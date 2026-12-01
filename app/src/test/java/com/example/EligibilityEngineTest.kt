package com.example

import com.example.data.catalog.DefaultSchemesCatalog
import com.example.data.model.EligibilityInput
import com.example.data.model.EligibilityStatus
import com.example.domain.eligibility.EligibilityEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EligibilityEngineTest {

    @Test
    fun `young unorganised worker without tax is eligible for PM-SYM, PMSBY, PMJJBY, APY, e-Shram and possibly PM-JAY`() {
        val input = EligibilityInput(
            age = 28,
            occupation = "Construction Labourer",
            employmentType = "Unorganised Sector",
            monthlyIncomeInr = 12000,
            paysIncomeTax = false,
            hasExistingStatutoryCover = false,
            hasAadhaar = true,
            hasBankAccount = true,
            hasEShram = false
        )

        val results = EligibilityEngine.evaluateAll(DefaultSchemesCatalog.defaultSchemes, input)
            .associateBy { it.scheme.id }

        assertEquals(EligibilityStatus.ELIGIBLE, results["pm_sym"]?.status)
        assertEquals(EligibilityStatus.ELIGIBLE, results["pmsby"]?.status)
        assertEquals(EligibilityStatus.ELIGIBLE, results["pmjjby"]?.status)
        assertEquals(EligibilityStatus.ELIGIBLE, results["apy"]?.status)
        assertEquals(EligibilityStatus.ELIGIBLE, results["e_shram"]?.status)
        assertEquals(EligibilityStatus.POSSIBLY_ELIGIBLE, results["pm_jay"]?.status)
    }

    @Test
    fun `worker with income above 15000 or age above 40 is not eligible for PM-SYM`() {
        val input = EligibilityInput(
            age = 45,
            occupation = "Auto / Cab Driver",
            employmentType = "Self-Employed",
            monthlyIncomeInr = 20000,
            paysIncomeTax = false,
            hasExistingStatutoryCover = false,
            hasAadhaar = true,
            hasBankAccount = true,
            hasEShram = true
        )

        val results = EligibilityEngine.evaluateAll(DefaultSchemesCatalog.defaultSchemes, input)
            .associateBy { it.scheme.id }

        assertEquals(EligibilityStatus.NOT_ELIGIBLE, results["pm_sym"]?.status)
        assertEquals(EligibilityStatus.NOT_ELIGIBLE, results["apy"]?.status)
        assertEquals(EligibilityStatus.ELIGIBLE, results["pmsby"]?.status)
        assertEquals(EligibilityStatus.ELIGIBLE, results["pmjjby"]?.status)
        assertTrue(results["pm_sym"]!!.reasons.any { it.contains("18–40") })
    }

    @Test
    fun `missing aadhaar triggers possibly eligible instead of hard rejection`() {
        val input = EligibilityInput(
            age = 25,
            occupation = "Street Vendor",
            employmentType = "Unorganised Sector",
            monthlyIncomeInr = 9000,
            paysIncomeTax = false,
            hasExistingStatutoryCover = false,
            hasAadhaar = false,
            hasBankAccount = true,
            hasEShram = false
        )

        val results = EligibilityEngine.evaluateAll(DefaultSchemesCatalog.defaultSchemes, input)
            .associateBy { it.scheme.id }

        assertEquals(EligibilityStatus.POSSIBLY_ELIGIBLE, results["pm_sym"]?.status)
        assertTrue(results["pm_sym"]!!.missingPrerequisites.contains("Aadhaar Card"))
    }
}
