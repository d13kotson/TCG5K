package com.example.tcg5k.stepsapi

import android.app.Activity
import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Instant
import androidx.core.content.edit
import kotlinx.coroutines.async
import kotlin.math.abs

class StepsAPI(activity: Activity?) {

    companion object {
        private const val STEP_PREFERENCE_KEY = "TOTAL_STEPS_TAKEN"
    }

    private val sharedPreferences = activity?.getPreferences(Context.MODE_PRIVATE)

    suspend fun readDeviceSteps(context: Context): Long {
        val healthConnectClient = HealthConnectClient.getOrCreate(context)
        try {

            val response = healthConnectClient.aggregate(
                AggregateRequest(
                    metrics = setOf(StepsRecord.COUNT_TOTAL),
                    timeRangeFilter = TimeRangeFilter.between(Instant.EPOCH, Instant.now())
                )
            )

            val steps = if (response[StepsRecord.COUNT_TOTAL] != null) response[StepsRecord.COUNT_TOTAL]!! else 0
            return steps

        } catch (e: Exception) {
            // Now this catch block only handles actual runtime exceptions,
            // rather than Errors from missing methods.
        }
        return 0
    }

    fun getBoughtPacks(): Int {
        return sharedPreferences?.getInt(STEP_PREFERENCE_KEY, 0) ?: 0
    }

    fun buyPack() {
        var count = getBoughtPacks()
        count++
        sharedPreferences?.edit {
            this.putInt(STEP_PREFERENCE_KEY, count)
        }
    }

    fun getAvailableSteps(context: Context, stepSetter: (steps: Long) -> Unit, formattedSetter: (formattedString: String) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            val getSteps = async { readDeviceSteps(context) }
            val steps = getSteps.await()

            val bought = getBoughtPacks()
            val stepsLeft = steps - bought * 5000
            stepSetter(stepsLeft)

            val totalCents = stepsLeft / 10
            val dollars = totalCents / 100
            val remainderCents = abs(totalCents % 100)
            formattedSetter("$$dollars.$remainderCents")
        }
    }
}