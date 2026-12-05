package com.redirectapps.tvkill

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class BrandContainerTest {
    @Test
    fun brandCatalogIsNotEmpty() {
        assertFalse(BrandContainer.allBrands.isEmpty())
    }

    @Test
    fun brandDesignationsAreUnique() {
        val designations = BrandContainer.allBrands.map { it.designation }
        assertEquals(designations.size, designations.toSet().size)
    }

    @Test
    fun lookupContainsEveryCatalogBrand() {
        BrandContainer.allBrands.forEach { brand ->
            assertEquals(brand, BrandContainer.brandByDesignation[brand.designation])
        }
    }
}
