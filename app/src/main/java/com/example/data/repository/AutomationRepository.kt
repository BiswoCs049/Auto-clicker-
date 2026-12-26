package com.example.data.repository

import com.example.data.database.AutomationDao
import com.example.data.database.entities.AutomationProfile
import com.example.data.database.entities.Macro
import com.example.data.database.entities.SessionHistory
import com.example.data.database.entities.TargetPoint
import com.example.domain.models.ActionType
import com.example.domain.models.AutomationConfig
import com.example.domain.models.AutomationMode
import com.example.domain.models.ClickTarget
import com.example.domain.models.MacroAction
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class AutomationRepository(private val dao: AutomationDao) {

    val allProfiles: Flow<List<AutomationProfile>> = dao.getAllProfiles()
    val allMacros: Flow<List<Macro>> = dao.getAllMacros()
    val allSessions: Flow<List<SessionHistory>> = dao.getAllSessions()
    val totalSessionsCount: Flow<Int> = dao.getTotalSessionsCount()
    val totalClicksSum: Flow<Long> = dao.getTotalClicksSum()
    val totalDurationSum: Flow<Long> = dao.getTotalDurationSum()

    fun getRecentSessions(limit: Int): Flow<List<SessionHistory>> = dao.getRecentSessions(limit)

    suspend fun getProfileById(id: Long): AutomationProfile? = dao.getProfileById(id)

    suspend fun saveProfileWithTargets(config: AutomationConfig): Long {
        val profile = AutomationProfile(
            id = config.profileId,
            profileName = config.profileName,
            clickInterval = config.clickIntervalMs,
            clickDuration = config.clickDurationMs,
            repeatCount = config.repeatCount,
            infiniteMode = config.isInfinite,
            randomInterval = config.randomInterval,
            randomRadius = config.randomRadiusPx,
            startDelay = config.startDelaySeconds * 1000L,
            mode = config.mode.name
        )
        val profileId = dao.insertProfile(profile)

        // Replace targets
        dao.deleteTargetsForProfile(profileId)
        val targets = config.targets.mapIndexed { index, target ->
            TargetPoint(
                profileId = profileId,
                xCoordinate = target.x,
                yCoordinate = target.y,
                targetOrder = index + 1,
                targetType = target.type.name,
                clickInterval = target.customInterval,
                clickDuration = target.customDuration
            )
        }
        dao.insertTargets(targets)
        return profileId
    }

    suspend fun deleteProfile(profile: AutomationProfile) {
        dao.deleteProfile(profile)
    }

    suspend fun getTargetsForProfile(profileId: Long): List<ClickTarget> {
        return dao.getTargetsForProfileSync(profileId).map { entity ->
            ClickTarget(
                id = entity.id,
                x = entity.xCoordinate,
                y = entity.yCoordinate,
                order = entity.targetOrder,
                type = try {
                    ActionType.valueOf(entity.targetType)
                } catch (e: Exception) {
                    ActionType.TAP
                },
                customInterval = entity.clickInterval,
                customDuration = entity.clickDuration
            )
        }
    }

    suspend fun saveMacro(
        id: Long = 0,
        name: String,
        actions: List<MacroAction>,
        speed: Float = 1.0f,
        loopCount: Int = 1,
        infinite: Boolean = false
    ): Long {
        val jsonArray = JSONArray()
        actions.forEach { action ->
            val obj = JSONObject()
            obj.put("type", action.type.name)
            obj.put("startX", action.startX.toDouble())
            obj.put("startY", action.startY.toDouble())
            obj.put("endX", action.endX.toDouble())
            obj.put("endY", action.endY.toDouble())
            obj.put("durationMs", action.durationMs)
            obj.put("delayAfterMs", action.delayAfterMs)
            obj.put("timestamp", action.timestamp)
            jsonArray.put(obj)
        }

        val macro = Macro(
            id = id,
            macroName = name,
            actionsJson = jsonArray.toString(),
            playbackSpeed = speed,
            loopCount = loopCount,
            infiniteLoop = infinite
        )
        return dao.insertMacro(macro)
    }

    fun parseMacroActions(json: String): List<MacroAction> {
        val list = mutableListOf<MacroAction>()
        if (json.isBlank()) return list
        try {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val type = try {
                    ActionType.valueOf(obj.getString("type"))
                } catch (e: Exception) {
                    ActionType.TAP
                }
                list.add(
                    MacroAction(
                        type = type,
                        startX = obj.getDouble("startX").toFloat(),
                        startY = obj.getDouble("startY").toFloat(),
                        endX = obj.optDouble("endX", obj.getDouble("startX")).toFloat(),
                        endY = obj.optDouble("endY", obj.getDouble("startY")).toFloat(),
                        durationMs = obj.optLong("durationMs", 50L),
                        delayAfterMs = obj.optLong("delayAfterMs", 100L),
                        timestamp = obj.optLong("timestamp", 0L)
                    )
                )
            }
        } catch (e: Exception) {
            // Log or ignore corrupted JSON
        }
        return list
    }

    suspend fun deleteMacro(macro: Macro) {
        dao.deleteMacro(macro)
    }

    suspend fun recordSession(
        profileName: String,
        mode: String,
        startTime: Long,
        endTime: Long,
        totalClicks: Long,
        totalDurationMs: Long,
        status: String
    ): Long {
        val session = SessionHistory(
            profileName = profileName,
            mode = mode,
            startTime = startTime,
            endTime = endTime,
            totalClicks = totalClicks,
            totalDurationMs = totalDurationMs,
            sessionStatus = status
        )
        return dao.insertSession(session)
    }

    suspend fun clearHistory() {
        dao.clearHistory()
    }
}
