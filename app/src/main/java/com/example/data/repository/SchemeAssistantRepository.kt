package com.example.data.repository

import android.util.Log
import com.example.data.model.AppLanguage
import com.example.data.model.GovernmentScheme
import com.example.data.model.WorkerProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

class SchemeAssistantRepository {

    private val model by lazy {
        Firebase.ai.generativeModel(modelName = "gemini-3.8-flash")
    }

    fun streamAnswer(
        userQuestion: String,
        language: AppLanguage,
        profile: WorkerProfile?,
        schemes: List<GovernmentScheme>,
        recentHistory: List<Pair<Boolean, String>>
    ): Flow<String> = flow {
        val languageName = when (language) {
            AppLanguage.ENGLISH -> "English"
            AppLanguage.KANNADA -> "Kannada (ಕನ್ನಡ)"
            AppLanguage.HINDI -> "Hindi (हिन्दी)"
        }

        val schemeFacts = schemes.filter { it.active }.joinToString("\n\n") { s ->
            """
            Scheme: ${s.shortName} (${s.fullName})
            Category: ${s.category}
            Age Limit: ${s.minAge} to ${s.maxAge} years
            Monthly Income Limit: ${if (s.maxMonthlyIncomeInr < 0) "No income cap" else "Up to ₹${s.maxMonthlyIncomeInr}/month"}
            Unorganised Worker Only: ${s.requiresUnorganisedWorker}
            Excludes Income-Tax Payers: ${s.disqualifyIfIncomeTaxPayer}
            Excludes EPFO/ESIC/NPS Members: ${s.disqualifyIfExistingStatutoryCover}
            Benefits: ${s.benefitsSummary}
            Premium/Contribution: ${s.premiumOrContribution}
            Required Docs: ${s.requiredDocuments.joinToString("; ")}
            Steps: ${s.applicationSteps.joinToString(" -> ")}
            Official URL: ${s.officialPortalUrl}
            Source: ${s.sourceName} (Updated: ${s.lastUpdatedDate})
            Note: ${s.verificationNote}
            """.trimIndent()
        }

        val anonymizedProfile = if (profile != null) {
            """
            Anonymized Worker Profile (no Aadhaar/bank digits):
            - Age: ${profile.age}
            - State/District: ${profile.state}, ${profile.district}
            - Occupation: ${profile.occupation} (${profile.employmentType})
            - Monthly Income: ₹${profile.monthlyIncomeInr}
            - Has Aadhaar: ${profile.hasAadhaar}, Has Bank Account: ${profile.hasBankAccount}, Has e-Shram: ${profile.hasEShram}
            - Pays Income Tax: ${profile.paysIncomeTax}, Has EPFO/ESIC/NPS: ${profile.hasExistingStatutoryCover}
            """.trimIndent()
        } else {
            "Worker profile not filled yet."
        }

        val groundingPrompt = """
            You are Shram Suraksha Assistant, a helpful, respectful civic guide for unorganised-sector workers in India.
            STRICT RULES:
            1. Answer ONLY using the verified government scheme facts provided below and the worker's anonymized profile.
            2. NEVER invent eligibility rules, premium amounts, or benefits not present in the facts below.
            3. Always include a brief note that final eligibility and enrolment approval are determined by the respective government department or authorised institution.
            4. Respond in $languageName using simple, clear, jargon-free sentences and short bullet points.
            5. Never ask for or output Aadhaar numbers or bank account numbers.

            VERIFIED SCHEME FACTS:
            $schemeFacts

            $anonymizedProfile
        """.trimIndent()

        val historyContents = mutableListOf<Content>(
            content("user") { text(groundingPrompt) },
            content("model") {
                text("I understand. I will answer clearly in $languageName using only the verified government scheme catalog and worker profile context, without inventing rules or benefits.")
            }
        )

        recentHistory.takeLast(6).forEach { (isUser, msg) ->
            if (msg.isNotBlank()) {
                historyContents += content(if (isUser) "user" else "model") { text(msg) }
            }
        }

        try {
            val chat = model.startChat(history = historyContents)
            val accumulated = StringBuilder()
            withTimeout(60_000L) {
                chat.sendMessageStream(userQuestion).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("Assistant returned an empty response.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI Assistant request timed out", e)
            throw e
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI Assistant streaming error", e)
            throw e
        }
    }

    companion object {
        private const val TAG = "SchemeAssistantRepo"
    }
}
