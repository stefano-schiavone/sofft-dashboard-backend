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
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
  private final NominatimClient nominatimClient;

  private static final Map<String, String> COUNTRY_MAP =
      Map.ofEntries(
          Map.entry("DE", "Germany"),
          Map.entry("DEU", "Germany"),
          Map.entry("FR", "France"),
          Map.entry("FRA", "France"),
          Map.entry("ES", "Spain"),
          Map.entry("ESP", "Spain"),
          Map.entry("IT", "Italy"),
          Map.entry("ITA", "Italy"),
          Map.entry("NL", "Netherlands"),
          Map.entry("NLD", "Netherlands"),
          Map.entry("BE", "Belgium"),
          Map.entry("BEL", "Belgium"),
          Map.entry("PT", "Portugal"),
          Map.entry("PRT", "Portugal"),
          Map.entry("AT", "Austria"),
          Map.entry("AUT", "Austria"),
          Map.entry("CH", "Switzerland"),
          Map.entry("CHE", "Switzerland"),
          Map.entry("GB", "United Kingdom"),
          Map.entry("GBR", "United Kingdom"),
          Map.entry("UK", "United Kingdom"),
          Map.entry("IE", "Ireland"),
          Map.entry("IRL", "Ireland"),
          Map.entry("DK", "Denmark"),
          Map.entry("DNK", "Denmark"),
          Map.entry("SE", "Sweden"),
          Map.entry("SWE", "Sweden"),
          Map.entry("NO", "Norway"),
          Map.entry("NOR", "Norway"),
          Map.entry("FI", "Finland"),
          Map.entry("FIN", "Finland"),
          Map.entry("PL", "Poland"),
          Map.entry("POL", "Poland"),
          Map.entry("CZ", "Czechia"),
          Map.entry("CZE", "Czechia"),
          Map.entry("SK", "Slovakia"),
          Map.entry("SVK", "Slovakia"),
          Map.entry("HU", "Hungary"),
          Map.entry("HUN", "Hungary"),
          Map.entry("RO", "Romania"),
          Map.entry("ROU", "Romania"),
          Map.entry("BG", "Bulgaria"),
          Map.entry("BGR", "Bulgaria"),
          Map.entry("HR", "Croatia"),
          Map.entry("HRV", "Croatia"),
          Map.entry("RS", "Serbia"),
          Map.entry("SRB", "Serbia"),
          Map.entry("SI", "Slovenia"),
          Map.entry("SVN", "Slovenia"),
          Map.entry("AL", "Albania"),
          Map.entry("ALB", "Albania"),
          Map.entry("US", "United States"),
          Map.entry("USA", "United States"),
          Map.entry("CA", "Canada"),
          Map.entry("CAN", "Canada"),
          Map.entry("MX", "Mexico"),
          Map.entry("MEX", "Mexico"),
          Map.entry("BR", "Brazil"),
          Map.entry("BRA", "Brazil"),
          Map.entry("AR", "Argentina"),
          Map.entry("ARG", "Argentina"),
          Map.entry("CL", "Chile"),
          Map.entry("CHL", "Chile"),
          Map.entry("CO", "Colombia"),
          Map.entry("COL", "Colombia"),
          Map.entry("CN", "China"),
          Map.entry("CHN", "China"),
          Map.entry("JP", "Japan"),
          Map.entry("JPN", "Japan"),
          Map.entry("KR", "South Korea"),
          Map.entry("KOR", "South Korea"),
          Map.entry("IN", "India"),
          Map.entry("IND", "India"),
          Map.entry("HK", "Hong Kong"),
          Map.entry("HKG", "Hong Kong"),
          Map.entry("SG", "Singapore"),
          Map.entry("SGP", "Singapore"),
          Map.entry("TH", "Thailand"),
          Map.entry("THA", "Thailand"),
          Map.entry("ID", "Indonesia"),
          Map.entry("IDN", "Indonesia"),
          Map.entry("MY", "Malaysia"),
          Map.entry("MYS", "Malaysia"),
          Map.entry("PH", "Philippines"),
          Map.entry("PHL", "Philippines"),
          Map.entry("VN", "Vietnam"),
          Map.entry("VNM", "Vietnam"),
          Map.entry("AE", "United Arab Emirates"),
          Map.entry("ARE", "United Arab Emirates"),
          Map.entry("SA", "Saudi Arabia"),
          Map.entry("SAU", "Saudi Arabia"),
          Map.entry("IL", "Israel"),
          Map.entry("ISR", "Israel"),
          Map.entry("TR", "Turkey"),
          Map.entry("TUR", "Turkey"),
          Map.entry("ZA", "South Africa"),
          Map.entry("ZAF", "South Africa"),
          Map.entry("EG", "Egypt"),
          Map.entry("EGY", "Egypt"),
          Map.entry("MA", "Morocco"),
          Map.entry("MAR", "Morocco"),
          Map.entry("NG", "Nigeria"),
          Map.entry("NGA", "Nigeria"));

  @Override
  public SalesPerson findTopSalesPerson() {
    var salesPersonEntity = salesPersonRepository.findTopSalesPerson();
    return salesPersonMapper.toModel(salesPersonEntity);
  }

  @Override
  public List<SalesOfferMapLocationDto> findAllSalesOfferLocations(String countryIso) {
    List<SalesOfferMapLocationProjection> projections =
        salesOfferRepository.findAllSalesOfferMapLocations(countryIso);

    List<SalesOfferMapLocationDto> result = new ArrayList<>();
    int missingCoordsCount = 0;
    int updatedAddressCount = 0;
    int failedGeocodeCount = 0;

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

        String code = dto.getAddressCountryCode();
        String countryName = COUNTRY_MAP.getOrDefault(code, code);

        StringBuilder sb = new StringBuilder();
        if (dto.getAddressStreet() != null && !dto.getAddressStreet().isBlank())
          sb.append(dto.getAddressStreet()).append(", ");
        if (dto.getAddressZipCode() != null && !dto.getAddressZipCode().isBlank())
          sb.append(dto.getAddressZipCode()).append(" ");
        if (dto.getAddressCity() != null && !dto.getAddressCity().isBlank())
          sb.append(dto.getAddressCity()).append(", ");
        if (countryName != null && !countryName.isBlank()) sb.append(countryName);

        String addressQuery = sb.toString().trim();

        if (!addressQuery.isEmpty()) {
          try {
            Optional<double[]> coordsOpt =
                nominatimClient.geocodeFull(
                    dto.getAddressStreet(),
                    dto.getAddressZipCode(),
                    dto.getAddressCity(),
                    countryName);

            if (coordsOpt.isPresent()) {
              double[] c = coordsOpt.get();

              dto.setAddressLatitude(c[0]);
              dto.setAddressLongitude(c[1]);

              if (dto.getAddressUuid() != null) {
                try {
                  Optional<AddressEntity> aeOpt = addressRepository.findById(dto.getAddressUuid());
                  if (aeOpt.isPresent()) {
                    AddressEntity ae = aeOpt.get();
                    boolean changed = false;

                    BigDecimal newLat = BigDecimal.valueOf(c[0]);
                    BigDecimal newLon = BigDecimal.valueOf(c[1]);

                    if (!Objects.equals(ae.getLatitude(), newLat)) {
                      ae.setLatitude(newLat);
                      changed = true;
                    }
                    if (!Objects.equals(ae.getLongitude(), newLon)) {
                      ae.setLongitude(newLon);
                      changed = true;
                    }

                    if (changed) {
                      addressRepository.saveAndFlush(ae);
                      updatedAddressCount++;
                    }
                  }
                } catch (Exception ignored) {
                  failedGeocodeCount++;
                }
              }

              try {
                Thread.sleep(1100);
              } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
              }
            } else {
              failedGeocodeCount++;
            }
          } catch (Exception ignored) {
            failedGeocodeCount++;
          }
        }
      }

      result.add(dto);
    }

    return result;
  }

  public List<String> GetSalesOfferLocations() {
    return salesOfferRepository.GetSalesOfferLocations();
  }
}
