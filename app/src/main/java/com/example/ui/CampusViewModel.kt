package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CampusViewModel(private val repository: CampusRepository) : ViewModel() {

    // Filtering states
    private val _selectedDay = MutableStateFlow("All")
    val selectedDay = _selectedDay.asStateFlow()

    private val _searchDepartment = MutableStateFlow("")
    val searchDepartment = _searchDepartment.asStateFlow()

    private val _messageCategory = MutableStateFlow("All")
    val messageCategory = _messageCategory.asStateFlow()

    // Streams from persistent Room DB
    val traders: StateFlow<List<Trader>> = _searchDepartment
        .flatMapLatest { dept ->
            if (dept.isBlank()) {
                repository.allTraders
            } else {
                repository.getTradersByDepartment(dept)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lectures: StateFlow<List<Lecture>> = _selectedDay
        .flatMapLatest { day ->
            if (day == "All") {
                repository.allLectures
            } else {
                repository.getLecturesByDay(day)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val networkReports: StateFlow<List<NetworkReport>> = repository.allNetworkReports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hotspots: StateFlow<List<Hotspot>> = repository.allHotspots
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val messages: StateFlow<List<StudentMessage>> = _messageCategory
        .flatMapLatest { cat ->
            repository.allMessages.map { list ->
                if (cat == "All") list else list.filter { it.category == cat }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val profiles: StateFlow<List<StudentProfile>> = repository.allProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Run prepopulate check at start
        viewModelScope.launch {
            repository.checkAndPrepopulate()
        }
    }

    // --- Actions ---

    fun setDayFilter(day: String) {
        _selectedDay.value = day
    }

    fun setDepartmentSearch(query: String) {
        _searchDepartment.value = query
    }

    fun setMessageCategoryFilter(category: String) {
        _messageCategory.value = category
    }

    // Traders
    fun addTrader(
        businessName: String,
        ownerName: String,
        department: String,
        location: String,
        category: String,
        description: String,
        contact: String,
        isPromoted: Boolean
    ) {
        viewModelScope.launch {
            repository.insertTrader(
                Trader(
                    businessName = businessName,
                    ownerName = ownerName,
                    department = department,
                    location = location,
                    category = category,
                    description = description,
                    contact = contact,
                    isPromoted = isPromoted
                )
            )
        }
    }

    fun removeTrader(id: Int) {
        viewModelScope.launch {
            repository.deleteTrader(id)
        }
    }

    // Lectures
    fun addLecture(
        courseTitle: String,
        courseCode: String,
        department: String,
        professor: String,
        dayOfWeek: String,
        startTime: String,
        endTime: String,
        location: String,
        numberOfStudents: Int,
        percentageOfStudents: Int,
        bestNetwork: String,
        notes: String
    ) {
        viewModelScope.launch {
            repository.insertLecture(
                Lecture(
                    courseTitle = courseTitle,
                    courseCode = courseCode,
                    department = department,
                    professor = professor,
                    dayOfWeek = dayOfWeek,
                    startTime = startTime,
                    endTime = endTime,
                    location = location,
                    numberOfStudents = numberOfStudents,
                    percentageOfStudents = percentageOfStudents,
                    bestNetwork = bestNetwork,
                    notes = notes
                )
            )
        }
    }

    fun removeLecture(id: Int) {
        viewModelScope.launch {
            repository.deleteLecture(id)
        }
    }

    // Network Report
    fun addNetworkReport(campusArea: String, networkName: String, signalStrength: Int, dataSpeedRating: Int) {
        viewModelScope.launch {
            repository.insertNetworkReport(
                NetworkReport(
                    campusArea = campusArea,
                    networkName = networkName,
                    signalStrength = signalStrength,
                    dataSpeedRating = dataSpeedRating
                )
            )
        }
    }

    // Hotspot
    fun addHotspot(name: String, category: String, location: String, rating: Float, description: String, isWeekendVibe: Boolean) {
        viewModelScope.launch {
            repository.insertHotspot(
                Hotspot(
                    name = name,
                    category = category,
                    location = location,
                    rating = rating,
                    description = description,
                    isWeekendVibe = isWeekendVibe
                )
            )
        }
    }

    fun upvoteHotspot(id: Int) {
        viewModelScope.launch {
            repository.upvoteHotspot(id)
        }
    }

    // Student Confessions/Needs
    fun addMessage(content: String, isAnonymous: Boolean, posterName: String, department: String, category: String) {
        viewModelScope.launch {
            val name = if (isAnonymous) "Anonymous" else posterName.ifBlank { "Unknown Student" }
            repository.insertMessage(
                StudentMessage(
                    content = content,
                    isAnonymous = isAnonymous,
                    posterName = name,
                    department = department,
                    category = category
                )
            )
        }
    }

    fun upvoteMessage(id: Int) {
        viewModelScope.launch {
            repository.upvoteMessage(id)
        }
    }

    // Profiles (Snap Score Ratings)
    fun addProfile(name: String, department: String, snapHandle: String, snapScore: Int) {
        viewModelScope.launch {
            repository.insertProfile(
                StudentProfile(
                    name = name,
                    department = department,
                    snapHandle = snapHandle,
                    snapScore = snapScore
                )
            )
        }
    }

    fun upvoteProfile(id: Int) {
        viewModelScope.launch {
            repository.upvoteProfile(id)
        }
    }
}

class CampusViewModelFactory(private val repository: CampusRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CampusViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CampusViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
