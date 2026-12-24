package com.example.domain

import org.json.JSONArray
import org.json.JSONObject

/**
 * Pure domain logic for multi-asset Zakat calculation (non-fatwa educational tool)
 * and structured calculation history JSON persistence.
 */
enum class NisabBasis(val key: String, val labelFr: String, val labelAr: String, val grams: Double) {
    GOLD("gold", "Or (85 g)", "الذهب (85 غ)", 85.0),
    SILVER("silver", "Argent (595 g)", "الفضة (595 غ)", 595.0);

    companion object {
        fun fromKey(key: String): NisabBasis = entries.firstOrNull { it.key == key } ?: GOLD
    }
}

data class ZakatInput(
    val currency: String = "MAD",
    val nisabBasis: NisabBasis = NisabBasis.GOLD,
    val cashAndSavings: Double = 0.0,
    val goldGrams: Double = 0.0,
    val goldPricePerGram: Double = 800.0,
    val silverGrams: Double = 0.0,
    val silverPricePerGram: Double = 10.0,
    val tradeGoodsValue: Double = 0.0,
    val immediateDebts: Double = 0.0,
)

data class ZakatBreakdown(
    val currency: String,
    val nisabBasis: NisabBasis,
    val goldValue: Double,
    val silverValue: Double,
    val cashValue: Double,
    val tradeGoodsValue: Double,
    val grossAssets: Double,
    val deductibleDebts: Double,
    val netZakatableWealth: Double,
    val nisabThreshold: Double,
    val isAboveNisab: Boolean,
    val zakatDue: Double,
)

data class ZakatHistoryEntry(
    val dateIso: String,
    val currency: String,
    val nisabBasisKey: String,
    val netWealth: Double,
    val zakatDue: Double,
    val nisabThreshold: Double,
)

object ZakatCalculator {
    const val ZAKAT_RATE = 0.025
    const val MAX_HISTORY_ENTRIES = 12

    fun calculate(input: ZakatInput): ZakatBreakdown {
        val goldP = input.goldPricePerGram.coerceAtLeast(0.0)
        val silverP = input.silverPricePerGram.coerceAtLeast(0.0)
        val goldVal = input.goldGrams.coerceAtLeast(0.0) * goldP
        val silverVal = input.silverGrams.coerceAtLeast(0.0) * silverP
        val cashVal = input.cashAndSavings.coerceAtLeast(0.0)
        val goodsVal = input.tradeGoodsValue.coerceAtLeast(0.0)
        val gross = cashVal + goldVal + silverVal + goodsVal
        val debts = input.immediateDebts.coerceAtLeast(0.0)
        val net = (gross - debts).coerceAtLeast(0.0)
        val nisab = when (input.nisabBasis) {
            NisabBasis.GOLD -> NisabBasis.GOLD.grams * goldP
            NisabBasis.SILVER -> NisabBasis.SILVER.grams * silverP
        }
        val above = nisab > 0.0 && net >= nisab
        val due = if (above) net * ZAKAT_RATE else 0.0
        return ZakatBreakdown(
            currency = input.currency,
            nisabBasis = input.nisabBasis,
            goldValue = goldVal,
            silverValue = silverVal,
            cashValue = cashVal,
            tradeGoodsValue = goodsVal,
            grossAssets = gross,
            deductibleDebts = debts,
            netZakatableWealth = net,
            nisabThreshold = nisab,
            isAboveNisab = above,
            zakatDue = due,
        )
    }

    fun encodeHistory(entries: List<ZakatHistoryEntry>): String {
        val arr = JSONArray()
        entries.take(MAX_HISTORY_ENTRIES).forEach { e ->
            arr.put(
                JSONObject().apply {
                    put("date", e.dateIso)
                    put("currency", e.currency)
                    put("basis", e.nisabBasisKey)
                    put("net", e.netWealth)
                    put("due", e.zakatDue)
                    put("nisab", e.nisabThreshold)
                }
            )
        }
        return arr.toString()
    }

    fun decodeHistory(rawJson: String): List<ZakatHistoryEntry> {
        if (rawJson.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(rawJson)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        ZakatHistoryEntry(
                            dateIso = o.optString("date", ""),
                            currency = o.optString("currency", "MAD"),
                            nisabBasisKey = o.optString("basis", NisabBasis.GOLD.key),
                            netWealth = o.optDouble("net", 0.0),
                            zakatDue = o.optDouble("due", 0.0),
                            nisabThreshold = o.optDouble("nisab", 0.0),
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
