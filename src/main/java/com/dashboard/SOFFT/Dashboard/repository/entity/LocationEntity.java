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

   @Column(name = "is_allow_to_pickup")
   private Boolean isAllowToPickup;

   @Column(name = "is_allow_to_view")
   private Boolean isAllowToView;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "address_uuid", referencedColumnName = "uuid", nullable = false)
   private AddressEntity address;
}
