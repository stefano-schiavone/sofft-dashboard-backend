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
        seedAddresses();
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
                address.setCompanyName(randomCompany.getName());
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
                // Attempt to set the product name; if a setter is not defined, use reflection to set a 'name' field if present.
                String productName = faker.commerce().productName();
                try {
                    java.lang.reflect.Field nameField = Product.class.getDeclaredField("name");
                    nameField.setAccessible(true);
                    nameField.set(product, productName);
                } catch (NoSuchFieldException | IllegalAccessException e) {
            
                }
            
                BigDecimal generatedPrice = new BigDecimal(faker.commerce().price());

                try {
                    java.lang.reflect.Method setPriceMethod = Product.class.getMethod("setPrice", BigDecimal.class);
                    setPriceMethod.invoke(product, generatedPrice);
                } catch (NoSuchMethodException | IllegalAccessException | java.lang.reflect.InvocationTargetException e) {
                    try {
                        java.lang.reflect.Field priceField = Product.class.getDeclaredField("price");
                        priceField.setAccessible(true);
                        priceField.set(product, generatedPrice);
                    } catch (NoSuchFieldException | IllegalAccessException ex) {
                        try {
                            java.lang.reflect.Field unitPriceField = Product.class.getDeclaredField("unitPrice");
                            unitPriceField.setAccessible(true);
                            unitPriceField.set(product, generatedPrice);
                        } catch (NoSuchFieldException | IllegalAccessException ignored) {
                            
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
                String industry = faker.company().industry();
                // Try to call setIndustry if it exists, otherwise try common field names via reflection
                try {
                    java.lang.reflect.Method setIndustryMethod = CustomerCompany.class.getMethod("setIndustry", String.class);
                    setIndustryMethod.invoke(company, industry);
                } catch (NoSuchMethodException | IllegalAccessException | java.lang.reflect.InvocationTargetException e) {
                    try {
                        java.lang.reflect.Field industryField = CustomerCompany.class.getDeclaredField("industry");
                        industryField.setAccessible(true);
                        industryField.set(company, industry);
                    } catch (NoSuchFieldException | IllegalAccessException ex) {
                        try {
                            java.lang.reflect.Field sectorField = CustomerCompany.class.getDeclaredField("sector");
                            sectorField.setAccessible(true);
                            sectorField.set(company, industry);
                        } catch (NoSuchFieldException | IllegalAccessException ignored) {
                            // No industry/sector field available; skip setting industry
                        }
                    }
                }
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
        if (salesOfferRepository.count() == 0 && customerCompanyRepository.count() > 0 && salesPersonRepository.count() > 0) {
            System.out.println("Seeding Sales Offers...");
            List<CustomerCompany> companies = customerCompanyRepository.findAll();
            List<SalesPerson> salesPeople = salesPersonRepository.findAll();
            
            for (int i = 0; i < 50; i++) {
                SalesOffer offer = new SalesOffer();
                java.util.Date offerDate = faker.date().past(365, java.util.concurrent.TimeUnit.DAYS);
                offer.setCreatedAt(offerDate.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime());
                offer.setStatus(faker.number().numberBetween(0, 3));
                
                offer.setCustomerCompany(faker.options().nextElement(companies));

                SalesPerson chosenSalesPerson = faker.options().nextElement(salesPeople);
                Person personForOffer = new Person();
                try {
                    try {
                        java.lang.reflect.Method getName = SalesPerson.class.getMethod("getName");
                        Object nameVal = getName.invoke(chosenSalesPerson);
                        try {
                            java.lang.reflect.Method setName = Person.class.getMethod("setName", String.class);
                            setName.invoke(personForOffer, nameVal);
                        } catch (NoSuchMethodException | IllegalAccessException | java.lang.reflect.InvocationTargetException ex) {
                            try {
                                java.lang.reflect.Field nameField = Person.class.getDeclaredField("name");
                                nameField.setAccessible(true);
                                nameField.set(personForOffer, nameVal);
                            } catch (NoSuchFieldException | IllegalAccessException ignored) { }
                        }
                    } catch (NoSuchMethodException | IllegalAccessException | java.lang.reflect.InvocationTargetException ignored) { }
                    try {
                        java.lang.reflect.Method getEmail = SalesPerson.class.getMethod("getEmail");
                        Object emailVal = getEmail.invoke(chosenSalesPerson);
                        try {
                            java.lang.reflect.Method setEmail = Person.class.getMethod("setEmail", String.class);
                            setEmail.invoke(personForOffer, emailVal);
                        } catch (NoSuchMethodException | IllegalAccessException | java.lang.reflect.InvocationTargetException ex) {
                            try {
                                java.lang.reflect.Field emailField = Person.class.getDeclaredField("email");
                                emailField.setAccessible(true);
                                emailField.set(personForOffer, emailVal);
                            } catch (NoSuchFieldException | IllegalAccessException ignored) { }
                        }
                    } catch (NoSuchMethodException | IllegalAccessException | java.lang.reflect.InvocationTargetException ignored) { }
                } catch (Exception ignored) {
                    // If any unexpected error happens, ignore and proceed with empty Person
                }

                personForOffer = personRepository.save(personForOffer);
                offer.setSalesPerson(personForOffer);
                
                salesOfferRepository.save(offer);
        }
    }
}
}