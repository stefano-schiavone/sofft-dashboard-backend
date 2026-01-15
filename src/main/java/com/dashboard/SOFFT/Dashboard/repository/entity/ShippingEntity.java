package com.dashboard.SOFFT.Dashboard.repository.entity;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "shipping", schema = "dbo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ShippingEntity {

   @Id
   @Column(name = "uuid", nullable = false, unique = true, updatable = false)
   private String uuid = UUID.randomUUID().toString();

   // Port of Loading
   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "port_of_loading", referencedColumnName = "uuid", nullable = false)
   private PortEntity portOfLoading;

   // Port of Destination
   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "port_of_destination", referencedColumnName = "uuid", nullable = false)
   private PortEntity portOfDestination;
}
