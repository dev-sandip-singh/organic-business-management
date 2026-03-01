package com.business.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.business.entities.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    User findByUemail(String uemail);

}

