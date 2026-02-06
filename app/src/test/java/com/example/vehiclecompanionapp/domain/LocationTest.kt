package com.example.vehiclecompanionapp.domain

import com.example.vehiclecompanionapp.domain.model.BoundingBox
import com.example.vehiclecompanionapp.domain.model.Location
import org.junit.Assert.*
import org.junit.Test

class LocationTest {

    @Test
    fun `create location with valid coordinates`() {
        val location = Location(latitude = 39.0965, longitude = -84.5173)

        assertEquals(39.0965, location.latitude, 0.0001)
        assertEquals(-84.5173, location.longitude, 0.0001)
    }

    @Test
    fun `toBoundingBox creates correct box`() {
        val location = Location(latitude = 40.0, longitude = -80.0)

        val box = location.toBoundingBox(radiusKm = 5.0)

        assertNotNull(box)
        assertTrue(box.southWest.latitude < location.latitude)
        assertTrue(box.northEast.latitude > location.latitude)
        assertTrue(box.southWest.longitude < location.longitude)
        assertTrue(box.northEast.longitude > location.longitude)
    }

    @Test
    fun `toApiString formats correctly`() {
        val location = Location(latitude = 39.1, longitude = -84.5)

        val apiString = location.toApiString()

        assertEquals("-84.5,39.1", apiString)
    }

    @Test
    fun `isValid returns true for valid coordinates`() {
        assertTrue(Location(latitude = 0.0, longitude = 0.0).isValid())
        assertTrue(Location(latitude = 90.0, longitude = 180.0).isValid())
        assertTrue(Location(latitude = -90.0, longitude = -180.0).isValid())
    }

    @Test
    fun `isValid returns false for invalid latitude`() {
        assertFalse(Location(latitude = 91.0, longitude = 0.0).isValid())
        assertFalse(Location(latitude = -91.0, longitude = 0.0).isValid())
    }

    @Test
    fun `isValid returns false for invalid longitude`() {
        assertFalse(Location(latitude = 0.0, longitude = 181.0).isValid())
        assertFalse(Location(latitude = 0.0, longitude = -181.0).isValid())
    }

    @Test
    fun `default location is Cincinnati`() {
        val default = Location.DEFAULT

        assertEquals(39.0965, default.latitude, 0.0001)
        assertEquals(-84.5173, default.longitude, 0.0001)
    }

    @Test
    fun `fromApiString parses correctly`() {
        val apiString = "-84.5,39.1"

        val location = Location.fromApiString(apiString)

        assertNotNull(location)
        assertEquals(39.1, location!!.latitude, 0.0001)
        assertEquals(-84.5, location.longitude, 0.0001)
    }

    @Test
    fun `fromApiString returns null for invalid format`() {
        assertNull(Location.fromApiString("invalid"))
        assertNull(Location.fromApiString("39.1"))
        assertNull(Location.fromApiString("abc,def"))
    }

    @Test
    fun `boundingBox center calculates correctly`() {
        val box = BoundingBox(
            southWest = Location(latitude = 38.0, longitude = -85.0),
            northEast = Location(latitude = 40.0, longitude = -83.0)
        )

        val center = box.center()

        assertEquals(39.0, center.latitude, 0.0001)
        assertEquals(-84.0, center.longitude, 0.0001)
    }

    @Test
    fun `boundingBox toApiStrings formats correctly`() {
        val box = BoundingBox(
            southWest = Location(latitude = 38.0, longitude = -85.0),
            northEast = Location(latitude = 40.0, longitude = -83.0)
        )

        val (swCorner, neCorner) = box.toApiStrings()

        assertEquals("-85.0,38.0", swCorner)
        assertEquals("-83.0,40.0", neCorner)
    }

    @Test
    fun `default bounding box is Cincinnati area`() {
        val defaultBox = BoundingBox.DEFAULT

        assertNotNull(defaultBox)
        val center = defaultBox.center()
        assertEquals(39.0965, center.latitude, 0.1) // Within 0.1 degrees
        assertEquals(-84.5173, center.longitude, 0.1)
    }
}
