package com.example.studentmanagerapp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun StudentsScreen(
    students: List<Student>,
    showAddDialog: Boolean,
    onDismissDialog: () -> Unit,
    onStudentAdded: (Student) -> Unit,
    onStudentUpdated: (Int, Student) -> Unit,
    onStudentDeleted: (Int) -> Unit
) {
    val editingIndexState = remember { mutableStateOf<Int?>(null) }
    val editingIndex = editingIndexState.value

    Box(modifier = Modifier.fillMaxSize()) {
        if (students.isEmpty()) {
            // Empty state
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Aucun étudiant",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                Text(
                    text = "Commencez par ajouter un étudiant",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = "${students.size} étudiant${if (students.size > 1) "s" else ""}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                itemsIndexed(students) { index, student ->
                    StudentCard(
                        student = student,
                        onEdit = { editingIndexState.value = index },
                        onDelete = { onStudentDeleted(index) }
                    )
                }
                // Bottom padding for FAB
                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }

    // Add Dialog
    if (showAddDialog) {
        StudentDialog(
            title = "Nouvel étudiant",
            initialStudent = null,
            onDismiss = onDismissDialog,
            onConfirm = { student -> onStudentAdded(student) }
        )
    }

    // Edit Dialog
    if (editingIndex != null) {
        StudentDialog(
            title = "Modifier",
            initialStudent = students.getOrNull(editingIndex),
            onDismiss = { editingIndexState.value = null },
            onConfirm = { student ->
                onStudentUpdated(editingIndex, student)
                editingIndexState.value = null
            }
        )
    }
}

@Composable
fun StudentCard(
    student: Student,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val admisColor = Color(0xFF4CAF50)
    val redoublantColor = Color(0xFFFF9800)
    val exclusColor = Color(0xFFF44336)
    
    val statusColor = when {
        student.grade >= 10f -> admisColor
        student.grade >= 5f -> redoublantColor
        else -> exclusColor
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = student.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "N° ${student.number}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = student.grade.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = student.status,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Filled.Edit,
                        contentDescription = "Modifier",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Supprimer",
                        tint = Color(0xFFF44336),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StudentDialog(
    title: String,
    initialStudent: Student?,
    onDismiss: () -> Unit,
    onConfirm: (Student) -> Unit
) {
    var number by remember { mutableStateOf(initialStudent?.number?.toString() ?: "") }
    var name by remember { mutableStateOf(initialStudent?.name ?: "") }
    var gradeText by remember { mutableStateOf(initialStudent?.grade?.toString() ?: "") }
    val errorState = remember { mutableStateOf("") }
    val error = errorState.value

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = number,
                    onValueChange = { 
                        if (it.all { char -> char.isDigit() }) {
                            number = it
                            if (errorState.value.isNotEmpty()) errorState.value = "" 
                        }
                    },
                    label = { Text("Numéro étudiant (Entier)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { 
                        name = it
                        if (errorState.value.isNotEmpty()) errorState.value = ""
                    },
                    label = { Text("Nom complet") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = gradeText,
                    onValueChange = { 
                        val input = it.replace(",", ".")
                        if (input.isEmpty() || (input.count { c -> c == '.' } <= 1 && input.all { c -> c.isDigit() || c == '.' })) {
                            gradeText = it
                            if (errorState.value.isNotEmpty()) errorState.value = ""
                        }
                    },
                    label = { Text("Moyenne (0 - 20)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (error.isNotEmpty()) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val grade = gradeText.replace(",", ".").toFloatOrNull()
                    val numAsLong = number.toLongOrNull()

                    val errorMessage = when {
                        number.isBlank() -> "Le numéro étudiant est requis"
                        numAsLong == null -> "Le numéro étudiant doit être un entier"
                        name.isBlank() -> "Le nom est requis"
                        grade == null -> "Moyenne invalide"
                        grade !in 0f..20f -> "La moyenne doit être entre 0 et 20"
                        else -> null
                    }
                    
                    if (errorMessage != null) {
                        errorState.value = errorMessage
                    } else if (grade != null && numAsLong != null) {
                        onConfirm(Student(number = numAsLong, name = name.trim(), grade = grade))
                    }
                }
            ) {
                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (initialStudent == null) "Ajouter" else "Sauvegarder")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}
