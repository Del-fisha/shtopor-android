package com.company.shtopor.vzvod.domain

/**
 * Пока по смене есть несинхронизированные или ещё летящие операции,
 * локальные счётчики нельзя затирать ответом сервера.
 * То же самое, если после запроса списка смен пользователь уже нажал «±»:
 * снимок сервера старше локальной записи.
 */
object LocalMetricsSyncPolicy {
    fun shouldOverwriteLocalFromServer(
        pendingOpsForShift: Int,
        inFlightAdjusts: Int = 0,
        localEpochUnchanged: Boolean = true
    ): Boolean = pendingOpsForShift <= 0 && inFlightAdjusts <= 0 && localEpochUnchanged
}
