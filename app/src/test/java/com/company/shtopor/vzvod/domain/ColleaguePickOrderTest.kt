package com.company.shtopor.vzvod.domain

import com.company.shtopor.vzvod.data.remote.dto.BotColleagueItem
import org.junit.Assert.assertEquals
import org.junit.Test

class ColleaguePickOrderTest {

    @Test
    fun ownDepartment_thenOther_thenNone_thenLastName() {
        val otherEarly = colleague("1", "Андреев А. А.", 2)
        val none = colleague("2", "Борисов Б. Б.", null)
        val ownLate = colleague("3", "Яковлев Я. Я.", 1)
        val ownEarly = colleague("4", "Сидоров С. С.", 1)

        val sorted = listOf(otherEarly, none, ownLate, ownEarly).sortedForShiftPartnerPick(1)

        assertEquals(listOf(ownEarly, ownLate, otherEarly, none), sorted)
    }

    @Test
    fun withoutOwnDepartment_departmentsStayTogetherBeforeNone() {
        val none = colleague("1", "Алексеев А. А.", 0)
        val second = colleague("2", "Яковлев Я. Я.", 2)
        val first = colleague("3", "Борисов Б. Б.", 1)

        val sorted = listOf(none, second, first).sortedForShiftPartnerPick(null)

        assertEquals(listOf(first, second, none), sorted)
    }

    private fun colleague(id: String, name: String, department: Int?) = BotColleagueItem(
        serviceInfoId = id,
        label = name,
        department = department
    )
}
