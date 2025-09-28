package com.dashboard.SOFFT.Dashboard.model;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "shipping")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Shipping {

  @Id
  @Builder.Default
  @Setter(AccessLevel.NONE)
  @Column(name = "uuid", nullable = false, unique = true, updatable = false)
  private String uuid = UUID.randomUUID().toString();

  // Port of Loading
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "portOfLoading", referencedColumnName = "uuid", nullable = false)
  private Port portOfLoading;

  // Port of Destination
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "portOfDestination", referencedColumnName = "uuid", nullable = false)
  private Port portOfDestination;
}
