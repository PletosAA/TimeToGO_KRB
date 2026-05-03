package com.rk.timetogo.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityLabelDao {

    @Insert
    suspend fun insertActivityLabel(label: ActivityLabelEntity): Long

    @Update
    suspend fun updateActivityLabel(label: ActivityLabelEntity)

    @Query("DELETE FROM activity_labels WHERE id = :id")
    suspend fun deleteActivityLabelById(id: Long)

    @Query("SELECT * FROM activity_labels ORDER BY title ASC")
    fun getAllActivityLabels(): Flow<List<ActivityLabelEntity>>

    @Query("SELECT COUNT(*) FROM activity_labels")
    suspend fun getActivityLabelsCount(): Int
}