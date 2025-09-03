package com.pgsample.pgapp;

import com.pgsample.pgapp.model.Account;
import com.pgsample.pgapp.model.AccountRequest;
import com.pgsample.pgapp.model.TransferRequest;
import com.pgsample.pgapp.repository.AccountRepository;
import com.pgsample.pgapp.service.AccountService;
import com.pgsample.pgapp.service.TransferService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.annotation.Commit;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(locations = "classpath:application.properties")
@Transactional
public class AccountServiceIntegrationTest {
    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransferService transferService;

    @BeforeEach
    void setUp() {
    }

    @Test
    @Rollback(false)
    void createAccount_ShouldPersistAccount() {
        accountRepository.deleteAll();
        // given
        AccountRequest request = new AccountRequest();
        request.setAccountId("ACC001");
        request.setBalance(new BigDecimal("1000.00"));

        // when
        Account savedAccount = accountService.createAccount(request);

        // then
        Account foundAccount = accountRepository.findByAccountNumber(savedAccount.getAccountNumber()).orElse(null);
        assertThat(foundAccount)
                .isNotNull()
                .satisfies(account -> {
                    assertThat(account.getAccountNumber()).isEqualTo("ACC001");
                    assertThat(account.getBalance()).isEqualTo(new BigDecimal("1000.00"));
                });

        // given
       request = new AccountRequest();
        request.setAccountId("ACC002");
        request.setBalance(new BigDecimal("1000.00"));

        // when
        savedAccount = accountService.createAccount(request);

        // then
        foundAccount = accountRepository.findByAccountNumber(savedAccount.getAccountNumber()).orElse(null);
        assertThat(foundAccount)
                .isNotNull()
                .satisfies(account -> {
                    assertThat(account.getAccountNumber()).isEqualTo("ACC002");
                    assertThat(account.getBalance()).isEqualTo(new BigDecimal("1000.00"));
                });

    }

    @Test
    @Rollback(false)
    void transferMoneyTest() throws InterruptedException, ExecutionException {
        TransferRequest request = new TransferRequest("ACC001","ACC002", new BigDecimal(10.0));

        ExecutorService executorService = Executors.newFixedThreadPool(10);
        List<Future<?>> tasks = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            tasks.add(executorService.submit(() -> {transferService.transfer(request);}));
        }
        executorService.shutdown();
        for (Future<?> task:tasks){
            try {
                task.get();
            }catch (ExecutionException e) {
                System.out.println("Task execution failed "+e);
                if (!(e.getCause() instanceof ObjectOptimisticLockingFailureException)){
                    throw new RuntimeException(e);
                }
            }
        }

        executorService.awaitTermination(10, TimeUnit.SECONDS);

    }



}
