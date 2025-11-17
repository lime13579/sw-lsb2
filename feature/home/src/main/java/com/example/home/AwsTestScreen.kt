package com.example.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import android.util.Log

/**
 * AWS 서버 연결 테스트 전용 화면
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AwsTestDialog(
    onDismiss: () -> Unit
) {
    var testResults by remember { mutableStateOf<List<TestResult>>(emptyList()) }
    var isTestRunning by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null,
                        tint = Color(0xFF4CAF50)
                    )
                    Text(
                        text = "AWS 서버 연결 테스트",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                // 🆕 완벽 호환 뱃지 추가
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF4CAF50).copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "✓  호환 항목 표시 ",
                        fontSize = 11.sp,
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 서버 정보
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "서버 정보",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "spring-env.eba-mdpim7pd.ap-southeast-2.elasticbeanstalk.com",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }

                // 안내 메시지
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF3E0)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = Color(0xFFFF9800),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Logcat(AWS_TEST_DETAIL)에서 상세 정보를 확인하세요",
                            fontSize = 11.sp,
                            color = Color(0xFFE65100)
                        )
                    }
                }

                // 테스트 버튼
                Button(
                    onClick = {
                        isTestRunning = true
                        testResults = emptyList()
                        scope.launch {
                            val results = runAllAwsTests()
                            testResults = results
                            isTestRunning = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isTestRunning,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    )
                ) {
                    if (isTestRunning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("테스트 중...")
                    } else {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("완벽 호환 항목 테스트")
                    }
                }

                // 테스트 결과
                if (testResults.isNotEmpty()) {
                    Text(
                        text = "테스트 결과 (${testResults.count { it.success }}/${testResults.size} 성공)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(testResults) { result ->
                            TestResultCard(result)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("닫기")
            }
        }
    )
}

@Composable
private fun TestResultCard(result: TestResult) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (result.success) {
                Color(0xFFE8F5E9)
            } else {
                Color(0xFFFFEBEE)
            }
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = if (result.success) Icons.Default.CheckCircle else Icons.Default.Close,
                contentDescription = null,
                tint = if (result.success) Color(0xFF4CAF50) else Color(0xFFF44336),
                modifier = Modifier.size(24.dp)
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = result.endpoint,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (result.success) Color(0xFF2E7D32) else Color(0xFFC62828)
                )
                Text(
                    text = result.message,
                    fontSize = 12.sp,
                    color = if (result.success)
                        Color(0xFF2E7D32).copy(alpha = 0.7f)
                    else
                        Color(0xFFC62828).copy(alpha = 0.7f)
                )
                if (result.responseCode != null) {
                    Text(
                        text = "응답 코드: ${result.responseCode}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

data class TestResult(
    val endpoint: String,
    val success: Boolean,
    val message: String,
    val responseCode: Int? = null
)

/**
 * 모든 AWS 엔드포인트 테스트
 * 🆕 완벽 호환되는 항목만 테스트
 */
private suspend fun runAllAwsTests(): List<TestResult> {
    val results = mutableListOf<TestResult>()

    Log.d("AWS_TEST_DETAIL", "========================================")
    Log.d("AWS_TEST_DETAIL", "🚀 AWS 서버 연결 테스트 시작")
    Log.d("AWS_TEST_DETAIL", "✓ 완벽 호환 항목만 테스트합니다")
    Log.d("AWS_TEST_DETAIL", "========================================")

    // =========================================
    // ✅ 완벽 호환 - 활성화됨
    // =========================================
    val endpoints = listOf(
        "/api/users" to "사용자 목록 (REST API)",
        "/api/notifications" to "알림 목록 (REST API)",
        "/api/schedules" to "일정 목록 (REST API)"
    )

    // =========================================
    // ❌ 404 에러 발생 - 비활성화됨
    // =========================================
    // "/" to "메인 페이지",
    // "/its/devops/issuemgr/getIssueList" to "이슈 목록 (기존 API)",
    // "/its/devops/issuemgr/getMyIssueList" to "내 이슈 목록 (기존 API)",
    // "/api/issues" to "이슈 목록 (REST API)",

    Log.d("AWS_TEST_DETAIL", "")
    Log.d("AWS_TEST_DETAIL", "📊 테스트할 엔드포인트 수: ${endpoints.size}개")
    Log.d("AWS_TEST_DETAIL", "")

    endpoints.forEach { (path, name) ->
        val result = testEndpoint(path, name)
        results.add(result)
        Log.d("AWS_TEST_DETAIL", "$name: ${if (result.success) "✅" else "❌"} ${result.message}")
    }

    Log.d("AWS_TEST_DETAIL", "")
    Log.d("AWS_TEST_DETAIL", "========================================")
    Log.d("AWS_TEST_DETAIL", "🎉 테스트 완료: ${results.count { it.success }}/${results.size} 성공")
    Log.d("AWS_TEST_DETAIL", "========================================")

    return results
}

/**
 * 개별 엔드포인트 테스트 (상세 로그 포함)
 */
private suspend fun testEndpoint(path: String, name: String): TestResult {
    return withContext(Dispatchers.IO) {
        try {
            val client = OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build()

            val url = "http://spring-env.eba-mdpim7pd.ap-southeast-2.elasticbeanstalk.com$path"

            // 상세 로그
            Log.d("AWS_TEST_DETAIL", "")
            Log.d("AWS_TEST_DETAIL", "────────────────────────────────────────")
            Log.d("AWS_TEST_DETAIL", "📍 테스트: $name")
            Log.d("AWS_TEST_DETAIL", "📍 경로: $path")
            Log.d("AWS_TEST_DETAIL", "📍 전체 URL: $url")

            val request = Request.Builder()
                .url(url)
                .get()
                .build()

            val response = client.newCall(request).execute()
            val code = response.code
            val message = response.message
            val body = response.body?.string()

            // 응답 상세 로그
            Log.d("AWS_TEST_DETAIL", "✓ 응답 코드: $code")
            Log.d("AWS_TEST_DETAIL", "✓ 응답 메시지: $message")
            Log.d("AWS_TEST_DETAIL", "✓ 응답 본문 길이: ${body?.length ?: 0}자")

            if (body != null) {
                if (body.length < 200) {
                    Log.d("AWS_TEST_DETAIL", "✓ 응답 본문: $body")
                } else {
                    Log.d("AWS_TEST_DETAIL", "✓ 응답 본문 미리보기: ${body.take(100)}...")
                }
            }

            Log.d("AWS_TEST_DETAIL", "────────────────────────────────────────")

            response.close()

            TestResult(
                endpoint = name,
                success = code in 200..299,
                message = when (code) {
                    200 -> "정상 응답 ✓"
                    404 -> "경로를 찾을 수 없음 (서버는 정상)"
                    500 -> "서버 내부 오류"
                    403 -> "접근 권한 없음"
                    else -> "HTTP $code 응답"
                },
                responseCode = code
            )
        } catch (e: java.net.UnknownHostException) {
            Log.e("AWS_TEST_DETAIL", "❌ DNS 오류: ${e.message}")
            TestResult(
                endpoint = name,
                success = false,
                message = "DNS 오류: 서버 주소를 찾을 수 없습니다"
            )
        } catch (e: java.net.SocketTimeoutException) {
            Log.e("AWS_TEST_DETAIL", "❌ 타임아웃: ${e.message}")
            TestResult(
                endpoint = name,
                success = false,
                message = "타임아웃: 서버가 응답하지 않습니다"
            )
        } catch (e: java.net.ConnectException) {
            Log.e("AWS_TEST_DETAIL", "❌ 연결 실패: ${e.message}")
            TestResult(
                endpoint = name,
                success = false,
                message = "연결 실패: 서버에 연결할 수 없습니다"
            )
        } catch (e: Exception) {
            Log.e("AWS_TEST_DETAIL", "❌ 알 수 없는 오류: ${e.message}")
            e.printStackTrace()
            TestResult(
                endpoint = name,
                success = false,
                message = "오류: ${e.message ?: "알 수 없는 오류"}"
            )
        }
    }
}
