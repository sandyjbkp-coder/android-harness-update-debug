package com.aistudio.knowledgebase.vkrxpm.viewmodel

import com.aistudio.knowledgebase.vkrxpm.data.model.SampleResponse
import com.aistudio.knowledgebase.vkrxpm.data.repository.SampleRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.TestCoroutineDispatcher
import kotlinx.coroutines.test.runBlockingTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.when
import app.cash.turbine.test
import kotlinx.coroutines.launch

/**
 * Unit tests for MainViewModel.
 * Tests cover:
 * - Initial state is Idle
 * - Loading state when fetching
 * - Success state with data
 * - Error state with user-friendly messages
 * - Retryable flag in error state
 * - Reset functionality
 */
@ExperimentalCoroutinesApi
class MainViewModelTest {

    private val testDispatcher = TestCoroutineDispatcher()
    private lateinit var mockRepository: SampleRepository
    private lateinit var viewModel: MainViewModel

    @Before
    fun setup() {
        mockRepository = mock(SampleRepository::class.java)
        viewModel = MainViewModel(repository = mockRepository)
    }

    @Test
    fun `initial state is Idle`() = runBlockingTest {
        val state = viewModel.uiState.first()
        assertTrue("Initial state should be Idle", state is UiState.Idle)
    }

    @Test
    fun `fetchSampleData emits Loading then Success`() = runBlockingTest {
        val sampleData = SampleResponse(userId = 1, id = 1, title = "Test Title", body = "Test Body")
        val successFlow = flowOf(SampleRepository.Result.Success(sampleData))
        when(mockRepository.getSampleData()).thenReturn(successFlow)

        viewModel.fetchSampleData()

        // Collect states
        viewModel.uiState.test(testDispatcher) {
            // First should be Loading
            awaitItem() { it is UiState.Loading }
            // Then Success
            val successState = awaitItem() { it is UiState.Success }
            assertTrue(successState is UiState.Success)
            val success = successState as UiState.Success
            assertEquals(sampleData, success.data)
        }

        verify(mockRepository).getSampleData()
    }

    @Test
    fun `fetchSampleData emits Loading then Error with user-friendly message`() = runBlockingTest {
        val errorFlow = flowOf(SampleRepository.Result.Error(Exception("Network error")))
        when(mockRepository.getSampleData()).thenReturn(errorFlow)

        viewModel.fetchSampleData()

        viewModel.uiState.test(testDispatcher) {
            // First should be Loading
            awaitItem() { it is UiState.Loading }
            // Then Error
            val errorState = awaitItem() { it is UiState.Error }
            assertTrue(errorState is UiState.Error)
            val error = errorState as UiState.Error
            assertTrue(error.message.isNotEmpty())
            assertTrue("Error should be retryable for network errors", error.isRetryable)
        }

        verify(mockRepository).getSampleData()
    }

    @Test
    fun `fetchSampleData emits Error with non-retryable flag for 401`() = runBlockingTest {
        val errorFlow = flowOf(SampleRepository.Result.Error(
            com.aistudio.knowledgebase.vkrxpm.data.repository.ApiException(401, "Unauthorized")
        ))
        when(mockRepository.getSampleData()).thenReturn(errorFlow)

        viewModel.fetchSampleData()

        viewModel.uiState.test(testDispatcher) {
            awaitItem() { it is UiState.Loading }
            val errorState = awaitItem() { it is UiState.Error }
            val error = errorState as UiState.Error
            assertFalse("401 should not be retryable", error.isRetryable)
        }

        verify(mockRepository).getSampleData()
    }

    @Test
    fun `fetchSampleData emits Error with non-retryable flag for 404`() = runBlockingTest {
        val errorFlow = flowOf(SampleRepository.Result.Error(
            com.aistudio.knowledgebase.vkrxpm.data.repository.ApiException(404, "Not Found")
        ))
        when(mockRepository.getSampleData()).thenReturn(errorFlow)

        viewModel.fetchSampleData()

        viewModel.uiState.test(testDispatcher) {
            awaitItem() { it is UiState.Loading }
            val errorState = awaitItem() { it is UiState.Error }
            val error = errorState as UiState.Error
            assertFalse("404 should not be retryable", error.isRetryable)
        }

        verify(mockRepository).getSampleData()
    }

    @Test
    fun `fetchSampleData emits Error with retryable flag for 429`() = runBlockingTest {
        val errorFlow = flowOf(SampleRepository.Result.Error(
            com.aistudio.knowledgebase.vkrxpm.data.repository.ApiException(429, "Too Many Requests")
        ))
        when(mockRepository.getSampleData()).thenReturn(errorFlow)

        viewModel.fetchSampleData()

        viewModel.uiState.test(testDispatcher) {
            awaitItem() { it is UiState.Loading }
            val errorState = awaitItem() { it is UiState.Error }
            val error = errorState as UiState.Error
            assertTrue("429 should be retryable", error.isRetryable)
        }

        verify(mockRepository).getSampleData()
    }

    @Test
    fun `fetchSampleData emits Error with retryable flag for 500`() = runBlockingTest {
        val errorFlow = flowOf(SampleRepository.Result.Error(
            com.aistudio.knowledgebase.vkrxpm.data.repository.ApiException(500, "Internal Server Error")
        ))
        when(mockRepository.getSampleData()).thenReturn(errorFlow)

        viewModel.fetchSampleData()

        viewModel.uiState.test(testDispatcher) {
            awaitItem() { it is UiState.Loading }
            val errorState = awaitItem() { it is UiState.Error }
            val error = errorState as UiState.Error
            assertTrue("500 should be retryable", error.isRetryable)
        }

        verify(mockRepository).getSampleData()
    }

    @Test
    fun `fetchSampleDataAlt emits Loading then Success`() = runBlockingTest {
        val sampleData = SampleResponse(userId = 2, id = 2, title = "Alt Title", body = "Alt Body")
        val successFlow = flowOf(SampleRepository.Result.Success(sampleData))
        when(mockRepository.getSampleDataAlt()).thenReturn(successFlow)

        viewModel.fetchSampleDataAlt()

        viewModel.uiState.test(testDispatcher) {
            awaitItem() { it is UiState.Loading }
            val successState = awaitItem() { it is UiState.Success }
            assertTrue(successState is UiState.Success)
            val success = successState as UiState.Success
            assertEquals(sampleData, success.data)
        }

        verify(mockRepository).getSampleDataAlt()
    }

    @Test
    fun `reset returns state to Idle`() = runBlockingTest {
        val sampleData = SampleResponse(userId = 1, id = 1, title = "Test", body = "Body")
        val successFlow = flowOf(SampleRepository.Result.Success(sampleData))
        when(mockRepository.getSampleData()).thenReturn(successFlow)

        viewModel.fetchSampleData()

        viewModel.uiState.test(testDispatcher) {
            awaitItem() { it is UiState.Loading }
            awaitItem() { it is UiState.Success }
        }

        viewModel.reset()

        viewModel.uiState.test(testDispatcher) {
            val state = awaitItem() { it is UiState.Idle }
            assertTrue(state is UiState.Idle)
        }
    }

    @Test
    fun `multiple fetches update state correctly`() = runBlockingTest {
        val data1 = SampleResponse(userId = 1, id = 1, title = "First", body = "Body 1")
        val data2 = SampleResponse(userId = 2, id = 2, title = "Second", body = "Body 2")

        var callCount = 0
        when(mockRepository.getSampleData()).thenAnswer {
            callCount++
            if (callCount == 1) {
                flowOf(SampleRepository.Result.Success(data1))
            } else {
                flowOf(SampleRepository.Result.Success(data2))
            }
        }

        // First fetch
        viewModel.fetchSampleData()
        viewModel.uiState.test(testDispatcher) {
            awaitItem() { it is UiState.Loading }
            val s1 = awaitItem() { it is UiState.Success }
            assertEquals(data1, (s1 as UiState.Success).data)
        }

        // Second fetch
        viewModel.fetchSampleData()
        viewModel.uiState.test(testDispatcher) {
            awaitItem() { it is UiState.Loading }
            val s2 = awaitItem() { it is UiState.Success }
            assertEquals(data2, (s2 as UiState.Success).data)
        }

        assertEquals(2, callCount)
    }

    @Test
    fun `fetch then error then fetch again updates state correctly`() = runBlockingTest {
        val data1 = SampleResponse(userId = 1, id = 1, title = "Success", body = "Body")
        val errorFlow = flowOf(SampleRepository.Result.Error(Exception("Network error")))

        var callCount = 0
        when(mockRepository.getSampleData()).thenAnswer {
            callCount++
            if (callCount == 1) {
                flowOf(SampleRepository.Result.Success(data1))
            } else {
                errorFlow
            }
        }

        // First fetch - success
        viewModel.fetchSampleData()
        viewModel.uiState.test(testDispatcher) {
            awaitItem() { it is UiState.Loading }
            val s1 = awaitItem() { it is UiState.Success }
            assertEquals(data1, (s1 as UiState.Success).data)
        }

        // Second fetch - error
        viewModel.fetchSampleData()
        viewModel.uiState.test(testDispatcher) {
            awaitItem() { it is UiState.Loading }
            val errorState = awaitItem() { it is UiState.Error }
            assertTrue(errorState.isRetryable)
        }

        assertEquals(2, callCount)
    }
}
