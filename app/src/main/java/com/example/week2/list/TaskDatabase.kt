package com.example.week2.list

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlinx.coroutines.flow.Flow

@Database(entities = [Task::class], version = 1)
@TypeConverters(TaskStatusConverters::class)
internal abstract class TaskDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var instance: TaskDatabase? = null

        fun getInstance(context: Context): TaskDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                TaskDatabase::class.java,
                "tasks.db",
            ).build().also { instance = it }
        }
    }
}

@Dao
internal interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY rowid")
    fun observeTasks(): Flow<List<Task>>

    @Query("SELECT EXISTS(SELECT 1 FROM tasks)")
    suspend fun hasTasks(): Boolean

    @Insert
    suspend fun insert(task: Task)

    @Insert
    suspend fun insertAll(tasks: List<Task>)

    @Query("UPDATE tasks SET title = :title, description = :description, status = :status WHERE id = :id")
    suspend fun update(id: String, title: String, description: String, status: TaskStatus)
}

internal class TaskStatusConverters {
    @TypeConverter
    fun encode(status: TaskStatus): String = status.value

    @TypeConverter
    fun decode(value: String): TaskStatus = TaskStatus.fromValue(value)
}
