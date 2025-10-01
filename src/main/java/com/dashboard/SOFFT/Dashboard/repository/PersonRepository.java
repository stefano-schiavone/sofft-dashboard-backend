package com.dashboard.SOFFT.Dashboard.repository; // Corrected package

import com.dashboard.SOFFT.Dashboard.model.Person; // Corrected import
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonRepository extends JpaRepository<Person, String> {
    // Spring Data JPA provides all the necessary methods like save(), findAll(), etc.
}