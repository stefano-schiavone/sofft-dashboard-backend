package com.dashboard.SOFFT.Dashboard.model;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "port")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Port {

  @Id
  @Builder.Default
  @Setter(AccessLevel.NONE)
  @Column(name = "uuid", nullable = false, unique = true, updatable = false)
  private String uuid = UUID.randomUUID().toString();

  @Column(name = "countryCode", length = 10)
  private String countryCode;

  @Column(name = "city", length = 50)
  private String city;

  @Column(name = "street", length = 70)
  private String street;

  @Column(name = "zipCode", length = 10)
  private String zipCode;
}
