package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CampusDao {

    // --- TRADERS ---
    @Query("SELECT * FROM traders ORDER BY isPromoted DESC, createdAt DESC")
    fun getAllTraders(): Flow<List<Trader>>

    @Query("SELECT * FROM traders WHERE department LIKE '%' || :dept || '%' ORDER BY isPromoted DESC, createdAt DESC")
    fun getTradersByDepartment(dept: String): Flow<List<Trader>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrader(trader: Trader)

    @Query("DELETE FROM traders WHERE id = :id")
    suspend fun deleteTrader(id: Int)


    // --- LECTURES ---
    @Query("SELECT * FROM lectures ORDER BY CASE dayOfWeek " +
            "WHEN 'Monday' THEN 1 " +
            "WHEN 'Tuesday' THEN 2 " +
            "WHEN 'Wednesday' THEN 3 " +
            "WHEN 'Thursday' THEN 4 " +
            "WHEN 'Friday' THEN 5 " +
            "WHEN 'Saturday' THEN 6 " +
            "WHEN 'Sunday' THEN 7 END, startTime ASC")
    fun getAllLectures(): Flow<List<Lecture>>

    @Query("SELECT * FROM lectures WHERE dayOfWeek = :day ORDER BY startTime ASC")
    fun getLecturesByDay(day: String): Flow<List<Lecture>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLecture(lecture: Lecture)

    @Query("DELETE FROM lectures WHERE id = :id")
    suspend fun deleteLecture(id: Int)


    // --- NETWORK REPORTS ---
    @Query("SELECT * FROM network_reports ORDER BY campusArea ASC")
    fun getAllNetworkReports(): Flow<List<NetworkReport>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNetworkReport(report: NetworkReport)


    // --- HOTSPOTS (Ilupeju Best Spots & Weekend Vibes) ---
    @Query("SELECT * FROM hotspots ORDER BY upvotes DESC, rating DESC")
    fun getAllHotspots(): Flow<List<Hotspot>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHotspot(hotspot: Hotspot)

    @Query("UPDATE hotspots SET upvotes = upvotes + 1 WHERE id = :id")
    suspend fun upvoteHotspot(id: Int)


    // --- STUDENT MESSAGES (Open / Anonymous Needs & Confessions) ---
    @Query("SELECT * FROM messages ORDER BY timestamp DESC")
    fun getAllMessages(): Flow<List<StudentMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: StudentMessage)

    @Query("UPDATE messages SET upvotes = upvotes + 1 WHERE id = :id")
    suspend fun upvoteMessage(id: Int)


    // --- STUDENT PROFILES (Snap Scores & Upvotes) ---
    @Query("SELECT * FROM student_profiles ORDER BY snapScore DESC, hubPoints DESC")
    fun getAllProfiles(): Flow<List<StudentProfile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: StudentProfile)

    @Query("UPDATE student_profiles SET hubPoints = hubPoints + 1 WHERE id = :id")
    suspend fun upvoteProfile(id: Int)
}
