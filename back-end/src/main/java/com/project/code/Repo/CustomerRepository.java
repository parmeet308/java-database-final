package com.project.code.Repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.code.Model.Customer;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Customer findByEmail(String email);

    // Named findByid (lowercase "id") because JpaRepository already declares
    // Optional<Customer> findById(Long id); redeclaring it with a different
    // return type does not compile.
    Customer findByid(Long id);
}
