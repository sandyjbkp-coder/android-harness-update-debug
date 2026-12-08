package com.aistudio.knowledgebase.vkrxpm.viewmodel

import com.aistudio.knowledgebase.vkrxpm.data.model.SampleResponse
import com.aistudio.knowledgebase.vkrxpm.data.repository.SampleRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.when
import kotlinx.coroutines.flow.first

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

    private lateinit var mockRepository: SampleRepository
    private lateinit var viewModel: MainViewModel

    @Before
    fun setup() {
        mockRepository = mock(SampleRepository::class.java)
        viewModel = MainViewModel(repository = mockRepository)
    }

    @Test
    fun `initial state is Idle`() = runTest {
        val state = viewModel.uiState.first()
        assertTrue("Initial state should be Idle", state is UiState.Idle)
    }

    @Test
    fun `fetchSampleData emits Loading then Success`() = runTest {
        val sampleData = SampleResponse(userId = 1, id = 1, title = "Test Title", body = "Test Body")
        val successFlow = flowOf(SampleRepository.Result.Success(sampleData))
        when(mockRepository.getSampleData()).thenReturn(successFlow)

        viewModel.fetchSampleData()

        // Collect first few states from the StateFlow by converting to Flow
        val states = mutableListOf<UiState>()
        viewModel.uiState.asFlow().take(3).collect { states.add(it) }

        assertEquals(3, states.size)
        assertTrue("First should be Loading", states[0] is UiState.Loading)
        assertTrue("Second should be Success", states[1] is UiState.Success)
        val success = states[1] as UiState.Success
        assertEquals(sampleData, success.data)

        verify(mockRepository).getSampleData()
    }

    @Test
    fun `fetchSampleData emits Loading then Error with user-friendly message`() = runTest {
        val errorFlow = flowOf(SampleRepository.Result.Error(Exception("Network error")))
        when(mockRepository.getSampleData()).thenReturn(errorFlow)

        viewModel.fetchSampleData()

        val states = mutableListOf<UiState>()
        viewModel.uiState.asFlow().take(3).collect { states.add(it) }

        assertTrue("First should be Loading", states[0] is UiState.Loading)
        assertTrue("Second should be Error", states[1] is UiState.Error)
        val error = states[1] as UiState.Error
        assertTrue(error.message.isNotEmpty())
        assertTrue("Error should be retryable for network errors", error.isRetryable)

        verify(mockRepository).getSampleData()
    }

    @Test
    fun `fetchSampleData emits Error with non-retryable flag for 401`() = runTest {
        val errorFlow = flowOf(SampleRepository.Result.Error(
            com.aistudio.knowledgebase.vkrxpm.data.repository.ApiException(401, "Unauthorized")
        ))
        when(mockRepository.getSampleData()).thenReturn(errorFlow)

        viewModel.fetchSampleData()

        val states = mutableListOf<UiState>()
        viewModel.uiState.asFlow().take(3).collect { states.add(it) }

        assertTrue("First should be Loading", states[0] is UiState.Loading)
        assertTrue("Second should be Error", states[1] is UiState.Error)
        val error = states[1] as UiState.Error
        assertFalse("401 should not be retryable", error.isRetryable)

        verify(mockRepository).getSampleData()
    }

    @Test
    fun `fetchSampleData emits Error with non-retryable flag for 404`() = runTest {
        val errorFlow = flowOf(SampleRepository.Result.Error(
            com.aistudio.knowledgebase.vkrxpm.data.repository.ApiException(404, "Not Found")
        ))
        when(mockRepository.getSampleData()).thenReturn(errorFlow)

        viewModel.fetchSampleData()

        val states = mutableListOf<UiState>()
        viewModel.uiState.asFlow().take(3).collect { states.add(it) }

        assertTrue("First should be Loading", states[0] is UiState.Loading)
        assertTrue("Second should be Error", states[1] is UiState.Error)
        val error = states[1] as UiState.Error
        assertFalse("404 should not be retryable", error.isRetryable)

        verify(mockRepository).getSampleData()
    }

    @Test
    fun `fetchSampleData emits Error with retryable flag for 429`() = runTest {
        val errorFlow = flowOf(SampleRepository.Result.Error(
            com.aistudio.knowledgebase.vkrxpm.data.repository.ApiException(429, "Too Many Requests")
        ))
        when(mockRepository.getSampleData()).thenReturn(errorFlow)

        viewModel.fetchSampleData()

        val states = mutableListOf<UiState>()
        viewModel.uiState.asFlow().take(3).collect { states.add(it) }

        assertTrue("First should be Loading", states[0] is UiState.Loading)
        assertTrue("Second should be Error", states[1] is UiState.Error)
        val error = states[1] as UiState.Error
        assertTrue("429 should be retryable", error.isRetryable)

        verify(mockRepository).getSampleData()
    }

    @Test
    fun `fetchSampleData emits Error with retryable flag for 500`() = runTest {
        val errorFlow = flowOf(SampleRepository.Result.Error(
            com.aistudio.knowledgebase.vkrxpm.data.repository.ApiException(500, "Internal Server Error")
        ))
        when(mockRepository.getSampleData()).thenReturn(errorFlow)

        viewModel.fetchSampleData()

        val states = mutableListOf<UiState>()
        viewModel.uiState.asFlow().take(3).collect { states.add(it) }

        assertTrue("First should be Loading", states[0] is UiState.Loading)
        assertTrue("Second should be Error", states[1] is UiState.Error)
        val error = states[1] as UiState.Error
        assertTrue("500 should be retryable", error.isRetryable)

        verify(mockRepository).getSampleData()
    }

    @Test
    fun `fetchSampleDataAlt emits Loading then Success`() = runTest {
        val sampleData = SampleResponse(userId = 2, id = 2, title = "Alt Title", body = "Alt Body")
        val successFlow = flowOf(SampleRepository.Result.Success(sampleData))
        when(mockRepository.getSampleDataAlt()).thenReturn(successFlow)

        viewModel.fetchSampleDataAlt()

        val states = mutableListOf<UiState>()
        viewModel.uiState.asFlow().take(3).collect { states.add(it) }

        assertTrue("First should be Loading", states[0] is UiState.Loading)
        assertTrue("Second should be Success", states[1] is UiState.Success)
        val success = states[1] as UiState.Success
        assertEquals(sampleData, success.data)

        verify(mockRepository).getSampleDataAlt()
    }

    @Test
    fun `reset returns state to Idle`() = runTest {
        val sampleData = SampleResponse(userId = 1, id = 1, title = "Test", body = "Body")
        val successFlow = flowOf(SampleRepository.Result.Success(sampleData))
        when(mockRepository.getSampleData()).thenReturn(successFlow)

        viewModel.fetchSampleData()

        var states = mutableListOf<UiState>()
        viewModel.uiState.asFlow().take(3).collect { states.add(it) }

        assertTrue("Should reach Success", states.any { it is UiState.Success })

        viewModel.reset()

        states = mutableListOf()
        viewModel.uiState.asFlow().take(2).collect { states.add(it) }

        assertTrue("Should return to Idle", states.any { it is UiState.Idle })
    }

    @Test
    fun `multiple fetches update state correctly`() = runTest {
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
        var states = mutableListOf<UiState>()
        viewModel.uiState.asFlow().take(3).collect { states.add(it) }
        assertTrue(states.any { it is UiState.Success })
        val success1 = states.first { it is UiState.Success } as UiState.Success
        assertEquals(data1, success1.data)

        // Second fetch
        viewModel.fetchSampleData()
        states = mutableListOf()
        viewModel.uiState.asFlow().take(3).collect { states.add(it) }
        assertTrue(states.any { it is UiState.Success })
        val success2 = states.first { it is UiState.Success } as UiState.Success
        assertEquals(data2, success2.data)

        assertEquals(2, callCount)
    }

    @Test
    fun `fetch then error then fetch again updates state correctly`() = runTest {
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
        var states = mutableListOf<UiState>()
        viewModel.uiState.asFlow().take(3).collect { states.add(it) }
        assertTrue(states.any { it is UiState.Success })
        val success1 = states.first { it is UiState.Success } as UiState.Success
        assertEquals(data1, success1.data)

        // Second fetch - error
        viewModel.fetchSampleData()
        states = mutableListOf()
        viewModel.uiState.asFlow().take(3).collect { states.add(it) }
        assertTrue(states.any { it is UiState.Error })
        val error = states.first { it is UiState.Error } as UiState.Error
        assertTrue(error.isRetryable)

        assertEquals(2, callCount)
    }
}
