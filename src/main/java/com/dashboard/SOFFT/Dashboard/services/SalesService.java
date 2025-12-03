package com.dashboard.SOFFT.Dashboard.services;

import com.dashboard.SOFFT.Dashboard.dto.SalesOfferMapLocationDto;
import com.dashboard.SOFFT.Dashboard.model.SalesPerson;
import com.dashboard.SOFFT.Dashboard.repository.AddressRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesOfferRepository;
import com.dashboard.SOFFT.Dashboard.repository.SalesPersonRepository;
import com.dashboard.SOFFT.Dashboard.repository.entity.AddressEntity;
import com.dashboard.SOFFT.Dashboard.repository.mapper.SalesPersonMapper;
import com.dashboard.SOFFT.Dashboard.repository.projection.SalesOfferMapLocationProjection;
import com.dashboard.SOFFT.Dashboard.services.interfaces.ISalesService;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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

   /**
    * NOTE: synchronous geocoding removed. This method now marks addresses that
    * miss coordinates as
    * IN_PROGRESS so the GeocodeWorker will pick them up asynchronously.
    */
   @Override
   public List<SalesOfferMapLocationDto> findAllSalesOfferLocations(String countryIso) {
      List<SalesOfferMapLocationProjection> projections = salesOfferRepository
            .findAllSalesOfferMapLocations(countryIso);

      List<SalesOfferMapLocationDto> result = new ArrayList<>();
      int missingCoordsCount = 0;
      int markedForAsyncCount = 0;

      for (SalesOfferMapLocationProjection p : projections) {
         SalesOfferMapLocationDto dto = new SalesOfferMapLocationDto();

         dto.setSalesOfferUuid(p.getSalesOfferUuid());
         dto.setCustomerCompanyName(p.getCustomerCompanyName());
         dto.setAddressUuid(p.getAddressUuid());
         dto.setAddressCountryCode(p.getAddressCountryCode());
         dto.setAddressCity(p.getAddressCity());
         dto.setAddressStreet(p.getAddressStreet());
         dto.setAddressZipCode(p.getAddressZipCode());
         dto.setAddressLatitude(p.getAddressLatitude());
         dto.setAddressLongitude(p.getAddressLongitude());

         if (dto.getAddressLatitude() == null || dto.getAddressLongitude() == null) {
            missingCoordsCount++;

            // Mark the corresponding address entity for async geocoding (if an address uuid
            // exists)
            if (dto.getAddressUuid() != null) {
               try {
                  Optional<AddressEntity> aeOpt = addressRepository.findById(dto.getAddressUuid());
                  if (aeOpt.isPresent()) {
                     AddressEntity ae = aeOpt.get();

                     // Only change if geocodeStatus isn't already IN_PROGRESS
                     if (!"IN_PROGRESS".equals(ae.getGeocodeStatus())) {
                        ae.setGeocodeStatus("IN_PROGRESS");
                        addressRepository.saveAndFlush(ae);
                        markedForAsyncCount++;
                        System.out.println(
                              "SalesService: marked address " + ae.getUuid() + " as IN_PROGRESS for async geocoding");
                     } else {
                        System.out.println("SalesService: address " + ae.getUuid() + " already IN_PROGRESS");
                     }
                  } else {
                     System.out.println("SalesService: address uuid " + dto.getAddressUuid() + " not found");
                  }
               } catch (Exception e) {
                  System.out.println("SalesService: failed to mark address " + dto.getAddressUuid()
                        + " for async geocoding: " + e.getMessage());
               }
            } else {
               System.out.println("SalesService: no address uuid available for sales offer " + dto.getSalesOfferUuid());
            }
         }

         result.add(dto);
      }

      System.out.println("SalesService: total projections=" + projections.size() + " missingCoords="
            + missingCoordsCount + " markedForAsync=" + markedForAsyncCount);

      return result;
   }

   public List<String> GetSalesOfferLocations() {
      return salesOfferRepository.GetSalesOfferLocations();
   }
}
