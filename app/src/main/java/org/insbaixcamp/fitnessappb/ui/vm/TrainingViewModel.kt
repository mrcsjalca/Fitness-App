package org.insbaixcamp.fitnessappb.ui.vm

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import org.insbaixcamp.fitnessappb.data.Exercise
import org.insbaixcamp.fitnessappb.data.ExerciseApiClient
import org.insbaixcamp.fitnessappb.data.ExerciseResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class TrainingViewModel : ViewModel() {
    var loadedExercises by mutableStateOf<List<Exercise>>(emptyList())
        private set

    var query by mutableStateOf("")
        private set

    val exercises by derivedStateOf {
        val search = query.trim()
        if (search.isEmpty()) loadedExercises
        else loadedExercises.filter { it.name.contains(search, ignoreCase = true) }
    }

    var totalExercises by mutableStateOf(0)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var hasError by mutableStateOf(false)
        private set

    var nextCursor by mutableStateOf<String?>(null)
        private set

    private var currentCall: Call<ExerciseResponse>? = null

    init {
        requestExercises(null)
    }

    fun findExercises(query: String) {
        this.query = query
    }

    fun retry() {
        if (hasError) requestExercises(nextCursor)
    }

    fun loadMore() {
        if (hasError) return
        val cursor = nextCursor ?: return
        requestExercises(cursor)
    }

    private fun requestExercises(cursor: String?) {
        if (isLoading) return
        isLoading = true
        hasError = false

        val call = ExerciseApiClient.service.getExercises(after = cursor)
        currentCall = call

        call.enqueue(object : Callback<ExerciseResponse> {
            override fun onResponse(call: Call<ExerciseResponse>, response: Response<ExerciseResponse>) {
                if (call !== currentCall) return

                currentCall = null
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    loadedExercises = (loadedExercises + body.data).distinctBy { it.exerciseId }
                    totalExercises = body.meta.total
                    nextCursor = body.meta.nextCursor?.takeIf {
                        body.meta.hasNextPage && it.isNotBlank() && it != cursor
                    }
                } else {
                    hasError = true
                }
                isLoading = false
            }

            override fun onFailure(call: Call<ExerciseResponse>, t: Throwable) {
                if (call !== currentCall) return

                currentCall = null
                hasError = !call.isCanceled
                isLoading = false
            }
        })
    }

    override fun onCleared() {
        currentCall?.cancel()
        currentCall = null
        super.onCleared()
    }
}