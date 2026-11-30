package com.example.mini_bank.application;

import com.example.mini_bank.domain.entities.Account;
import com.example.mini_bank.domain.services.IbanGenerator;
import com.example.mini_bank.domain.valueObjects.Iban;
import com.example.mini_bank.infrastructure.AccountNumberGenerator;
import com.example.mini_bank.infrastructure.repository.AccountRepository;
import com.example.mini_bank.infrastructure.exceptions.AccountNotFoundException;
import com.example.mini_bank.presentation.CreateAccountRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final AccountNumberGenerator accountNumberGenerator;

    public AccountService(AccountRepository accountRepository, AccountNumberGenerator accountNumberGenerator){
        this.accountRepository = accountRepository;
        this.accountNumberGenerator = accountNumberGenerator;
    }

    @Transactional
    public Account createAccount(Long userId, CreateAccountRequest request){
        Objects.requireNonNull(request,"request cannot be null");
        String accountNumber = accountNumberGenerator.generate();
        Iban iban = IbanGenerator.generateIban(accountNumber);
        Account account =  Account.open(userId,iban,request.currency());
        account = accountRepository.save(account);
        return account;
    }

    public Account getOwnedAccount(Long accountId, Long userId){
        return accountRepository.findById(accountId)
                .filter(a -> a.getUserId().equals(userId))
                .orElseThrow(() -> new AccountNotFoundException());
    }

    @Transactional(readOnly = true)
    public List<Account> getAccounts(Long userId) {
        return accountRepository.findByUserIdOrderByIdDesc(userId);
    }
}
