package com.example.anthar_jalawatchnaturalresources.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.anthar_jalawatchnaturalresources.data.BorewellLog
import com.example.anthar_jalawatchnaturalresources.data.SessionManager
import com.example.anthar_jalawatchnaturalresources.data.User
import com.example.anthar_jalawatchnaturalresources.location.LocationTracker
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.random.Random

data class WeatherState(
    val temperature: Int = 28,
    val condition: String = "Clear",
    val humidity: Int = 65,
    val rainfallChance: Int = 10,
    val lastUpdated: Long = System.currentTimeMillis()
)

class BorewellViewModel(application: Application) : AndroidViewModel(application) {
    private val sessionManager = SessionManager(application)
    
    private val _logs = mutableStateListOf<BorewellLog>()
    val logs: List<BorewellLog> get() = _logs

    private val _registeredUsers = mutableStateListOf<User>()
    
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser = _currentUser.asStateFlow()

    private val _isSessionLoading = MutableStateFlow(true)
    val isSessionLoading = _isSessionLoading.asStateFlow()

    private val _weather = MutableStateFlow(WeatherState())
    val weather = _weather.asStateFlow()

    private val _currentLocation = MutableStateFlow<android.location.Location?>(null)
    val currentLocation = _currentLocation.asStateFlow()

    private var isLocationTrackingStarted = false

    fun login(emailOrPhone: String): Boolean {
        val user = _registeredUsers.find { it.emailOrPhone == emailOrPhone }
        return if (user != null) {
            _currentUser.value = user
            viewModelScope.launch {
                sessionManager.saveUser(user)
            }
            true
        } else {
            if (emailOrPhone == "admin@water.com") {
                val admin = User("Admin", "admin@water.com", "Honnur")
                _registeredUsers.add(admin)
                _currentUser.value = admin
                viewModelScope.launch { sessionManager.saveUser(admin) }
                return true
            }
            false
        }
    }

    fun signUp(user: User) {
        if (_registeredUsers.none { it.emailOrPhone == user.emailOrPhone }) {
            _registeredUsers.add(user)
            _currentUser.value = user
            viewModelScope.launch {
                sessionManager.saveUser(user)
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        viewModelScope.launch {
            sessionManager.clearSession()
        }
    }

    fun updateProfile(updatedUser: User) {
        _currentUser.value = updatedUser
        viewModelScope.launch {
            sessionManager.saveUser(updatedUser)
        }
    }

    fun startLocationTracking(locationTracker: LocationTracker) {
        if (isLocationTrackingStarted) return
        isLocationTrackingStarted = true
        
        viewModelScope.launch {
            locationTracker.getLocationUpdates().collect { location ->
                _currentLocation.value = location
            }
        }
    }

    fun updateLocation(locationTracker: LocationTracker) {
        viewModelScope.launch {
            _currentLocation.value = locationTracker.getCurrentLocation()
        }
    }

    init {
        // Pre-register an admin user for testing
        _registeredUsers.add(User("Admin", "admin@water.com", "Honnur"))

        // Load existing session
        viewModelScope.launch {
            val savedUser = sessionManager.userFlow.first()
            if (savedUser != null) {
                if (_registeredUsers.none { it.emailOrPhone == savedUser.emailOrPhone }) {
                    _registeredUsers.add(savedUser)
                }
                _currentUser.value = savedUser
            }
            _isSessionLoading.value = false
        }

        // Add some mock data for demonstration
        _logs.addAll(listOf(
            BorewellLog("BH-01", 120.0, 2018, 2.5, "Good", "Initial log", 12.9720, 77.5950),
            BorewellLog("BH-02", 450.0, 2015, 0.5, "Poor", "Yield decreasing", 12.9710, 77.5940),
            BorewellLog("BH-03", 200.0, 2020, 2.0, "Good", "Clean water", 12.9730, 77.5960),
            BorewellLog("BH-04", 550.0, 2012, 0.2, "Severe", "Almost dry", 12.9705, 77.5935),
            BorewellLog("BH-05", 80.0, 2022, 3.5, "Excellent", "New recharge pit working", 12.9725, 77.5955),
            BorewellLog("BH-06", 310.0, 2016, 1.2, "Moderate", "Requires maintenance", 12.9715, 77.5950)
        ))
        
        startLiveWeatherUpdates()
    }

    private fun startLiveWeatherUpdates() {
        viewModelScope.launch {
            while (true) {
                val conditions = listOf("Clear", "Partly Cloudy", "Sunny", "Cloudy")
                _weather.value = WeatherState(
                    temperature = 25 + Random.nextInt(10),
                    condition = conditions.random(),
                    humidity = 40 + Random.nextInt(40),
                    rainfallChance = Random.nextInt(60),
                    lastUpdated = System.currentTimeMillis()
                )
                delay(30000)
            }
        }
    }

    fun addLog(log: BorewellLog) {
        _logs.add(log)
    }

    fun getAverageDepth(): Double {
        if (_logs.isEmpty()) return 0.0
        var totalDepth = 0.0
        for (log in _logs) {
            totalDepth += log.depth
        }
        return totalDepth / _logs.size
    }
}
