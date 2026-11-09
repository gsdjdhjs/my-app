package com.example.alarm

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

class AlarmStorage(private val context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("yawmi_alarms_prefs", Context.MODE_PRIVATE)
    private val _alarmsFlow = MutableStateFlow<List<AlarmItem>>(emptyList())
    val alarmsFlow: StateFlow<List<AlarmItem>> = _alarmsFlow.asStateFlow()

    init {
        loadAlarms()
    }

    fun loadAlarms(): List<AlarmItem> {
        val jsonString = prefs.getString("alarms_json", null)
        val list = mutableListOf<AlarmItem>()
        if (jsonString != null) {
            try {
                val array = JSONArray(jsonString)
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        AlarmItem(
                            id = obj.getInt("id"),
                            hour = obj.getInt("hour"),
                            minute = obj.getInt("minute"),
                            label = obj.optString("label", "منبه"),
                            isEnabled = obj.optBoolean("isEnabled", true),
                            soundUriString = obj.optString("soundUriString", ""),
                            soundTitle = obj.optString("soundTitle", "الافتراضي / Default"),
                            vibrate = obj.optBoolean("vibrate", true),
                            isSamsungOptimized = obj.optBoolean("isSamsungOptimized", true)
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        } else {
            // Default first alarm (e.g. Morning 06:30 for day planner)
            list.add(
                AlarmItem(
                    id = 1,
                    hour = 6,
                    minute = 30,
                    label = "استيقاظ وبداية اليوم 🌅",
                    isEnabled = false,
                    soundUriString = "",
                    soundTitle = "الافتراضي / Default",
                    vibrate = true,
                    isSamsungOptimized = true
                )
            )
            saveAlarmsInternal(list)
        }
        _alarmsFlow.value = list
        return list
    }

    private fun saveAlarmsInternal(list: List<AlarmItem>) {
        val array = JSONArray()
        list.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("hour", item.hour)
                put("minute", item.minute)
                put("label", item.label)
                put("isEnabled", item.isEnabled)
                put("soundUriString", item.soundUriString)
                put("soundTitle", item.soundTitle)
                put("vibrate", item.vibrate)
                put("isSamsungOptimized", item.isSamsungOptimized)
            }
            array.put(obj)
        }
        prefs.edit().putString("alarms_json", array.toString()).apply()
        _alarmsFlow.value = list
    }

    fun addOrUpdateAlarm(alarm: AlarmItem) {
        val current = _alarmsFlow.value.toMutableList()
        val index = current.indexOfFirst { it.id == alarm.id }
        if (index != -1) {
            current[index] = alarm
        } else {
            current.add(alarm)
        }
        saveAlarmsInternal(current)

        if (alarm.isEnabled) {
            AlarmScheduler.scheduleAlarm(context, alarm)
        } else {
            AlarmScheduler.cancelAlarm(context, alarm.id)
        }
    }

    fun toggleAlarm(alarm: AlarmItem) {
        val updated = alarm.copy(isEnabled = !alarm.isEnabled)
        addOrUpdateAlarm(updated)
    }

    fun deleteAlarm(alarmId: Int) {
        AlarmScheduler.cancelAlarm(context, alarmId)
        val current = _alarmsFlow.value.filter { it.id != alarmId }
        saveAlarmsInternal(current)
    }
}
