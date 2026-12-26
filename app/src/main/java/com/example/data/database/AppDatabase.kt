package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.database.entities.AutomationProfile
import com.example.data.database.entities.Macro
import com.example.data.database.entities.SessionHistory
import com.example.data.database.entities.TargetPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        AutomationProfile::class,
        TargetPoint::class,
        Macro::class,
        SessionHistory::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun automationDao(): AutomationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "auto_tap_pro.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Populate default starter profiles
                            CoroutineScope(Dispatchers.IO).launch {
                                val dao = getInstance(context).automationDao()
                                seedDefaultProfiles(dao)
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun seedDefaultProfiles(dao: AutomationDao) {
            val singleProfile = AutomationProfile(
                profileName = "Fast Single Clicker",
                clickInterval = 50L,
                clickDuration = 25L,
                infiniteMode = true,
                mode = "SINGLE"
            )
            val singleId = dao.insertProfile(singleProfile)
            dao.insertTarget(
                TargetPoint(
                    profileId = singleId,
                    xCoordinate = 540f,
                    yCoordinate = 1100f,
                    targetOrder = 1,
                    targetType = "TAP"
                )
            )

            val multiProfile = AutomationProfile(
                profileName = "Dual Target Sequencer",
                clickInterval = 200L,
                clickDuration = 50L,
                infiniteMode = true,
                mode = "MULTI"
            )
            val multiId = dao.insertProfile(multiProfile)
            dao.insertTargets(
                listOf(
                    TargetPoint(
                        profileId = multiId,
                        xCoordinate = 350f,
                        yCoordinate = 900f,
                        targetOrder = 1,
                        targetType = "TAP"
                    ),
                    TargetPoint(
                        profileId = multiId,
                        xCoordinate = 720f,
                        yCoordinate = 1250f,
                        targetOrder = 2,
                        targetType = "TAP"
                    )
                )
            )

            val swipeProfile = AutomationProfile(
                profileName = "Auto Scroll Down",
                clickInterval = 1000L,
                clickDuration = 350L,
                infiniteMode = true,
                mode = "SWIPE"
            )
            val swipeId = dao.insertProfile(swipeProfile)
            dao.insertTargets(
                listOf(
                    TargetPoint(
                        profileId = swipeId,
                        xCoordinate = 540f,
                        yCoordinate = 1400f,
                        targetOrder = 1,
                        targetType = "SWIPE_START"
                    ),
                    TargetPoint(
                        profileId = swipeId,
                        xCoordinate = 540f,
                        yCoordinate = 500f,
                        targetOrder = 2,
                        targetType = "SWIPE_END"
                    )
                )
            )
        }
    }
}
