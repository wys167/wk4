package com.example.week2.list

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Observer
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.week1.R

private val TaskCardColor = Color(0xFFF5F5F5)
private val TaskStatusColor = Color(0xFF8088FF)
private val EditButtonColor = Color(0xFFFF373B)

@Composable
internal fun TaskListRoute(
    viewModel: TaskListViewModel,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Task) -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val tasks by produceState(viewModel.tasks.value.orEmpty(), viewModel, lifecycleOwner) {
        val observer = Observer<List<Task>> { value = it }
        viewModel.tasks.observe(lifecycleOwner, observer)
        awaitDispose { viewModel.tasks.removeObserver(observer) }
    }
    TaskListScreen(tasks, onBack, onAdd, onEdit)
}

@Composable
private fun TaskListScreen(
    tasks: List<Task>,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Task) -> Unit,
) {
    var firstTaskRemoved by remember { mutableStateOf(false) }
    var demoAttempt by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        TaskToolbar(R.string.task_list, onBack)
        if (tasks.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 24.dp, end = 24.dp, top = 92.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(26.dp),
            ) {
                Image(painterResource(R.drawable.ic_empty_tasks), contentDescription = null)
                Text(
                    text = stringResource(R.string.task_empty),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            TaskListDemoControls(
                firstTaskRemoved = firstTaskRemoved,
                canRemoveFirstTask = tasks.size >= 3,
                onRemoveOrRestore = {
                    if (firstTaskRemoved) {
                        firstTaskRemoved = false
                        demoAttempt++
                    } else {
                        firstTaskRemoved = true
                    }
                },
            )
            val visibleTasks = if (firstTaskRemoved) tasks.drop(1) else tasks
            key(demoAttempt) {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(26.dp),
                ) {
                    items(visibleTasks,
                        key = {it.id}) { task ->
                        // Intentionally retain row state by position during demo deletion.
                        val displayedStatus = remember(tasks) { task.status }
                        TaskCard(task, displayedStatus, onEdit = { onEdit(task) })
                    }
                }
            }
        }
        Button(
            onClick = onAdd,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 29.dp, end = 29.dp, top = 12.dp, bottom = 16.dp)
                .heightIn(min = 54.dp),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text(
                text = stringResource(R.string.add_task),
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun TaskListDemoControls(
    firstTaskRemoved: Boolean,
    canRemoveFirstTask: Boolean,
    onRemoveOrRestore: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
    ) {
//        Text(
//            stringResource(R.string.task_demo_without_key),
//            fontSize = 16.sp,
//            lineHeight = 22.sp,
//        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(R.string.task_demo_instruction),
                modifier = Modifier.weight(1f),
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
            TextButton(
                onClick = onRemoveOrRestore,
                enabled = canRemoveFirstTask || firstTaskRemoved,
            ) {
                Text(
                    stringResource(if (firstTaskRemoved) R.string.task_demo_restore_first else R.string.task_demo_remove_first),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            }
        }
    }
}

@Composable
private fun TaskCard(task: Task, displayedStatus: TaskStatus, onEdit: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 128.dp)
            .background(TaskCardColor, RoundedCornerShape(18.dp))
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 10.dp, top = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = task.title,
                modifier = Modifier.weight(1f),
                fontSize = 18.sp,
                lineHeight = 24.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(displayedStatus.label),
                color = TaskStatusColor,
                fontSize = 18.sp,
                lineHeight = 24.sp,
            )
        }
        Text(
            text = task.description.ifEmpty { stringResource(R.string.task_description_empty) },
            modifier = Modifier.padding(start = 10.dp, top = 6.dp),
            fontSize = 18.sp,
            lineHeight = 24.sp,
        )
        val editDescription = stringResource(R.string.edit_task_with_title, task.title)
        Button(
            onClick = onEdit,
            modifier = Modifier.align(Alignment.End).padding(top = 8.dp).semantics {
                contentDescription = editDescription
            },
            shape = RoundedCornerShape(6.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EditButtonColor),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
        ) {
            Text(stringResource(R.string.edit), fontSize = 14.sp, lineHeight = 20.sp)
        }
    }
}

@Preview(showBackground = true, locale = "zh")
@Composable
private fun TaskListPreview() {
    TaskTheme {
        TaskListScreen(
            tasks = listOf(Task("preview", "复习 Kotlin", "", 0L, TaskStatus.NOT_STARTED)),
            onBack = {},
            onAdd = {},
            onEdit = {},
        )
    }
}
