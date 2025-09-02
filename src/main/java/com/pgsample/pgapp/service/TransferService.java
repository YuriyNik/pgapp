package com.pgsample.pgapp.service;

import com.pgsample.pgapp.exception.AccountNotFoundException;
import com.pgsample.pgapp.exception.InsufficientFundsException;
import com.pgsample.pgapp.model.Account;
import com.pgsample.pgapp.model.TransferRequest;
import com.pgsample.pgapp.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TransferService {
    private final AccountRepository accountRepository;

    public TransferService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public void transfer(TransferRequest request) {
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
