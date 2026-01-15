package com.dashboard.SOFFT.Dashboard.repository.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "price", schema = "dbo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PriceEntity {

   @Id
   @Column(name = "uuid", nullable = false, unique = true, updatable = false)
   private String uuid;

   @Column(name = "currency", length = 30)
   private String currency;

   @Column(name = "amount")
   private Double amount;
}
