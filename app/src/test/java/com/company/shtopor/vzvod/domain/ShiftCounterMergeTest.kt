package com.company.shtopor.vzvod.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ShiftCounterMergeTest {

    private val local = ShiftCounterValues(
        ibdr = 6,
        migrant = 4,
        statements = 1,
        claims = 0,
        admin = 2,
        criminal = 1
    )

    @Test
    fun ibdrResponse_keepsLocalMigrant() {
        val server = local.copy(ibdr = 6, migrant = 3)
        val merged = ShiftCounterMerge.merge(
            local = local,
            server = server,
            owned = setOf(ShiftCounter.IBDR),
            capturedEpoch = mapOf(ShiftCounter.IBDR to 1L),
            currentEpoch = mapOf(ShiftCounter.IBDR to 1L, ShiftCounter.MIGRANT to 2L)
        )
        assertEquals(6, merged.ibdr)
        assertEquals(4, merged.migrant)
    }

    @Test
    fun migrantResponse_keepsLocalIbdr() {
        val server = local.copy(ibdr = 5, migrant = 4)
        val merged = ShiftCounterMerge.merge(
            local = local,
            server = server,
            owned = setOf(ShiftCounter.MIGRANT),
            capturedEpoch = mapOf(ShiftCounter.MIGRANT to 1L),
            currentEpoch = mapOf(ShiftCounter.MIGRANT to 1L, ShiftCounter.IBDR to 3L)
        )
        assertEquals(6, merged.ibdr)
        assertEquals(4, merged.migrant)
    }

    @Test
    fun staleIbdrResponse_keepsNewerLocalIbdr() {
        val server = local.copy(ibdr = 6)
        val newer = local.copy(ibdr = 7)
        val merged = ShiftCounterMerge.merge(
            local = newer,
            server = server,
            owned = setOf(ShiftCounter.IBDR),
            capturedEpoch = mapOf(ShiftCounter.IBDR to 1L),
            currentEpoch = mapOf(ShiftCounter.IBDR to 2L)
        )
        assertEquals(7, merged.ibdr)
        assertEquals(4, merged.migrant)
    }

    @Test
    fun ibdrResponse_keepsOwnBothCounter() {
        val localBoth = local.copy(migrantAndIbdr = 3)
        val server = localBoth.copy(ibdr = 9, migrantAndIbdr = 1)
        val merged = ShiftCounterMerge.merge(
            local = localBoth,
            server = server,
            owned = setOf(ShiftCounter.IBDR),
            capturedEpoch = mapOf(ShiftCounter.IBDR to 1L),
            currentEpoch = mapOf(ShiftCounter.IBDR to 1L)
        )
        assertEquals(9, merged.ibdr)
        assertEquals(3, merged.migrantAndIbdr)
    }

    @Test
    fun bothOwned_takesServerForEachFreshField() {
        val server = local.copy(ibdr = 8, migrant = 9)
        val merged = ShiftCounterMerge.merge(
            local = local,
            server = server,
            owned = setOf(ShiftCounter.IBDR, ShiftCounter.MIGRANT),
            capturedEpoch = mapOf(ShiftCounter.IBDR to 1L, ShiftCounter.MIGRANT to 1L),
            currentEpoch = mapOf(ShiftCounter.IBDR to 1L, ShiftCounter.MIGRANT to 1L)
        )
        assertEquals(8, merged.ibdr)
        assertEquals(9, merged.migrant)
        assertEquals(1, merged.statements)
    }
}

class ShiftCounterClockTest {

    @Test
    fun bump_advancesOnlyOwnedFields() {
        val clock = ShiftCounterClock()
        val first = clock.bump(setOf(ShiftCounter.IBDR))
        val second = clock.bump(setOf(ShiftCounter.MIGRANT))
        assertEquals(1L, first[ShiftCounter.IBDR])
        assertEquals(1L, second[ShiftCounter.MIGRANT])
        assertEquals(1L, clock.current()[ShiftCounter.IBDR])
        assertEquals(2L, clock.stamp())
    }
}
