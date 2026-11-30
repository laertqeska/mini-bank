package com.example.mini_bank.application;

import com.example.mini_bank.application.exceptions.IdempotencyConflictException;
import com.example.mini_bank.domain.entities.*;
import com.example.mini_bank.domain.valueObjects.*;
import com.example.mini_bank.infrastructure.repository.AccountRepository;
import com.example.mini_bank.infrastructure.exceptions.AccountNotFoundException;
import com.example.mini_bank.infrastructure.repository.*;
import com.example.mini_bank.presentation.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;


import java.util.ArrayList;
import java.util.List;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Currency;
import java.util.HexFormat;
import java.util.Locale;

@Service
public class MoneyMovementService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final TransferRepository transferRepository;
    private final TransactionRepository transactionRepository;
    private final IdempotencyRecordRepository idempotencyRepository;

    public MoneyMovementService(
            AccountRepository accountRepository,
            UserRepository userRepository,
            TransferRepository transferRepository,
            TransactionRepository transactionRepository,
            IdempotencyRecordRepository idempotencyRepository
    ) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
        this.transferRepository = transferRepository;
        this.transactionRepository = transactionRepository;
        this.idempotencyRepository = idempotencyRepository;
    }

    // ADMIN teller deposit
    @Transactional
    public TransactionResponse deposit(Long accountId, MoneyRequest request) {

        Account account = lockAccount(accountId);
        Money amount = toMoney(request);

        account.deposit(amount);

        Transaction transaction = Transaction.deposit(
                account.getId(),
                amount,
                account.getBalance()
        );

        return TransactionResponse.from(
                transactionRepository.save(transaction)
        );
    }

    // Customer withdrawal
    @Transactional
    public TransactionResponse withdraw(
            Long userId,
            Long accountId,
            MoneyRequest request
    ) {

        Account account = lockAccount(accountId);

        ensureOwnership(account, userId);

        Money amount = toMoney(request);

        account.withdraw(amount);

        Transaction transaction = Transaction.withdraw(
                account.getId(),
                amount,
                account.getBalance()
        );

        return TransactionResponse.from(
                transactionRepository.save(transaction)
        );
    }


    @Transactional
    public TransferResponse transfer(
            Long userId,
            String idempotencyKey,
            TransferRequest request
    ) {

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException(
                    "Idempotency-Key header is required"
            );
        }

        IdempotencyKey key = IdempotencyKey.of(idempotencyKey);

        User user = userRepository.findByIdForUpdate(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND)
                );

        Money amount = new Money(
                request.amount(),
                Currency.getInstance(
                        request.currency().toUpperCase(Locale.ROOT)
                )
        );

        String requestHash = createRequestHash(request);


        var existing = idempotencyRepository.findByUserAndKey(
                userId,
                key.value()
        );

        if (existing.isPresent()) {
            IdempotencyRecord record = existing.get();

            if (!record.getRequestHash().equals(requestHash)) {
                throw new IdempotencyConflictException(
                        "Idempotency key was already used with different request data"
                );
            }

            if (record.getTransferId() == null) {
                throw new IllegalStateException(
                        "Completed idempotency record has no transfer"
                );
            }

            Transfer previousTransfer = transferRepository
                    .findById(record.getTransferId())
                    .orElseThrow(() ->
                            new IllegalStateException(
                                    "Original transfer could not be found"
                            )
                    );

            return TransferResponse.from(previousTransfer);
        }

        Long fromId = request.fromAccountId();
        Long toId = request.toAccountId();

        if (fromId.equals(toId)) {
            throw new IllegalArgumentException(
                    "Cannot transfer to the same account"
            );
        }

        Long firstId = Math.min(fromId, toId);
        Long secondId = Math.max(fromId, toId);

        Account first = lockAccount(firstId);
        Account second = lockAccount(secondId);

        Account fromAccount = fromId.equals(firstId) ? first : second;
        Account toAccount = toId.equals(firstId) ? first : second;

        ensureOwnership(fromAccount, userId);

        if (!fromAccount.getBalance().currency()
                .equals(toAccount.getBalance().currency())) {
            throw new IllegalArgumentException(
                    "Source and destination accounts must use the same currency"
            );
        }

        if (!fromAccount.getBalance().currency()
                .equals(amount.currency())) {
            throw new IllegalArgumentException(
                    "Transfer currency must match account currency"
            );
        }

        Transfer transfer = Transfer.create(
                fromAccount,
                toAccount,
                amount
        );


        transfer = transferRepository.saveAndFlush(transfer);

        fromAccount.withdraw(amount);
        toAccount.deposit(amount);

        Transaction debit = Transaction.transferOut(
                fromAccount.getId(),
                amount,
                fromAccount.getBalance(),
                transfer.getId()
        );

        Transaction credit = Transaction.transferIn(
                toAccount.getId(),
                amount,
                toAccount.getBalance(),
                transfer.getId()
        );

        transactionRepository.save(debit);
        transactionRepository.save(credit);

        transfer.complete();

        IdempotencyRecord record = IdempotencyRecord.create(
                user,
                key,
                requestHash
        );

        record.complete(transfer.getId(), 201);

        idempotencyRepository.save(record);

        return TransferResponse.from(transfer);
    }

    @Transactional(readOnly = true)
    public TransferResponse getTransfer(Long transferId, Long userId) {

        Transfer transfer = transferRepository.findById(transferId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND)
                );

        boolean isSender = transfer.getFromAccount()
                .getUserId().equals(userId);

        boolean isRecipient = transfer.getToAccount()
                .getUserId().equals(userId);

        if (!isSender && !isRecipient) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        return TransferResponse.from(transfer);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getAccountTransactions(
            Long accountId,
            Long userId,
            EntryType type,
            java.time.Instant from,
            java.time.Instant to,
            int page,
            int size
    ) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(AccountNotFoundException::new);

        ensureOwnership(account, userId);

        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException(
                    "from must not be after to"
            );
        }

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Invalid pagination parameters"
            );
        }

        Specification<Transaction> specification = (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            predicates.add(
                    cb.equal(root.get("accountId"), accountId)
            );

            if (type != null) {
                predicates.add(
                        cb.equal(root.get("entryType"), type)
                );
            }

            if (from != null) {
                predicates.add(
                        cb.greaterThanOrEqualTo(
                                root.get("createdAt"),
                                from
                        )
                );
            }

            if (to != null) {
                predicates.add(
                        cb.lessThanOrEqualTo(
                                root.get("createdAt"),
                                to
                        )
                );
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return transactionRepository.findAll(
                        specification,
                        PageRequest.of(
                                page,
                                size,
                                Sort.by(Sort.Direction.DESC, "createdAt")
                        )
                )
                .map(TransactionResponse::from);
    }

    @Transactional(readOnly = true)
    public TransactionResponse getTransaction(
            Long transactionId,
            Long userId
    ) {

        Transaction transaction = transactionRepository
                .findById(transactionId)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND)
                );

        Account account = accountRepository.findById(
                transaction.getAccountId()
        ).orElseThrow(AccountNotFoundException::new);

        ensureOwnership(account, userId);

        return TransactionResponse.from(transaction);
    }

    private Account lockAccount(Long accountId) {
        return accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(AccountNotFoundException::new);
    }

    private void ensureOwnership(Account account, Long userId) {
        if (!account.getUserId().equals(userId)) {
            throw new AccountNotFoundException();
        }
    }

    private Money toMoney(MoneyRequest request) {
        return new Money(
                request.amount(),
                Currency.getInstance(
                        request.currency().toUpperCase(Locale.ROOT)
                )
        );
    }

    private String createRequestHash(TransferRequest request) {

        String canonicalRequest =
                request.fromAccountId() + "|" +
                        request.toAccountId() + "|" +
                        request.amount().stripTrailingZeros().toPlainString() + "|" +
                        request.currency().toUpperCase(Locale.ROOT);

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    canonicalRequest.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm unavailable",
                    exception
            );
        }
    }
}