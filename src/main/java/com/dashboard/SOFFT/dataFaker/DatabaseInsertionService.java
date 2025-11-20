package com.dashboard.SOFFT.dataFaker;

import com.dashboard.SOFFT.Dashboard.repository.*;
import com.dashboard.SOFFT.Dashboard.repository.entity.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

  /** Clean all tables except users and insert new fake data */
  @Transactional
  public void cleanAndInsertFakeData() {
    System.out.println("Starting database cleanup and data insertion...");

    // Clean all tables in correct order to avoid foreign key constraints
    cleanAllTables();

    // Generate and insert new data
    generateAndInsertData();

    System.out.println("Database cleanup and data insertion completed successfully!");
  }

  // NOTE: Temporary for loading and reloading Addresses
  // add to DatabaseInsertionService
  @PersistenceContext private EntityManager em;

  @Transactional
  public void cleanAndRegenerateAddresses(int count, boolean reassignToDependents) {
    System.out.println("Starting address-only cleanup and generation...");
    Random random = new Random();

    // 1) create & persist a fallback address and flush immediately so it becomes managed
    AddressEntity fallback = dataFakerService.generateAddressEntity();
    fallback.setUuid("fallback-" + UUID.randomUUID().toString());
    fallback.setCompanyName("FALLBACK ADDRESS (TEMP)");
    if (fallback.getContactAddressId() == null) {
      fallback.setContactAddressId(-9999);
    }
    // persist and flush so fallback exists in DB
    addressRepository.saveAndFlush(fallback);

    // 2) Perform DB-level bulk updates to point all dependent FK columns to fallback
    // Delivery: set both from and to to fallback (unconditionally)
    int updatedDeliveries =
        em.createQuery("UPDATE DeliveryEntity d SET d.fromAddress = :fb, d.toAddress = :fb")
            .setParameter("fb", fallback)
            .executeUpdate();
    em.flush();
    System.out.println("Updated " + updatedDeliveries + " delivery rows to fallback");

    // Location.address (if non-nullable) -> set to fallback
    int updatedLocations =
        em.createQuery("UPDATE LocationEntity l SET l.address = :fb")
            .setParameter("fb", fallback)
            .executeUpdate();
    em.flush();
    System.out.println("Updated " + updatedLocations + " location rows to fallback");

    // Seller.address -> set to fallback
    int updatedSellers =
        em.createQuery("UPDATE SellerEntity s SET s.address = :fb")
            .setParameter("fb", fallback)
            .executeUpdate();
    em.flush();
    System.out.println("Updated " + updatedSellers + " seller rows to fallback");

    // If you have more tables referencing address, add similar bulk updates here:
    // em.createQuery("UPDATE SomeEntity e SET e.address = :fb").setParameter("fb",
    // fallback).executeUpdate(); em.flush();

    // 3) Delete all addresses except the fallback (DB-level delete)
    int deleted =
        em.createQuery("DELETE FROM AddressEntity a WHERE a.uuid <> :fbUuid")
            .setParameter("fbUuid", fallback.getUuid())
            .executeUpdate();
    em.flush();
    System.out.println("Deleted " + deleted + " old addresses (kept fallback)");

    // 4) Generate and save new addresses, then flush
    List<AddressEntity> newAddresses =
        dataFakerService.generateEntities(AddressEntity.class, count);
    addressRepository.saveAll(newAddresses);
    addressRepository.flush();
    // place this after you saveAll(newAddresses) and flush in cleanAndRegenerateAddresses
    List<CustomerCompanyEntity> companies = customerCompanyRepository.findAll();
    if (!companies.isEmpty()) {
      for (AddressEntity addr : newAddresses) {
        // try to match by contactAddressId -> companyContactId if dataset provides it
        CustomerCompanyEntity matched = null;
        if (addr.getContactAddressId() != null) {
          for (CustomerCompanyEntity c : companies) {
            if (c.getCompanyContactId() != null
                && c.getCompanyContactId().equals(addr.getContactAddressId())) {
              matched = c;
              break;
            }
          }
        }
        // fallback: random company
        if (matched == null) {
          matched = companies.get(new Random().nextInt(companies.size()));
        }

        // set owning side (this updates the FK)
        addr.setCustomerCompany(matched);

        // maintain inverse collection in-memory (optional)
        if (matched.getAddresses() == null) {
          matched.setAddresses(new ArrayList<>());
        }
        matched.getAddresses().add(addr);
      }

      // persist the owning side so DB FK is written
      addressRepository.saveAll(newAddresses);
      addressRepository.flush();

      // also persist companies if you want the inverse to be stored in DB (not required for FK)
      customerCompanyRepository.saveAll(companies);
      customerCompanyRepository.flush();
    }
    System.out.println("Generated and saved " + newAddresses.size() + " new addresses");

    // 5) Optionally reassign dependents to the newly generated addresses (in-memory + saveAll)
    if (reassignToDependents && !newAddresses.isEmpty()) {
      List<LocationEntity> allLocations = locationRepository.findAll();
      for (LocationEntity loc : allLocations) {
        loc.setAddress(newAddresses.get(random.nextInt(newAddresses.size())));
      }
      locationRepository.saveAll(allLocations);
      locationRepository.flush();

      List<SellerEntity> allSellers = sellerRepository.findAll();
      for (SellerEntity s : allSellers) {
        s.setAddress(newAddresses.get(random.nextInt(newAddresses.size())));
      }
      sellerRepository.saveAll(allSellers);
      sellerRepository.flush();

      List<DeliveryEntity> allDeliveries = deliveryRepository.findAll();
      for (DeliveryEntity d : allDeliveries) {
        AddressEntity from = newAddresses.get(random.nextInt(newAddresses.size()));
        AddressEntity to;
        do {
          to = newAddresses.get(random.nextInt(newAddresses.size()));
        } while (to.equals(from) && newAddresses.size() > 1);
        d.setFromAddress(from);
        d.setToAddress(to);
      }
      deliveryRepository.saveAll(allDeliveries);
      deliveryRepository.flush();

      // 6) delete the fallback address now that everything points to real addresses
      em.createQuery("DELETE FROM AddressEntity a WHERE a.uuid = :fbUuid")
          .setParameter("fbUuid", fallback.getUuid())
          .executeUpdate();
      em.flush();
      System.out.println("Deleted fallback address: " + fallback.getUuid());
    } else {
      System.out.println(
          "Left fallback address in place. Set reassignToDependents=true to reassign and remove"
              + " it.");
    }

    System.out.println("Address-only cleanup and generation complete");
  }

  /** Clean all tables except users in proper order */
  private void cleanAllTables() {
    System.out.println("Cleaning all tables (except users)...");

    // Clean in reverse order of dependencies
    salesOfferOrderRepository.deleteAll();
    salesOfferLineRepository.deleteAll();
    depotRepository.deleteAll();
    salesOfferRepository.deleteAll();
    crossSellProductRepository.deleteAll();
    discountRepository.deleteAll();
    deliveryRepository.deleteAll();
    shippingRepository.deleteAll();
    productRepository.deleteAll();
    locationRepository.deleteAll();
    sellerRepository.deleteAll();
    salesPersonRepository.deleteAll();
    portRepository.deleteAll();
    priceBreakdownRepository.deleteAll();
    priceRepository.deleteAll();
    personRepository.deleteAll();
    addressRepository.deleteAll();
    customerCompanyRepository.deleteAll();

    System.out.println("All tables cleaned successfully!");
  }

  /** Generate and insert new fake data */
  private void generateAndInsertData() {
    System.out.println("Generating and inserting new fake data...");

    // Generate and save INDEPENDENT entities first
    List<SalesPersonEntity> salesPersons = generateAndSaveSalesPersons(50);
    List<PortEntity> ports = generateAndSavePorts(30);
    List<PriceEntity> prices = generateAndSavePrices(1000);
    List<PriceBreakdownEntity> priceBreakdowns = generateAndSavePriceBreakdowns(800);
    List<AddressEntity> addresses = generateAndSaveAddresses(1000);
    List<CustomerCompanyEntity> customerCompanies = generateAndSaveCustomerCompanies(1000);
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

    // Generate CrossSellProducts but DON'T save them yet (will save after relationships)
    List<CrossSellProductEntity> crossSellProducts = generateCrossSellProducts(600);

    // Generate SalesOffers but DON'T save them yet (will save after relationships)
    List<SalesOfferEntity> salesOffers = generateSalesOffers(4000);

    // Generate SalesOfferOrders but DON'T save them yet (will save after relationships)
    List<SalesOfferOrderEntity> salesOfferOrders = generateSalesOfferOrders(4000);

    // Now build relationships between entities
    buildRelationshipsBetweenSavedEntities(
        salesPersons,
        ports,
        prices,
        priceBreakdowns,
        customerCompanies,
        addresses,
        persons,
        depots,
        locations,
        sellers,
        products,
        shippings,
        deliveries,
        discounts,
        crossSellProducts,
        salesOfferLines,
        salesOffers,
        salesOfferOrders);

    System.out.println("All data generated and relationships built successfully!");
  }

  /** Build relationships between already-saved entities */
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
    buildAddressCompanyRelationships(addresses, customerCompanies, random);
    buildSellerRelationships(sellers, addresses, salesPersons, random);
    buildProductRelationships(products, locations, sellers, depots, random);
    buildShippingRelationships(shippings, ports, random);
    buildDeliveryRelationships(deliveries, addresses, shippings, random);
    buildDiscountRelationships(discounts, prices, random);
    buildPersonCompanyRelationships(persons, customerCompanies, random);

    // Build complex relationships
    buildCrossSellProductRelationships(crossSellProducts, prices, salesOfferLines, random);
    buildSalesOfferLineRelationships(
        salesOfferLines, products, prices, deliveries, customerCompanies, priceBreakdowns, random);
    buildSalesOfferRelationships(
        salesOffers,
        discounts,
        customerCompanies,
        salesOfferLines,
        salesPersons,
        prices,
        priceBreakdowns,
        random);
    buildSalesOfferOrderRelationships(salesOfferOrders, salesOffers, random);
    buildDepotRelationships(depots, salesOffers, random);

    // Save entities with updated relationships (IMPORTANT: save addresses after setting
    // customerCompany)
    saveEntitiesWithRelationships(
        addresses,
        locations,
        sellers,
        products,
        shippings,
        deliveries,
        discounts,
        crossSellProducts,
        salesOfferLines,
        salesOffers,
        salesOfferOrders,
        depots,
        persons,
        customerCompanies);

    System.out.println("All relationships built and saved successfully!");
  }

  /** Save entities with updated relationships */
  private void saveEntitiesWithRelationships(
      List<AddressEntity> addresses,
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

    // Persist addresses last/again because they are the FK owning side for customer_company_uuid
    // Make sure customer companies already exist (they were saved earlier). Now persist the owning
    // side.
    addressRepository.saveAll(addresses);

    locationRepository.saveAll(locations);
    sellerRepository.saveAll(sellers);
    productRepository.saveAll(products);
    shippingRepository.saveAll(shippings);
    deliveryRepository.saveAll(deliveries);
    discountRepository.saveAll(discounts);
    crossSellProductRepository.saveAll(crossSellProducts);
    salesOfferRepository.saveAll(salesOffers);
    salesOfferLineRepository.saveAll(salesOfferLines);
    salesOfferOrderRepository.saveAll(salesOfferOrders);
    depotRepository.saveAll(depots);
    personRepository.saveAll(persons);
    customerCompanyRepository.saveAll(customerCompanies);

    System.out.println("Entities with relationships saved successfully!");
  }

  // Individual generation methods - these save entities immediately
  private List<SalesPersonEntity> generateAndSaveSalesPersons(int count) {
    List<SalesPersonEntity> entities =
        dataFakerService.generateEntities(SalesPersonEntity.class, count);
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
    List<PriceBreakdownEntity> entities =
        dataFakerService.generateEntities(PriceBreakdownEntity.class, count);
    priceBreakdownRepository.saveAll(entities);
    System.out.println("Generated and saved " + entities.size() + " price breakdowns");
    return entities;
  }

  private List<CustomerCompanyEntity> generateAndSaveCustomerCompanies(int count) {
    List<CustomerCompanyEntity> entities =
        dataFakerService.generateEntities(CustomerCompanyEntity.class, count);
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
        AddressEntity randomAddress =
            availableAddresses.get(random.nextInt(availableAddresses.size()));
        location.setAddress(randomAddress);
      } else {
        System.err.println("Warning: No addresses available for location, creating fallback");
        AddressEntity fallbackAddress =
            dataFakerService.generateEntities(AddressEntity.class, 1).get(0);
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
        } while (destinationPort != null
            && destinationPort.equals(loadingPort)
            && availablePorts.size() > 1);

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
        System.err.println(
            "Warning: No addresses available for delivery fromAddress, creating fallback");
        AddressEntity fallbackAddress =
            dataFakerService.generateEntities(AddressEntity.class, 1).get(0);
        addressRepository.save(fallbackAddress);
        delivery.setFromAddress(fallbackAddress);
        availableAddresses.add(fallbackAddress);
      }

      if (!availableAddresses.isEmpty()) {
        AddressEntity toAddress;
        do {
          toAddress = getRandomElement(availableAddresses, random);
        } while (toAddress != null
            && toAddress.equals(delivery.getFromAddress())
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
        ShippingEntity fallbackShipping =
            dataFakerService.generateEntities(ShippingEntity.class, 1).get(0);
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
    List<CrossSellProductEntity> entities =
        dataFakerService.generateEntities(CrossSellProductEntity.class, count);
    System.out.println("Generated " + entities.size() + " cross-sell products (not saved yet)");
    return entities;
  }

  private List<SalesOfferLineEntity> generateAndSaveSalesOfferLines(int count) {
    List<SalesOfferLineEntity> entities =
        dataFakerService.generateEntities(SalesOfferLineEntity.class, count);
    salesOfferLineRepository.saveAll(entities);
    System.out.println("Generated and saved " + entities.size() + " sales offer lines");
    return entities;
  }

  // Generate but DON'T save (will save after relationships)
  private List<SalesOfferEntity> generateSalesOffers(int count) {
    List<SalesOfferEntity> entities =
        dataFakerService.generateEntities(SalesOfferEntity.class, count);
    System.out.println("Generated " + entities.size() + " sales offers (not saved yet)");
    return entities;
  }

  // Generate but DON'T save (will save after relationships)
  private List<SalesOfferOrderEntity> generateSalesOfferOrders(int count) {
    List<SalesOfferOrderEntity> entities =
        dataFakerService.generateEntities(SalesOfferOrderEntity.class, count);
    System.out.println("Generated " + entities.size() + " sales offer orders (not saved yet)");
    return entities;
  }

  // Relationship building methods
  private void buildBasicRelationships(
      List<LocationEntity> locations, List<AddressEntity> addresses, Random random) {
    for (LocationEntity location : locations) {
      AddressEntity address = getRandomElement(addresses, random);
      if (address != null) {
        location.setAddress(address);
      }
    }
  }

  private void buildSellerRelationships(
      List<SellerEntity> sellers,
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

  // --- snippet: add a method to assign addresses to companies ---
  private void buildAddressCompanyRelationships(
      List<AddressEntity> addresses, List<CustomerCompanyEntity> customerCompanies, Random random) {

    for (AddressEntity address : addresses) {
      CustomerCompanyEntity company = getRandomElement(customerCompanies, random);
      if (company != null) {
        // set owning side
        address.setCustomerCompany(company);

        // maintain inverse if you use it
        if (company.getAddresses() == null) {
          company.setAddresses(new ArrayList<>());
        }
        if (!company.getAddresses().contains(address)) {
          company.getAddresses().add(address);
        }
      }
    }
  }

  private void buildProductRelationships(
      List<ProductEntity> products,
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

  private void buildShippingRelationships(
      List<ShippingEntity> shippings, List<PortEntity> ports, Random random) {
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

  private void buildDeliveryRelationships(
      List<DeliveryEntity> deliveries,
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

  private void buildDiscountRelationships(
      List<DiscountEntity> discounts, List<PriceEntity> prices, Random random) {
    for (DiscountEntity discount : discounts) {
      PriceEntity price = getRandomElement(prices, random);
      if (price != null) {
        discount.setPrice(price);
      }
    }
  }

  private void buildPersonCompanyRelationships(
      List<PersonEntity> persons, List<CustomerCompanyEntity> customerCompanies, Random random) {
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

  private void buildCrossSellProductRelationships(
      List<CrossSellProductEntity> crossSellProducts,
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

  private void buildSalesOfferLineRelationships(
      List<SalesOfferLineEntity> salesOfferLines,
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

  private void buildSalesOfferRelationships(
      List<SalesOfferEntity> salesOffers,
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

      // Assign 1-5 sales offer lines to each sales offer (only lines not already assigned)
      int offerLineCount = random.nextInt(5) + 1;
      Set<SalesOfferLineEntity> assignedLines = new HashSet<>();

      // Safety bounds to avoid infinite loops when there aren't enough unassigned lines
      int maxAttempts = Math.max(10, salesOfferLines.size() * 2);
      int attempts = 0;
      while (assignedLines.size() < offerLineCount && attempts < maxAttempts) {
        attempts++;
        SalesOfferLineEntity salesOfferLine = getRandomElement(salesOfferLines, random);
        if (salesOfferLine == null) {
          continue;
        }
        // Skip if already owned by another SalesOffer
        if (salesOfferLine.getSalesOffer() != null) {
          continue;
        }
        if (!assignedLines.contains(salesOfferLine)) {
          assignedLines.add(salesOfferLine);
        }
      }

      // Set owning side and update inverse collection
      if (!assignedLines.isEmpty()) {
        if (salesOffer.getSalesOfferLines() == null) {
          salesOffer.setSalesOfferLines(new ArrayList<>());
        }
        for (SalesOfferLineEntity line : assignedLines) {
          line.setSalesOffer(salesOffer); // owning side -> sets FK
          salesOffer.getSalesOfferLines().add(line); // keep in-memory model consistent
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

  private void buildSalesOfferOrderRelationships(
      List<SalesOfferOrderEntity> salesOfferOrders,
      List<SalesOfferEntity> salesOffers,
      Random random) {
    for (SalesOfferOrderEntity order : salesOfferOrders) {
      SalesOfferEntity salesOffer = getRandomElement(salesOffers, random);
      if (salesOffer != null) {
        order.setSalesOffer(salesOffer);
      }
    }
  }

  private void buildDepotRelationships(
      List<DepotEntity> depots, List<SalesOfferEntity> salesOffers, Random random) {
    for (DepotEntity depot : depots) {
      SalesOfferEntity salesOffer = getRandomElement(salesOffers, random);
      if (salesOffer != null) {
        depot.setSalesOffer(salesOffer);
      }
    }
  }

  /** Get random element from list */
  private <T> T getRandomElement(List<T> list, Random random) {
    if (list == null || list.isEmpty()) {
      return null;
    }
    return list.get(random.nextInt(list.size()));
  }

  /** Get database statistics */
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
