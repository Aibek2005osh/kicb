package com.example.userphoneapp.repository;

import com.example.userphoneapp.entity.User;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);

    @Query("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.phones ORDER BY u.id")
    List<User> findAllWithPhones();
}