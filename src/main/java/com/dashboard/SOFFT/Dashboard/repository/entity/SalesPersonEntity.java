package com.dashboard.SOFFT.Dashboard.repository.entity;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "sales_person")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SalesPersonEntity {

  @Id
  @Setter(AccessLevel.NONE)
  @Column(name = "uuid", nullable = false, unique = true, updatable = false)
  private String uuid = UUID.randomUUID().toString();

  @Column(name = "name", length = 50)
  private String name;

  @Column(name = "email", length = 100)
  private String email;

  @Column(name = "phoneNumber", length = 20)
  private String phoneNumber;

  @Column(name = "type")
  private Integer type;

  @Column(name = "id")
  private Integer id;
}
