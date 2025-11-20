package com.dashboard.SOFFT.dataFaker;

import com.dashboard.SOFFT.Dashboard.repository.entity.AddressEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.CrossSellProductEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.CustomerCompanyEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.DeliveryEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.DepotEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.DiscountEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.LocationEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.PersonEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.PortEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.PriceBreakdownEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.PriceEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.ProductEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferLineEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.SalesOfferOrderEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.SalesPersonEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.SellerEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.ShippingEntity;
import com.dashboard.SOFFT.Dashboard.repository.entity.UserEntity;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import net.datafaker.Faker;
import org.springframework.stereotype.Service;

@Service
public class DataFakerService {

  private final Faker faker;
  private final AtomicInteger contactAddressIdCounter = new AtomicInteger(1);
  private final AtomicInteger companyContactIdCounter = new AtomicInteger(1);
  private final AtomicInteger personContactIdCounter = new AtomicInteger(1);
  private final AtomicInteger ticketIdCounter = new AtomicInteger(1000);
  private final AtomicInteger depotIdCounter = new AtomicInteger(1);
  private final AtomicInteger productIdCounter = new AtomicInteger(1);
  private final AtomicInteger truckIdCounter = new AtomicInteger(1);
  private List<AddressEntity> predefinedAddresses;

  public DataFakerService() {
    this.faker = new Faker();
    this.predefinedAddresses = loadAddressesFromJson();
  }

  // Generate multiple entities
  public <T> List<T> generateEntities(Class<T> entityClass, int count) {
    List<T> entities = new ArrayList<>();
    for (int i = 0; i < count; i++) {
      entities.add(generateEntity(entityClass));
    }
    return entities;
  }

  @SuppressWarnings("unchecked")
  public <T> T generateEntity(Class<T> entityClass) {
    return (T)
        switch (entityClass.getSimpleName()) {
          case "AddressEntity" -> generateAddressEntity();
          case "CustomerCompanyEntity" -> generateCustomerCompanyEntity();
          case "PersonEntity" -> generatePersonEntity();
          case "PriceEntity" -> generatePriceEntity();
          case "PriceBreakdownEntity" -> generatePriceBreakdownEntity();
          case "ProductEntity" -> generateProductEntity();
          case "LocationEntity" -> generateLocationEntity();
          case "DepotEntity" -> generateDepotEntity();
          case "SellerEntity" -> generateSellerEntity();
          case "SalesPersonEntity" -> generateSalesPersonEntity();
          case "PortEntity" -> generatePortEntity();
          case "ShippingEntity" -> generateShippingEntity();
          case "DeliveryEntity" -> generateDeliveryEntity();
          case "DiscountEntity" -> generateDiscountEntity();
          case "CrossSellProductEntity" -> generateCrossSellProductEntity();
          case "SalesOfferLineEntity" -> generateSalesOfferLineEntity();
          case "SalesOfferEntity" -> generateSalesOfferEntity();
          case "SalesOfferOrderEntity" -> generateSalesOfferOrderEntity();
          case "UserEntity" -> generateUserEntity();
          default ->
              throw new IllegalArgumentException(
                  "Unsupported entity type: " + entityClass.getSimpleName());
        };
  }

  private List<AddressEntity> loadAddressesFromJson() {
    try {
      ObjectMapper mapper = new ObjectMapper();
      InputStream input = getClass().getResourceAsStream("/data/addresses.json");
      return Arrays.asList(mapper.readValue(input, AddressEntity[].class));
    } catch (Exception e) {
      throw new RuntimeException("Failed to load addresses.json", e);
    }
  }

  private AtomicInteger addressIndex = new AtomicInteger(0);

  public AddressEntity generateAddressEntity() {

    int index = addressIndex.getAndUpdate(i -> (i + 1) % predefinedAddresses.size());

    AddressEntity source = predefinedAddresses.get(index);

    AddressEntity address = new AddressEntity();

    // Preserve the UUID from the JSON dataset when present, otherwise generate a new one
    if (source.getUuid() != null && !source.getUuid().isBlank()) {
      address.setUuid(source.getUuid());
    } else {
      address.setUuid(UUID.randomUUID().toString());
    }

    // Preserve contactAddressId if present; otherwise generate a fallback id
    if (source.getContactAddressId() != null) {
      address.setContactAddressId(source.getContactAddressId());
    } else {
      address.setContactAddressId(contactAddressIdCounter.getAndIncrement());
    }

    address.setCompanyName(source.getCompanyName());
    address.setCountryCode(source.getCountryCode());
    address.setCity(source.getCity());
    address.setStreet(source.getStreet());
    address.setZipCode(source.getZipCode());
    address.setArea(source.getArea());
    address.setType(source.getType());

    // preserve geolocation if present
    address.setLatitude(source.getLatitude());
    address.setLongitude(source.getLongitude());

    // customerCompany will be set when creating relationships (so keep null here)
    address.setCustomerCompany(null);

    return address;
  }

  // Customer Company Entity Faker
  public CustomerCompanyEntity generateCustomerCompanyEntity() {
    CustomerCompanyEntity company = new CustomerCompanyEntity();
    company.setUuid(UUID.randomUUID().toString());
    company.setName(faker.company().name());
    company.setVatNumber("GB" + faker.number().digits(10));
    company.setCompanyContactId(companyContactIdCounter.getAndIncrement());
    // addresses and persons will be set when creating relationships
    company.setAddresses(new ArrayList<>());
    company.setPersons(new ArrayList<>());
    return company;
  }

  // Person Entity Faker
  public PersonEntity generatePersonEntity() {
    PersonEntity person = new PersonEntity();
    person.setUuid(UUID.randomUUID().toString());
    person.setPersonContactId(personContactIdCounter.getAndIncrement());
    person.setName(faker.name().fullName());
    person.setEmail(faker.internet().emailAddress());
    person.setPhoneNumber(faker.number().numberBetween(1000000, 9999999));
    return person;
  }

  // Price Entity Faker
  public PriceEntity generatePriceEntity() {
    PriceEntity price = new PriceEntity();
    price.setCurrency(faker.currency().code());
    price.setAmount(faker.number().randomDouble(2, 1000, 100000));
    return price;
  }

  // Price Breakdown Entity Faker
  public PriceBreakdownEntity generatePriceBreakdownEntity() {
    PriceBreakdownEntity breakdown = new PriceBreakdownEntity();
    breakdown.setUuid(UUID.randomUUID().toString());
    breakdown.setItemsTotal(BigDecimal.valueOf(faker.number().randomDouble(2, 50000, 200000)));
    breakdown.setDiscount(BigDecimal.valueOf(faker.number().randomDouble(2, 0, 10000)));
    breakdown.setTax(BigDecimal.valueOf(faker.number().randomDouble(2, 5000, 30000)));
    return breakdown;
  }

  // Product Entity Faker
  public ProductEntity generateProductEntity() {
    ProductEntity product = new ProductEntity();
    product.setUuid(UUID.randomUUID().toString());
    product.setId(productIdCounter.getAndIncrement());
    product.setTruckId(truckIdCounter.getAndIncrement());
    product.setProductType(faker.options().option("New", "Used", "Refurbished"));
    product.setBrand(faker.options().option("Volvo", "Scania", "MAN", "Mercedes", "DAF"));
    product.setModel(faker.commerce().productName());
    product.setType(faker.options().option("Truck", "Trailer", "Van", "Bus"));
    product.setConfiguration(faker.options().option("6x4", "4x2", "8x4"));
    product.setImageUrl("https://example.com/images/" + faker.internet().slug() + ".jpg");
    product.setStatus(faker.options().option("Available", "Sold", "Reserved"));
    product.setColor(faker.color().name());
    product.setFirstRegistrationDate(
        LocalDateTime.now().minusDays(faker.number().numberBetween(1, 3650)));
    product.setProductionDate(LocalDateTime.now().minusDays(faker.number().numberBetween(1, 4000)));
    product.setMileage(faker.number().numberBetween(0, 500000));
    product.setEnginePower(faker.number().randomDouble(1, 200, 600));
    product.setLicenseplate(faker.bothify("??##???").toUpperCase());
    product.setVin(faker.regexify("[A-HJ-NPR-Z0-9]{17}"));
    // location, seller, depot will be set when creating relationships
    return product;
  }

  // Location Entity Faker
  public LocationEntity generateLocationEntity() {
    LocationEntity location = new LocationEntity();
    location.setUuid(UUID.randomUUID().toString());
    location.setIsAllowToPickup(faker.bool().bool());
    location.setIsAllowToView(faker.bool().bool());
    // address will be set when creating relationships
    return location;
  }

  // Depot Entity Faker
  public DepotEntity generateDepotEntity() {
    DepotEntity depot = new DepotEntity();
    depot.setUuid(UUID.randomUUID().toString());
    depot.setDepotId(depotIdCounter.getAndIncrement());
    depot.setName(faker.company().name() + " Depot");
    depot.setCompanyName(faker.company().name());
    // salesOffer will be set when creating relationships
    return depot;
  }

  // Seller Entity Faker
  // Seller Entity Faker
  // Seller Entity Faker
  public SellerEntity generateSellerEntity() {
    SellerEntity seller = new SellerEntity();
    seller.setUuid(UUID.randomUUID().toString());

    // Generate shorter names to fit the column lengths
    String companyName = faker.company().name();
    String sellerName = faker.company().name();

    // Truncate to reasonable lengths (adjust based on your column sizes)
    if (companyName.length() > 25) {
      companyName = companyName.substring(0, 25);
    }
    if (sellerName.length() > 25) {
      sellerName = sellerName.substring(0, 25);
    }

    seller.setName(sellerName);
    seller.setCompanyName(companyName);
    seller.setDepotId(faker.number().numberBetween(1, 50));
    seller.setDepositPercent(faker.number().numberBetween(5, 30));
    seller.setDepositMinimumAmount(faker.number().numberBetween(1000, 10000));
    // address and salesPerson will be set when creating relationships
    return seller;
  }

  // Sales Person Entity Faker
  public SalesPersonEntity generateSalesPersonEntity() {
    SalesPersonEntity salesPerson = new SalesPersonEntity();
    salesPerson.setName(faker.name().fullName());
    salesPerson.setEmail(faker.internet().emailAddress());
    salesPerson.setPhoneNumber(faker.phoneNumber().phoneNumber());
    salesPerson.setType(faker.number().numberBetween(1, 3));
    salesPerson.setId(faker.number().numberBetween(1000, 9999));
    return salesPerson;
  }

  // Port Entity Faker
  public PortEntity generatePortEntity() {
    PortEntity port = new PortEntity();
    port.setUuid(UUID.randomUUID().toString());
    port.setCountryCode(faker.address().countryCode());
    port.setCity(faker.address().cityName());
    port.setStreet(faker.address().streetAddress());
    port.setZipCode(faker.address().zipCode());
    return port;
  }

  // Shipping Entity Faker
  public ShippingEntity generateShippingEntity() {
    ShippingEntity shipping = new ShippingEntity();
    shipping.setUuid(UUID.randomUUID().toString());
    // portOfLoading and portOfDestination will be set when creating relationships
    // Make sure these fields are not null in your ShippingEntity class
    return shipping;
  }

  // Delivery Entity Faker
  public DeliveryEntity generateDeliveryEntity() {
    DeliveryEntity delivery = new DeliveryEntity();
    delivery.setUuid(UUID.randomUUID().toString());
    delivery.setIncoterm(faker.options().option("EXW", "FCA", "FOB", "CIF", "DAP"));
    delivery.setDestinationCountryCode(faker.address().countryCode());
    delivery.setTransportDays(faker.number().numberBetween(1, 30));
    delivery.setOriginalPrice(faker.number().randomDouble(2, 500, 5000));
    delivery.setPrice(faker.number().randomDouble(2, 400, 4500));
    // fromAddress, toAddress, shipping will be set when creating relationships
    return delivery;
  }

  // Discount Entity Faker
  public DiscountEntity generateDiscountEntity() {
    DiscountEntity discount = new DiscountEntity();
    // price will be set when creating relationships
    return discount;
  }

  // Cross Sell Product Entity Faker
  // Cross Sell Product Entity Faker
  public CrossSellProductEntity generateCrossSellProductEntity() {
    CrossSellProductEntity crossSell = new CrossSellProductEntity();
    crossSell.setUuid(UUID.randomUUID().toString());
    crossSell.setLabel(
        faker
            .options()
            .option(
                // Premium packages
                "Premium Comfort Package",
                "Executive Interior Upgrade",
                "Advanced Safety Bundle",
                "Professional Driver Package",

                // Specific vehicle upgrades
                "Heavy-Duty Suspension Kit",
                "All-Weather Tire Package",
                "LED Lighting Upgrade",
                "Enhanced Braking System",

                // Technology packages
                "Fleet Telematics System",
                "Advanced Navigation Package",
                "Driver Assistance Package",
                "Entertainment System Upgrade",

                // Maintenance & service
                "Extended Warranty Package",
                "Prepaid Maintenance Plan",
                "Roadside Assistance Package",
                "Service Contract Extension",

                // Commercial features
                "Loading Equipment Package",
                "Refrigeration Unit Upgrade",
                "Cargo Security System",
                "Weight Monitoring System"));
    crossSell.setType(
        faker
            .options()
            .option(
                "varianty",
                "bamper",
                "wheels",
                "engine_parts",
                "transmission",
                "brake_systems",
                "suspension",
                "exhaust",
                "cooling",
                "electrical",
                "lighting",
                "interior",
                "safety",
                "telematics",
                "loading",
                "refrigeration",
                "body_parts",
                "maintenance"));

    // ADD THESE LINES - Set price relationships
    crossSell.setOriginalPrice(generatePriceEntity());
    crossSell.setPrice(generatePriceEntity());

    // salesOfferLine will be set when creating relationships in
    // DatabaseInsertionService
    return crossSell;
  }

  // Sales Offer Line Entity Faker
  public SalesOfferLineEntity generateSalesOfferLineEntity() {
    SalesOfferLineEntity offerLine = new SalesOfferLineEntity();
    offerLine.setUuid(UUID.randomUUID().toString());
    offerLine.setStatus(faker.number().numberBetween(1, 5));
    offerLine.setReservedUntil(LocalDateTime.now().plusDays(faker.number().numberBetween(1, 30)));
    offerLine.setNote(faker.lorem().paragraph());
    offerLine.setFinancingType(faker.options().option("Cash", "Lease", "Loan", "Financing"));
    offerLine.setIsProductSeenPhysically(faker.bool().bool());
    offerLine.setTicketId(ticketIdCounter.getAndIncrement());
    offerLine.setStatusDescription(
        faker.options().option("Pending", "Accepted", "Rejected", "Expired"));
    offerLine.setCreatedAt(LocalDateTime.now().minusDays(faker.number().numberBetween(1, 90)));
    offerLine.setUpdatedAt(LocalDateTime.now().minusDays(faker.number().numberBetween(0, 30)));
    offerLine.setExpiresAt(LocalDateTime.now().plusDays(faker.number().numberBetween(1, 60)));
    offerLine.setLeasingCompanyId(faker.number().numberBetween(1, 20));
    offerLine.setVatRatePercent(faker.number().randomDouble(2, 5, 25));
    offerLine.setIsDepositApplicable(faker.bool().bool());
    offerLine.setAgreements(faker.lorem().paragraph(2));
    // product, productPrice, delivery, crossSellProducts, customerCompany,
    // totalPriceExcludingVat, priceBreakdown will be set when creating
    // relationships
    return offerLine;
  }

  // Sales Offer Entity Faker
  public SalesOfferEntity generateSalesOfferEntity() {
    SalesOfferEntity salesOffer = new SalesOfferEntity();
    salesOffer.setUuid(UUID.randomUUID().toString());
    salesOffer.setTicketId(ticketIdCounter.getAndIncrement());
    salesOffer.setReferenceId("REF-" + faker.number().numberBetween(10000, 99999));
    salesOffer.setStatus(faker.number().numberBetween(1, 5));
    salesOffer.setExpiresAt(LocalDateTime.now().plusDays(faker.number().numberBetween(1, 60)));
    salesOffer.setCurrency(faker.currency().code());
    salesOffer.setExchangeRate(BigDecimal.valueOf(faker.number().randomDouble(6, 1, 2)));
    salesOffer.setCreatedAt(LocalDateTime.now().minusDays(faker.number().numberBetween(1, 90)));
    salesOffer.setUpdatedAt(LocalDateTime.now().minusDays(faker.number().numberBetween(0, 30)));
    // discount, customerCompany, salesOfferLines, salesPerson,
    // totalPriceExcludingVat, priceBreakdown will be set when creating
    // relationships
    return salesOffer;
  }

  // Sales Offer Order Entity Faker
  public SalesOfferOrderEntity generateSalesOfferOrderEntity() {
    SalesOfferOrderEntity order = new SalesOfferOrderEntity();
    order.setOrderId(UUID.randomUUID().toString());
    order.setCreatedAt(LocalDateTime.now().minusDays(faker.number().numberBetween(0, 30)));
    // salesOffer will be set when creating relationships
    return order;
  }

  // User Entity Faker
  public UserEntity generateUserEntity() {
    UserEntity user = new UserEntity();
    user.setId(UUID.randomUUID());
    user.setFullName(faker.name().fullName());
    user.setEmail(faker.internet().emailAddress());
    user.setPassword(faker.internet().password(8, 12));
    return user;
  }
}
