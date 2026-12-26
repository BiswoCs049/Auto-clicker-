package com.example

import com.example.data.database.AppDatabase
import com.example.data.database.entities.AutomationProfile
import com.example.data.database.entities.Macro
import com.example.data.database.entities.SessionHistory
import com.example.data.database.entities.TargetPoint
import com.example.data.repository.AutomationRepository
import com.example.domain.models.ActionType
import com.example.domain.models.MacroAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MacroSerializationTest {

    @Test
    fun testMacroActionsJsonSerializationAndParsing() {
        val dummyDao = DummyDao()
        val repository = AutomationRepository(dummyDao)

        val originalActions = listOf(
            MacroAction(
                type = ActionType.TAP,
                startX = 250f,
                startY = 600f,
                durationMs = 40L,
                delayAfterMs = 150L,
                timestamp = 0L
            ),
            MacroAction(
                type = ActionType.SWIPE,
                startX = 300f,
                startY = 1200f,
                endX = 300f,
                endY = 400f,
                durationMs = 300L,
                delayAfterMs = 500L,
                timestamp = 200L
            ),
            MacroAction(
                type = ActionType.LONG_PRESS,
                startX = 500f,
                startY = 800f,
                durationMs = 900L,
                delayAfterMs = 200L,
                timestamp = 1000L
            )
        )

        // Mock saving creates JSON
        val jsonArray = org.json.JSONArray()
        originalActions.forEach { a ->
            val obj = org.json.JSONObject()
            obj.put("type", a.type.name)
            obj.put("startX", a.startX.toDouble())
            obj.put("startY", a.startY.toDouble())
            obj.put("endX", a.endX.toDouble())
            obj.put("endY", a.endY.toDouble())
            obj.put("durationMs", a.durationMs)
            obj.put("delayAfterMs", a.delayAfterMs)
            obj.put("timestamp", a.timestamp)
            jsonArray.put(obj)
        }

        val jsonString = jsonArray.toString()
        val parsed = repository.parseMacroActions(jsonString)

        assertEquals(3, parsed.size)
        assertEquals(ActionType.TAP, parsed[0].type)
        assertEquals(250f, parsed[0].startX)
        assertEquals(ActionType.SWIPE, parsed[1].type)
        assertEquals(1200f, parsed[1].startY)
        assertEquals(400f, parsed[1].endY)
        assertEquals(ActionType.LONG_PRESS, parsed[2].type)
        assertEquals(900L, parsed[2].durationMs)
    }

    private class DummyDao : com.example.data.database.AutomationDao {
        override fun getAllProfiles() = kotlinx.coroutines.flow.flowOf(emptyList<AutomationProfile>())
        override fun getProfilesByMode(mode: String) = kotlinx.coroutines.flow.flowOf(emptyList<AutomationProfile>())
        override suspend fun getProfileById(id: Long) = null
        override suspend fun insertProfile(profile: AutomationProfile) = 1L
        override suspend fun updateProfile(profile: AutomationProfile) {}
        override suspend fun deleteProfile(profile: AutomationProfile) {}
        override fun getTargetsForProfile(profileId: Long) = kotlinx.coroutines.flow.flowOf(emptyList<TargetPoint>())
        override suspend fun getTargetsForProfileSync(profileId: Long) = emptyList<TargetPoint>()
        override suspend fun insertTarget(target: TargetPoint) = 1L
        override suspend fun insertTargets(targets: List<TargetPoint>) {}
        override suspend fun updateTarget(target: TargetPoint) {}
        override suspend fun deleteTarget(target: TargetPoint) {}
        override suspend fun deleteTargetsForProfile(profileId: Long) {}
        override fun getAllMacros() = kotlinx.coroutines.flow.flowOf(emptyList<Macro>())
        override suspend fun getMacroById(id: Long) = null
        override suspend fun insertMacro(macro: Macro) = 1L
        override suspend fun updateMacro(macro: Macro) {}
        override suspend fun deleteMacro(macro: Macro) {}
        override fun getAllSessions() = kotlinx.coroutines.flow.flowOf(emptyList<SessionHistory>())
        override fun getRecentSessions(limit: Int) = kotlinx.coroutines.flow.flowOf(emptyList<SessionHistory>())
        override suspend fun insertSession(session: SessionHistory) = 1L
        override fun getTotalSessionsCount() = kotlinx.coroutines.flow.flowOf(0)
        override fun getTotalClicksSum() = kotlinx.coroutines.flow.flowOf(0L)
        override fun getTotalDurationSum() = kotlinx.coroutines.flow.flowOf(0L)
        override suspend fun clearHistory() {}
    }
}
