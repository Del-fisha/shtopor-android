package com.company.shtopor.vzvod.domain

import com.company.shtopor.vzvod.data.remote.dto.BotColleagueItem

/**
 * Список напарников при создании смены:
 * своё отделение, затем другое, затем без отделения, внутри — фамилия.
 * [myDepartment] — отделение текущего сотрудника (1 или 2).
 */
fun List<BotColleagueItem>.sortedForShiftPartnerPick(myDepartment: Int?): List<BotColleagueItem> =
    sortedWith(
        compareBy<BotColleagueItem> { partnerDepartmentGroup(it.department, myDepartment) }
            .thenBy { lastNameKey(it.shortName) }
    )

internal fun partnerDepartmentGroup(department: Int?, myDepartment: Int?): Int {
    val dep = department?.takeIf { it == 1 || it == 2 }
    val mine = myDepartment?.takeIf { it == 1 || it == 2 }
    if (dep == null) return 2
    if (mine != null && dep == mine) return 0
    return 1
}

private fun lastNameKey(label: String): String =
    label.trim().substringBefore(' ').lowercase()
