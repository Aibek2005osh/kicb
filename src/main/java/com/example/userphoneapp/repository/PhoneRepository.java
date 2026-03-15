package com.example.userphoneapp.repository;

import com.example.userphoneapp.entity.Phone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PhoneRepository extends JpaRepository<Phone, Long> {

    List<Phone> findByUserId(Long userId);

    @Query("SELECT p FROM Phone p JOIN FETCH p.user ORDER BY p.id")
    List<Phone> findAllWithUser();

    boolean existsByPhoneNumberAndIdNot(String phoneNumber, Long id);

    boolean existsByPhoneNumber(String phoneNumber);
}