package com.example.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.usecase.home.GetDashboardDataUseCase
import com.example.domain.usecase.issue.GetIssueListUseCase
import com.example.domain.usecase.unified.GetUnifiedItemsUseCase
import com.example.domain.usecase.calendar.GoogleCalendarUseCases
import com.example.domain.model.issue.IssueFilter
import com.example.domain.model.issue.IssueSortType
import com.example.domain.model.unified.ItemSource
import com.example.data.local.CompletedIssuesManager
import com.example.domain.usecase.auth.CheckLoginStatusUseCase
import com.example.domain.usecase.auth.LogoutUseCase
import com.example.domain.usecase.auth.SaveTokenUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getDashboardDataUseCase: GetDashboardDataUseCase,
    private val getIssueListUseCase: GetIssueListUseCase,
    private val getUnifiedItemsUseCase: GetUnifiedItemsUseCase,
    private val completedIssuesManager: CompletedIssuesManager,
    private val googleCalendarUseCases: GoogleCalendarUseCases,
    private val checkLoginStatusUseCase: CheckLoginStatusUseCase,
    private val saveTokenUseCase: SaveTokenUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state = _state.asStateFlow()

    private val _effect = Channel<HomeEffect>(Channel.UNLIMITED)
    val effect = _effect.receiveAsFlow()

    init {
        handleIntent(HomeIntent.LoadDashboard)
        checkLoginStatus()
    }

    fun handleIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.LoadDashboard -> loadDashboard()
            is HomeIntent.RefreshDashboard -> refreshDashboard()
            is HomeIntent.SelectProject -> selectProject(intent.project)
            is HomeIntent.NavigateToTaskDetail -> {
                sendEffect(HomeEffect.NavigateToTaskList)
            }
            is HomeIntent.NavigateToStatusDetail -> {
                sendEffect(HomeEffect.NavigateToStatusChart)
            }
            is HomeIntent.NavigateToTypeDetail -> {
                sendEffect(HomeEffect.NavigateToTypeChart)
            }
            is HomeIntent.OpenDrawer -> {
                _state.update { it.copy(isDrawerOpen = true) }
            }
            is HomeIntent.CloseDrawer -> {
                _state.update { it.copy(isDrawerOpen = false) }
            }
            is HomeIntent.OpenRecentIssuesSheet -> {
                _state.update { it.copy(isRecentIssuesSheetOpen = true) }
                handleIntent(HomeIntent.LoadRecentIssues)
            }
            is HomeIntent.CloseRecentIssuesSheet -> {
                _state.update { it.copy(isRecentIssuesSheetOpen = false) }
            }
            is HomeIntent.LoadRecentIssues -> loadRecentIssues()
            is HomeIntent.OpenUnifiedSheet -> {
                _state.update { it.copy(isUnifiedSheetOpen = true) }
                handleIntent(HomeIntent.LoadUnifiedItems)
            }
            is HomeIntent.CloseUnifiedSheet -> {
                _state.update { it.copy(isUnifiedSheetOpen = false) }
            }
            is HomeIntent.LoadUnifiedItems -> loadUnifiedItems()
            is HomeIntent.ToggleSource -> toggleSource(intent.source)

            // 상태 변경 관련
            is HomeIntent.SelectIssueForStatusChange -> {
                _state.update {
                    it.copy(
                        selectedIssue = intent.issue,
                        showStatusChangeDialog = true
                    )
                }
            }
            is HomeIntent.CancelStatusChange -> {
                _state.update {
                    it.copy(
                        selectedIssue = null,
                        showStatusChangeDialog = false
                    )
                }
            }
            is HomeIntent.UpdateIssueStatus -> {
                updateIssueStatus(intent.issue, intent.newStatusCode)
            }
            is HomeIntent.ConfirmCompleteIssue -> {
                _state.update {
                    it.copy(
                        selectedIssue = intent.issue,
                        showStatusChangeDialog = false,
                        showCompleteConfirmDialog = true
                    )
                }
            }
            is HomeIntent.CancelCompleteIssue -> {
                _state.update {
                    it.copy(
                        selectedIssue = null,
                        showCompleteConfirmDialog = false
                    )
                }
            }
            is HomeIntent.CompleteIssue -> {
                completeIssue(intent.issue)
            }

            // ⭐ 구글 OAuth 관련
            is HomeIntent.StartGoogleOAuth -> startGoogleOAuth()
            is HomeIntent.CompleteGoogleOAuth -> completeGoogleOAuth(intent.token)
            is HomeIntent.Logout -> logout()

            // ⭐ 구글 캘린더 관련
            is HomeIntent.OpenGoogleCalendarSheet -> {
                _state.update { it.copy(isGoogleCalendarSheetOpen = true) }
                handleIntent(HomeIntent.LoadGoogleCalendarEvents)
            }
            is HomeIntent.CloseGoogleCalendarSheet -> {
                _state.update { it.copy(isGoogleCalendarSheetOpen = false) }
            }
            is HomeIntent.LoadGoogleCalendarEvents -> loadGoogleCalendarEvents()
            is HomeIntent.RefreshGoogleCalendarEvents -> refreshGoogleCalendarEvents()
        }
    }

    private fun selectProject(project: com.example.domain.model.home.Project) {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    dashboardData = it.dashboardData.copy(selectedProject = project),
                    isDrawerOpen = false
                )
            }
            loadDashboardWithSelectedProject(project)
        }
    }

    private fun loadDashboard() {
        loadDashboardWithSelectedProject(_state.value.dashboardData.selectedProject)
    }

    private fun loadDashboardWithSelectedProject(selectedProject: com.example.domain.model.home.Project?) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            getDashboardDataUseCase(selectedProject)
                .catch { throwable ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = throwable.message ?: "알 수 없는 오류가 발생했습니다."
                        )
                    }
                    sendEffect(HomeEffect.ShowError(throwable.message ?: "오류가 발생했습니다."))
                }
                .collect { dashboardData ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            dashboardData = dashboardData.copy(selectedProject = selectedProject),
                            error = null
                        )
                    }
                }
        }
    }

    private fun loadRecentIssues() {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingRecentIssues = true) }

            val selectedProject = _state.value.dashboardData.selectedProject
            if (selectedProject == null) {
                _state.update {
                    it.copy(
                        isLoadingRecentIssues = false,
                        recentIssues = emptyList()
                    )
                }
                return@launch
            }

            try {
                val filter = IssueFilter(projectId = selectedProject.projectNo)
                getIssueListUseCase(filter, IssueSortType.CREATED_DATE)
                    .catch { throwable ->
                        _state.update {
                            it.copy(
                                isLoadingRecentIssues = false,
                                recentIssues = emptyList()
                            )
                        }
                    }
                    .collect { issues ->
                        val twoWeeksAgo = Calendar.getInstance().apply {
                            add(Calendar.DAY_OF_YEAR, -14)
                        }.time

                        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        val filteredIssues = issues.filter { issue ->
                            try {
                                val issueDate = dateFormat.parse(issue.createdDate.take(10))
                                val isRecent = issueDate != null && issueDate.after(twoWeeksAgo)
                                val isNotCompleted = !completedIssuesManager.isCompleted(issue.id)
                                isRecent && isNotCompleted
                            } catch (e: Exception) {
                                false
                            }
                        }

                        _state.update {
                            it.copy(
                                isLoadingRecentIssues = false,
                                recentIssues = filteredIssues
                            )
                        }
                    }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoadingRecentIssues = false,
                        recentIssues = emptyList()
                    )
                }
            }
        }
    }

    private fun loadUnifiedItems() {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingUnifiedItems = true) }

            try {
                val endDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val startDate = Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_YEAR, -14)
                }.time.let { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(it) }

                getUnifiedItemsUseCase(
                    startDate = startDate,
                    endDate = endDate,
                    sources = _state.value.selectedSources
                )
                    .catch { throwable ->
                        _state.update {
                            it.copy(
                                isLoadingUnifiedItems = false,
                                unifiedItems = emptyList()
                            )
                        }
                    }
                    .collect { items ->
                        _state.update {
                            it.copy(
                                isLoadingUnifiedItems = false,
                                unifiedItems = items
                            )
                        }
                    }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoadingUnifiedItems = false,
                        unifiedItems = emptyList()
                    )
                }
            }
        }
    }

    private fun toggleSource(source: ItemSource) {
        val currentSources = _state.value.selectedSources.toMutableList()
        if (source in currentSources) {
            currentSources.remove(source)
        } else {
            currentSources.add(source)
        }
        _state.update { it.copy(selectedSources = currentSources) }
        loadUnifiedItems()
    }

    private fun updateIssueStatus(issue: com.example.domain.model.issue.Issue, newStatusCode: String) {
        viewModelScope.launch {
            val newStatus = mapStatusCode(newStatusCode)
            val updatedIssue = issue.copy(status = newStatus)

            val updatedIssues = _state.value.recentIssues.map { currentIssue ->
                if (currentIssue.id == issue.id) {
                    updatedIssue
                } else {
                    currentIssue
                }
            }

            _state.update {
                it.copy(
                    recentIssues = updatedIssues,
                    showStatusChangeDialog = false,
                    selectedIssue = null
                )
            }

            sendEffect(HomeEffect.ShowStatusUpdateSuccess("상태가 변경되었습니다"))
        }
    }

    private fun completeIssue(issue: com.example.domain.model.issue.Issue) {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    showCompleteConfirmDialog = false,
                    selectedIssue = null
                )
            }

            completedIssuesManager.addCompletedIssue(issue.id)

            val updatedIssues = _state.value.recentIssues.filter { it.id != issue.id }
            _state.update {
                it.copy(recentIssues = updatedIssues)
            }

            sendEffect(HomeEffect.ShowStatusUpdateSuccess("이슈가 완료되었습니다"))
        }
    }

    private fun mapStatusCode(code: String): com.example.domain.model.issue.IssueStatus {
        return when (code) {
            "REGISTERED" -> com.example.domain.model.issue.IssueStatus.REGISTERED
            "IN_PROGRESS" -> com.example.domain.model.issue.IssueStatus.IN_PROGRESS
            "RESOLVED" -> com.example.domain.model.issue.IssueStatus.RESOLVED
            "CLOSED" -> com.example.domain.model.issue.IssueStatus.CLOSED
            else -> com.example.domain.model.issue.IssueStatus.REGISTERED
        }
    }

    private fun refreshDashboard() {
        loadDashboard()
        sendEffect(HomeEffect.ShowRefreshComplete)
    }

    private fun sendEffect(effect: HomeEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }

    // ⭐ 로그인 상태 확인 (앱 시작 시)
    private fun checkLoginStatus() {
        viewModelScope.launch {
            Log.d("GoogleCalendar", "Checking login status...")

            checkLoginStatusUseCase().fold(
                onSuccess = { userInfo ->
                    _state.update {
                        it.copy(
                            isLoggedIn = userInfo != null,
                            userInfo = userInfo,
                            isGoogleAuthenticated = userInfo != null
                        )
                    }

                    if (userInfo != null) {
                        Log.d("GoogleCalendar", "User logged in: ${userInfo.email}")
                    } else {
                        Log.d("GoogleCalendar", "User not logged in")
                    }
                },
                onFailure = { error ->
                    Log.e("GoogleCalendar", "Login check failed: ${error.message}")
                    _state.update {
                        it.copy(
                            isLoggedIn = false,
                            userInfo = null,
                            isGoogleAuthenticated = false
                        )
                    }
                }
            )
        }
    }

    // ⭐ 구글 OAuth 시작 (브라우저로 이동)
    private fun startGoogleOAuth() {
        Log.d("GoogleCalendar", "Starting OAuth flow...")

        val userId = _state.value.userInfo?.userId ?: 5L
        val oauthUrl = "https://spring-env.eba-mdpim7pd.ap-southeast-2.elasticbeanstalk.com/oauth2/authorization/google?userId=$userId"

        sendEffect(HomeEffect.OpenBrowser(oauthUrl))
    }

    // ⭐ Deep Link로부터 JWT 토큰 수신 완료
    private fun completeGoogleOAuth(token: String) {
        viewModelScope.launch {
            Log.d("GoogleCalendar", "Completing OAuth with token...")

            saveTokenUseCase(token)
            checkLoginStatus()

            sendEffect(HomeEffect.ShowMessage("구글 계정 연동 완료!"))
            loadGoogleCalendarEvents()
        }
    }

    // ⭐ 로그아웃
    private fun logout() {
        viewModelScope.launch {
            val userId = _state.value.userInfo?.userId
            if (userId != null) {
                logoutUseCase(userId).fold(
                    onSuccess = { message ->
                        _state.update {
                            it.copy(
                                isLoggedIn = false,
                                userInfo = null,
                                isGoogleAuthenticated = false,
                                googleCalendarEvents = emptyList()
                            )
                        }
                        sendEffect(HomeEffect.ShowMessage(message))
                    },
                    onFailure = { error ->
                        _state.update {
                            it.copy(
                                isLoggedIn = false,
                                userInfo = null,
                                isGoogleAuthenticated = false,
                                googleCalendarEvents = emptyList()
                            )
                        }
                        sendEffect(HomeEffect.ShowError(error.message ?: "로그아웃 실패"))
                    }
                )
            }
        }
    }

    // ⭐ 구글 캘린더 이벤트 로드
    private fun loadGoogleCalendarEvents() {
        viewModelScope.launch {
            try {
                _state.update { it.copy(isLoadingGoogleCalendar = true, googleCalendarError = null) }

                val userInfoResult = googleCalendarUseCases.getGoogleUserInfo()

                userInfoResult.fold(
                    onSuccess = { userInfo ->
                        _state.update { it.copy(isGoogleAuthenticated = userInfo.isAuthenticated) }

                        if (!userInfo.isAuthenticated) {
                            _state.update {
                                it.copy(
                                    isLoadingGoogleCalendar = false,
                                    googleCalendarError = "구글 계정 연동이 필요합니다"
                                )
                            }
                            sendEffect(HomeEffect.ShowGoogleCalendarError("구글 계정 연동이 필요합니다"))
                            return@launch
                        }

                        val eventsResult = googleCalendarUseCases.getUpcomingGoogleEvents()

                        eventsResult.fold(
                            onSuccess = { events ->
                                _state.update {
                                    it.copy(
                                        googleCalendarEvents = events,
                                        isLoadingGoogleCalendar = false
                                    )
                                }
                                sendEffect(HomeEffect.ShowGoogleCalendarLoadComplete)
                            },
                            onFailure = { error ->
                                _state.update {
                                    it.copy(
                                        isLoadingGoogleCalendar = false,
                                        googleCalendarError = error.message
                                    )
                                }
                                sendEffect(HomeEffect.ShowGoogleCalendarError(
                                    error.message ?: "캘린더 이벤트를 불러오는데 실패했습니다"
                                ))
                            }
                        )
                    },
                    onFailure = { error ->
                        _state.update {
                            it.copy(
                                isLoadingGoogleCalendar = false,
                                googleCalendarError = error.message
                            )
                        }
                        sendEffect(HomeEffect.ShowGoogleCalendarError(
                            error.message ?: "사용자 정보를 확인하는데 실패했습니다"
                        ))
                    }
                )
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoadingGoogleCalendar = false,
                        googleCalendarError = e.message
                    )
                }
                sendEffect(HomeEffect.ShowGoogleCalendarError(
                    e.message ?: "오류가 발생했습니다"
                ))
            }
        }
    }

    // ⭐ 구글 캘린더 이벤트 새로고침
    private fun refreshGoogleCalendarEvents() {
        loadGoogleCalendarEvents()
    }

    fun testAWSConnectionSimple() {
        viewModelScope.launch {
            Log.d("AWS_TEST", "========================================")
            Log.d("AWS_TEST", "간단 테스트 시작")

            try {
                withContext(Dispatchers.IO) {
                    Log.d("AWS_TEST", "IO 스레드 진입")

                    val client = OkHttpClient.Builder()
                        .connectTimeout(15, TimeUnit.SECONDS)
                        .readTimeout(15, TimeUnit.SECONDS)
                        .build()

                    Log.d("AWS_TEST", "OkHttpClient 생성 완료")

                    val url = "http://spring-env.eba-mdpim7pd.ap-southeast-2.elasticbeanstalk.com/"
                    Log.d("AWS_TEST", "접속 시도: $url")

                    val request = Request.Builder()
                        .url(url)
                        .get()
                        .build()

                    Log.d("AWS_TEST", "Request 생성 완료")

                    val response = client.newCall(request).execute()

                    Log.d("AWS_TEST", "========================================")
                    Log.d("AWS_TEST", "✅ 응답 받음!")
                    Log.d("AWS_TEST", "응답 코드: ${response.code}")
                    Log.d("AWS_TEST", "응답 메시지: ${response.message}")
                    Log.d("AWS_TEST", "========================================")

                    response.close()
                }
            } catch (e: Exception) {
                Log.e("AWS_TEST", "========================================")
                Log.e("AWS_TEST", "❌ 에러 발생!")
                Log.e("AWS_TEST", "에러 타입: ${e.javaClass.simpleName}")
                Log.e("AWS_TEST", "에러 메시지: ${e.message}")
                Log.e("AWS_TEST", "========================================")
                e.printStackTrace()
            }
        }
    }
}