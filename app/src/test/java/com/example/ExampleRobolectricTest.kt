package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.automation.engine.AutomationEngine
import com.example.data.database.AppDatabase
import com.example.data.database.entities.AutomationProfile
import com.example.data.database.entities.SessionHistory
import com.example.data.database.entities.TargetPoint
import com.example.domain.models.AutomationConfig
import com.example.domain.models.AutomationMode
import com.example.domain.models.ClickTarget
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    private lateinit var database: AppDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun testAppNameString() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Auto Tap Pro", appName)
    }

    @Test
    fun testRoomProfileAndTargetInsertion() = runBlocking {
        val dao = database.automationDao()
        val profile = AutomationProfile(
            profileName = "Robolectric Test Profile",
            clickInterval = 60L,
            clickDuration = 30L,
            repeatCount = 5,
            infiniteMode = false,
            mode = "MULTI"
        )
        val profileId = dao.insertProfile(profile)
        assertTrue(profileId > 0)

        val target1 = TargetPoint(
            profileId = profileId,
            xCoordinate = 100f,
            yCoordinate = 200f,
            targetOrder = 1
        )
        val target2 = TargetPoint(
            profileId = profileId,
            xCoordinate = 300f,
            yCoordinate = 400f,
            targetOrder = 2
        )
        dao.insertTargets(listOf(target1, target2))

        val retrievedTargets = dao.getTargetsForProfileSync(profileId)
        assertEquals(2, retrievedTargets.size)
        assertEquals(100f, retrievedTargets[0].xCoordinate)
        assertEquals(300f, retrievedTargets[1].xCoordinate)

        val retrievedProfile = dao.getProfileById(profileId)
        assertNotNull(retrievedProfile)
        assertEquals("Robolectric Test Profile", retrievedProfile?.profileName)
    }

    @Test
    fun testRoomSessionHistory() = runBlocking {
        val dao = database.automationDao()
        val session = SessionHistory(
            profileName = "Fast Auto Tap",
            startTime = System.currentTimeMillis() - 5000,
            endTime = System.currentTimeMillis(),
            totalClicks = 120,
            totalDurationMs = 5000,
            sessionStatus = "COMPLETED"
        )
        dao.insertSession(session)

        val count = dao.getTotalSessionsCount().first()
        val clicks = dao.getTotalClicksSum().first()
        val duration = dao.getTotalDurationSum().first()

        assertEquals(1, count)
        assertEquals(120L, clicks)
        assertEquals(5000L, duration)
    }

    @Test
    fun testAutomationEngineStartAndStop() = runBlocking {
        val engine = AutomationEngine()
        val config = AutomationConfig(
            mode = AutomationMode.SINGLE,
            clickIntervalMs = 50L,
            clickDurationMs = 20L,
            repeatCount = 3,
            isInfinite = false,
            targets = listOf(ClickTarget(x = 100f, y = 100f))
        )
        engine.start(config)
        // Ensure starting does not throw and can be stopped cleanly
        engine.stop()
        val stats = engine.stats.value
        assertNotNull(stats)
    }
}
