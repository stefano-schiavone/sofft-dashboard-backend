package com.dashboard.SOFFT.Dashboard.model;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "location")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Location {

  @Id
  @Builder.Default
  @Setter(AccessLevel.NONE)
  @Column(name = "uuid", nullable = false, unique = true, updatable = false)
  private String uuid = UUID.randomUUID().toString();

  @Column(name = "isAllowToPickup")
  private Boolean isAllowToPickup;

  @Column(name = "isAllowToView")
  private Boolean isAllowToView;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "address_uuid", referencedColumnName = "uuid", nullable = false)
  private Address address;
}
