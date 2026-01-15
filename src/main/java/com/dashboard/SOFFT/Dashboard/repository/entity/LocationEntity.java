package com.dashboard.SOFFT.Dashboard.repository.entity;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "location", schema = "dbo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LocationEntity {

   @Id
   @Column(name = "uuid", nullable = false, unique = true, updatable = false)
   private String uuid = UUID.randomUUID().toString();

   @Column(name = "isAllowToPickup")
   private Boolean isAllowToPickup;

   @Column(name = "isAllowToView")
   private Boolean isAllowToView;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "address_uuid", referencedColumnName = "uuid", nullable = false)
   private AddressEntity address;
}
