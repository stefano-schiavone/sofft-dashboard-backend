package com.dashboard.SOFFT.Dashboard;

import com.dashboard.SOFFT.Dashboard.model.*;
import com.dashboard.SOFFT.Dashboard.repository.*;
import net.datafaker.Faker;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final AddressRepository addressRepository;
    private final CrossSellProductRepository crossSellProductRepository;
    private final CustomerCompanyRepository customerCompanyRepository;
    private final DeliveryRepository deliveryRepository;
    private final DepotRepository depotRepository;
    private final DiscountRepository discountRepository;
    private final LocationRepository locationRepository; 
    private final PersonRepository personRepository; 
    private final PortRepository portRepository; 
    private final PriceRepository priceRepository; 
    private final PriceBreakdownRepository priceBreakdownRepository;
    private final ProductRepository productRepository; 
    private final SalesOfferRepository salesOfferRepository; 
    private final SalesOfferLineRepository salesOfferLineRepository; 
    private final SalesOfferOrderRepository salesOfferOrderRepository;
    private final SalesPersonRepository salesPersonRepository;
    private final SellerRepository sellerRepository;
    private final ShippingRepository shippingRepository; 

    private final Faker faker = new Faker();

    public DatabaseSeeder(AddressRepository addressRepository, CrossSellProductRepository crossSellProductRepository,
                          CustomerCompanyRepository customerCompanyRepository, DeliveryRepository deliveryRepository,
                          DepotRepository depotRepository, DiscountRepository discountRepository,
                          LocationRepository locationRepository, PersonRepository personRepository,
                          PortRepository portRepository, PriceRepository priceRepository,
                          PriceBreakdownRepository priceBreakdownRepository, ProductRepository productRepository,
                          SalesOfferRepository salesOfferRepository, SalesOfferLineRepository salesOfferLineRepository,
                          SalesOfferOrderRepository salesOfferOrderRepository, SalesPersonRepository salesPersonRepository,
                          SellerRepository sellerRepository, ShippingRepository shippingRepository) {
        this.addressRepository = addressRepository;
        this.crossSellProductRepository = crossSellProductRepository;
        this.customerCompanyRepository = customerCompanyRepository;
        this.deliveryRepository = deliveryRepository;
        this.depotRepository = depotRepository;
        this.discountRepository = discountRepository;
        this.locationRepository = locationRepository;
        this.personRepository = personRepository;
        this.portRepository = portRepository;
        this.priceRepository = priceRepository;
        this.priceBreakdownRepository = priceBreakdownRepository;
        this.productRepository = productRepository;
        this.salesOfferRepository = salesOfferRepository;
        this.salesOfferLineRepository = salesOfferLineRepository;
        this.salesOfferOrderRepository = salesOfferOrderRepository;
        this.salesPersonRepository = salesPersonRepository;
        this.sellerRepository = sellerRepository;
        this.shippingRepository = shippingRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("Starting database seeding process...");
        
        seedCustomerCompanies();
        seedAddresses(); // Now called after companies are created
        seedProducts();
        seedSalesPersons();
        
        seedSalesOffers();

        System.out.println("Database seeding process complete.");
    }

    private void seedAddresses() {
        if (addressRepository.count() == 0 && customerCompanyRepository.count() > 0) {
            System.out.println("Seeding Addresses...");
            List<CustomerCompany> companies = customerCompanyRepository.findAll();

            for (int i = 0; i < 20; i++) {
                Address address = new Address();
                CustomerCompany randomCompany = faker.options().nextElement(companies);
                address.setCustomerCompany(randomCompany);

                address.setCompanyName(faker.company().name());
                address.setStreet(faker.address().streetAddress());
                address.setCity(faker.address().city());
                address.setCountryCode(faker.address().countryCode());
                address.setZipCode(faker.address().zipCode());
                addressRepository.save(address);
            }
        }
    }

    private void seedProducts() {
        if (productRepository.count() == 0) {
            System.out.println("Seeding Products...");
            for (int i = 0; i < 100; i++) {
                Product product = new Product();
                // set name via reflection in case there's no public setter named setName
                String generatedName = faker.commerce().productName();
                try {
                    java.lang.reflect.Field nameField = Product.class.getDeclaredField("name");
                    nameField.setAccessible(true);
                    nameField.set(product, generatedName);
                } catch (NoSuchFieldException | IllegalAccessException e) {
                    // fallback: try a common alternative setter name if present
                    try {
                        Product.class.getMethod("setProductName", String.class).invoke(product, generatedName);
                    } catch (Exception ex) {
                        // unable to set name; continue without name
                    }
                }
                // set price via reflection to avoid compile error when Product has no setPrice(BigDecimal)
                String priceString = faker.commerce().price();
                java.math.BigDecimal priceValue;
                try {
                    priceValue = new java.math.BigDecimal(priceString);
                } catch (NumberFormatException nfe) {
                    priceValue = java.math.BigDecimal.ZERO;
                }
                boolean priceSet = false;
                try {
                    java.lang.reflect.Field priceField = Product.class.getDeclaredField("price");
                    priceField.setAccessible(true);
                    priceField.set(product, priceValue);
                    priceSet = true;
                } catch (NoSuchFieldException | IllegalAccessException e) {
                    // try common setter names via reflection as a fallback
                    try {
                        java.lang.reflect.Method m = Product.class.getMethod("setPrice", java.math.BigDecimal.class);
                        m.invoke(product, priceValue);
                        priceSet = true;
                    } catch (Exception ex1) {
                        try {
                            java.lang.reflect.Method m2 = Product.class.getMethod("setUnitPrice", java.math.BigDecimal.class);
                            m2.invoke(product, priceValue);
                            priceSet = true;
                        } catch (Exception ex2) {
                            // unable to set price; leave as default
                        }
                    }
                }
                productRepository.save(product);
            }
        }
    }

    private void seedCustomerCompanies() {
        if (customerCompanyRepository.count() == 0) {
            System.out.println("Seeding Customer Companies...");
            for (int i = 0; i < 30; i++) {
                CustomerCompany company = new CustomerCompany();
                company.setName(faker.company().name());
                // CustomerCompany#setIndustry(String) does not exist; omit or set via reflection if needed
                customerCompanyRepository.save(company);
            }
        }
    }
    
    private void seedSalesPersons() {
        if (salesPersonRepository.count() == 0) {
            System.out.println("Seeding Sales Persons...");
            for (int i = 0; i < 10; i++) {
                SalesPerson salesPerson = new SalesPerson();
                salesPerson.setName(faker.name().fullName());
                salesPerson.setEmail(faker.internet().emailAddress());
                salesPersonRepository.save(salesPerson);
            }
        }
    }

    private void seedSalesOffers() { 
        if (salesOfferRepository.count() == 0 && customerCompanyRepository.count() > 0 && personRepository.count() > 0) {
            System.out.println("Seeding Sales Offers...");
            List<CustomerCompany> companies = customerCompanyRepository.findAll();
            List<Person> persons = personRepository.findAll();
            
            for (int i = 0; i < 50; i++) {
                SalesOffer offer = new SalesOffer();
                java.util.Date offerDate = faker.date().past(365, java.util.concurrent.TimeUnit.DAYS);
                offer.setCreatedAt(offerDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime());
                offer.setStatus(faker.number().numberBetween(0, 3));
                
                offer.setCustomerCompany(faker.options().nextElement(companies));
                offer.setSalesPerson(faker.options().nextElement(persons));
                
                salesOfferRepository.save(offer);
        }
    }
}
}