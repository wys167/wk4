package com.example.week2.test

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Database(entities = [Task::class], version = 2)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

    companion object{
        @Volatile
        var instance: AppDatabase? = null
        var migration_1_2 = object : Migration(1,2){
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("alter table `Task` add column `priority` integer default 0 not null")
            }
        }
        var migrationList = arrayOf(
            migration_1_2
        )

        fun get(app: Context): AppDatabase = instance?:synchronized(this){
            instance?: Room.databaseBuilder(
                app.applicationContext,
                AppDatabase::class.java,
                "task.db"
            )
                .addMigrations(*migrationList)
                .build().also { instance=it }
        }
    }
}
@Dao
interface TaskDao {
    @Query("select * from `Task`")
    fun query(): Flow<List<Task>>

    @Query("select count(*) from `Task`")
    suspend fun getSum(): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: Task)

    @Delete
    suspend fun delete(task: Task)
}