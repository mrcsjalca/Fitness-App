package org.insbaixcamp.fitnessappb.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.filterNotNull
import org.insbaixcamp.fitnessappb.R
import org.insbaixcamp.fitnessappb.ui.component.ExerciseItem
import org.insbaixcamp.fitnessappb.ui.vm.TrainingViewModel

@Composable
fun TrainingScreen(viewModel: TrainingViewModel = viewModel()) {
    val listState = rememberLazyListState()
    val exercises = viewModel.exercises
    val isLoading = viewModel.isLoading
    val hasError = viewModel.hasError
    val isSearching = viewModel.query.isNotBlank()

    LaunchedEffect(listState, viewModel) {
        snapshotFlow {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            val count = viewModel.loadedExercises.size
            val nearEnd = count == 0 || lastVisible >= count - 2
            if (nearEnd && viewModel.query.isBlank() && !viewModel.isLoading && !viewModel.hasError) {
                viewModel.nextCursor
            } else {
                null
            }
        }.filterNotNull().collect { viewModel.loadMore() }
    }

    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = viewModel.query,
            onValueChange = viewModel::findExercises,
            label = { Text(stringResource(R.string.exercise_search)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
        )
        if (viewModel.totalExercises > 0) {
            Text(
                text = stringResource(
                    R.string.exercise_count,
                    viewModel.loadedExercises.size,
                    viewModel.totalExercises
                ),
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
                style = MaterialTheme.typography.labelLarge
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp)
        ) {
            items(exercises, key = { it.exerciseId }) { exercise ->
                ExerciseItem(exercise)
            }
            if (isLoading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text(stringResource(R.string.exercise_loading))
                    }
                }
            } else if (hasError) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(stringResource(R.string.exercise_connection_error))
                        TextButton(onClick = viewModel::retry) {
                            Text(stringResource(R.string.exercise_retry))
                        }
                    }
                }
            } else if (exercises.isEmpty() && (isSearching || viewModel.nextCursor == null)) {
                item {
                    Text(stringResource(R.string.exercise_empty), Modifier.padding(vertical = 12.dp))
                }
            }
        }
    }
}