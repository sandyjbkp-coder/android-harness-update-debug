package com.aistudio.knowledgebase.vkrxpm.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aistudio.knowledgebase.vkrxpm.data.model.SampleResponse
import com.aistudio.knowledgebase.vkrxpm.viewmodel.MainViewModel
import com.aistudio.knowledgebase.vkrxpm.viewmodel.UiState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues

/**
 * Main screen composable showing sample data fetch functionality.
 */
@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Sample API Demo",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            when (val state = uiState) {
                is UiState.Idle -> {
                    Button(onClick = { viewModel.fetchSampleData() }) {
                        Text("Fetch Sample Data", fontSize = 16.sp)
                    }
                }
                is UiState.Loading -> {
                    CircularProgressIndicator()
                    Text("Loading...", fontSize = 16.sp)
                }
                is UiState.Success -> {
                    SampleDataCard(data = state.data)
                    Button(onClick = { viewModel.reset() }) {
                        Text("Fetch Again", fontSize = 16.sp)
                    }
                }
                is UiState.Error -> {
                    ErrorCard(
                        message = state.message,
                        isRetryable = state.isRetryable,
                        onRetry = { viewModel.fetchSampleData() }
                    )
                }
            }

            // Secondary button for testing alternate endpoint
            Button(
                onClick = { viewModel.fetchSampleDataAlt() },
                modifier = Modifier.padding(top = 16.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Text("Fetch Alternate Data", fontSize = 16.sp)
            }
        }
    }
}

/**
 * Card displaying the fetched sample data.
 */
@Composable
fun SampleDataCard(data: SampleResponse) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = "User ID: ${data.userId}", fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text(text = "Post ID: ${data.id}", fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text(text = "Title: ${data.title}", fontSize = 16.sp)
            Text(text = "Body: ${data.body}", fontSize = 14.sp)
        }
    }
}

/**
 * Card displaying an error with retry option.
 */
@Composable
fun ErrorCard(message: String, isRetryable: Boolean, onRetry: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = androidx.compose.material3.MaterialTheme.colorScheme.errorContainer
        )
    ) {
        androidx.compose.foundation.layout.Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Error",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onErrorContainer
            )
            Text(
                text = message,
                fontSize = 14.sp,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onErrorContainer,
                textAlign = TextAlign.Center
            )
            if (isRetryable) {
                Button(onClick = onRetry) {
                    Text("Retry", fontSize = 16.sp)
                }
            } else {
                Button(onClick = onRetry, colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHighest
                )) {
                    Text("Try Again", fontSize = 16.sp)
                }
            }
        }
    }
}
