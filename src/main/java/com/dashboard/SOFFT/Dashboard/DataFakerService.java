// package com.dashboard.SOFFT.Dashboard;

// import com.dashboard.SOFFT.Dashboard.model.*;
// import com.dashboard.SOFFT.Dashboard.repository.*;

// import jakarta.persistence.EntityManager;
// import jakarta.persistence.PersistenceContext;
// import net.datafaker.Faker;
// import org.springframework.stereotype.Component;
// import org.springframework.transaction.annotation.Transactional;

// import java.math.BigDecimal;
// import java.time.LocalDateTime;
// import java.time.ZoneId;
// import java.util.ArrayList;
// import java.util.List;
// import java.util.UUID;
// import java.util.concurrent.TimeUnit;

// @Component
// public class DataFakerService {

//     private final Faker faker = new Faker();

//     @PersistenceContext
//     private EntityManager entityManager;

//     private final AddressRepository addressRepository;
//     private final CustomerCompanyRepository customerCompanyRepository;
//     private final PersonRepository personRepository;
//     private final PriceRepository priceRepository;
//     private final LocationRepository locationRepository;
//     private final PortRepository portRepository;
//     private final ShippingRepository shippingRepository;
//     private final DeliveryRepository deliveryRepository;
//     private final SalesPersonRepository salesPersonRepository;
//     private final SellerRepository sellerRepository;
//     private final DepotRepository depotRepository;
//     private final ProductRepository productRepository;
//     private final PriceBreakdownRepository priceBreakdownRepository;
//     private final DiscountRepository discountRepository;
//     private final CrossSellProductRepository crossSellProductRepository;
//     private final SalesOfferLineRepository salesOfferLineRepository;
//     private final SalesOfferRepository salesOfferRepository;
//     private final SalesOfferOrderRepository salesOfferOrderRepository;
//     private final UsersRepository usersRepository;

//     public DataFakerService(
//             AddressRepository addressRepository,
//             CustomerCompanyRepository customerCompanyRepository,
//             PersonRepository personRepository,
//             PriceRepository priceRepository,
//             LocationRepository locationRepository,
//             PortRepository portRepository,
//             ShippingRepository shippingRepository,
//             DeliveryRepository deliveryRepository,
//             SalesPersonRepository salesPersonRepository,
//             SellerRepository sellerRepository,
//             DepotRepository depotRepository,
//             ProductRepository productRepository,
//             PriceBreakdownRepository priceBreakdownRepository,
//             DiscountRepository discountRepository,
//             CrossSellProductRepository crossSellProductRepository,
//             SalesOfferLineRepository salesOfferLineRepository,
//             SalesOfferRepository salesOfferRepository,
//             SalesOfferOrderRepository salesOfferOrderRepository,
//             UsersRepository usersRepository) {
//         this.addressRepository = addressRepository;
//         this.customerCompanyRepository = customerCompanyRepository;
//         this.personRepository = personRepository;
//         this.priceRepository = priceRepository;
//         this.locationRepository = locationRepository;
//         this.portRepository = portRepository;
//         this.shippingRepository = shippingRepository;
//         this.deliveryRepository = deliveryRepository;
//         this.salesPersonRepository = salesPersonRepository;
//         this.sellerRepository = sellerRepository;
//         this.depotRepository = depotRepository;
//         this.productRepository = productRepository;
//         this.priceBreakdownRepository = priceBreakdownRepository;
//         this.discountRepository = discountRepository;
//         this.crossSellProductRepository = crossSellProductRepository;
//         this.salesOfferLineRepository = salesOfferLineRepository;
//         this.salesOfferRepository = salesOfferRepository;
//         this.salesOfferOrderRepository = salesOfferOrderRepository;
//         this.usersRepository = usersRepository;
//     }

//     @Transactional
//     public void generateFakeData(int count) {
//         clearAllData();
        
//         System.out.println("🚀 Starting fake data generation for " + count + " records...\n");
        
//         // Step 1: Generate independent entities
//         System.out.println("📍 Step 1: Generating base entities...");
//         List<Address> addresses = generateAddresses(count);
//         List<Price> prices = generatePrices(count * 3);
//         List<Port> ports = generatePorts(10);
//         List<SalesPerson> salesPersons = generateSalesPersons(count / 2);
        
//         // Step 2: Create persons for CustomerCompany contacts
//         System.out.println("\n👥 Step 2: Creating persons (not saved yet)...");
//         List<Person> persons = createPersonsWithoutSaving(count);
//         System.out.println("   ↳ Created " + persons.size() + " person objects");
        
//         // Step 3: Generate companies
//         System.out.println("\n🏢 Step 3: Generating companies and linking persons...");
//         List<CustomerCompany> companies = generateCustomerCompanies(count, addresses, persons);
        
//         // Step 4: Generate dependent entities
//         System.out.println("\n📦 Step 4: Generating dependent entities...");
//         List<Location> locations = generateLocations(count, addresses);
//         List<Shipping> shippings = generateShippings(count, ports);
//         List<Delivery> deliveries = generateDeliveries(count, addresses, shippings);
//         List<Seller> sellers = generateSellers(count, addresses, salesPersons);
//         List<Depot> depots = generateDepots(count);
        
//         // Step 5: Generate products
//         System.out.println("\n🚚 Step 5: Generating products...");
//         List<Product> products = generateProducts(count, locations, sellers, depots);
        
//         // Step 6: Generate price-related entities
//         System.out.println("\n💰 Step 6: Generating price breakdowns and discounts...");
//         List<PriceBreakdown> priceBreakdowns = generatePriceBreakdowns(count);
//         List<Discount> discounts = generateDiscounts(count, prices);
//         List<CrossSellProduct> crossSellProducts = generateCrossSellProducts(count, prices);
        
//         // Step 7: Generate sales offer lines (no salesPerson needed)
//         System.out.println("\n📋 Step 7: Generating sales offer lines...");
//         List<SalesOfferLine> salesOfferLines = generateSalesOfferLines(
//             count, 
//             products, 
//             prices, 
//             deliveries, 
//             companies, 
//             priceBreakdowns, 
//             crossSellProducts
//         );
        
//         // Step 8: Generate sales offers (uses salesPersons)
//         System.out.println("\n📄 Step 8: Generating sales offers...");
//         List<SalesOffer> salesOffers = generateSalesOffers(
//             count, 
//             discounts, 
//             companies, 
//             salesOfferLines, 
//             salesPersons,
//             prices, 
//             priceBreakdowns
//         );
        
//         // DEBUG: Verify sales offers have salesPerson UUIDs
//         if (!salesOffers.isEmpty()) {
//             SalesOffer sampleOffer = salesOffers.get(0);
//             if (sampleOffer.getSalesPerson() != null) {
//                 System.out.println("   ↳ Sample SalesOffer SalesPerson UUID: " + sampleOffer.getSalesPerson().getUuid());
//                 System.out.println("   ↳ Sample SalesOffer SalesPerson Name: " + sampleOffer.getSalesPerson().getName());
//             } else {
//                 System.out.println("   ⚠️ WARNING: Sample SalesOffer has NULL salesPerson!");
//             }
//         }
        
//         // Step 9: Update depots with sales offers
//         System.out.println("\n🔄 Step 9: Updating depot relationships...");
//         updateDepotSalesOffers(depots, salesOffers);
        
//         // Step 10: Generate sales offer orders
//         System.out.println("\n📝 Step 10: Generating sales offer orders...");
//         List<SalesOfferOrder> salesOfferOrders = generateSalesOfferOrders(count, salesOffers);
        
//         // Step 11: Generate users
//         System.out.println("\n👤 Step 11: Generating users...");
//         generateUsers(count);
        
//         System.out.println("\n✅ Generated " + count + " records successfully!");
//         System.out.println("\n📊 Summary:");
//         System.out.println("   • Total SalesPersons: " + salesPersons.size());
//         System.out.println("   • Total Persons (for companies): " + persons.size());
//         System.out.println("   • Total SalesOffers: " + salesOffers.size());
//         System.out.println("   • Total SalesOfferLines: " + salesOfferLines.size());
//     }

//     @Transactional
//     public void clearAllData() {
//         System.out.println("🗑️  Clearing all existing data...");
        
//         try {
//             entityManager.createNativeQuery(
//                 "EXEC sp_MSforeachtable 'ALTER TABLE ? NOCHECK CONSTRAINT ALL'"
//             ).executeUpdate();
            
//             System.out.println("   ↳ Disabled all foreign key constraints");
            
//             salesOfferOrderRepository.deleteAll();
//             salesOfferRepository.deleteAll();
//             crossSellProductRepository.deleteAll();
//             salesOfferLineRepository.deleteAll();
//             productRepository.deleteAll();
//             depotRepository.deleteAll();
//             sellerRepository.deleteAll();
//             deliveryRepository.deleteAll();
//             shippingRepository.deleteAll();
//             locationRepository.deleteAll();
//             discountRepository.deleteAll();
//             priceBreakdownRepository.deleteAll();
//             customerCompanyRepository.deleteAll();
//             addressRepository.deleteAll();
//             personRepository.deleteAll();
//             salesPersonRepository.deleteAll();
//             portRepository.deleteAll();
//             priceRepository.deleteAll();
//             usersRepository.deleteAll();
            
//             System.out.println("   ↳ Deleted all records");
            
//             entityManager.createNativeQuery(
//                 "EXEC sp_MSforeachtable 'ALTER TABLE ? WITH CHECK CHECK CONSTRAINT ALL'"
//             ).executeUpdate();
            
//             System.out.println("   ↳ Re-enabled all foreign key constraints");
//             System.out.println("✅ All data cleared successfully!\n");
            
//         } catch (Exception e) {
//             System.err.println("❌ Error clearing data: " + e.getMessage());
//             throw e;
//         }
//     }

//     private String truncate(String value, int maxLength) {
//         if (value == null) return null;
//         return value.length() > maxLength ? value.substring(0, maxLength) : value;
//     }

//     private List<Address> generateAddresses(int count) {
//         List<Address> addresses = new ArrayList<>();
//         for (int i = 0; i < count; i++) {
//             Address address = new Address();
//             address.setContactAddressId(faker.number().numberBetween(1000, 9999));
//             address.setCompanyName(truncate(faker.company().name(), 50));
//             address.setCountryCode(truncate(faker.address().countryCode(), 5));
//             address.setCity(truncate(faker.address().city(), 50));
//             address.setStreet(truncate(faker.address().streetAddress(), 60));
//             address.setZipCode(truncate(faker.address().zipCode(), 10));
//             address.setArea(truncate(faker.address().stateAbbr(), 10));
//             address.setType(faker.number().numberBetween(1, 5));
//             addresses.add(address);
//         }
//         return addressRepository.saveAll(addresses);
//     }

//     private List<Person> createPersonsWithoutSaving(int count) {
//         List<Person> persons = new ArrayList<>();
//         for (int i = 0; i < count; i++) {
//             Person person = new Person();
//             person.setPersonContactId(faker.number().numberBetween(1000, 9999));
//             person.setName(truncate(faker.name().fullName(), 50));
//             person.setEmail(truncate(faker.internet().emailAddress(), 50));
//             person.setPhoneNumber(faker.number().numberBetween(100000000, 999999999));
//             persons.add(person);
//         }
//         return persons;
//     }

//     private List<Price> generatePrices(int count) {
//         List<Price> prices = new ArrayList<>();
//         for (int i = 0; i < count; i++) {
//             Price price = new Price();
//             price.setCurrency(truncate(faker.options().option("EUR", "USD", "GBP"), 30));
//             price.setAmount(faker.number().randomDouble(2, 100, 100000));
//             prices.add(price);
//         }
//         return priceRepository.saveAll(prices);
//     }

//     private List<Port> generatePorts(int count) {
//         List<Port> ports = new ArrayList<>();
//         for (int i = 0; i < count; i++) {
//             Port port = new Port();
//             port.setCountryCode(truncate(faker.address().countryCode(), 10));
//             port.setCity(truncate(faker.address().city(), 50));
//             port.setStreet(truncate(faker.address().streetAddress(), 70));
//             port.setZipCode(truncate(faker.address().zipCode(), 10));
//             ports.add(port);
//         }
//         return portRepository.saveAll(ports);
//     }

//     private List<SalesPerson> generateSalesPersons(int count) {
//         List<SalesPerson> salesPersons = new ArrayList<>();
//         for (int i = 0; i < count; i++) {
//             SalesPerson salesPerson = new SalesPerson();
//             salesPerson.setName(truncate(faker.name().fullName(), 50));
//             salesPerson.setEmail(truncate(faker.internet().emailAddress(), 100));
//             salesPerson.setPhoneNumber(truncate(faker.phoneNumber().phoneNumber(), 20));
//             salesPerson.setType(faker.number().numberBetween(1, 3));
//             salesPerson.setId(faker.number().numberBetween(1000, 9999));
//             salesPersons.add(salesPerson);
//         }
//         return salesPersonRepository.saveAll(salesPersons);
//     }

//     private List<CustomerCompany> generateCustomerCompanies(int count, List<Address> addresses, List<Person> persons) {
//         List<CustomerCompany> companies = new ArrayList<>();
        
//         for (int i = 0; i < count; i++) {
//             CustomerCompany company = new CustomerCompany();
//             company.setName(truncate(faker.company().name(), 60));
//             company.setVatNumber(truncate(faker.regexify("[A-Z]{2}[0-9]{9}"), 50));
//             company.setCompanyContactId(faker.number().numberBetween(1000, 9999));
//             company.setPersons(new ArrayList<>());
//             companies.add(company);
//         }
        
//         if (!persons.isEmpty() && !companies.isEmpty()) {
//             System.out.println("   ↳ Linking " + persons.size() + " persons to " + companies.size() + " companies...");
//             for (int i = 0; i < persons.size(); i++) {
//                 CustomerCompany company = companies.get(i % companies.size());
//                 company.getPersons().add(persons.get(i));
//             }
            
//             int totalLinked = companies.stream()
//                 .mapToInt(c -> c.getPersons().size())
//                 .sum();
//             System.out.println("   ↳ Total persons linked: " + totalLinked);
//         }
        
//         System.out.println("   ↳ Saving companies (cascade will save persons)...");
//         companies = customerCompanyRepository.saveAll(companies);
//         entityManager.flush();
//         System.out.println("   ↳ Saved " + companies.size() + " companies with their persons");
        
//         if (!addresses.isEmpty() && !companies.isEmpty()) {
//             for (int i = 0; i < Math.min(count, addresses.size()); i++) {
//                 Address address = addresses.get(i);
//                 CustomerCompany company = companies.get(i % companies.size());
//                 address.setCustomerCompany(company);
//             }
//             addressRepository.saveAll(addresses);
//         }
        
//         return companies;
//     }

//     private List<Location> generateLocations(int count, List<Address> addresses) {
//         List<Location> locations = new ArrayList<>();
//         for (int i = 0; i < count && i < addresses.size(); i++) {
//             Location location = new Location();
//             location.setIsAllowToPickup(faker.bool().bool());
//             location.setIsAllowToView(faker.bool().bool());
//             location.setAddress(addresses.get(i));
//             locations.add(location);
//         }
//         return locationRepository.saveAll(locations);
//     }

//     private List<Shipping> generateShippings(int count, List<Port> ports) {
//         List<Shipping> shippings = new ArrayList<>();
//         if (ports.size() < 2) return shippings;
        
//         for (int i = 0; i < count; i++) {
//             Shipping shipping = new Shipping();
//             shipping.setPortOfLoading(ports.get(faker.number().numberBetween(0, ports.size())));
//             shipping.setPortOfDestination(ports.get(faker.number().numberBetween(0, ports.size())));
//             shippings.add(shipping);
//         }
//         return shippingRepository.saveAll(shippings);
//     }

//     private List<Delivery> generateDeliveries(int count, List<Address> addresses, List<Shipping> shippings) {
//         List<Delivery> deliveries = new ArrayList<>();
//         if (addresses.size() < 2) return deliveries;
        
//         for (int i = 0; i < count; i++) {
//             Delivery delivery = new Delivery();
//             delivery.setFromAddress(addresses.get(faker.number().numberBetween(0, addresses.size())));
//             delivery.setToAddress(addresses.get(faker.number().numberBetween(0, addresses.size())));
//             delivery.setIncoterm(truncate(faker.options().option("FOB", "CIF", "EXW", "DDP"), 10));
//             delivery.setDestinationCountryCode(truncate(faker.address().countryCode(), 10));
//             delivery.setTransportDays(faker.number().numberBetween(1, 30));
//             delivery.setOriginalPrice(faker.number().randomDouble(2, 100, 5000));
//             delivery.setPrice(faker.number().randomDouble(2, 100, 5000));
//             if (!shippings.isEmpty()) {
//                 delivery.setShipping(shippings.get(faker.number().numberBetween(0, shippings.size())));
//             }
//             deliveries.add(delivery);
//         }
//         return deliveryRepository.saveAll(deliveries);
//     }

//     private List<Seller> generateSellers(int count, List<Address> addresses, List<SalesPerson> salesPersons) {
//         List<Seller> sellers = new ArrayList<>();
//         for (int i = 0; i < count; i++) {
//             Seller seller = new Seller();
//             seller.setName(truncate(faker.company().name(), 30));
//             seller.setCompanyName(truncate(faker.company().name(), 30));
//             seller.setDepotId(faker.number().numberBetween(1, 100));
//             seller.setDepositPercent(faker.number().numberBetween(5, 30));
//             seller.setDepositMinimumAmount(faker.number().numberBetween(500, 5000));
            
//             if (!addresses.isEmpty()) {
//                 seller.setAddress(addresses.get(faker.number().numberBetween(0, addresses.size())));
//             }
//             if (!salesPersons.isEmpty()) {
//                 seller.setSalesPerson(salesPersons.get(faker.number().numberBetween(0, salesPersons.size())));
//             }
            
//             sellers.add(seller);
//         }
//         return sellerRepository.saveAll(sellers);
//     }

//     private List<Depot> generateDepots(int count) {
//         List<Depot> depots = new ArrayList<>();
//         for (int i = 0; i < count; i++) {
//             Depot depot = new Depot();
//             depot.setDepotId(faker.number().numberBetween(1, 100));
//             depot.setName(truncate(faker.company().name(), 100));
//             depot.setCompanyName(truncate(faker.company().name(), 100));
//             depots.add(depot);
//         }
//         return depotRepository.saveAll(depots);
//     }

//     private void updateDepotSalesOffers(List<Depot> depots, List<SalesOffer> salesOffers) {
//         if (depots.isEmpty() || salesOffers.isEmpty()) return;
        
//         for (Depot depot : depots) {
//             depot.setSalesOffer(salesOffers.get(faker.number().numberBetween(0, salesOffers.size())));
//         }
//         depotRepository.saveAll(depots);
//     }

//     private List<Product> generateProducts(int count, List<Location> locations, List<Seller> sellers, List<Depot> depots) {
//         List<Product> products = new ArrayList<>();
//         for (int i = 0; i < count; i++) {
//             Product product = new Product();
//             product.setId(faker.number().numberBetween(1000, 9999));
//             product.setTruckId(faker.number().numberBetween(1000, 9999));
//             product.setProductType(truncate(faker.options().option("Truck", "Trailer", "Van"), 50));
//             product.setBrand(truncate(faker.options().option("Volvo", "Scania", "MAN", "Mercedes", "DAF"), 50));
//             product.setModel(truncate(faker.bothify("??###"), 50));
//             product.setType(truncate(faker.options().option("Semi", "Rigid", "Trailer"), 50));
//             product.setConfiguration(truncate(faker.options().option("4x2", "6x2", "6x4", "8x4"), 50));
//             product.setImageUrl(truncate(faker.internet().url(), 2096));
//             product.setStatus(truncate(faker.options().option("Available", "Sold", "Reserved"), 50));
//             product.setColor(truncate(faker.color().name(), 20));
//             product.setFirstRegistrationDate(toLocalDateTime(faker.date().past(3650, TimeUnit.DAYS)));
//             product.setProductionDate(toLocalDateTime(faker.date().past(4000, TimeUnit.DAYS)));
//             product.setMileage(faker.number().numberBetween(10000, 500000));
//             product.setEnginePower(faker.number().randomDouble(2, 200, 600));
//             product.setLicenseplate(truncate(faker.regexify("[A-Z]{2}-[0-9]{2}-[A-Z]{2}"), 20));
//             product.setVin(truncate(faker.regexify("[A-Z0-9]{17}"), 255));
            
//             if (!locations.isEmpty()) {
//                 product.setLocation(locations.get(faker.number().numberBetween(0, locations.size())));
//             }
//             if (!sellers.isEmpty()) {
//                 product.setSeller(sellers.get(faker.number().numberBetween(0, sellers.size())));
//             }
//             if (!depots.isEmpty()) {
//                 product.setDepot(depots.get(faker.number().numberBetween(0, depots.size())));
//             }
            
//             products.add(product);
//         }
//         return productRepository.saveAll(products);
//     }

//     private List<PriceBreakdown> generatePriceBreakdowns(int count) {
//         List<PriceBreakdown> priceBreakdowns = new ArrayList<>();
//         for (int i = 0; i < count; i++) {
//             PriceBreakdown pb = new PriceBreakdown();
//             pb.setItemsTotal(BigDecimal.valueOf(faker.number().randomDouble(2, 5000, 50000)));
//             pb.setDiscount(BigDecimal.valueOf(faker.number().randomDouble(2, 0, 5000)));
//             pb.setTax(BigDecimal.valueOf(faker.number().randomDouble(2, 500, 10000)));
//             priceBreakdowns.add(pb);
//         }
//         return priceBreakdownRepository.saveAll(priceBreakdowns);
//     }

//     private List<Discount> generateDiscounts(int count, List<Price> prices) {
//         List<Discount> discounts = new ArrayList<>();
//         for (int i = 0; i < count && i < prices.size(); i++) {
//             Discount discount = new Discount();
//             discount.setPrice(prices.get(i));
//             discounts.add(discount);
//         }
//         return discountRepository.saveAll(discounts);
//     }

//     private List<CrossSellProduct> generateCrossSellProducts(int count, List<Price> prices) {
//         List<CrossSellProduct> crossSellProducts = new ArrayList<>();
//         if (prices.size() < 2) return crossSellProducts;
        
//         for (int i = 0; i < count; i++) {
//             CrossSellProduct crossSell = new CrossSellProduct();
//             crossSell.setOriginalPrice(prices.get(faker.number().numberBetween(0, prices.size())));
//             crossSell.setPrice(prices.get(faker.number().numberBetween(0, prices.size())));
//             crossSell.setLabel(truncate(faker.commerce().productName(), 250));
//             crossSell.setType(truncate(faker.options().option("document", "service", "product", "other"), 50));
//             crossSellProducts.add(crossSell);
//         }
//         return crossSellProductRepository.saveAll(crossSellProducts);
//     }

//     // REMOVED salesPersons parameter - SalesOfferLine doesn't have salesPerson field
//     private List<SalesOfferLine> generateSalesOfferLines(int count, List<Product> products, List<Price> prices,
//                                                         List<Delivery> deliveries, List<CustomerCompany> companies,
//                                                         List<PriceBreakdown> priceBreakdowns,
//                                                         List<CrossSellProduct> crossSellProducts) {
//         List<SalesOfferLine> lines = new ArrayList<>();
//         for (int i = 0; i < count; i++) {
//             SalesOfferLine line = new SalesOfferLine();
//             line.setStatus(faker.number().numberBetween(1, 5));
//             line.setReservedUntil(toLocalDateTime(faker.date().future(30, TimeUnit.DAYS)));
//             line.setNote(faker.lorem().sentence());
//             line.setFinancingType(truncate(faker.options().option("Lease", "Cash", "Loan"), 50));
//             line.setIsProductSeenPhysically(faker.bool().bool());
//             line.setTicketId(faker.number().numberBetween(10000, 99999));
//             line.setStatusDescription(truncate(faker.options().option("Pending", "Approved", "Rejected"), 20));
//             line.setCreatedAt(LocalDateTime.now().minusDays(faker.number().numberBetween(1, 90)));
//             line.setUpdatedAt(LocalDateTime.now());
//             line.setExpiresAt(toLocalDateTime(faker.date().future(60, TimeUnit.DAYS)));
//             line.setLeasingCompanyId(faker.number().numberBetween(1, 50));
//             line.setVatRatePercent(faker.number().randomDouble(2, 15, 25));
//             line.setIsDepositApplicable(faker.bool().bool());
//             line.setAgreements(faker.lorem().paragraph());
            
//             if (!products.isEmpty()) {
//                 line.setProduct(products.get(faker.number().numberBetween(0, products.size())));
//             }
//             if (prices.size() >= 2) {
//                 line.setProductPrice(prices.get(faker.number().numberBetween(0, prices.size())));
//                 line.setTotalPriceExcludingVat(prices.get(faker.number().numberBetween(0, prices.size())));
//             }
//             if (!deliveries.isEmpty()) {
//                 line.setDelivery(deliveries.get(faker.number().numberBetween(0, deliveries.size())));
//             }
//             if (!companies.isEmpty()) {
//                 line.setCustomerCompany(companies.get(faker.number().numberBetween(0, companies.size())));
//             }
//             if (!priceBreakdowns.isEmpty()) {
//                 line.setPriceBreakdown(priceBreakdowns.get(faker.number().numberBetween(0, priceBreakdowns.size())));
//             }
            
//             lines.add(line);
//         }
        
//         lines = salesOfferLineRepository.saveAll(lines);
        
//         if (!crossSellProducts.isEmpty() && !lines.isEmpty()) {
//             for (int i = 0; i < Math.min(crossSellProducts.size(), lines.size()); i++) {
//                 CrossSellProduct crossSell = crossSellProducts.get(i);
//                 SalesOfferLine line = lines.get(i);
                
//                 crossSell.setSalesOfferLine(line);
//                 line.setCrossSellProducts(crossSell);
//             }
            
//             crossSellProductRepository.saveAll(crossSellProducts);
//             lines = salesOfferLineRepository.saveAll(lines);
//         }
        
//         return lines;
//     }

//     private List<SalesOffer> generateSalesOffers(int count, List<Discount> discounts, List<CustomerCompany> companies,
//                                                 List<SalesOfferLine> lines, List<SalesPerson> salesPersons,
//                                                 List<Price> prices, List<PriceBreakdown> priceBreakdowns) {
//         List<SalesOffer> offers = new ArrayList<>();
//         for (int i = 0; i < count && i < lines.size(); i++) {
//             SalesOffer offer = new SalesOffer();
//             offer.setTicketId(faker.number().numberBetween(10000, 99999));
//             offer.setReferenceId(truncate(faker.regexify("[A-Z]{3}-[0-9]{4}"), 30));
//             offer.setStatus(faker.number().numberBetween(1, 5));
//             offer.setExpiresAt(toLocalDateTime(faker.date().future(90, TimeUnit.DAYS)));
//             offer.setCurrency(truncate(faker.options().option("EUR", "USD", "GBP"), 10));
//             offer.setExchangeRate(BigDecimal.valueOf(faker.number().randomDouble(6, 2, 2)));
//             offer.setCreatedAt(LocalDateTime.now().minusDays(faker.number().numberBetween(1, 180)));
//             offer.setUpdatedAt(LocalDateTime.now());
            
//             if (!discounts.isEmpty()) {
//                 offer.setDiscount(discounts.get(faker.number().numberBetween(0, discounts.size())));
//             }
//             if (!companies.isEmpty()) {
//                 offer.setCustomerCompany(companies.get(faker.number().numberBetween(0, companies.size())));
//             }
//             if (!lines.isEmpty()) {
//                 offer.setSalesOfferLines(lines.get(i));
//             }
//             if (!salesPersons.isEmpty()) {
//                 offer.setSalesPerson(salesPersons.get(faker.number().numberBetween(0, salesPersons.size())));
//             }
//             if (!prices.isEmpty()) {
//                 offer.setTotalPriceExcludingVat(prices.get(faker.number().numberBetween(0, prices.size())));
//             }
//             if (!priceBreakdowns.isEmpty()) {
//                 offer.setPriceBreakdown(priceBreakdowns.get(faker.number().numberBetween(0, priceBreakdowns.size())));
//             }
            
//             offers.add(offer);
//         }
//         return salesOfferRepository.saveAll(offers);
//     }

//     private List<SalesOfferOrder> generateSalesOfferOrders(int count, List<SalesOffer> salesOffers) {
//         List<SalesOfferOrder> orders = new ArrayList<>();
//         if (salesOffers.isEmpty()) return orders;
        
//         for (int i = 0; i < count; i++) {
//             SalesOfferOrder order = new SalesOfferOrder();
//             order.setSalesOffer(salesOffers.get(faker.number().numberBetween(0, salesOffers.size())));
//             order.setCreatedAt(LocalDateTime.now().minusDays(faker.number().numberBetween(1, 90)));
//             orders.add(order);
//         }
//         return salesOfferOrderRepository.saveAll(orders);
//     }

//     private void generateUsers(int count) {
//         List<Users> users = new ArrayList<>();
//         for (int i = 0; i < count; i++) {
//             Users user = new Users();
//             user.setEmail(truncate(faker.internet().emailAddress(), 50));
//             user.setPassword(faker.internet().password(8, 16, true, true, true));
//             users.add(user);
//         }
//         usersRepository.saveAll(users);
//     }

//     private LocalDateTime toLocalDateTime(java.util.Date date) {
//         return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
//     }
// }
