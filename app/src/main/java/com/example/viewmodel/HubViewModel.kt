package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.SensitivityEngine
import com.example.data.catalog.VerifiedDeviceCatalog
import com.example.data.firebase.HubRepository
import com.example.data.model.AppContent
import com.example.data.model.CommunityPost
import com.example.data.model.CompareItem
import com.example.data.model.DeviceSpec
import com.example.data.model.DeviceSubmission
import com.example.data.model.GeneratedProfile
import com.example.data.model.Playstyle
import com.example.data.model.PostComment
import com.example.data.model.SavedProfile
import com.example.data.model.SensitivityNumbers
import com.example.data.model.UiState
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class HubViewModel(
    private val repository: HubRepository,
    val currentUser: FirebaseUser
) : ViewModel() {

    val currentUserId: String = currentUser.uid

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    // Search / Filter
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedBrand = MutableStateFlow<String?>(null)
    val selectedBrand: StateFlow<String?> = _selectedBrand.asStateFlow()

    // Active generator state
    private val defaultDevice = VerifiedDeviceCatalog.devices.firstOrNull()
        ?: DeviceSpec(id = "default", brand = "Samsung", model = "Galaxy S24 Ultra", ramOptionsGb = listOf(12L), refreshRateHz = 120L, touchSamplingHz = 240L, screenInches = 6.8, chipset = "Snapdragon 8 Gen 3")

    private val _selectedDevice = MutableStateFlow(defaultDevice)
    val selectedDevice: StateFlow<DeviceSpec> = _selectedDevice.asStateFlow()

    private val _selectedRamGb = MutableStateFlow(defaultDevice.ramOptionsGb.firstOrNull()?.toInt() ?: 8)
    val selectedRamGb: StateFlow<Int> = _selectedRamGb.asStateFlow()

    private val _selectedPlaystyle = MutableStateFlow(Playstyle.BALANCED)
    val selectedPlaystyle: StateFlow<Playstyle> = _selectedPlaystyle.asStateFlow()

    private val _customNumbers = MutableStateFlow<SensitivityNumbers?>(null)

    val generatedProfile: StateFlow<GeneratedProfile> = combine(
        _selectedDevice,
        _selectedRamGb,
        _selectedPlaystyle,
        _customNumbers
    ) { device, ram, style, custom ->
        val generated = SensitivityEngine.generate(device, ram, style)
        if (custom != null) generated.copy(numbers = custom) else generated
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        SensitivityEngine.generate(defaultDevice, defaultDevice.ramOptionsGb.first().toInt(), Playstyle.BALANCED)
    )

    // Compare tray (holds up to 2 items)
    private val _compareSlotA = MutableStateFlow<CompareItem?>(null)
    val compareSlotA: StateFlow<CompareItem?> = _compareSlotA.asStateFlow()

    private val _compareSlotB = MutableStateFlow<CompareItem?>(null)
    val compareSlotB: StateFlow<CompareItem?> = _compareSlotB.asStateFlow()

    // Community filter & active comments post
    private val _communityPlaystyleFilter = MutableStateFlow<Playstyle?>(null)
    val communityPlaystyleFilter: StateFlow<Playstyle?> = _communityPlaystyleFilter.asStateFlow()

    private val _activeCommentPostId = MutableStateFlow<String?>(null)
    val activeCommentPostId: StateFlow<String?> = _activeCommentPostId.asStateFlow()

    private val _likedPostIds = MutableStateFlow<Set<String>>(emptySet())
    val likedPostIds: StateFlow<Set<String>> = _likedPostIds.asStateFlow()

    // Firestore streams with two-tier Flow unwrapping
    val appContent: StateFlow<AppContent> = repository.observeAppContent(currentUserId)
        .unwrapCatch { AppContent() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppContent())

    private val cloudDevices: StateFlow<List<DeviceSpec>> = repository.observeCloudDevices(currentUserId)
        .unwrapCatch { emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allDevices: StateFlow<List<DeviceSpec>> = cloudDevices.map { cloud ->
        val merged = LinkedHashMap<String, DeviceSpec>()
        VerifiedDeviceCatalog.devices.forEach { merged[it.fullName.lowercase()] = it }
        cloud.forEach { merged[it.fullName.lowercase()] = it }
        merged.values.toList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), VerifiedDeviceCatalog.devices)

    val allBrands: StateFlow<List<String>> = allDevices.map { list ->
        val base = VerifiedDeviceCatalog.brands.toMutableList()
        list.map { it.brand }.filter { it.isNotBlank() && it !in base }.distinct().forEach { base.add(it) }
        base
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), VerifiedDeviceCatalog.brands)

    val filteredDevices: StateFlow<List<DeviceSpec>> = combine(
        allDevices,
        _selectedBrand,
        _searchQuery
    ) { devices, brand, query ->
        val q = query.trim().lowercase()
        devices.filter { spec ->
            val brandOk = brand == null || spec.brand.equals(brand, ignoreCase = true)
            val queryOk = q.isEmpty() ||
                spec.fullName.lowercase().contains(q) ||
                spec.chipset.lowercase().contains(q) ||
                spec.brand.lowercase().contains(q) ||
                "${spec.refreshRateHz}hz".contains(q)
            brandOk && queryOk
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), VerifiedDeviceCatalog.devices)

    val savedProfilesState: StateFlow<UiState<List<SavedProfile>>> =
        repository.observeSavedProfiles(currentUserId)
            .map<List<SavedProfile>, UiState<List<SavedProfile>>> { UiState.Success(it) }
            .catch { error -> emit(unwrapToError(error, "Could not load saved profiles")) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val communityPostsState: StateFlow<UiState<List<CommunityPost>>> =
        repository.observeCommunityPosts(currentUserId)
            .map<List<CommunityPost>, UiState<List<CommunityPost>>> { UiState.Success(it) }
            .catch { error -> emit(unwrapToError(error, "Could not load community feed")) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val mySubmissionsState: StateFlow<UiState<List<DeviceSubmission>>> =
        repository.observeMySubmissions(currentUserId)
            .map<List<DeviceSubmission>, UiState<List<DeviceSubmission>>> { UiState.Success(it) }
            .catch { error -> emit(unwrapToError(error, "Could not load submissions")) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val adminSubmissionsState: StateFlow<UiState<List<DeviceSubmission>>> = _isAdmin
        .flatMapLatest { admin ->
            if (!admin) flowOf(UiState.Success(emptyList()))
            else repository.observeAllSubmissionsAdmin(currentUserId)
                .map<List<DeviceSubmission>, UiState<List<DeviceSubmission>>> { UiState.Success(it) }
                .catch { error -> emit(unwrapToError(error, "Could not load admin submissions")) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val activeCommentsState: StateFlow<UiState<List<PostComment>>> = _activeCommentPostId
        .flatMapLatest { postId ->
            if (postId.isNullOrBlank()) flowOf(UiState.Success(emptyList()))
            else repository.observeComments(postId, currentUserId)
                .map<List<PostComment>, UiState<List<PostComment>>> { UiState.Success(it) }
                .catch { error -> emit(unwrapToError(error, "Could not load comments")) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(emptyList()))

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUser)
            _isAdmin.value = repository.checkIsAdmin(currentUser)
        }
        viewModelScope.launch {
            communityPostsState.collect { state ->
                if (state is UiState.Success && state.data.isNotEmpty()) {
                    repository.observeUserLikedPostIds(currentUserId, state.data.map { it.id })
                        .collect { liked -> _likedPostIds.value = liked }
                }
            }
        }
    }

    // --- UI Intent Actions ---
    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun selectBrand(brand: String?) { _selectedBrand.value = if (_selectedBrand.value == brand) null else brand }
    fun setCommunityFilter(style: Playstyle?) { _communityPlaystyleFilter.value = if (_communityPlaystyleFilter.value == style) null else style }

    fun selectDeviceForGenerator(device: DeviceSpec, ramGb: Int? = null) {
        _selectedDevice.value = device
        val chosenRam = ramGb ?: device.ramOptionsGb.firstOrNull()?.toInt() ?: 8
        _selectedRamGb.value = chosenRam
        _customNumbers.value = null
        viewModelScope.launch { repository.updateSelectedDevice(device.id, chosenRam) }
    }

    fun selectRam(ramGb: Int) {
        _selectedRamGb.value = ramGb
        _customNumbers.value = null
    }

    fun selectPlaystyle(style: Playstyle) {
        _selectedPlaystyle.value = style
        _customNumbers.value = null
    }

    fun adjustNumber(field: String, value: Int) {
        val current = generatedProfile.value.numbers
        val clamped = value.coerceIn(0, 200)
        _customNumbers.value = when (field) {
            "general" -> current.copy(general = clamped)
            "redDot" -> current.copy(redDot = clamped)
            "scope2x" -> current.copy(scope2x = clamped)
            "scope4x" -> current.copy(scope4x = clamped)
            "sniperScope" -> current.copy(sniperScope = clamped)
            "freeLook" -> current.copy(freeLook = clamped)
            else -> current
        }
    }

    fun resetToSuggested() {
        _customNumbers.value = null
        emitMessage("Reset to spec-suggested starting point")
    }

    fun saveCurrentProfile(label: String, notes: String = "") {
        val gen = generatedProfile.value
        viewModelScope.launch {
            val res = repository.saveProfile(
                label = label,
                device = gen.device,
                ramGb = gen.ramGb,
                playstyle = gen.playstyle,
                numbers = gen.numbers,
                notes = notes
            )
            if (res.isSuccess) emitMessage("Profile saved to Favorites")
            else emitMessage(res.exceptionOrNull()?.message ?: "Failed to save profile")
        }
    }

    fun loadSavedProfileIntoGenerator(saved: SavedProfile) {
        val matched = allDevices.value.firstOrNull { it.id == saved.deviceId || it.fullName.equals(saved.deviceName, true) }
            ?: DeviceSpec(
                id = saved.deviceId,
                brand = saved.brand,
                model = saved.deviceName.removePrefix(saved.brand).trim().ifBlank { saved.deviceName },
                ramOptionsGb = listOf(saved.ramGb),
                refreshRateHz = saved.refreshRateHz,
                touchSamplingHz = saved.touchSamplingHz
            )
        _selectedDevice.value = matched
        _selectedRamGb.value = saved.ramGb.toInt()
        _selectedPlaystyle.value = saved.parsedPlaystyle
        _customNumbers.value = saved.numbers
    }

    fun toggleFavorite(profile: SavedProfile) {
        viewModelScope.launch {
            val res = repository.toggleFavoriteProfile(profile.id, !profile.favorite)
            if (res.isFailure) emitMessage("Could not update favorite")
        }
    }

    fun deleteSavedProfile(profileId: String) {
        viewModelScope.launch {
            val res = repository.deleteSavedProfile(profileId)
            if (res.isSuccess) emitMessage("Profile deleted")
            else emitMessage("Could not delete profile")
        }
    }

    fun pinForCompare(item: CompareItem, slot: Char? = null) {
        when {
            slot == 'A' || (_compareSlotA.value == null && slot == null) -> {
                _compareSlotA.value = item
                emitMessage("Added \"${item.label}\" to Compare Slot A")
            }
            slot == 'B' || _compareSlotB.value == null -> {
                _compareSlotB.value = item
                emitMessage("Added \"${item.label}\" to Compare Slot B")
            }
            else -> {
                _compareSlotB.value = item
                emitMessage("Replaced Slot B with \"${item.label}\"")
            }
        }
    }

    fun clearCompare() {
        _compareSlotA.value = null
        _compareSlotB.value = null
    }

    // --- Community Actions ---
    fun createPost(
        title: String,
        body: String,
        deviceName: String,
        brand: String,
        ramGb: Int,
        playstyle: Playstyle,
        numbers: SensitivityNumbers,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val res = repository.createCommunityPost(title, body, deviceName, brand, ramGb, playstyle, numbers)
            if (res.isSuccess) {
                emitMessage("Post published to Community")
                onDone()
            } else {
                emitMessage(res.exceptionOrNull()?.message ?: "Could not publish post")
            }
        }
    }

    fun toggleLike(post: CommunityPost) {
        val wasLiked = post.id in _likedPostIds.value
        // Optimistic UI feedback
        _likedPostIds.value = if (wasLiked) _likedPostIds.value - post.id else _likedPostIds.value + post.id
        viewModelScope.launch {
            val res = repository.toggleLike(post.id, wasLiked)
            if (res.isFailure) {
                _likedPostIds.value = if (wasLiked) _likedPostIds.value + post.id else _likedPostIds.value - post.id
                emitMessage("Could not update like")
            } else {
                val nowLiked = res.getOrDefault(!wasLiked)
                _likedPostIds.value = if (nowLiked) _likedPostIds.value + post.id else _likedPostIds.value - post.id
            }
        }
    }

    fun openComments(postId: String?) { _activeCommentPostId.value = postId }

    fun addComment(postId: String, text: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.addComment(postId, text)
            if (res.isSuccess) {
                onDone()
            } else {
                emitMessage(res.exceptionOrNull()?.message ?: "Could not post comment")
            }
        }
    }

    fun deleteComment(postId: String, commentId: String) {
        viewModelScope.launch {
            val res = repository.deleteComment(postId, commentId)
            if (res.isSuccess) emitMessage("Comment deleted")
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            val res = repository.deleteCommunityPost(postId)
            if (res.isSuccess) emitMessage("Post removed")
            else emitMessage(res.exceptionOrNull()?.message ?: "Could not remove post")
        }
    }

    fun updatePostAdmin(postId: String, title: String, body: String, numbers: SensitivityNumbers, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.updatePostSensitivity(postId, title, body, numbers)
            if (res.isSuccess) {
                emitMessage("Post updated")
                onDone()
            } else {
                emitMessage(res.exceptionOrNull()?.message ?: "Update failed")
            }
        }
    }

    // --- Submissions & Admin ---
    fun submitDevice(
        brand: String,
        model: String,
        ramGb: Int,
        refreshRateHz: Int,
        touchSamplingHz: Int,
        notes: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val res = repository.submitDeviceRequest(brand, model, ramGb, refreshRateHz, touchSamplingHz, notes)
            if (res.isSuccess) {
                emitMessage("Submitted for admin review")
                onDone()
            } else {
                emitMessage(res.exceptionOrNull()?.message ?: "Submission failed")
            }
        }
    }

    fun saveDeviceAdmin(device: DeviceSpec, existingId: String? = null, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val res = repository.upsertDevice(device, existingId)
            if (res.isSuccess) {
                emitMessage("Device saved to cloud catalog")
                onDone()
            } else {
                emitMessage(res.exceptionOrNull()?.message ?: "Could not save device")
            }
        }
    }

    fun deleteDeviceAdmin(deviceId: String) {
        viewModelScope.launch {
            val res = repository.deleteDevice(deviceId)
            if (res.isSuccess) emitMessage("Cloud device removed")
            else emitMessage(res.exceptionOrNull()?.message ?: "Could not remove device")
        }
    }

    fun reviewSubmission(submission: DeviceSubmission, approve: Boolean) {
        viewModelScope.launch {
            val res = repository.reviewSubmission(submission, approve)
            if (res.isSuccess) emitMessage(if (approve) "Approved & added to catalog" else "Submission rejected")
            else emitMessage(res.exceptionOrNull()?.message ?: "Action failed")
        }
    }

    fun updateAppContent(
        headline: String,
        announcement: String,
        featuredTip: String,
        creatorNote: String
    ) {
        viewModelScope.launch {
            val res = repository.updateAppContent(headline, announcement, featuredTip, creatorNote)
            if (res.isSuccess) emitMessage("App content published live")
            else emitMessage(res.exceptionOrNull()?.message ?: "Could not update content")
        }
    }

    fun notifyMessage(msg: String) = emitMessage(msg)

    private fun emitMessage(msg: String) {
        _events.tryEmit(msg)
    }

    private fun <T> Flow<T>.unwrapCatch(fallback: () -> T): Flow<T> = this.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        emit(fallback())
    }

    private fun unwrapToError(error: Throwable, fallback: String): UiState.Error {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        return UiState.Error(root.message ?: fallback)
    }
}
