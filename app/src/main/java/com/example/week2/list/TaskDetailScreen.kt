package com.example.week2.list

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.week1.R
import com.example.week1.error.TaskStatus

private val TaskInputColor = Color(0xFFD9D9D9)
private val TaskCancelColor = Color(0xFFD6D4D4)
private val UncheckedBorderColor = Color(0xFFC5C5C5)

@Composable
internal fun TaskDetailRoute(
    initialTitle: String,
    initialDescription: String,
    initialStatus: TaskStatus,
    onClose: () -> Unit,
    onSave: (String, String, TaskStatus) -> Unit,
) {
    var title by rememberSaveable { mutableStateOf(initialTitle) }
    var description by rememberSaveable { mutableStateOf(initialDescription) }
    var status by rememberSaveable { mutableStateOf(initialStatus) }
    var titleHasError by rememberSaveable { mutableStateOf(value = false) }
    val titleFocus = remember { FocusRequester() }

    TaskDetailScreen(
        title = title,
        description = description,
        status = status,
        titleHasError = titleHasError,
        titleFocus = titleFocus,
        onTitleChange = {
            title = it
            titleHasError = false
        },
        onDescriptionChange = { description = it },
        onStatusChange = { status = it },
        onClose = onClose,
        onSave = {
            val trimmedTitle = title.trim()
            if (trimmedTitle.isEmpty()) {
                titleHasError = true
                titleFocus.requestFocus()
            } else {
                onSave(trimmedTitle, description.trim(), status)
            }
        },
    )
}

@Composable
private fun TaskDetailScreen(
    title: String,
    description: String,
    status: TaskStatus,
    titleHasError: Boolean,
    titleFocus: FocusRequester,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onStatusChange: (TaskStatus) -> Unit,
    onClose: () -> Unit,
    onSave: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        TaskToolbar(R.string.task_detail, onClose)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
        ) {
            TaskTextInput(
                value = title,
                onValueChange = onTitleChange,
                label = stringResource(R.string.task_name_label),
                hint = stringResource(R.string.task_name_hint),
                maxLength = 100,
                modifier = Modifier.focusRequester(titleFocus),
                errorMessage = if (titleHasError) stringResource(R.string.name_required) else null,
            )
            Spacer(Modifier.height(24.dp))
            TaskTextInput(
                value = description,
                onValueChange = onDescriptionChange,
                label = stringResource(R.string.task_description_label),
                hint = stringResource(R.string.task_description_hint),
                maxLength = 2000,
            )
            Text(
                text = stringResource(R.string.task_status_label),
                modifier = Modifier.padding(top = 28.dp),
                fontSize = 18.sp,
                lineHeight = 24.sp,
            )
            Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp).selectableGroup()) {
                TaskStatus.entries.forEach { option ->
                    StatusOption(
                        status = option,
                        selected = option == status,
                        onClick = { onStatusChange(option) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 32.dp, end = 32.dp, top = 12.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(40.dp),
        ) {
            Button(
                onClick = onClose,
                modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TaskCancelColor,
                    contentColor = Color.Black,
                ),
            ) {
                Text(stringResource(R.string.cancel), fontSize = 18.sp, lineHeight = 24.sp)
            }
            Button(
                onClick = onSave,
                modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text(stringResource(R.string.save), fontSize = 18.sp, lineHeight = 24.sp)
            }
        }
    }
}

@Composable
private fun TaskTextInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    hint: String,
    maxLength: Int,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
) {
    Text(label, fontSize = 18.sp, lineHeight = 24.sp)
    BasicTextField(
        value = value,
        onValueChange = { onValueChange(it.take(maxLength)) },
        modifier = modifier
            .padding(top = 18.dp)
            .fillMaxWidth()
            .semantics {
                contentDescription = label
                if (errorMessage != null) error(errorMessage)
            },
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 18.sp,
            lineHeight = 24.sp,
        ),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
                    .background(TaskInputColor, RoundedCornerShape(22.dp))
                    .padding(18.dp),
            ) {
                if (value.isEmpty()) {
                    Text(hint, color = Color.Gray, fontSize = 18.sp, lineHeight = 24.sp)
                }
                innerTextField()
            }
        },
    )
    if (errorMessage != null) {
        Text(
            text = errorMessage,
            modifier = Modifier.padding(start = 18.dp, top = 4.dp),
            color = MaterialTheme.colorScheme.error,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )
    }
}

@Composable
private fun StatusOption(
    status: TaskStatus,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(start = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selected) {
            Image(painterResource(R.drawable.ic_status_checked), contentDescription = null)
        } else {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .border(1.dp, UncheckedBorderColor, CircleShape),
            )
        }
        Text(stringResource(status.label), fontSize = 16.sp, lineHeight = 22.sp)
    }
}

@Preview(showBackground = true, locale = "zh")
@Composable
private fun TaskDetailPreview() {
    TaskTheme {
        TaskDetailScreen(
            title = "复习 Kotlin",
            description = "",
            status = TaskStatus.IN_PROGRESS,
            titleHasError = false,
            titleFocus = remember { FocusRequester() },
            onTitleChange = {},
            onDescriptionChange = {},
            onStatusChange = {},
            onClose = {},
            onSave = {},
        )
    }
}
