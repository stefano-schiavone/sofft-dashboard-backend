package com.dashboard.SOFFT.Dashboard.model;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "price")
@Getter
@Setter
@NoArgsConstructor // Needed for JPA
@AllArgsConstructor
@Builder
public class Price {

  @Id
  @Builder.Default
  @Setter(AccessLevel.NONE)
  @Column(name = "uuid", nullable = false, unique = true, updatable = false)
  private String uuid = UUID.randomUUID().toString();

  @Column(name = "currency", length = 30)
  private String currency;

  @Column(name = "amount")
  private Double amount;
}
