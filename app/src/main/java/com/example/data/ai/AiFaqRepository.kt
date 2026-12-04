package com.example.data.ai

import com.example.data.i18n.AppLanguage
import com.example.data.local.FaqEntity
import kotlinx.coroutines.delay

data class AiFaqResponse(
    val answer: String,
    val matchedCategory: String?,
    val isSamplePlaceholder: Boolean = true
)

interface AiFaqRepository {
    val requiresFirebaseNotice: Boolean
    suspend fun askQuestion(
        question: String,
        language: AppLanguage,
        knownFaqs: List<FaqEntity>
    ): AiFaqResponse
}

/**
 * Sample / offline grounded FAQ repository used when Firebase AI Logic is not enabled.
 * All answers are grounded strictly in the local campus FAQ table; unavailable topics
 * direct users to contact REVA University officially.
 */
class SampleCampusFaqAiRepository : AiFaqRepository {
    override val requiresFirebaseNotice: Boolean = true

    override suspend fun askQuestion(
        question: String,
        language: AppLanguage,
        knownFaqs: List<FaqEntity>
    ): AiFaqResponse {
        delay(320) // Brief natural thinking delay
        val normalized = question.lowercase().trim()
        val tokens = normalized.split(Regex("[^a-z0-9]+")).filter { it.length >= 3 }

        val bestMatch = knownFaqs
            .map { faq ->
                val haystack = "${faq.category} ${faq.question} ${faq.keywords} ${faq.answer}".lowercase()
                val score = tokens.count { token -> haystack.contains(token) } +
                    (if (haystack.contains(normalized) && normalized.length > 4) 4 else 0)
                faq to score
            }
            .filter { it.second > 0 }
            .maxByOrNull { it.second }

        if (bestMatch != null) {
            val faq = bestMatch.first
            val langPrefix = when (language) {
                AppLanguage.KANNADA -> "[ಮಾದರಿ FAQ ಉತ್ತರ] "
                AppLanguage.TELUGU -> "[నమూనా FAQ సమాధానం] "
                AppLanguage.HINDI -> "[नमूना FAQ उत्तर] "
                AppLanguage.ENGLISH -> "[Sample FAQ Match] "
            }
            return AiFaqResponse(
                answer = "$langPrefix${faq.answer}",
                matchedCategory = faq.category,
                isSamplePlaceholder = true
            )
        }

        val fallbackMessage = when (language) {
            AppLanguage.KANNADA -> "[ಮಾದರಿ ಸಹಾಯಕ] ಈ ಪ್ರಶ್ನೆಗೆ ದೃಢೀಕರಿಸಿದ ಮಾಹಿತಿ ಲಭ್ಯವಿಲ್ಲ. ಅಧಿಕೃತ ವಿವರಗಳಿಗಾಗಿ ದಯವಿಟ್ಟು ರೇವಾ ವಿಶ್ವವಿದ್ಯಾಲಯದ ಆಡಳಿತ ಕಚೇರಿ ಅಥವಾ reva.edu.in ಅನ್ನು ಸಂಪರ್ಕಿಸಿ."
            AppLanguage.TELUGU -> "[నమూనా సహాయకుడు] ఈ ప్రశ్నకు ధృవీకరించబడిన సమాచారం అందుబాటులో లేదు. అధికారిక వివరాల కోసం దయచేసి రేవా విశ్వవిద్యాలయ అడ్మినిస్ట్రేటివ్ ఆఫీసు లేదా reva.edu.in ను సంప్రదించండి."
            AppLanguage.HINDI -> "[नमूना सहायक] इस प्रश्न के लिए सत्यापित जानकारी उपलब्ध नहीं है। आधिकारिक विवरण के लिए कृपया रेवा विश्वविद्यालय के प्रशासनिक कार्यालय या reva.edu.in से संपर्क करें।"
            AppLanguage.ENGLISH -> "[Sample Assistant] Verified information for that specific question isn't in the offline FAQ directory. Please contact the REVA University Administrative Office near the Main Gate or visit reva.edu.in for official guidance."
        }
        return AiFaqResponse(
            answer = fallbackMessage,
            matchedCategory = "University Contact",
            isSamplePlaceholder = true
        )
    }
}
