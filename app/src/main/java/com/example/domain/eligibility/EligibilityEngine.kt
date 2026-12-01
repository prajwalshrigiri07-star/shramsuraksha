package com.example.domain.eligibility

import com.example.data.model.EligibilityEvaluation
import com.example.data.model.EligibilityInput
import com.example.data.model.EligibilityStatus
import com.example.data.model.GovernmentScheme

object EligibilityEngine {

    fun evaluateAll(
        schemes: List<GovernmentScheme>,
        input: EligibilityInput
    ): List<EligibilityEvaluation> {
        return schemes
            .filter { it.active }
            .map { evaluateScheme(it, input) }
            .sortedBy {
                when (it.status) {
                    EligibilityStatus.ELIGIBLE -> 0
                    EligibilityStatus.POSSIBLY_ELIGIBLE -> 1
                    EligibilityStatus.NOT_ELIGIBLE -> 2
                }
            }
    }

    fun evaluateScheme(
        scheme: GovernmentScheme,
        input: EligibilityInput
    ): EligibilityEvaluation {
        val reasons = mutableListOf<String>()
        val missingPrerequisites = mutableListOf<String>()
        var hardFailed = false
        var needsVerification = false

        // 1. Age boundary check
        if (input.age < scheme.minAge || input.age > scheme.maxAge) {
            hardFailed = true
            reasons += "Age ${input.age} is outside the required ${scheme.minAge}–${scheme.maxAge} years range."
        } else {
            reasons += "Age ${input.age} meets the ${scheme.minAge}–${scheme.maxAge} years criteria."
        }

        // 2. Income limit check (-1 means no cap)
        if (scheme.maxMonthlyIncomeInr >= 0) {
            if (input.monthlyIncomeInr > scheme.maxMonthlyIncomeInr) {
                hardFailed = true
                reasons += "Monthly income ₹${input.monthlyIncomeInr} exceeds the ₹${scheme.maxMonthlyIncomeInr} limit."
            } else {
                reasons += "Monthly income ₹${input.monthlyIncomeInr} is within the ₹${scheme.maxMonthlyIncomeInr} limit."
            }
        }

        // 3. Unorganised worker category check
        val isFormalSalaried = input.employmentType.contains("Formal", ignoreCase = true)
        if (scheme.requiresUnorganisedWorker && isFormalSalaried) {
            hardFailed = true
            reasons += "Scheme is reserved for unorganised-sector workers (not formal salaried employees)."
        } else if (scheme.requiresUnorganisedWorker) {
            reasons += "Employment category (${input.employmentType}) qualifies as unorganised/informal sector."
        }

        // 4. Income tax payer exclusion
        if (scheme.disqualifyIfIncomeTaxPayer && input.paysIncomeTax) {
            hardFailed = true
            reasons += "Income-tax payers are excluded under current government rules."
        } else if (scheme.disqualifyIfIncomeTaxPayer) {
            reasons += "Non-income-tax payer requirement satisfied."
        }

        // 5. Existing statutory pension/insurance exclusion (EPFO / ESIC / NPS)
        if (scheme.disqualifyIfExistingStatutoryCover && input.hasExistingStatutoryCover) {
            hardFailed = true
            reasons += "Workers already covered under EPFO, ESIC, or NPS are not eligible."
        } else if (scheme.disqualifyIfExistingStatutoryCover) {
            reasons += "No conflicting EPFO/ESIC/NPS statutory coverage reported."
        }

        // 6. Document & account prerequisites (trigger POSSIBLY_ELIGIBLE if core rules pass)
        if (!hardFailed) {
            if (scheme.requiresAadhaar && !input.hasAadhaar) {
                needsVerification = true
                missingPrerequisites += "Aadhaar Card"
                reasons += "Aadhaar card is required before enrolment can be completed."
            }
            if (scheme.requiresBankAccount && !input.hasBankAccount) {
                needsVerification = true
                missingPrerequisites += "Savings / Jan Dhan Bank Account"
                reasons += "An active bank account with IFSC is required for contributions/benefits."
            }
            if (scheme.requiresEShram && !input.hasEShram) {
                needsVerification = true
                missingPrerequisites += "e-Shram Registration"
                reasons += "e-Shram UAN registration is required or recommended first."
            }
            if (scheme.verificationNote.isNotBlank() &&
                (scheme.id == "pm_jay" || scheme.shortName.contains("PM-JAY", ignoreCase = true))
            ) {
                needsVerification = true
                reasons += scheme.verificationNote
            }
        }

        val finalStatus = when {
            hardFailed -> EligibilityStatus.NOT_ELIGIBLE
            needsVerification -> EligibilityStatus.POSSIBLY_ELIGIBLE
            else -> EligibilityStatus.ELIGIBLE
        }

        return EligibilityEvaluation(
            scheme = scheme,
            status = finalStatus,
            reasons = reasons,
            missingPrerequisites = missingPrerequisites
        )
    }
}
