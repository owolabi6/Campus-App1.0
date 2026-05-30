package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "traders")
data class Trader(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val businessName: String,
    val ownerName: String,
    val department: String,
    val location: String,
    val category: String, // "Food", "Fashion", "Tech", "Books", "Services", "Other"
    val description: String,
    val contact: String,
    val isPromoted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "lectures")
data class Lecture(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val courseTitle: String,
    val courseCode: String,
    val department: String,
    val professor: String,
    val dayOfWeek: String, // "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    val startTime: String, // HH:MM
    val endTime: String,   // HH:MM
    val location: String,  // e.g. "Lecture Theatre 1"
    val numberOfStudents: Int,
    val percentageOfStudents: Int, // e.g. attendance percentage
    val bestNetwork: String, // "MTN", "Airtel", "Glo", "9mobile", "None"
    val notes: String = ""
)

@Entity(tableName = "network_reports")
data class NetworkReport(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val campusArea: String, // e.g. "Main Hostel", "Library", "Ilupeju Main Pavilion"
    val networkName: String, // "MTN", "Airtel", "Glo", "9mobile"
    val signalStrength: Int, // 1 to 5 stars
    val dataSpeedRating: Int, // 1 to 5 stars
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "hotspots")
data class Hotspot(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String, // e.g. "Best Sport/Chill Area in Ilupeju"
    val category: String, // "Chill Spot", "Food & Drink", "Sports", "Study Spot", "Vibes"
    val location: String,
    val rating: Float, // e.g. 4.8
    val description: String,
    val isWeekendVibe: Boolean = false, // true if it comes alive on weekends, false otherwise
    val upvotes: Int = 0
)

@Entity(tableName = "messages")
data class StudentMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val content: String,
    val isAnonymous: Boolean,
    val posterName: String, // "Anonymous" or student's real name/alias
    val department: String,
    val category: String, // "Confession", "Request", "Academic", "General"
    val timestamp: Long = System.currentTimeMillis(),
    val upvotes: Int = 0,
    val snapScoreRating: Int = 0 // a fun rating they can attach or earn
)

@Entity(tableName = "student_profiles")
data class StudentProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val department: String,
    val snapHandle: String,
    val snapScore: Int,
    val hubPoints: Int = 0, // Upvotes received on the campus board
    val timestamp: Long = System.currentTimeMillis()
)
