package com.dashboard.SOFFT.Dashboard.repository; // Corrected package

// Corrected import
import com.dashboard.SOFFT.Dashboard.repository.entity.PersonEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonRepository extends JpaRepository<PersonEntity, String> {
  // Spring Data JPA provides all the necessary methods like save(), findAll(), etc.
}

