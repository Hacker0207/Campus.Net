package com.example.campusnet.ui.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.campusnet.data.ApprovalStatus
import com.example.campusnet.data.AuthRepository
import com.example.campusnet.data.CampusUser
import com.example.campusnet.data.Note
import com.example.campusnet.data.NoteStatus
import com.example.campusnet.data.NotesRepository
import com.example.campusnet.data.ProblemsRepository
import com.example.campusnet.data.UserRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import androidx.compose.material3.SnackbarHostState

class AppViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val notesRepository: NotesRepository,
    private val problemsRepository: ProblemsRepository
) : ViewModel() {

    val authState: StateFlow<com.google.firebase.auth.FirebaseUser?> = authRepository.currentUserFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), authRepository.currentUser)

    val currentUser: StateFlow<CampusUser?> = authState
        .flatMapLatest { user ->
            if (user != null) userRepository.userFlow(user.uid)
            else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val pendingUsers: StateFlow<List<CampusUser>> = userRepository.pendingUsersFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val approvedNotes: StateFlow<List<Note>> = notesRepository.approvedNotesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingNotes: StateFlow<List<Note>> = notesRepository.pendingNotesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myProblems: StateFlow<List<com.example.campusnet.data.Problem>> = authState
        .flatMapLatest { user ->
            if (user != null) problemsRepository.problemsByUserFlow(user.uid)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val snackbarHostState = SnackbarHostState()

    fun approveUser(user: CampusUser) {
        viewModelScope.launch {
            userRepository.setApprovalStatus(user.uid, ApprovalStatus.APPROVED)
                .onSuccess { snackbarHostState.showSnackbar("User approved") }
                .onFailure { snackbarHostState.showSnackbar(it.message ?: "Failed") }
        }
    }

    fun rejectUser(user: CampusUser) {
        viewModelScope.launch {
            userRepository.setApprovalStatus(user.uid, ApprovalStatus.REJECTED)
                .onSuccess { snackbarHostState.showSnackbar("User rejected") }
                .onFailure { snackbarHostState.showSnackbar(it.message ?: "Failed") }
        }
    }

    fun acceptNote(note: Note) {
        viewModelScope.launch {
            val uid = authRepository.currentUser?.uid
            notesRepository.setNoteStatus(note.id, NoteStatus.APPROVED, uid)
                .onSuccess { snackbarHostState.showSnackbar("Note approved") }
                .onFailure { snackbarHostState.showSnackbar(it.message ?: "Failed") }
        }
    }

    fun rejectNote(note: Note) {
        viewModelScope.launch {
            val uid = authRepository.currentUser?.uid
            notesRepository.setNoteStatus(note.id, NoteStatus.REJECTED, uid)
                .onSuccess { snackbarHostState.showSnackbar("Note rejected") }
                .onFailure { snackbarHostState.showSnackbar(it.message ?: "Failed") }
        }
    }
}

class AppViewModelFactory(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val notesRepository: NotesRepository,
    private val problemsRepository: ProblemsRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass != AppViewModel::class.java) throw IllegalArgumentException("Unknown ViewModel")
        return AppViewModel(authRepository, userRepository, notesRepository, problemsRepository) as T
    }
}
