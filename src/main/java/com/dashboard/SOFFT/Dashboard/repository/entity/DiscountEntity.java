package com.dashboard.SOFFT.Dashboard.repository.entity;

import jakarta.persistence.*;
import java.util.UUID;
import lombok.*;

@Entity
@Data
@Table(name = "discount", schema = "dbo")
@NoArgsConstructor
@AllArgsConstructor
public class DiscountEntity {

   @Id
   @Column(name = "uuid", nullable = false, unique = true, updatable = false)
   private String uuid = UUID.randomUUID().toString();

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "price_uuid", referencedColumnName = "uuid")
   private PriceEntity price;
}
