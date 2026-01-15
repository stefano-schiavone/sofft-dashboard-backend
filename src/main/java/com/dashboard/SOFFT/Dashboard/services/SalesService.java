package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.dto.SalesOfferMapLocationDto;
import com.dashboard.SOFFT.Dashboard.model.SalesPerson;
import com.dashboard.SOFFT.Dashboard.repository.AddressRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesPersonRepository;
import com.dashboard.SOFFT.Dashboard.repository.entity.AddressEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferEntity;
import com.dashboard.SOFFT.Dashboard.repository.mapper.SalesPersonMapper;
import com.dashboard.SOFFT.Dashboard.services.interfaces.ISalesService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
@Slf4j
public class SalesService implements ISalesService {

   private final SalesPersonRepository salesPersonRepository;
   private final SalesOfferRepository salesOfferRepository;
   private final AddressRepository addressRepository;
   private final SalesPersonMapper salesPersonMapper;

   @Override
   public SalesPerson findTopSalesPerson() {
      var salesPersonEntity = salesPersonRepository.findTopSalesPerson();
      return salesPersonMapper.toModel(salesPersonEntity);
   }

   // existing single-arg delegates to the three-arg variant
   @Override
   public List<SalesOfferMapLocationDto> findAllSalesOfferLocations(String countryIso) {
      return findAllSalesOfferLocations(countryIso, null, null);
   }

   @Override
   public List<SalesOfferMapLocationDto> findAllSalesOfferLocations(String countryIso, LocalDateTime startDate,
         LocalDateTime endDate) {
      // Use the JPQL method which respects date filters
      List<SalesOfferEntity> offers = salesOfferRepository.findOffersWithAddressByCountryAndDate(countryIso, startDate,
            endDate);

      List<SalesOfferMapLocationDto> result = new ArrayList<>();
      int missingCoordsCount = 0;
      int markedForAsyncCount = 0;

      for (SalesOfferEntity so : offers) {
         SalesOfferMapLocationDto dto = new SalesOfferMapLocationDto();
         dto.setSalesOfferUuid(so.getUuid());
         dto.setCustomerCompanyName(so.getCustomerCompany() != null ? so.getCustomerCompany().getName() : null);

         // Choose first address (if a company has multiple addresses you may want a
         // different strategy)
         var addresses = (so.getCustomerCompany() != null) ? so.getCustomerCompany().getAddresses() : null;
         AddressEntity chosen = null;
         if (addresses != null && !addresses.isEmpty()) {
            chosen = addresses.iterator().next(); // first address
         }

         if (chosen != null) {
            dto.setAddressUuid(chosen.getUuid());
            dto.setAddressCountryCode(chosen.getCountryCode());
            dto.setAddressCity(chosen.getCity());
            dto.setAddressStreet(chosen.getStreet());
            dto.setAddressZipCode(chosen.getZipCode());
            dto.setAddressLatitude(chosen.getLatitude().doubleValue());
            dto.setAddressLongitude(chosen.getLongitude().doubleValue());
         } else {
            dto.setAddressUuid(null);
         }

         if (dto.getAddressLatitude() == null || dto.getAddressLongitude() == null) {
            missingCoordsCount++;

            // Mark the corresponding address entity for async geocoding (if an address uuid
            // exists)
            if (dto.getAddressUuid() != null) {
               try {
                  Optional<AddressEntity> aeOpt = addressRepository.findById(UUID.fromString(dto.getAddressUuid()));
                  if (aeOpt.isPresent()) {
                     AddressEntity ae = aeOpt.get();

                     // Only change if geocodeStatus isn't already IN_PROGRESS
                     if (!"IN_PROGRESS".equals(ae.getGeocodeStatus())) {
                        ae.setGeocodeStatus("IN_PROGRESS");
                        addressRepository.saveAndFlush(ae);
                        markedForAsyncCount++;
                        log.info("SalesService: marked address {} as IN_PROGRESS for async geocoding", ae.getUuid());
                     } else {
                        log.debug("SalesService: address {} already IN_PROGRESS", ae.getUuid());
                     }
                  } else {
                     log.debug("SalesService: address uuid {} not found", dto.getAddressUuid());
                  }
               } catch (Exception e) {
                  log.warn("SalesService: failed to mark address {} for async geocoding: {}", dto.getAddressUuid(),
                        e.getMessage());
               }
            } else {
               log.debug("SalesService: no address uuid available for sales offer {}", dto.getSalesOfferUuid());
            }
         }

         result.add(dto);
      }

      log.info("SalesService: returned offers={}, missingCoords={}, markedForAsync={}", offers.size(),
            missingCoordsCount, markedForAsyncCount);

      return result;
   }

   /**
    * Returns a HashMap mapping country_code -> number of offers, optionally
    * filtered by date range.
    */
   @Override
   public HashMap<String, Integer> getSalesOfferNumbers(LocalDateTime startDate, LocalDateTime endDate) {
      // Use a repository helper that returns the country codes in the date range
      List<String> locations = salesOfferRepository.GetSalesOfferLocationsByDate(startDate, endDate);
      HashMap<String, Integer> numbersMap = new HashMap<>();

      for (String loc : locations) {
         int currentNumber = numbersMap.getOrDefault(loc, 0);
         numbersMap.put(loc, currentNumber + 1);
      }

      numbersMap.remove(null);

      log.debug("SalesService:getSalesOfferNumbers -> {}", numbersMap);

      return numbersMap;
   }

   public List<String> GetSalesOfferLocations() {
      return salesOfferRepository.GetSalesOfferLocations();
   }
}
