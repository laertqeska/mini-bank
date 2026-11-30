package com.example.mini_bank.presentation.exceptions;

import com.example.mini_bank.application.exceptions.EmailAlreadyUsedException;
import com.example.mini_bank.application.exceptions.IdempotencyConflictException;
import com.example.mini_bank.domain.exceptions.AccountNotActiveException;
import com.example.mini_bank.domain.exceptions.CurrencyMismatchException;
import com.example.mini_bank.domain.exceptions.InsufficientFundsException;
import com.example.mini_bank.infrastructure.exceptions.AccountNotFoundException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EmailAlreadyUsedException.class)
    public ProblemDetail handleEmailTaken(EmailAlreadyUsedException ex) {
        return problem(
                HttpStatus.CONFLICT,
                "EMAIL_ALREADY_USED",
                ex.getMessage()
        );
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleBadCredentials(BadCredentialsException ex) {
        return problem(
                HttpStatus.UNAUTHORIZED,
                "INVALID_CREDENTIALS",
                "Invalid email or password"
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleDenied(AccessDeniedException ex) {
        return problem(
                HttpStatus.FORBIDDEN,
                "FORBIDDEN",
                "You do not have permission to do this"
        );
    }

    @ExceptionHandler(AccountNotFoundException.class)
    public ProblemDetail handleAccountNotFound(AccountNotFoundException ex) {
        return problem(
                HttpStatus.NOT_FOUND,
                "ACCOUNT_NOT_FOUND",
                ex.getMessage()
        );
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ProblemDetail handleInsufficientFunds(
            InsufficientFundsException ex
    ) {
        return problem(
                HttpStatus.CONFLICT,
                "INSUFFICIENT_FUNDS",
                ex.getMessage()
        );
    }

    @ExceptionHandler(AccountNotActiveException.class)
    public ProblemDetail handleInactiveAccount(
            AccountNotActiveException ex
    ) {
        return problem(
                HttpStatus.CONFLICT,
                "ACCOUNT_NOT_ACTIVE",
                ex.getMessage()
        );
    }

    @ExceptionHandler(IdempotencyConflictException.class)
    public ProblemDetail handleIdempotencyConflict(
            IdempotencyConflictException ex
    ) {
        return problem(
                HttpStatus.CONFLICT,
                "IDEMPOTENCY_CONFLICT",
                ex.getMessage()
        );
    }

    @ExceptionHandler(CurrencyMismatchException.class)
    public ProblemDetail handleCurrencyMismatch(
            CurrencyMismatchException ex
    ) {
        return problem(
                HttpStatus.UNPROCESSABLE_CONTENT,
                "CURRENCY_MISMATCH",
                ex.getMessage()
        );
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ProblemDetail handleOptimisticLock(
            OptimisticLockingFailureException ex
    ) {
        return problem(
                HttpStatus.CONFLICT,
                "CONCURRENT_MODIFICATION",
                "The account was modified concurrently. Retry the operation."
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(
            MethodArgumentNotValidException ex
    ) {
        String detail = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining("; "));

        return problem(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_FAILED",
                detail
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(
            IllegalArgumentException ex
    ) {
        return problem(
                HttpStatus.BAD_REQUEST,
                "INVALID_REQUEST",
                ex.getMessage()
        );
    }

    private ProblemDetail problem(
            HttpStatus status,
            String code,
            String detail
    ) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(
                status,
                detail
        );

        pd.setProperty("error", code);

        return pd;
    }
}