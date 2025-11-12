package com.dashboard.SOFFT.dataFaker;

import com.dashboard.SOFFT.Dashboard.repository.*;
import com.dashboard.SOFFT.Dashboard.repository.entity.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class DatabaseInsertionService {

    private final AddressRepository addressRepository;
    private final CustomerCompanyRepository customerCompanyRepository;
    private final PersonRepository personRepository;
    private final PriceRepository priceRepository;
    private final PriceBreakdownRepository priceBreakdownRepository;
    private final ProductRepository productRepository;
    private final LocationRepository locationRepository;
    private final DepotRepository depotRepository;
    private final SellerRepository sellerRepository;
    private final SalesPersonRepository salesPersonRepository;
    private final PortRepository portRepository;
    private final ShippingRepository shippingRepository;
    private final DeliveryRepository deliveryRepository;
    private final DiscountRepository discountRepository;
    private final CrossSellProductRepository crossSellProductRepository;
    private final SalesOfferLineRepository salesOfferLineRepository;
    private final SalesOfferRepository salesOfferRepository;
    private final SalesOfferOrderRepository salesOfferOrderRepository;
    private final UserRepository userRepository;
    private final DataFakerService dataFakerService;

    public DatabaseInsertionService(
            AddressRepository addressRepository,
            CustomerCompanyRepository customerCompanyRepository,
            PersonRepository personRepository,
            PriceRepository priceRepository,
            PriceBreakdownRepository priceBreakdownRepository,
            ProductRepository productRepository,
            LocationRepository locationRepository,
            DepotRepository depotRepository,
            SellerRepository sellerRepository,
            SalesPersonRepository salesPersonRepository,
            PortRepository portRepository,
            ShippingRepository shippingRepository,
            DeliveryRepository deliveryRepository,
            DiscountRepository discountRepository,
            CrossSellProductRepository crossSellProductRepository,
            SalesOfferLineRepository salesOfferLineRepository,
            SalesOfferRepository salesOfferRepository,
            SalesOfferOrderRepository salesOfferOrderRepository,
            UserRepository userRepository,
            DataFakerService dataFakerService) {
        this.addressRepository = addressRepository;
        this.customerCompanyRepository = customerCompanyRepository;
        this.personRepository = personRepository;
        this.priceRepository = priceRepository;
        this.priceBreakdownRepository = priceBreakdownRepository;
        this.productRepository = productRepository;
        this.locationRepository = locationRepository;
        this.depotRepository = depotRepository;
        this.sellerRepository = sellerRepository;
        this.salesPersonRepository = salesPersonRepository;
        this.portRepository = portRepository;
        this.shippingRepository = shippingRepository;
        this.deliveryRepository = deliveryRepository;
        this.discountRepository = discountRepository;
        this.crossSellProductRepository = crossSellProductRepository;
        this.salesOfferLineRepository = salesOfferLineRepository;
        this.salesOfferRepository = salesOfferRepository;
        this.salesOfferOrderRepository = salesOfferOrderRepository;
        this.userRepository = userRepository;
        this.dataFakerService = dataFakerService;
    }

    /**
     * Clean all tables except users and insert new fake data
     */
    @Transactional
    public void cleanAndInsertFakeData() {
        System.out.println("Starting database cleanup and data insertion...");

        // Clean all tables in correct order to avoid foreign key constraints
        cleanAllTables();

        // Generate and insert new data
        generateAndInsertData();

        System.out.println("Database cleanup and data insertion completed successfully!");
    }

    /**
     * Clean all tables except users in proper order
     */
    private void cleanAllTables() {
        System.out.println("Cleaning all tables (except users)...");

        // Clean in reverse order of dependencies
        salesOfferOrderRepository.deleteAll();
        salesOfferRepository.deleteAll();
        salesOfferLineRepository.deleteAll();
        crossSellProductRepository.deleteAll();
        discountRepository.deleteAll();
        deliveryRepository.deleteAll();
        shippingRepository.deleteAll();
        productRepository.deleteAll();
        locationRepository.deleteAll();
        sellerRepository.deleteAll();
        depotRepository.deleteAll();
        salesPersonRepository.deleteAll();
        portRepository.deleteAll();
        priceBreakdownRepository.deleteAll();
        priceRepository.deleteAll();
        personRepository.deleteAll();
        addressRepository.deleteAll();
        customerCompanyRepository.deleteAll();

        System.out.println("All tables cleaned successfully!");
    }

    /**
     * Generate and insert new fake data
     */
    private void generateAndInsertData() {
        System.out.println("Generating and inserting new fake data...");

        // Generate and save INDEPENDENT entities first
        List<SalesPersonEntity> salesPersons = generateAndSaveSalesPersons(50);
        List<PortEntity> ports = generateAndSavePorts(30);
        List<PriceEntity> prices = generateAndSavePrices(1000);
        List<PriceBreakdownEntity> priceBreakdowns = generateAndSavePriceBreakdowns(800);
        List<AddressEntity> addresses = generateAndSaveAddresses(400);
        List<CustomerCompanyEntity> customerCompanies = generateAndSaveCustomerCompanies(200);
        List<PersonEntity> persons = generateAndSavePersons(600);
        List<LocationEntity> locations = generateAndSaveLocations(300);
        List<SellerEntity> sellers = generateAndSaveSellers(150);
        List<DepotEntity> depots = generateAndSaveDepots(100);
        List<ProductEntity> products = generateAndSaveProducts(1000);
        List<ShippingEntity> shippings = generateAndSaveShippings(500);
        List<DeliveryEntity> deliveries = generateAndSaveDeliveries(800);
        List<DiscountEntity> discounts = generateAndSaveDiscounts(400);

        // Generate SalesOfferLines BEFORE CrossSellProducts
        List<SalesOfferLineEntity> salesOfferLines = generateAndSaveSalesOfferLines(800);

        // Generate CrossSellProducts but DON'T save them yet (will save after
        // relationships)
        List<CrossSellProductEntity> crossSellProducts = generateCrossSellProducts(600);

        // Generate SalesOffers but DON'T save them yet (will save after relationships)
        List<SalesOfferEntity> salesOffers = generateSalesOffers(600);

        // Generate SalesOfferOrders but DON'T save them yet (will save after
        // relationships)
        List<SalesOfferOrderEntity> salesOfferOrders = generateSalesOfferOrders(400);

        // Now build relationships between entities
        buildRelationshipsBetweenSavedEntities(
                salesPersons, ports, prices, priceBreakdowns, customerCompanies,
                addresses, persons, depots, locations, sellers, products,
                shippings, deliveries, discounts, crossSellProducts,
                salesOfferLines, salesOffers, salesOfferOrders);

        System.out.println("All data generated and relationships built successfully!");
    }

    /**
     * Build relationships between already-saved entities
     */
    private void buildRelationshipsBetweenSavedEntities(
            List<SalesPersonEntity> salesPersons,
            List<PortEntity> ports,
            List<PriceEntity> prices,
            List<PriceBreakdownEntity> priceBreakdowns,
            List<CustomerCompanyEntity> customerCompanies,
            List<AddressEntity> addresses,
            List<PersonEntity> persons,
            List<DepotEntity> depots,
            List<LocationEntity> locations,
            List<SellerEntity> sellers,
            List<ProductEntity> products,
            List<ShippingEntity> shippings,
            List<DeliveryEntity> deliveries,
            List<DiscountEntity> discounts,
            List<CrossSellProductEntity> crossSellProducts,
            List<SalesOfferLineEntity> salesOfferLines,
            List<SalesOfferEntity> salesOffers,
            List<SalesOfferOrderEntity> salesOfferOrders) {

        System.out.println("Building relationships between saved entities...");
        Random random = new Random();

        // Build basic relationships first
        buildBasicRelationships(locations, addresses, random);
        buildSellerRelationships(sellers, addresses, salesPersons, random);
        buildProductRelationships(products, locations, sellers, depots, random);
        buildShippingRelationships(shippings, ports, random);
        buildDeliveryRelationships(deliveries, addresses, shippings, random);
        buildDiscountRelationships(discounts, prices, random);
        buildPersonCompanyRelationships(persons, customerCompanies, random);

        // Build complex relationships
        buildCrossSellProductRelationships(crossSellProducts, prices, salesOfferLines, random);
        buildSalesOfferLineRelationships(salesOfferLines, products, prices, deliveries,
                customerCompanies, priceBreakdowns, random);
        buildSalesOfferRelationships(salesOffers, discounts, customerCompanies,
                salesOfferLines, salesPersons, prices, priceBreakdowns, random);
        buildSalesOfferOrderRelationships(salesOfferOrders, salesOffers, random);
        buildDepotRelationships(depots, salesOffers, random);

        // Save entities with updated relationships
        saveEntitiesWithRelationships(
                locations, sellers, products, shippings, deliveries, discounts,
                crossSellProducts, salesOfferLines, salesOffers, salesOfferOrders, depots,
                persons, customerCompanies);

        System.out.println("All relationships built and saved successfully!");
    }

    /**
     * Save entities with updated relationships
     */
    private void saveEntitiesWithRelationships(
            List<LocationEntity> locations,
            List<SellerEntity> sellers,
            List<ProductEntity> products,
            List<ShippingEntity> shippings,
            List<DeliveryEntity> deliveries,
            List<DiscountEntity> discounts,
            List<CrossSellProductEntity> crossSellProducts,
            List<SalesOfferLineEntity> salesOfferLines,
            List<SalesOfferEntity> salesOffers,
            List<SalesOfferOrderEntity> salesOfferOrders,
            List<DepotEntity> depots,
            List<PersonEntity> persons,
            List<CustomerCompanyEntity> customerCompanies) {

        System.out.println("Saving entities with relationships...");

        // Save all entities with their relationships
        locationRepository.saveAll(locations);
        sellerRepository.saveAll(sellers);
        productRepository.saveAll(products);
        shippingRepository.saveAll(shippings);
        deliveryRepository.saveAll(deliveries);
        discountRepository.saveAll(discounts);
        crossSellProductRepository.saveAll(crossSellProducts);
        salesOfferLineRepository.saveAll(salesOfferLines);
        salesOfferRepository.saveAll(salesOffers);
        salesOfferOrderRepository.saveAll(salesOfferOrders);
        depotRepository.saveAll(depots);
        personRepository.saveAll(persons);
        customerCompanyRepository.saveAll(customerCompanies);

        System.out.println("Entities with relationships saved successfully!");
    }

    // Individual generation methods - these save entities immediately
    private List<SalesPersonEntity> generateAndSaveSalesPersons(int count) {
        List<SalesPersonEntity> entities = dataFakerService.generateEntities(SalesPersonEntity.class, count);
        salesPersonRepository.saveAll(entities);
        System.out.println("Generated and saved " + entities.size() + " sales persons");
        return entities;
    }

    private List<PortEntity> generateAndSavePorts(int count) {
        List<PortEntity> entities = dataFakerService.generateEntities(PortEntity.class, count);
        portRepository.saveAll(entities);
        System.out.println("Generated and saved " + entities.size() + " ports");
        return entities;
    }

    private List<PriceEntity> generateAndSavePrices(int count) {
        List<PriceEntity> entities = dataFakerService.generateEntities(PriceEntity.class, count);
        priceRepository.saveAll(entities);
        System.out.println("Generated and saved " + entities.size() + " prices");
        return entities;
    }

    private List<PriceBreakdownEntity> generateAndSavePriceBreakdowns(int count) {
        List<PriceBreakdownEntity> entities = dataFakerService.generateEntities(PriceBreakdownEntity.class, count);
        priceBreakdownRepository.saveAll(entities);
        System.out.println("Generated and saved " + entities.size() + " price breakdowns");
        return entities;
    }

    private List<CustomerCompanyEntity> generateAndSaveCustomerCompanies(int count) {
        List<CustomerCompanyEntity> entities = dataFakerService.generateEntities(CustomerCompanyEntity.class, count);
        customerCompanyRepository.saveAll(entities);
        System.out.println("Generated and saved " + entities.size() + " customer companies");
        return entities;
    }

    private List<AddressEntity> generateAndSaveAddresses(int count) {
        List<AddressEntity> entities = dataFakerService.generateEntities(AddressEntity.class, count);
        addressRepository.saveAll(entities);
        System.out.println("Generated and saved " + entities.size() + " addresses");
        return entities;
    }

    private List<PersonEntity> generateAndSavePersons(int count) {
        List<PersonEntity> entities = dataFakerService.generateEntities(PersonEntity.class, count);
        personRepository.saveAll(entities);
        System.out.println("Generated and saved " + entities.size() + " persons");
        return entities;
    }

    private List<DepotEntity> generateAndSaveDepots(int count) {
        List<DepotEntity> entities = dataFakerService.generateEntities(DepotEntity.class, count);
        depotRepository.saveAll(entities);
        System.out.println("Generated and saved " + entities.size() + " depots");
        return entities;
    }

    private List<LocationEntity> generateAndSaveLocations(int count) {
        List<LocationEntity> entities = dataFakerService.generateEntities(LocationEntity.class, count);
        List<AddressEntity> availableAddresses = addressRepository.findAll();
        Random random = new Random();

        for (LocationEntity location : entities) {
            if (!availableAddresses.isEmpty()) {
                AddressEntity randomAddress = availableAddresses.get(random.nextInt(availableAddresses.size()));
                location.setAddress(randomAddress);
            } else {
                System.err.println("Warning: No addresses available for location, creating fallback");
                AddressEntity fallbackAddress = dataFakerService.generateEntities(AddressEntity.class, 1).get(0);
                addressRepository.save(fallbackAddress);
                location.setAddress(fallbackAddress);
                availableAddresses.add(fallbackAddress);
            }
        }

        locationRepository.saveAll(entities);
        System.out.println("Generated and saved " + entities.size() + " locations");
        return entities;
    }

    private List<SellerEntity> generateAndSaveSellers(int count) {
        List<SellerEntity> entities = dataFakerService.generateEntities(SellerEntity.class, count);
        sellerRepository.saveAll(entities);
        System.out.println("Generated and saved " + entities.size() + " sellers");
        return entities;
    }

    private List<ProductEntity> generateAndSaveProducts(int count) {
        List<ProductEntity> entities = dataFakerService.generateEntities(ProductEntity.class, count);
        productRepository.saveAll(entities);
        System.out.println("Generated and saved " + entities.size() + " products");
        return entities;
    }

    private List<ShippingEntity> generateAndSaveShippings(int count) {
        List<ShippingEntity> entities = dataFakerService.generateEntities(ShippingEntity.class, count);
        List<PortEntity> availablePorts = portRepository.findAll();
        Random random = new Random();

        for (ShippingEntity shipping : entities) {
            if (!availablePorts.isEmpty()) {
                PortEntity loadingPort = getRandomElement(availablePorts, random);
                if (loadingPort != null) {
                    shipping.setPortOfLoading(loadingPort);
                }

                PortEntity destinationPort;
                do {
                    destinationPort = getRandomElement(availablePorts, random);
                } while (destinationPort != null && destinationPort.equals(loadingPort) && availablePorts.size() > 1);

                if (destinationPort != null) {
                    shipping.setPortOfDestination(destinationPort);
                } else if (!availablePorts.isEmpty()) {
                    shipping.setPortOfDestination(availablePorts.get(0));
                }
            } else {
                System.err.println("Warning: No ports available for shipping, creating fallback");
                PortEntity fallbackPort1 = dataFakerService.generateEntities(PortEntity.class, 1).get(0);
                PortEntity fallbackPort2 = dataFakerService.generateEntities(PortEntity.class, 1).get(0);
                portRepository.saveAll(List.of(fallbackPort1, fallbackPort2));
                shipping.setPortOfLoading(fallbackPort1);
                shipping.setPortOfDestination(fallbackPort2);
                availablePorts.addAll(List.of(fallbackPort1, fallbackPort2));
            }
        }

        shippingRepository.saveAll(entities);
        System.out.println("Generated and saved " + entities.size() + " shippings");
        return entities;
    }

    private List<DeliveryEntity> generateAndSaveDeliveries(int count) {
        List<DeliveryEntity> entities = dataFakerService.generateEntities(DeliveryEntity.class, count);
        List<AddressEntity> availableAddresses = addressRepository.findAll();
        List<ShippingEntity> availableShippings = shippingRepository.findAll();
        Random random = new Random();

        for (DeliveryEntity delivery : entities) {
            if (!availableAddresses.isEmpty()) {
                AddressEntity fromAddress = getRandomElement(availableAddresses, random);
                if (fromAddress != null) {
                    delivery.setFromAddress(fromAddress);
                }
            } else {
                System.err.println("Warning: No addresses available for delivery fromAddress, creating fallback");
                AddressEntity fallbackAddress = dataFakerService.generateEntities(AddressEntity.class, 1).get(0);
                addressRepository.save(fallbackAddress);
                delivery.setFromAddress(fallbackAddress);
                availableAddresses.add(fallbackAddress);
            }

            if (!availableAddresses.isEmpty()) {
                AddressEntity toAddress;
                do {
                    toAddress = getRandomElement(availableAddresses, random);
                } while (toAddress != null && toAddress.equals(delivery.getFromAddress())
                        && availableAddresses.size() > 1);

                if (toAddress != null) {
                    delivery.setToAddress(toAddress);
                } else if (!availableAddresses.isEmpty()) {
                    delivery.setToAddress(availableAddresses.get(0));
                }
            }

            if (!availableShippings.isEmpty()) {
                ShippingEntity shipping = getRandomElement(availableShippings, random);
                if (shipping != null) {
                    delivery.setShipping(shipping);
                }
            } else {
                System.err.println("Warning: No shippings available for delivery, creating fallback");
                ShippingEntity fallbackShipping = dataFakerService.generateEntities(ShippingEntity.class, 1).get(0);
                List<PortEntity> availablePorts = portRepository.findAll();
                if (!availablePorts.isEmpty()) {
                    fallbackShipping.setPortOfLoading(availablePorts.get(0));
                    if (availablePorts.size() > 1) {
                        fallbackShipping.setPortOfDestination(availablePorts.get(1));
                    } else {
                        fallbackShipping.setPortOfDestination(availablePorts.get(0));
                    }
                }
                shippingRepository.save(fallbackShipping);
                delivery.setShipping(fallbackShipping);
                availableShippings.add(fallbackShipping);
            }
        }

        deliveryRepository.saveAll(entities);
        System.out.println("Generated and saved " + entities.size() + " deliveries");
        return entities;
    }

    private List<DiscountEntity> generateAndSaveDiscounts(int count) {
        List<DiscountEntity> entities = dataFakerService.generateEntities(DiscountEntity.class, count);
        discountRepository.saveAll(entities);
        System.out.println("Generated and saved " + entities.size() + " discounts");
        return entities;
    }

    // Generate but DON'T save (will save after relationships)
    private List<CrossSellProductEntity> generateCrossSellProducts(int count) {
        List<CrossSellProductEntity> entities = dataFakerService.generateEntities(CrossSellProductEntity.class, count);
        System.out.println("Generated " + entities.size() + " cross-sell products (not saved yet)");
        return entities;
    }

    private List<SalesOfferLineEntity> generateAndSaveSalesOfferLines(int count) {
        List<SalesOfferLineEntity> entities = dataFakerService.generateEntities(SalesOfferLineEntity.class, count);
        salesOfferLineRepository.saveAll(entities);
        System.out.println("Generated and saved " + entities.size() + " sales offer lines");
        return entities;
    }

    // Generate but DON'T save (will save after relationships)
    private List<SalesOfferEntity> generateSalesOffers(int count) {
        List<SalesOfferEntity> entities = dataFakerService.generateEntities(SalesOfferEntity.class, count);
        System.out.println("Generated " + entities.size() + " sales offers (not saved yet)");
        return entities;
    }

    // Generate but DON'T save (will save after relationships)
    private List<SalesOfferOrderEntity> generateSalesOfferOrders(int count) {
        List<SalesOfferOrderEntity> entities = dataFakerService.generateEntities(SalesOfferOrderEntity.class, count);
        System.out.println("Generated " + entities.size() + " sales offer orders (not saved yet)");
        return entities;
    }

    // Relationship building methods
    private void buildBasicRelationships(List<LocationEntity> locations,
            List<AddressEntity> addresses,
            Random random) {
        for (LocationEntity location : locations) {
            AddressEntity address = getRandomElement(addresses, random);
            if (address != null) {
                location.setAddress(address);
            }
        }
    }

    private void buildSellerRelationships(List<SellerEntity> sellers,
            List<AddressEntity> addresses,
            List<SalesPersonEntity> salesPersons,
            Random random) {
        for (SellerEntity seller : sellers) {
            AddressEntity address = getRandomElement(addresses, random);
            if (address != null) {
                seller.setAddress(address);
            }

            SalesPersonEntity salesPerson = getRandomElement(salesPersons, random);
            if (salesPerson != null) {
                seller.setSalesPerson(salesPerson);
            }
        }
    }

    private void buildProductRelationships(List<ProductEntity> products,
            List<LocationEntity> locations,
            List<SellerEntity> sellers,
            List<DepotEntity> depots,
            Random random) {
        for (ProductEntity product : products) {
            LocationEntity location = getRandomElement(locations, random);
            if (location != null) {
                product.setLocation(location);
            }

            SellerEntity seller = getRandomElement(sellers, random);
            if (seller != null) {
                product.setSeller(seller);
            }

            DepotEntity depot = getRandomElement(depots, random);
            if (depot != null) {
                product.setDepot(depot);
            }
        }
    }

    private void buildShippingRelationships(List<ShippingEntity> shippings,
            List<PortEntity> ports,
            Random random) {
        for (ShippingEntity shipping : shippings) {
            PortEntity loadingPort = getRandomElement(ports, random);
            if (loadingPort != null) {
                shipping.setPortOfLoading(loadingPort);
            }

            PortEntity destinationPort = getRandomElement(ports, random);
            if (destinationPort != null) {
                shipping.setPortOfDestination(destinationPort);
            }
        }
    }

    private void buildDeliveryRelationships(List<DeliveryEntity> deliveries,
            List<AddressEntity> addresses,
            List<ShippingEntity> shippings,
            Random random) {
        for (DeliveryEntity delivery : deliveries) {
            AddressEntity fromAddress = getRandomElement(addresses, random);
            if (fromAddress != null) {
                delivery.setFromAddress(fromAddress);
            }

            AddressEntity toAddress = getRandomElement(addresses, random);
            if (toAddress != null) {
                delivery.setToAddress(toAddress);
            }

            ShippingEntity shipping = getRandomElement(shippings, random);
            if (shipping != null) {
                delivery.setShipping(shipping);
            }
        }
    }

    private void buildDiscountRelationships(List<DiscountEntity> discounts,
            List<PriceEntity> prices,
            Random random) {
        for (DiscountEntity discount : discounts) {
            PriceEntity price = getRandomElement(prices, random);
            if (price != null) {
                discount.setPrice(price);
            }
        }
    }

    private void buildPersonCompanyRelationships(List<PersonEntity> persons,
            List<CustomerCompanyEntity> customerCompanies,
            Random random) {
        for (PersonEntity person : persons) {
            CustomerCompanyEntity customerCompany = getRandomElement(customerCompanies, random);
            if (customerCompany != null) {
                // Also add person to company's persons list (bidirectional)
                if (customerCompany.getPersons() == null) {
                    customerCompany.setPersons(new ArrayList<>());
                }
                customerCompany.getPersons().add(person);
            }
        }
    }

    private void buildCrossSellProductRelationships(List<CrossSellProductEntity> crossSellProducts,
            List<PriceEntity> prices,
            List<SalesOfferLineEntity> salesOfferLines,
            Random random) {

        System.out.println("Building cross-sell product relationships...");
        System.out.println("Available prices: " + prices.size());
        System.out.println("Available sales offer lines: " + salesOfferLines.size());

        for (CrossSellProductEntity crossSell : crossSellProducts) {
            // Set price relationships using EXISTING prices
            PriceEntity originalPrice = getRandomElement(prices, random);
            if (originalPrice != null) {
                crossSell.setOriginalPrice(originalPrice);
            } else {
                System.err.println("Warning: No original price available for cross-sell product");
                continue; // Skip this one
            }

            PriceEntity price = getRandomElement(prices, random);
            if (price != null) {
                crossSell.setPrice(price);
            } else {
                System.err.println("Warning: No price available for cross-sell product");
                continue; // Skip this one
            }

            // Set sales offer line relationship
            SalesOfferLineEntity salesOfferLine = getRandomElement(salesOfferLines, random);
            if (salesOfferLine != null) {
                crossSell.setSalesOfferLine(salesOfferLine);
                salesOfferLine.setCrossSellProducts(crossSell);
            } else {
                System.err.println("Warning: No sales offer line available for cross-sell product");
            }
        }
    }

    private void buildSalesOfferLineRelationships(List<SalesOfferLineEntity> salesOfferLines,
            List<ProductEntity> products,
            List<PriceEntity> prices,
            List<DeliveryEntity> deliveries,
            List<CustomerCompanyEntity> customerCompanies,
            List<PriceBreakdownEntity> priceBreakdowns,
            Random random) {
        for (SalesOfferLineEntity offerLine : salesOfferLines) {
            ProductEntity product = getRandomElement(products, random);
            if (product != null) {
                offerLine.setProduct(product);
            }

            PriceEntity productPrice = getRandomElement(prices, random);
            if (productPrice != null) {
                offerLine.setProductPrice(productPrice);
            }

            DeliveryEntity delivery = getRandomElement(deliveries, random);
            if (delivery != null) {
                offerLine.setDelivery(delivery);
            }

            CustomerCompanyEntity customerCompany = getRandomElement(customerCompanies, random);
            if (customerCompany != null) {
                offerLine.setCustomerCompany(customerCompany);
            }

            PriceEntity totalPrice = getRandomElement(prices, random);
            if (totalPrice != null) {
                offerLine.setTotalPriceExcludingVat(totalPrice);
            }

            PriceBreakdownEntity priceBreakdown = getRandomElement(priceBreakdowns, random);
            if (priceBreakdown != null) {
                offerLine.setPriceBreakdown(priceBreakdown);
            }
        }
    }

    private void buildSalesOfferRelationships(List<SalesOfferEntity> salesOffers,
            List<DiscountEntity> discounts,
            List<CustomerCompanyEntity> customerCompanies,
            List<SalesOfferLineEntity> salesOfferLines,
            List<SalesPersonEntity> salesPersons,
            List<PriceEntity> prices,
            List<PriceBreakdownEntity> priceBreakdowns,
            Random random) {
        for (SalesOfferEntity salesOffer : salesOffers) {
            DiscountEntity discount = getRandomElement(discounts, random);
            if (discount != null) {
                salesOffer.setDiscount(discount);
            }

            CustomerCompanyEntity customerCompany = getRandomElement(customerCompanies, random);
            if (customerCompany != null) {
                salesOffer.setCustomerCompany(customerCompany);
            }

            // Assign 1-5 sales offer lines to each sales offer
            int offerLineCount = random.nextInt(5) + 1;
            Set<SalesOfferLineEntity> assignedLines = new HashSet<>();
            for (int i = 0; i < offerLineCount && !salesOfferLines.isEmpty(); i++) {
                SalesOfferLineEntity salesOfferLine = getRandomElement(salesOfferLines, random);
                if (salesOfferLine != null && !assignedLines.contains(salesOfferLine)) {
                    assignedLines.add(salesOfferLine);
                    // Set the sales offer on the sales offer line (bidirectional)
                }
            }

            SalesPersonEntity salesPerson = getRandomElement(salesPersons, random);
            if (salesPerson != null) {
                salesOffer.setSalesPerson(salesPerson);
            }

            PriceEntity totalPrice = getRandomElement(prices, random);
            if (totalPrice != null) {
                salesOffer.setTotalPriceExcludingVat(totalPrice);
            }

            PriceBreakdownEntity priceBreakdown = getRandomElement(priceBreakdowns, random);
            if (priceBreakdown != null) {
                salesOffer.setPriceBreakdown(priceBreakdown);
            }
        }
    }

    private void buildSalesOfferOrderRelationships(List<SalesOfferOrderEntity> salesOfferOrders,
            List<SalesOfferEntity> salesOffers,
            Random random) {
        for (SalesOfferOrderEntity order : salesOfferOrders) {
            SalesOfferEntity salesOffer = getRandomElement(salesOffers, random);
            if (salesOffer != null) {
                order.setSalesOffer(salesOffer);
            }
        }
    }

    private void buildDepotRelationships(List<DepotEntity> depots,
            List<SalesOfferEntity> salesOffers,
            Random random) {
        for (DepotEntity depot : depots) {
            SalesOfferEntity salesOffer = getRandomElement(salesOffers, random);
            if (salesOffer != null) {
                depot.setSalesOffer(salesOffer);
            }
        }
    }

    /**
     * Get random element from list
     */
    private <T> T getRandomElement(List<T> list, Random random) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        return list.get(random.nextInt(list.size()));
    }

    /**
     * Get database statistics
     */
    public void printDatabaseStatistics() {
        System.out.println("\n=== DATABASE STATISTICS ===");
        System.out.println("Addresses: " + addressRepository.count());
        System.out.println("Customer Companies: " + customerCompanyRepository.count());
        System.out.println("Persons: " + personRepository.count());
        System.out.println("Prices: " + priceRepository.count());
        System.out.println("Price Breakdowns: " + priceBreakdownRepository.count());
        System.out.println("Products: " + productRepository.count());
        System.out.println("Locations: " + locationRepository.count());
        System.out.println("Depots: " + depotRepository.count());
        System.out.println("Sellers: " + sellerRepository.count());
        System.out.println("Sales Persons: " + salesPersonRepository.count());
        System.out.println("Ports: " + portRepository.count());
        System.out.println("Shippings: " + shippingRepository.count());
        System.out.println("Deliveries: " + deliveryRepository.count());
        System.out.println("Discounts: " + discountRepository.count());
        System.out.println("Cross-Sell Products: " + crossSellProductRepository.count());
        System.out.println("Sales Offer Lines: " + salesOfferLineRepository.count());
        System.out.println("Sales Offers: " + salesOfferRepository.count());
        System.out.println("Sales Offer Orders: " + salesOfferOrderRepository.count());
        System.out.println("Users: " + userRepository.count() + " (not touched)");
        System.out.println("===========================\n");
    }
}