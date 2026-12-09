package com.company.shtopor.vzvod.domain

/**
 * Счётчики смены пишутся по отдельности.
 * Ответ «ИБДР +» не имеет права подменять «Мигрант», и наоборот.
 * Своё поле берём с сервера, только если после этого нажатия его локально не меняли.
 */
enum class ShiftCounter {
    IBDR,
    MIGRANT,
    MIGRANT_AND_IBDR,
    STATEMENTS,
    CLAIMS,
    ADMIN,
    CRIMINAL
}

data class ShiftCounterValues(
    val ibdr: Int,
    val migrant: Int,
    val statements: Int,
    val claims: Int,
    val admin: Int,
    val criminal: Int,
    val migrantAndIbdr: Int = 0
) {
    fun get(field: ShiftCounter): Int = when (field) {
        ShiftCounter.IBDR -> ibdr
        ShiftCounter.MIGRANT -> migrant
        ShiftCounter.MIGRANT_AND_IBDR -> migrantAndIbdr
        ShiftCounter.STATEMENTS -> statements
        ShiftCounter.CLAIMS -> claims
        ShiftCounter.ADMIN -> admin
        ShiftCounter.CRIMINAL -> criminal
    }

    fun with(field: ShiftCounter, value: Int): ShiftCounterValues = when (field) {
        ShiftCounter.IBDR -> copy(ibdr = value)
        ShiftCounter.MIGRANT -> copy(migrant = value)
        ShiftCounter.MIGRANT_AND_IBDR -> copy(migrantAndIbdr = value)
        ShiftCounter.STATEMENTS -> copy(statements = value)
        ShiftCounter.CLAIMS -> copy(claims = value)
        ShiftCounter.ADMIN -> copy(admin = value)
        ShiftCounter.CRIMINAL -> copy(criminal = value)
    }
}

object ShiftCounterMerge {
    fun merge(
        local: ShiftCounterValues,
        server: ShiftCounterValues,
        owned: Set<ShiftCounter>,
        capturedEpoch: Map<ShiftCounter, Long>,
        currentEpoch: Map<ShiftCounter, Long>
    ): ShiftCounterValues {
        var result = local
        for (field in owned) {
            val captured = capturedEpoch[field] ?: continue
            val current = currentEpoch[field] ?: 0L
            if (current == captured) {
                result = result.with(field, server.get(field))
            }
        }
        return result
    }
}

/**
 * Номер записи по каждому счётчику. Чужой ответ применяем, только если номер не вырос.
 */
class ShiftCounterClock {
    private val epochs = java.util.EnumMap<ShiftCounter, Long>(ShiftCounter::class.java)

    fun bump(fields: Set<ShiftCounter>): Map<ShiftCounter, Long> {
        val captured = LinkedHashMap<ShiftCounter, Long>()
        for (field in fields) {
            val next = (epochs[field] ?: 0L) + 1L
            epochs[field] = next
            captured[field] = next
        }
        return captured
    }

    fun current(): Map<ShiftCounter, Long> = HashMap(epochs)

    fun stamp(): Long = epochs.values.sum()
}
