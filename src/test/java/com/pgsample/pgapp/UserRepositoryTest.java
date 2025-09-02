package com.pgsample.pgapp;

import com.pgsample.pgapp.model.User;
import com.pgsample.pgapp.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository repo;

    @Test
    void testSaveUser() {
        User user = new User();
        user.setName("Alice");
        user.setEmail("alice@example.com");
        repo.save(user);

        assertThat(repo.findAll()).hasSize(1);
    }
}
