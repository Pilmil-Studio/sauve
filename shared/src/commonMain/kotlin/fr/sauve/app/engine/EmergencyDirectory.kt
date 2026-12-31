package fr.sauve.app.engine

import fr.sauve.app.i18n.tr

enum class EmergencyRegion {
    EUROPE,
    AMERICAS,
    AFRICA,
    ASIA_OCEANIA,
    MIDDLE_EAST,
    ;

    fun label(): String = when (this) {
        EUROPE -> tr("Europe", "Europe")
        AMERICAS -> tr("Amériques", "Americas")
        AFRICA -> tr("Afrique", "Africa")
        ASIA_OCEANIA -> tr("Asie-Océanie", "Asia-Pacific")
        MIDDLE_EAST -> tr("Moyen-Orient", "Middle East")
    }
}

data class CountryEmergencyNumbers(
    val isoCode: String,
    val nameFr: String,
    val nameEn: String,
    val region: EmergencyRegion,
    val medical: String,
    val fire: String?,
    val general: String?,
    val smsNumber: String?,
    val isEuMember: Boolean,
    val source: String,
    val verifiedDate: String,
) {
    fun displayName(): String = tr(nameFr, nameEn)
}

data class ResolvedEmergencyNumbers(
    val country: CountryEmergencyNumbers?,
    val primaryMedical: String,
    val primaryGeneral: String?,
    val fire: String?,
    val sms: String?,
    val isFallback: Boolean,
)

/**
 * Annuaire hors ligne des numéros d'urgence de 70 pays (aucune permission de localisation ni réseau).
 * Priorité : choix manuel > code région système > repli honnête 112 (UE).
 */
object EmergencyDirectory {
    private const val EU_SOURCE = "Your Europe / EENA (112 UE)"
    private const val ITU_SOURCE = "ITU-T E.129 / autorités nationales"
    private const val VERIFIED_DATE = "2026-12-29"

    val COUNTRIES: List<CountryEmergencyNumbers> = listOf(
        // Europe — 27 États membres de l'Union européenne
        CountryEmergencyNumbers("FR", "France", "France", EmergencyRegion.EUROPE, "15", "18", "112", "114", true, "DGSCGC PSC 2026 / $EU_SOURCE", VERIFIED_DATE),
        CountryEmergencyNumbers("DE", "Allemagne", "Germany", EmergencyRegion.EUROPE, "112", "112", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("AT", "Autriche", "Austria", EmergencyRegion.EUROPE, "144", "122", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("BE", "Belgique", "Belgium", EmergencyRegion.EUROPE, "112", "112", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("BG", "Bulgarie", "Bulgaria", EmergencyRegion.EUROPE, "112", "112", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("CY", "Chypre", "Cyprus", EmergencyRegion.EUROPE, "112", "112", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("HR", "Croatie", "Croatia", EmergencyRegion.EUROPE, "194", "193", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("DK", "Danemark", "Denmark", EmergencyRegion.EUROPE, "112", "112", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("ES", "Espagne", "Spain", EmergencyRegion.EUROPE, "112", "112", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("EE", "Estonie", "Estonia", EmergencyRegion.EUROPE, "112", "112", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("FI", "Finlande", "Finland", EmergencyRegion.EUROPE, "112", "112", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("GR", "Grèce", "Greece", EmergencyRegion.EUROPE, "166", "199", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("HU", "Hongrie", "Hungary", EmergencyRegion.EUROPE, "104", "105", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("IE", "Irlande", "Ireland", EmergencyRegion.EUROPE, "112", "112", "999", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("IT", "Italie", "Italy", EmergencyRegion.EUROPE, "118", "115", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("LV", "Lettonie", "Latvia", EmergencyRegion.EUROPE, "113", "112", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("LT", "Lituanie", "Lithuania", EmergencyRegion.EUROPE, "112", "112", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("LU", "Luxembourg", "Luxembourg", EmergencyRegion.EUROPE, "112", "112", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("MT", "Malte", "Malta", EmergencyRegion.EUROPE, "112", "112", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("NL", "Pays-Bas", "Netherlands", EmergencyRegion.EUROPE, "112", "112", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("PL", "Pologne", "Poland", EmergencyRegion.EUROPE, "999", "998", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("PT", "Portugal", "Portugal", EmergencyRegion.EUROPE, "112", "112", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("RO", "Roumanie", "Romania", EmergencyRegion.EUROPE, "112", "112", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("SK", "Slovaquie", "Slovakia", EmergencyRegion.EUROPE, "155", "150", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("SI", "Slovénie", "Slovenia", EmergencyRegion.EUROPE, "112", "112", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("SE", "Suède", "Sweden", EmergencyRegion.EUROPE, "112", "112", "112", null, true, EU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("CZ", "Tchéquie", "Czechia", EmergencyRegion.EUROPE, "155", "150", "112", null, true, EU_SOURCE, VERIFIED_DATE),

        // Europe hors UE
        CountryEmergencyNumbers("CH", "Suisse", "Switzerland", EmergencyRegion.EUROPE, "144", "118", "112", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("GB", "Royaume-Uni", "United Kingdom", EmergencyRegion.EUROPE, "999", "999", "112", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("NO", "Norvège", "Norway", EmergencyRegion.EUROPE, "113", "110", "112", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("IS", "Islande", "Iceland", EmergencyRegion.EUROPE, "112", "112", "112", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("TR", "Turquie", "Turkey", EmergencyRegion.EUROPE, "112", "112", "112", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("UA", "Ukraine", "Ukraine", EmergencyRegion.EUROPE, "103", "101", "112", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("RS", "Serbie", "Serbia", EmergencyRegion.EUROPE, "194", "193", "112", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("BA", "Bosnie-Herzégovine", "Bosnia and Herzegovina", EmergencyRegion.EUROPE, "124", "123", "112", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("AL", "Albanie", "Albania", EmergencyRegion.EUROPE, "127", "128", "112", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("ME", "Monténégro", "Montenegro", EmergencyRegion.EUROPE, "124", "123", "112", null, false, ITU_SOURCE, VERIFIED_DATE),

        // Amériques
        CountryEmergencyNumbers("US", "États-Unis", "United States", EmergencyRegion.AMERICAS, "911", "911", "911", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("CA", "Canada", "Canada", EmergencyRegion.AMERICAS, "911", "911", "911", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("MX", "Mexique", "Mexico", EmergencyRegion.AMERICAS, "911", "911", "911", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("BR", "Brésil", "Brazil", EmergencyRegion.AMERICAS, "192", "193", null, null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("AR", "Argentine", "Argentina", EmergencyRegion.AMERICAS, "107", "100", "911", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("CL", "Chili", "Chile", EmergencyRegion.AMERICAS, "131", "132", null, null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("CO", "Colombie", "Colombia", EmergencyRegion.AMERICAS, "123", "119", "123", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("PE", "Pérou", "Peru", EmergencyRegion.AMERICAS, "106", "116", null, null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("CR", "Costa Rica", "Costa Rica", EmergencyRegion.AMERICAS, "911", "118", "911", null, false, ITU_SOURCE, VERIFIED_DATE),

        // Afrique
        CountryEmergencyNumbers("MA", "Maroc", "Morocco", EmergencyRegion.AFRICA, "15", "15", "112", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("TN", "Tunisie", "Tunisia", EmergencyRegion.AFRICA, "190", "198", null, null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("DZ", "Algérie", "Algeria", EmergencyRegion.AFRICA, "14", "14", null, null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("SN", "Sénégal", "Senegal", EmergencyRegion.AFRICA, "1515", "18", null, null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("CI", "Côte d'Ivoire", "Ivory Coast", EmergencyRegion.AFRICA, "185", "180", null, null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("ZA", "Afrique du Sud", "South Africa", EmergencyRegion.AFRICA, "10177", null, "112", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("EG", "Égypte", "Egypt", EmergencyRegion.AFRICA, "123", "180", null, null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("KE", "Kenya", "Kenya", EmergencyRegion.AFRICA, "999", "999", "112", null, false, ITU_SOURCE, VERIFIED_DATE),

        // Asie & Océanie
        CountryEmergencyNumbers("JP", "Japon", "Japan", EmergencyRegion.ASIA_OCEANIA, "119", "119", null, null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("KR", "Corée du Sud", "South Korea", EmergencyRegion.ASIA_OCEANIA, "119", "119", "112", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("CN", "Chine", "China", EmergencyRegion.ASIA_OCEANIA, "120", "119", null, null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("IN", "Inde", "India", EmergencyRegion.ASIA_OCEANIA, "108", "101", "112", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("AU", "Australie", "Australia", EmergencyRegion.ASIA_OCEANIA, "000", "000", "112", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("NZ", "Nouvelle-Zélande", "New Zealand", EmergencyRegion.ASIA_OCEANIA, "111", "111", "111", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("SG", "Singapour", "Singapore", EmergencyRegion.ASIA_OCEANIA, "995", "995", null, null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("TH", "Thaïlande", "Thailand", EmergencyRegion.ASIA_OCEANIA, "1669", "199", null, null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("VN", "Vietnam", "Vietnam", EmergencyRegion.ASIA_OCEANIA, "115", "114", "112", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("ID", "Indonésie", "Indonesia", EmergencyRegion.ASIA_OCEANIA, "119", "113", "112", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("MY", "Malaisie", "Malaysia", EmergencyRegion.ASIA_OCEANIA, "999", "994", "112", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("PH", "Philippines", "Philippines", EmergencyRegion.ASIA_OCEANIA, "911", "911", "911", null, false, ITU_SOURCE, VERIFIED_DATE),

        // Moyen-Orient
        CountryEmergencyNumbers("IL", "Israël", "Israel", EmergencyRegion.MIDDLE_EAST, "101", "102", null, null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("AE", "Émirats arabes unis", "United Arab Emirates", EmergencyRegion.MIDDLE_EAST, "998", "997", "112", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("SA", "Arabie saoudite", "Saudi Arabia", EmergencyRegion.MIDDLE_EAST, "997", "998", "911", null, false, ITU_SOURCE, VERIFIED_DATE),
        CountryEmergencyNumbers("LB", "Liban", "Lebanon", EmergencyRegion.MIDDLE_EAST, "140", "175", "112", null, false, ITU_SOURCE, VERIFIED_DATE),
    )

    private val byIso: Map<String, CountryEmergencyNumbers> = COUNTRIES.associateBy { it.isoCode }

    fun findByIso(isoCode: String?): CountryEmergencyNumbers? =
        isoCode?.trim()?.uppercase()?.let { byIso[it] }

    fun resolve(manualIso: String?, systemCountryIso: String?): ResolvedEmergencyNumbers {
        val country = findByIso(manualIso) ?: findByIso(systemCountryIso)
        return if (country != null) {
            ResolvedEmergencyNumbers(
                country = country,
                primaryMedical = country.medical,
                primaryGeneral = country.general?.takeIf { it != country.medical },
                fire = country.fire?.takeIf { it != country.medical && it != country.general },
                sms = country.smsNumber,
                isFallback = false,
            )
        } else {
            ResolvedEmergencyNumbers(
                country = null,
                primaryMedical = "112",
                primaryGeneral = null,
                fire = null,
                sms = null,
                isFallback = true,
            )
        }
    }

    fun search(query: String, region: EmergencyRegion? = null): List<CountryEmergencyNumbers> {
        val normalizedQuery = normalize(query)
        return COUNTRIES.filter { entry ->
            val regionOk = region == null || entry.region == region
            if (!regionOk) return@filter false
            if (normalizedQuery.isEmpty()) return@filter true
            normalize(entry.nameFr).contains(normalizedQuery) ||
                normalize(entry.nameEn).contains(normalizedQuery) ||
                entry.isoCode.lowercase().contains(normalizedQuery) ||
                entry.medical.contains(normalizedQuery) ||
                entry.general.orEmpty().contains(normalizedQuery)
        }.sortedBy { normalize(it.displayName()) }
    }

    private fun normalize(value: String): String = value.trim().lowercase()
        .replace('é', 'e').replace('è', 'e').replace('ê', 'e').replace('ë', 'e')
        .replace('à', 'a').replace('â', 'a').replace('ä', 'a')
        .replace('î', 'i').replace('ï', 'i')
        .replace('ô', 'o').replace('ö', 'o')
        .replace('ù', 'u').replace('û', 'u').replace('ü', 'u')
        .replace('ç', 'c')
}
