package fr.sauve.app

import fr.sauve.app.engine.EmergencyDirectory
import fr.sauve.app.engine.EmergencyRegion
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EmergencyDirectoryTest {

    @Test
    fun directoryContainsAtLeastFiftySourcedUniqueCountries() {
        val list = EmergencyDirectory.COUNTRIES
        assertTrue(list.size >= 50, "Attendu >= 50 pays, trouvé ${list.size}")
        assertEquals(list.size, list.map { it.isoCode }.toSet().size)

        list.forEach { entry ->
            assertEquals(2, entry.isoCode.length)
            assertTrue(entry.nameFr.isNotBlank())
            assertTrue(entry.nameEn.isNotBlank())
            assertTrue(entry.medical.isNotBlank())
            assertTrue(entry.source.isNotBlank())
            assertTrue(entry.verifiedDate.isNotBlank())
        }
    }

    @Test
    fun resolutionPrioritizesManualOverSystemAndFallsBackHonestly() {
        val manualOverSystem = EmergencyDirectory.resolve(manualIso = "JP", systemCountryIso = "FR")
        assertFalse(manualOverSystem.isFallback)
        assertEquals("JP", manualOverSystem.country?.isoCode)
        assertEquals("119", manualOverSystem.primaryMedical)

        val systemFallback = EmergencyDirectory.resolve(manualIso = null, systemCountryIso = "FR")
        assertFalse(systemFallback.isFallback)
        assertEquals("15", systemFallback.primaryMedical)
        assertEquals("18", systemFallback.fire)
        assertEquals("112", systemFallback.primaryGeneral)
        assertEquals("114", systemFallback.sms)

        val unknownFallback = EmergencyDirectory.resolve(manualIso = "ZZ", systemCountryIso = null)
        assertTrue(unknownFallback.isFallback)
        assertNull(unknownFallback.country)
        assertEquals("112", unknownFallback.primaryMedical)
    }

    @Test
    fun searchFiltersByAccentlessNameIsoNumberAndRegion() {
        assertTrue(EmergencyDirectory.search("etats-unis").any { it.isoCode == "US" })
        assertTrue(EmergencyDirectory.search("911").any { it.isoCode == "CA" })
        assertTrue(EmergencyDirectory.search("senegal", EmergencyRegion.AFRICA).any { it.isoCode == "SN" })
        assertTrue(EmergencyDirectory.search("senegal", EmergencyRegion.EUROPE).isEmpty())
        assertNotNull(EmergencyDirectory.findByIso("ch"))
    }
}
