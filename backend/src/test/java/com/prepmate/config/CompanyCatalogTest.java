package com.prepmate.config;

import com.prepmate.config.CompanyCatalogSeeder.CompanySeed;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CompanyCatalogTest {

    @Test
    void eachCategoryHasExactly100UniqueVerifiedCompanies() {
        List<CompanySeed> product = CompanyCatalogSeeder.productBasedTop100();
        List<CompanySeed> service = CompanyCatalogSeeder.serviceBasedTop100();
        List<CompanySeed> startups = CompanyCatalogSeeder.startupsTop100();

        assertEquals(100, product.size(), "Product-Based must have 100 companies");
        assertEquals(100, service.size(), "Service-Based must have 100 companies");
        assertEquals(100, startups.size(), "Startups must have 100 companies");

        assertUniqueAndValid(product);
        assertUniqueAndValid(service);
        assertUniqueAndValid(startups);
    }

    private void assertUniqueAndValid(List<CompanySeed> list) {
        Set<String> names = new HashSet<>();
        for (CompanySeed s : list) {
            assertTrue(names.add(s.name().trim().toUpperCase()), "Duplicate company: " + s.name());
            assertFalse(s.domain().isBlank());
            assertTrue(s.careersUrl().startsWith("https://"), "Invalid careers URL for " + s.name());
            assertFalse(s.description().isBlank());
        }
    }
}
