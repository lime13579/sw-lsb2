package com.example.home

import com.example.domain.base.UiIntent
import com.example.domain.base.UiState
import com.example.domain.base.UiEffect
import com.example.domain.model.home.DashboardData
import com.example.domain.model.issue.Issue
import com.example.domain.model.unified.UnifiedItem
import com.example.domain.model.unified.ItemSource
import com.example.domain.model.calendar.GoogleCalendarEvent
import com.example.domain.model.auth.UserInfo

sealed class HomeIntent : UiIntent {
    object LoadDashboard : HomeIntent()
    object RefreshDashboard : HomeIntent()
    object NavigateToTaskDetail : HomeIntent()
    object NavigateToStatusDetail : HomeIntent()
    object NavigateToTypeDetail : HomeIntent()
    data class SelectProject(val project: com.example.domain.model.home.Project) : HomeIntent()

    object OpenDrawer : HomeIntent()
    object CloseDrawer : HomeIntent()

    object OpenRecentIssuesSheet : HomeIntent()
    object CloseRecentIssuesSheet : HomeIntent()
    object LoadRecentIssues : HomeIntent()

    object OpenUnifiedSheet : HomeIntent()
    object CloseUnifiedSheet : HomeIntent()
    object LoadUnifiedItems : HomeIntent()
    data class ToggleSource(val source: ItemSource) : HomeIntent()

    // 🆕 이슈 상태 관리
    data class SelectIssueForStatusChange(val issue: Issue) : HomeIntent()
    object CancelStatusChange : HomeIntent()
    data class UpdateIssueStatus(val issue: Issue, val newStatusCode: String) : HomeIntent()
    data class ConfirmCompleteIssue(val issue: Issue) : HomeIntent()
    object CancelCompleteIssue : HomeIntent()
    data class CompleteIssue(val issue: Issue) : HomeIntent()

    // ⭐ 구글 캘린더 관리
    object OpenGoogleCalendarSheet : HomeIntent()
    object CloseGoogleCalendarSheet : HomeIntent()
    object LoadGoogleCalendarEvents : HomeIntent()
    object RefreshGoogleCalendarEvents : HomeIntent()

    // 🔐 구글 OAuth 관리 (토큰 방식)
    object StartGoogleOAuth : HomeIntent()  // 구글 로그인 시작
    data class CompleteGoogleOAuth(val token: String) : HomeIntent()  // Deep Link로부터 토큰 수신
    object Logout : HomeIntent()  // 로그아웃
}

data class HomeState(
    val isLoading: Boolean = false,
    val dashboardData: DashboardData = DashboardData(),
    val error: String? = null,

    val isDrawerOpen: Boolean = false,

    val isRecentIssuesSheetOpen: Boolean = false,
    val recentIssues: List<Issue> = emptyList(),
    val isLoadingRecentIssues: Boolean = false,

    val isUnifiedSheetOpen: Boolean = false,
    val unifiedItems: List<UnifiedItem> = emptyList(),
    val isLoadingUnifiedItems: Boolean = false,
    val selectedSources: List<ItemSource> = ItemSource.values().toList(),

    // 🆕 상태 변경 관련
    val selectedIssue: Issue? = null,
    val showStatusChangeDialog: Boolean = false,
    val showCompleteConfirmDialog: Boolean = false,
    val isUpdatingStatus: Boolean = false,

    // ⭐ 구글 캘린더 관련
    val isGoogleCalendarSheetOpen: Boolean = false,
    val googleCalendarEvents: List<GoogleCalendarEvent> = emptyList(),
    val isLoadingGoogleCalendar: Boolean = false,
    val googleCalendarError: String? = null,
    val isGoogleAuthenticated: Boolean = false,

    // 🔐 로그인 상태
    val isLoggedIn: Boolean = false,
    val userInfo: UserInfo? = null
) : UiState

sealed class HomeEffect : UiEffect {
    object NavigateToTaskList : HomeEffect()
    object NavigateToStatusChart : HomeEffect()
    object NavigateToTypeChart : HomeEffect()
    data class ShowError(val message: String) : HomeEffect()
    object ShowRefreshComplete : HomeEffect()
    data class ShowStatusUpdateSuccess(val message: String) : HomeEffect()
    data class ShowGoogleCalendarError(val message: String) : HomeEffect()
    object ShowGoogleCalendarLoadComplete : HomeEffect()

    // 🔐 OAuth 관련
    data class OpenBrowser(val url: String) : HomeEffect()  // 브라우저 열기
    data class ShowMessage(val message: String) : HomeEffect()  // 일반 메시지
}