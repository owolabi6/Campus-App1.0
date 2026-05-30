package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class CampusRepository(private val campusDao: CampusDao) {

    val allTraders: Flow<List<Trader>> = campusDao.getAllTraders()
    fun getTradersByDepartment(dept: String): Flow<List<Trader>> = campusDao.getTradersByDepartment(dept)
    
    val allLectures: Flow<List<Lecture>> = campusDao.getAllLectures()
    fun getLecturesByDay(day: String): Flow<List<Lecture>> = campusDao.getLecturesByDay(day)

    val allNetworkReports: Flow<List<NetworkReport>> = campusDao.getAllNetworkReports()
    val allHotspots: Flow<List<Hotspot>> = campusDao.getAllHotspots()
    val allMessages: Flow<List<StudentMessage>> = campusDao.getAllMessages()
    val allProfiles: Flow<List<StudentProfile>> = campusDao.getAllProfiles()

    suspend fun insertTrader(trader: Trader) = campusDao.insertTrader(trader)
    suspend fun deleteTrader(id: Int) = campusDao.deleteTrader(id)

    suspend fun insertLecture(lecture: Lecture) = campusDao.insertLecture(lecture)
    suspend fun deleteLecture(id: Int) = campusDao.deleteLecture(id)

    suspend fun insertNetworkReport(report: NetworkReport) = campusDao.insertNetworkReport(report)

    suspend fun insertHotspot(hotspot: Hotspot) = campusDao.insertHotspot(hotspot)
    suspend fun upvoteHotspot(id: Int) = campusDao.upvoteHotspot(id)

    suspend fun insertMessage(message: StudentMessage) = campusDao.insertMessage(message)
    suspend fun upvoteMessage(id: Int) = campusDao.upvoteMessage(id)

    suspend fun insertProfile(profile: StudentProfile) = campusDao.insertProfile(profile)
    suspend fun upvoteProfile(id: Int) = campusDao.upvoteProfile(id)

    /**
     * Checks if tables are empty and prepopulates them with rich mock data for first-time use.
     */
    suspend fun checkAndPrepopulate() {
        val traders = allTraders.first()
        if (traders.isEmpty()) {
            // 1. Populate Traders
            campusDao.insertTrader(
                Trader(
                    businessName = "Ada's Campus Bites",
                    ownerName = "Adanma Johnson",
                    department = "Food Science",
                    location = "Beside Engineering Lecture Theatre",
                    category = "Food",
                    description = "Freshly prepared jollof rice, hot puff puff, and cold zobo. Order for class parties!",
                    contact = "@AdaCampusBites",
                    isPromoted = true
                )
            )
            campusDao.insertTrader(
                Trader(
                    businessName = "Malik's Dev & Tech",
                    ownerName = "Haruna Malik",
                    department = "Computer Science",
                    location = "Block B Student Pavilions",
                    category = "Tech",
                    description = "Laptop software repairs, phone screen replacement, printing class projects, and coding tutorials.",
                    contact = "08123456789 / @MalikCodes",
                    isPromoted = true
                )
            )
            campusDao.insertTrader(
                Trader(
                    businessName = "Ibrahim's Sneaker plug",
                    ownerName = "Ibrahim Bello",
                    department = "Business Administration",
                    location = "Male Hostel A, Room 302",
                    category = "Fashion",
                    description = "Guaranteed original sneakers and crocs at student-friendly prices. Delivery to your department!",
                    contact = "@Ibrah_Plug"
                )
            )
            campusDao.insertTrader(
                Trader(
                    businessName = "Chidi's Academic Photocopy & Bookstore",
                    ownerName = "Chidi Okafor",
                    department = "Library & Information Science",
                    location = "Directly behind Library Annex",
                    category = "Books",
                    description = "Past questions, textbook xerox, handouts printing, and project editing services.",
                    contact = "@ChidiAcademicPrint"
                )
            )

            // 2. Populate Lectures (Timetable)
            campusDao.insertLecture(
                Lecture(
                    courseTitle = "Artificial Intelligence Systems",
                    courseCode = "CIT 411",
                    department = "Computer Science",
                    professor = "Prof. Malikowo",
                    dayOfWeek = "Monday",
                    startTime = "09:00",
                    endTime = "11:00",
                    location = "Main Lecture Hall 1",
                    numberOfStudents = 120,
                    percentageOfStudents = 85,
                    bestNetwork = "MTN",
                    notes = "Course covers Machine Learning foundations and Neural Networks. Mid-semester is soon!"
                )
            )
            campusDao.insertLecture(
                Lecture(
                    courseTitle = "Principles of Marketing",
                    courseCode = "BUS 302",
                    department = "Business Administration",
                    professor = "Dr. Johnson",
                    dayOfWeek = "Monday",
                    startTime = "12:00",
                    endTime = "14:00",
                    location = "Management Sciences Block A",
                    numberOfStudents = 250,
                    percentageOfStudents = 75,
                    bestNetwork = "Airtel",
                    notes = "Make sure to download and print the Marketing Plan Guidelines handout from the trader board."
                )
            )
            campusDao.insertLecture(
                Lecture(
                    courseTitle = "Mobile Application Design",
                    courseCode = "CIT 416",
                    department = "Computer Science",
                    professor = "Engr. Haruna O.",
                    dayOfWeek = "Wednesday",
                    startTime = "10:00",
                    endTime = "12:00",
                    location = "Software Laboratory 2",
                    numberOfStudents = 60,
                    percentageOfStudents = 95,
                    bestNetwork = "MTN",
                    notes = "We'll build Android applications using Jetpack Compose and Room Database context."
                )
            )
            campusDao.insertLecture(
                Lecture(
                    courseTitle = "Organic Chemistry I",
                    courseCode = "CHM 201",
                    department = "Pure & Applied Sciences",
                    professor = "Prof. Soyinka",
                    dayOfWeek = "Thursday",
                    startTime = "08:00",
                    endTime = "10:00",
                    location = "Chemistry Amphitheatre",
                    numberOfStudents = 400,
                    percentageOfStudents = 60,
                    bestNetwork = "Glo",
                    notes = "Requires heavy study. Very crowded lecture room. Arrive 15 minutes early."
                )
            )

            // 3. Populate Network Reports
            campusDao.insertNetworkReport(NetworkReport(campusArea = "Main Hostel Block", networkName = "MTN", signalStrength = 5, dataSpeedRating = 4))
            campusDao.insertNetworkReport(NetworkReport(campusArea = "Main Hostel Block", networkName = "Airtel", signalStrength = 4, dataSpeedRating = 5))
            campusDao.insertNetworkReport(NetworkReport(campusArea = "Main Hostel Block", networkName = "Glo", signalStrength = 2, dataSpeedRating = 1))
            campusDao.insertNetworkReport(NetworkReport(campusArea = "Main Hostel Block", networkName = "9mobile", signalStrength = 3, dataSpeedRating = 3))

            campusDao.insertNetworkReport(NetworkReport(campusArea = "Main Library Annex", networkName = "MTN", signalStrength = 4, dataSpeedRating = 3))
            campusDao.insertNetworkReport(NetworkReport(campusArea = "Main Library Annex", networkName = "Airtel", signalStrength = 5, dataSpeedRating = 5))
            campusDao.insertNetworkReport(NetworkReport(campusArea = "Science Pavilion", networkName = "Glo", signalStrength = 5, dataSpeedRating = 3))
            campusDao.insertNetworkReport(NetworkReport(campusArea = "Software Lab 2", networkName = "MTN", signalStrength = 5, dataSpeedRating = 5))

            // 4. Populate Hotspots (Best Spot & Weekend Vibes)
            campusDao.insertHotspot(
                Hotspot(
                    name = "Ilupeju Main Pavilion Chillout",
                    category = "Chill Spot",
                    location = "Behind the Administrative Complex",
                    rating = 4.9f,
                    description = "The absolute best spot at Ilupeju to relax, get suya, or catch cold drinks under the big mango trees. Active afternoon and evening chat logs.",
                    isWeekendVibe = false,
                    upvotes = 34
                )
            )
            campusDao.insertHotspot(
                Hotspot(
                    name = "Friday Night Live Vibe",
                    category = "Vibes",
                    location = "Hostel Plaza Courtyard",
                    rating = 4.7f,
                    description = "Weekend vibes! Fun games, dance competitions, live DJ, popcorn stand, and standard college socialization. Starts at 7 PM of every Friday.",
                    isWeekendVibe = true,
                    upvotes = 56
                )
            )
            campusDao.insertHotspot(
                Hotspot(
                    name = "The Campus Sports Court",
                    category = "Sports",
                    location = "Beside the Fitness Gym",
                    rating = 4.6f,
                    description = "Basketball matches, volleyball on Friday afternoons, and standard college fitness, standard student tournament on Saturdays.",
                    isWeekendVibe = true,
                    upvotes = 22
                )
            )
            campusDao.insertHotspot(
                Hotspot(
                    name = "Library Basement Hub",
                    category = "Study Spot",
                    location = "Underground level, Library Annex",
                    rating = 4.4f,
                    description = "Extremely silent, perfect group discussion pods, has active Air Conditioning and stable Airtel 5G network speeds.",
                    isWeekendVibe = false,
                    upvotes = 15
                )
            )

            // 5. Populate Student Messages (Needs / Confessions / Assistance)
            campusDao.insertMessage(
                StudentMessage(
                    content = "Looking for a study partner in CIT 411 Artificial Intelligence! Let us master neural nets together. Shoot a message or drop snap handle in profiles.",
                    isAnonymous = false,
                    posterName = "Malik Haruna",
                    department = "Computer Science",
                    category = "Academic",
                    upvotes = 12
                )
            )
            campusDao.insertMessage(
                StudentMessage(
                    content = "Confession: I accidentally took someone's red umbrella from the library lounge during Tuesday's heavy rain. I'm sorry, drop coordinate here to get it back!",
                    isAnonymous = true,
                    posterName = "Anonymous Falcon",
                    department = "Economics",
                    category = "Confession",
                    upvotes = 19
                )
            )
            campusDao.insertMessage(
                StudentMessage(
                    content = "Desperately need to buy a secondhand Android device for testing under Engr. Haruna's class. Maximum budget is ₦50,000. Any trader/student available?",
                    isAnonymous = false,
                    posterName = "Princess Ada",
                    department = "Microbiology",
                    category = "Request",
                    upvotes = 8
                )
            )

            // 6. Populate Student Profiles (Snap Score rating)
            campusDao.insertProfile(
                StudentProfile(
                    name = "Malik Haruna",
                    department = "Computer Science",
                    snapHandle = "malik_codes",
                    snapScore = 18902,
                    hubPoints = 25
                )
            )
            campusDao.insertProfile(
                StudentProfile(
                    name = "Ada Johnson",
                    department = "Food Science",
                    snapHandle = "ada_bites",
                    snapScore = 54203,
                    hubPoints = 42
                )
            )
            campusDao.insertProfile(
                StudentProfile(
                    name = "Temi Adebayo",
                    department = "Business Admin",
                    snapHandle = "temi_weekend_vibe",
                    snapScore = 124500,
                    hubPoints = 18
                )
            )
        }
    }
}
