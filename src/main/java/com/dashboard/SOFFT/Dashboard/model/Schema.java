package com.dashboard.SOFFT.Dashboard.model;

public class Schema {
    public static final String SCHEMA_CONTEXT = """
            VEHICLE SALES PLATFORM - SAFE SCHEMA

            // CORRECT COLUMN NAMES BASED ON ENTITY MAPPINGS:
            sales_offer_line (
                uuid,
                product_uuid → product.uuid,
                sales_offer_uuid → sales_offer.uuid,
                productPrice_uuid → price.uuid,
                customer_company_uuid → customer_company.uuid,  // NOTE: underscore, not camelCase
                financingType,
                status,
                statusDescription,
                createdAt,
                totalPriceExcludingVat_uuid → price.uuid
            )

            sales_offer (
                uuid,
                customer_company_uuid → customer_company.uuid,  // NOTE: underscore, not camelCase
                salesPerson_uuid → sales_person.uuid,
                status,
                createdAt,
                totalPriceExcludingVat_uuid → price.uuid
            )

            product (
                uuid,
                productType,
                brand,
                model,
                type,
                configuration,
                status,
                mileage,
                enginePower,
                productionDate,
                seller_uuid → seller.uuid
            )

            price (
                uuid,
                amount,
                currency
            )

            customer_company (
                uuid,
                name,
                vatNumber
            )

            sales_person (
                uuid,
                name,
                email,
                type
            )

            seller (
                uuid,
                name,
                companyName,
                salesPerson_uuid → sales_person.uuid
            )

            // CORRECT JOIN SYNTAX - USE UNDERSCORE COLUMN NAMES:
            - sales_offer_line JOIN sales_offer ON sales_offer_line.sales_offer_uuid = sales_offer.uuid
            - sales_offer JOIN customer_company ON sales_offer.customer_company_uuid = customer_company.uuid
            - sales_offer JOIN sales_person ON sales_offer.salesPerson_uuid = sales_person.uuid

            // EXAMPLE VALID QUERY:
            SELECT
                CC.name AS CustomerCompanyName,
                SP.name AS SalesPersonName,
                SUM(P.amount) AS TotalSalesAmount
            FROM sales_offer_line SOL
            JOIN sales_offer SO ON SOL.sales_offer_uuid = SO.uuid
            JOIN customer_company CC ON SO.customer_company_uuid = CC.uuid
            JOIN sales_person SP ON SO.salesPerson_uuid = SP.uuid
            JOIN price P ON SOL.productPrice_uuid = P.uuid
            GROUP BY CC.name, SP.name
            ORDER BY TotalSalesAmount DESC

            // STATUS NOTES:
            - sales_offer.status is INTEGER (not string)
            - Use numeric status codes like 1, 2, 3 etc.
            """;
}
