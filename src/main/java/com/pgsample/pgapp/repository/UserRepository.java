package com.pgsample.pgapp.repository;

import com.pgsample.pgapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
