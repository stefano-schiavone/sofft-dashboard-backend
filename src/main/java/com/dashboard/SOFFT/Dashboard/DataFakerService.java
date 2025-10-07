// package com.dashboard.SOFFT.Dashboard;
// import com.dashboard.SOFFT.Dashboard.model.*;
// import com.dashboard.SOFFT.Dashboard.repository.*;
// import net.datafaker.Faker;
// import org.springframework.stereotype.Component;
// import org.springframework.transaction.annotation.Transactional;

// import java.math.BigDecimal;
// import java.time.LocalDateTime;
// import java.time.ZoneId;
// import java.util.ArrayList;
// import java.util.List;
// import java.util.concurrent.TimeUnit;

// @Component
// public class DataFakerService {

//     private final Faker faker = new Faker();

//     // Repositories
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
//         // Generate base entities first
//         List<Address> addresses = generateAddresses(count);
//         List<Person> persons = generatePersons(count);
//         List<Price> prices = generatePrices(count * 2);
//         List<Port> ports = generatePorts(10);
//         List<SalesPerson> salesPersons = generateSalesPersons(count / 2);
        
//         // Generate dependent entities
//         List<CustomerCompany> companies = generateCustomerCompanies(count, addresses, persons);
//         List<Location> locations = generateLocations(count, addresses);
//         List<Shipping> shippings = generateShippings(count, ports);
//         List<Delivery> deliveries = generateDeliveries(count, addresses, shippings);
//         List<Seller> sellers = generateSellers(count, addresses, salesPersons);
//         List<Depot> depots = generateDepots(count, null); // Will link to sales offers later
//         List<Product> products = generateProducts(count, locations, sellers, depots);
//         List<PriceBreakdown> priceBreakdowns = generatePriceBreakdowns(count);
//         List<Discount> discounts = generateDiscounts(count, prices);
        
//         // Generate sales-related entities
//         List<SalesOfferLine> salesOfferLines = generateSalesOfferLines(count, products, prices, deliveries, companies, persons, priceBreakdowns, null);
//         List<SalesOffer> salesOffers = generateSalesOffers(count, discounts, companies, salesOfferLines, persons, prices, priceBreakdowns);
//         List<SalesOfferOrder> salesOfferOrders = generateSalesOfferOrders(count, salesOffers);
        
//         // Generate users
//         generateUsers(count);
//     }

//     private List<Address> generateAddresses(int count) {
//         List<Address> addresses = new ArrayList<>();
//         for (int i = 0; i < count; i++) {
//             Address address = new Address();
//             address.setContactAddressId(faker.number().numberBetween(1000, 9999));
//             address.setCompanyName(faker.company().name());
//             address.setCountryCode(faker.address().countryCode());
//             address.setCity(faker.address().city());
//             address.setStreet(faker.address().streetAddress());
//             address.setZipCode(faker.address().zipCode());
//             address.setArea(faker.address().state());
//             address.setType(faker.number().numberBetween(1, 5));
//             addresses.add(address);
//         }
//         return addressRepository.saveAll(addresses);
//     }

//     private List<Person> generatePersons(int count) {
//         List<Person> persons = new ArrayList<>();
//         for (int i = 0; i < count; i++) {
//             Person person = new Person();
//             person.setPersonContactId(faker.number().numberBetween(1000, 9999));
//             person.setName(faker.name().fullName());
//             person.setEmail(faker.internet().emailAddress());
//             person.setPhoneNumber(faker.number().numberBetween(100000000, 999999999));
//             persons.add(person);
//         }
//         return personRepository.saveAll(persons);
//     }

//     private List<Price> generatePrices(int count) {
//         List<Price> prices = new ArrayList<>();
//         for (int i = 0; i < count; i++) {
//             Price price = new Price();
//             price.setCurrency(faker.options().option("EUR", "USD", "GBP"));
//             price.setAmount(faker.number().randomDouble(2, 100, 100000));
//             prices.add(price);
//         }
//         return priceRepository.saveAll(prices);
//     }

//     private List<Port> generatePorts(int count) {
//         List<Port> ports = new ArrayList<>();
//         for (int i = 0; i < count; i++) {
//             Port port = new Port();
//             port.setCountryCode(faker.address().countryCode());
//             port.setCity(faker.address().city());
//             port.setStreet(faker.address().streetAddress());
//             port.setZipCode(faker.address().zipCode());
//             ports.add(port);
//         }
//         return portRepository.saveAll(ports);
//     }

//     private List<SalesPerson> generateSalesPersons(int count) {
//         List<SalesPerson> salesPersons = new ArrayList<>();
//         for (int i = 0; i < count; i++) {
//             SalesPerson salesPerson = new SalesPerson();
//             salesPerson.setName(faker.name().fullName());
//             salesPerson.setEmail(faker.internet().emailAddress());
//             salesPerson.setPhoneNumber(faker.phoneNumber().phoneNumber());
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
//             company.setName(faker.company().name());
//             company.setVatNumber(faker.regexify("[A-Z]{2}[0-9]{9}"));
//             company.setCompanyContactId(faker.number().numberBetween(1000, 9999));
            
//             // Link some addresses
//             if (!addresses.isEmpty()) {
//                 List<Address> companyAddresses = new ArrayList<>();
//                 for (int j = 0; j < Math.min(2, addresses.size()); j++) {
//                     Address addr = addresses.get(faker.number().numberBetween(0, addresses.size()));
//                     addr.setCustomerCompany(company);
//                     companyAddresses.add(addr);
//                 }
//                 company.setAddresses(companyAddresses);
//             }
            
//             // Link some persons
//             if (!persons.isEmpty()) {
//                 List<Person> companyPersons = new ArrayList<>();
//                 for (int j = 0; j < Math.min(2, persons.size()); j++) {
//                     companyPersons.add(persons.get(faker.number().numberBetween(0, persons.size())));
//                 }
//                 company.setPersons(companyPersons);
//             }
            
//             companies.add(company);
//         }
//         return customerCompanyRepository.saveAll(companies);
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
//             delivery.setIncoterm(faker.options().option("FOB", "CIF", "EXW", "DDP"));
//             delivery.setDestinationCountryCode(faker.address().countryCode());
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
//             seller.setName(faker.company().name());
//             seller.setCompanyName(faker.company().name());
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

//     private List<Depot> generateDepots(int count, List<SalesOffer> salesOffers) {
//         List<Depot> depots = new ArrayList<>();
//         for (int i = 0; i < count; i++) {
//             Depot depot = new Depot();
//             depot.setDepotId(faker.number().numberBetween(1, 100));
//             depot.setName(faker.company().name());
//             depot.setCompanyName(faker.company().name());
//             depots.add(depot);
//         }
//         return depotRepository.saveAll(depots);
//     }

//     private List<Product> generateProducts(int count, List<Location> locations, List<Seller> sellers, List<Depot> depots) {
//         List<Product> products = new ArrayList<>();
//         for (int i = 0; i < count; i++) {
//             Product product = new Product();
//             product.setId(faker.number().numberBetween(1000, 9999));
//             product.setTruckId(faker.number().numberBetween(1000, 9999));
//             product.setProductType(faker.options().option("Truck", "Trailer", "Van"));
//             product.setBrand(faker.options().option("Volvo", "Scania", "MAN", "Mercedes", "DAF"));
//             product.setModel(faker.bothify("??###"));
//             product.setType(faker.options().option("Semi", "Rigid", "Trailer"));
//             product.setConfiguration(faker.options().option("4x2", "6x2", "6x4", "8x4"));
//             product.setImageUrl(faker.internet().url());
//             product.setStatus(faker.options().option("Available", "Sold", "Reserved"));
//             product.setColor(faker.color().name());
//             product.setFirstRegistrationDate(toLocalDateTime(faker.date().past(3650, TimeUnit.DAYS)));
//             product.setProductionDate(toLocalDateTime(faker.date().past(4000, TimeUnit.DAYS)));
//             product.setMileage(faker.number().numberBetween(10000, 500000));
//             product.setEnginePower(faker.number().randomDouble(2, 200, 600));
//             product.setLicenseplate(faker.regexify("[A-Z]{2}-[0-9]{2}-[A-Z]{2}"));
//             product.setVin(faker.regexify("[A-Z0-9]{17}"));
            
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

//     private List<SalesOfferLine> generateSalesOfferLines(int count, List<Product> products, List<Price> prices,
//                                                           List<Delivery> deliveries, List<CustomerCompany> companies,
//                                                           List<Person> persons, List<PriceBreakdown> priceBreakdowns,
//                                                           List<CrossSellProduct> crossSellProducts) {
//         List<SalesOfferLine> lines = new ArrayList<>();
//         for (int i = 0; i < count; i++) {
//             SalesOfferLine line = new SalesOfferLine();
//             line.setStatus(faker.number().numberBetween(1, 5));
//             line.setReservedUntil(toLocalDateTime(faker.date().future(30, TimeUnit.DAYS)));
//             line.setNote(faker.lorem().sentence());
//             line.setFinancingType(faker.options().option("Lease", "Cash", "Loan"));
//             line.setIsProductSeenPhysically(faker.bool().bool());
//             line.setTicketId(faker.number().numberBetween(10000, 99999));
//             line.setStatusDescription(faker.options().option("Pending", "Approved", "Rejected"));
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
//             if (!prices.isEmpty()) {
//                 line.setProductPrice(prices.get(faker.number().numberBetween(0, prices.size())));
//                 line.setTotalPriceExcludingVat(prices.get(faker.number().numberBetween(0, prices.size())));
//             }
//             if (!deliveries.isEmpty()) {
//                 line.setDelivery(deliveries.get(faker.number().numberBetween(0, deliveries.size())));
//             }
//             if (!companies.isEmpty()) {
//                 line.setCustomerCompany(companies.get(faker.number().numberBetween(0, companies.size())));
//             }
//             if (!persons.isEmpty()) {
//                 line.setSalesPerson(persons.get(faker.number().numberBetween(0, persons.size())));
//             }
//             if (!priceBreakdowns.isEmpty()) {
//                 line.setPriceBreakdown(priceBreakdowns.get(faker.number().numberBetween(0, priceBreakdowns.size())));
//             }
            
//             lines.add(line);
//         }
//         return salesOfferLineRepository.saveAll(lines);
//     }

//     private List<SalesOffer> generateSalesOffers(int count, List<Discount> discounts, List<CustomerCompany> companies,
//                                                    List<SalesOfferLine> lines, List<Person> persons,
//                                                    List<Price> prices, List<PriceBreakdown> priceBreakdowns) {
//         List<SalesOffer> offers = new ArrayList<>();
//         for (int i = 0; i < count; i++) {
//             SalesOffer offer = new SalesOffer();
//             offer.setTicketId(faker.number().numberBetween(10000, 99999));
//             offer.setReferenceId(faker.regexify("[A-Z]{3}-[0-9]{4}"));
//             offer.setStatus(faker.number().numberBetween(1, 5));
//             offer.setExpiresAt(toLocalDateTime(faker.date().future(90, TimeUnit.DAYS)));
//             offer.setCurrency(faker.options().option("EUR", "USD", "GBP"));
//             offer.setExchangeRate(BigDecimal.valueOf(faker.number().randomDouble(6, 1, 5)));
//             offer.setCreatedAt(LocalDateTime.now().minusDays(faker.number().numberBetween(1, 180)));
//             offer.setUpdatedAt(LocalDateTime.now());
            
//             if (!discounts.isEmpty()) {
//                 offer.setDiscount(discounts.get(faker.number().numberBetween(0, discounts.size())));
//             }
//             if (!companies.isEmpty()) {
//                 offer.setCustomerCompany(companies.get(faker.number().numberBetween(0, companies.size())));
//             }
//             if (!lines.isEmpty()) {
//                 offer.setSalesOfferLines(lines.get(faker.number().numberBetween(0, lines.size())));
//             }
//             if (!persons.isEmpty()) {
//                 offer.setSalesPerson(persons.get(faker.number().numberBetween(0, persons.size())));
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
//             user.setEmail(faker.internet().emailAddress());
//             user.setPassword(faker.internet().password(8, 16, true, true, true));
//             users.add(user);
//         }
//         usersRepository.saveAll(users);
//     }

//     private LocalDateTime toLocalDateTime(java.util.Date date) {
//         return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
//     }
// }
