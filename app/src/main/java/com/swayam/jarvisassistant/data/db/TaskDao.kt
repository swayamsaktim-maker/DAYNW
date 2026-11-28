package com.swayam.jarvisassistant.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY dateStr ASC, startTimeStr ASC")
    fun getAllTasksFlow(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks")
    fun getAllTasksSync(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE finalResultStr = 'PENDING'")
    fun getUnfinalizedTasksSync(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    fun getTaskById(id: String): TaskEntity?

    @Query("UPDATE tasks SET finalResultStr = :resultStr WHERE id = :taskId AND finalResultStr = 'PENDING'")
    fun updateFinalResultAtomic(taskId: String, resultStr: String): Int

    @Query("UPDATE tasks SET isSelfTicked = :isSelfTicked WHERE id = :taskId AND finalResultStr = 'PENDING'")
    fun updateSelfTickAtomic(taskId: String, isSelfTicked: Boolean): Int

    @Query("UPDATE tasks SET preReminderAnnounced = 1 WHERE id = :taskId AND preReminderAnnounced = 0")
    fun markPreReminderAnnouncedAtomic(taskId: String): Int

    @Query("UPDATE tasks SET startAlertAnnounced = 1 WHERE id = :taskId AND startAlertAnnounced = 0")
    fun markStartAlertAnnouncedAtomic(taskId: String): Int

    @Query("UPDATE tasks SET endAlertAnnounced = 1 WHERE id = :taskId AND endAlertAnnounced = 0")
    fun markEndAlertAnnouncedAtomic(taskId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdateTask(task: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertInitialTasks(tasks: List<TaskEntity>)

    @Query("DELETE FROM tasks WHERE id = :id")
    fun deleteTaskById(id: String)
}
