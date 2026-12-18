package com.pico.spatial.sample.physics.data
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
class CatalogTest {
 @Test fun catalogHasTwelveTasks() { assertEquals(12, InspectionCatalog.HAZARDS.size) }
 @Test fun catalogHasFourItems() { assertEquals(4, InspectionCatalog.DEVICES.size) }
 @Test fun disclaimerPresent() { assertTrue(InspectionCatalog.PAGE_DISCLAIMER.isNotBlank()) }
}
