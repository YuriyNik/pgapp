package com.pgsample.pgapp.service;

import com.pgsample.pgapp.exception.AccountNotFoundException;
import com.pgsample.pgapp.exception.InsufficientFundsException;
import com.pgsample.pgapp.model.Account;
import com.pgsample.pgapp.model.TransferRequest;
import com.pgsample.pgapp.repository.AccountRepository;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TransferService {
    private static final int MAX_RETRIES = 5;
    private static final long RETRY_DELAY = 100;

    private final AccountRepository accountRepository;

    public TransferService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }
    @Transactional(propagation = Propagation.REQUIRES_NEW,
            noRollbackFor = ObjectOptimisticLockingFailureException.class)
    public void transfer(TransferRequest request) {
        int attempts = 0;
        Exception lastException = null;

        while (attempts< MAX_RETRIES) {
            try {
                doTransfer(request);
                return;
            } catch (Exception e) {
                lastException = e;
                System.out.println("Transfer error: " + e.getClass().getName() + ";full exception" + e);
                if (e instanceof ObjectOptimisticLockingFailureException) {
                    System.out.println("ObjectOptimisticLockingFailureException retry the transaction");
                    attempts++;
                    if (attempts == MAX_RETRIES) {
                        throw new RuntimeException("Failed to transfer after " + MAX_RETRIES + " attempts", e);
                    }
                    try {
                        Thread.sleep(RETRY_DELAY * attempts);
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Transfer interrupted", ex);
                    }
                } else {
                    throw new IllegalArgumentException(e);
                }
            }
        }
        throw new RuntimeException("Failed to transfer after " + MAX_RETRIES + " attempts", lastException);
    }
    private void doTransfer(TransferRequest request) throws Exception{
        Account fromAccount = accountRepository.findByAccountNumber(request.getFromAccount()).orElseThrow(() -> new AccountNotFoundException("Account not found: " + request.getFromAccount()));
        Account toAccount = accountRepository.findByAccountNumber(request.getToAccount()).orElseThrow(() -> new AccountNotFoundException("Account not found: " + request.getToAccount()));
        if (fromAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientFundsException("Insufficient funds in account: " + request.getFromAccount());
        }
        fromAccount.setBalance(fromAccount.getBalance().subtract(request.getAmount()));
        toAccount.setBalance(toAccount.getBalance().add(request.getAmount()));
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
    }
}
