package com.pgsample.pgapp.service;

import com.pgsample.pgapp.model.Account;
import com.pgsample.pgapp.model.AccountRequest;
import com.pgsample.pgapp.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AccountService {
    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public Account createAccount(AccountRequest request) {
        Account account = new Account();
        account.setAccountNumber(request.getAccountId());
        account.setBalance(request.getBalance());
        accountRepository.save(account);
        return account;
    }
}