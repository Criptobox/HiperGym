package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.DifficultyLevel
import com.example.domain.model.Exercise
import com.example.domain.model.HypertrophyProgram
import com.example.domain.model.MuscleGroup
import com.example.domain.model.RoutineExercise
import com.example.domain.model.TrainingGoal
import com.example.domain.model.WorkoutDay
import com.example.domain.util.CustomProgramCodec
import com.example.ui.theme.MonoFontFamily

private data class DraftRoutineDay(
    val id: String,
    val title: String,
    val focusSummary: String,
    val exercises: List<RoutineExercise>
)

@Composable
fun CustomRoutineBuilderScreen(
    allExercises: List<Exercise>,
    initialProgram: HypertrophyProgram?,
    defaultGoal: TrainingGoal,
    isDuplicateMode: Boolean,
    onBack: () -> Unit,
    onSave: (HypertrophyProgram) -> Unit,
    modifier: Modifier = Modifier
) {
    val exerciseMap = remember(allExercises) { allExercises.associateBy { it.id } }
    val programId = remember(initialProgram, isDuplicateMode) {
        if (initialProgram != null && initialProgram.isCustom && !isDuplicateMode) {
            initialProgram.id
        } else {
            "custom_${System.currentTimeMillis()}"
        }
    }

    var name by remember(initialProgram, isDuplicateMode) {
        mutableStateOf(
            when {
                initialProgram == null -> ""
                isDuplicateMode -> "${initialProgram.name} (Mi versión)"
                else -> initialProgram.name
            }
        )
    }
    var subtitle by remember(initialProgram) {
        mutableStateOf(initialProgram?.subtitle ?: "Adaptada a mi equipo y recuperación")
    }
    var goal by remember(initialProgram, defaultGoal) {
        mutableStateOf(initialProgram?.goal ?: defaultGoal)
    }
    var level by remember(initialProgram) {
        mutableStateOf(initialProgram?.level ?: DifficultyLevel.INTERMEDIATE)
    }
    var days by remember(initialProgram) {
        mutableStateOf(
            if (initialProgram != null && initialProgram.days.isNotEmpty()) {
                initialProgram.days.mapIndexed { idx, d ->
                    DraftRoutineDay(
                        id = if (isDuplicateMode) "${programId}_day_${idx + 1}" else d.id,
                        title = d.title,
                        focusSummary = d.focusSummary,
                        exercises = d.exercises
                    )
                }
            } else {
                listOf(
                    DraftRoutineDay(
                        id = "${programId}_day_1",
                        title = "Día 1 · Tren Superior",
                        focusSummary = "Pecho, espalda y brazos",
                        exercises = emptyList()
                    )
                )
            }
        )
    }
    var selectedDayIndex by remember { mutableIntStateOf(0) }
    var showExercisePicker by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val safeDayIdx = selectedDayIndex.coerceIn(0, (days.size - 1).coerceAtLeast(0))
    val currentDay = days.getOrNull(safeDayIdx)

    fun updateCurrentDay(transform: (DraftRoutineDay) -> DraftRoutineDay) {
        days = days.mapIndexed { idx, d -> if (idx == safeDayIdx) transform(d) else d }
        validationError = null
    }

    val repPresets = listOf("5-8", "6-10", "8-12", "10-15", "12-20")
    val restPresets = listOf(60, 90, 120, 180)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                    Text(
                        text = when {
                            initialProgram == null -> "Nueva Rutina"
                            isDuplicateMode -> "Duplicar Rutina"
                            else -> "Editar Rutina"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = {
                        val trimmedName = name.trim()
                        val validDays = days.filter { it.exercises.isNotEmpty() }
                        when {
                            trimmedName.isEmpty() -> {
                                validationError = "Escribe un nombre para tu rutina."
                            }
                            validDays.isEmpty() -> {
                                validationError = "Añade al menos 1 ejercicio a un día."
                            }
                            else -> {
                                val workoutDays = validDays.mapIndexed { idx, d ->
                                    val muscles = d.exercises
                                        .mapNotNull { exerciseMap[it.exerciseId]?.primaryMuscle?.labelEs }
                                        .distinct()
                                        .take(3)
                                        .joinToString(" · ")
                                    WorkoutDay(
                                        id = d.id.ifBlank { "${programId}_day_${idx + 1}" },
                                        title = d.title.trim().ifBlank { "Día ${idx + 1}" },
                                        focusSummary = d.focusSummary.trim().ifBlank {
                                            muscles.ifBlank { "Personalizado" }
                                        },
                                        estimatedMinutes = (d.exercises.sumOf { it.targetSets } * 3)
                                            .coerceIn(20, 120),
                                        exercises = d.exercises
                                    )
                                }
                                val weeklySets = CustomProgramCodec.computeWeeklyMuscleSets(
                                    workoutDays
                                ) { exerciseMap[it] }
                                val built = HypertrophyProgram(
                                    id = programId,
                                    name = trimmedName,
                                    subtitle = subtitle.trim().ifBlank { "Rutina personalizada" },
                                    daysPerWeek = workoutDays.size.coerceIn(1, 7),
                                    level = level,
                                    goal = goal,
                                    goalBadge = "PROPIA · ${workoutDays.size} ${if (workoutDays.size == 1) "DÍA" else "DÍAS"}",
                                    scientificRationale = "Rutina personalizada creada en HiperGym (${weeklySets.values.sum()} series semanales efectivas).",
                                    weeklyMuscleSets = weeklySets,
                                    days = workoutDays,
                                    isCustom = true
                                )
                                onSave(built)
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("save_custom_routine_button")
                ) {
                    Text("Guardar")
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 760.dp)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (validationError != null) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = validationError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            // Metadata card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                            RoundedCornerShape(20.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it.take(48); validationError = null },
                            label = { Text("Nombre de la rutina") },
                            placeholder = { Text("Ej. Torso / Pierna 4 días") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_routine_name_input")
                        )
                        OutlinedTextField(
                            value = subtitle,
                            onValueChange = { subtitle = it.take(80) },
                            label = { Text("Descripción breve") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "Objetivo",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TrainingGoal.entries.forEach { g ->
                                FilterChip(
                                    selected = goal == g,
                                    onClick = { goal = g },
                                    label = { Text(g.shortLabel) }
                                )
                            }
                        }

                        Text(
                            text = "Nivel",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DifficultyLevel.entries.forEach { lvl ->
                                FilterChip(
                                    selected = level == lvl,
                                    onClick = { level = lvl },
                                    label = { Text(lvl.labelEs) }
                                )
                            }
                        }
                    }
                }
            }

            // Day tabs selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Días de entrenamiento (${days.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (days.size < 7) {
                            OutlinedButton(
                                onClick = {
                                    val nextNum = days.size + 1
                                    days = days + DraftRoutineDay(
                                        id = "${programId}_day_${System.currentTimeMillis()}_$nextNum",
                                        title = "Día $nextNum",
                                        focusSummary = "",
                                        exercises = emptyList()
                                    )
                                    selectedDayIndex = days.lastIndex
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Día", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        days.forEachIndexed { idx, d ->
                            FilterChip(
                                selected = idx == safeDayIdx,
                                onClick = { selectedDayIndex = idx },
                                label = {
                                    Text("Día ${idx + 1} (${d.exercises.size})")
                                }
                            )
                        }
                    }
                }
            }

            // Current Day editor header
            if (currentDay != null) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = currentDay.title,
                            onValueChange = { updated ->
                                updateCurrentDay { it.copy(title = updated.take(44)) }
                            },
                            label = { Text("Título del día ${safeDayIdx + 1}") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        if (days.size > 1) {
                            IconButton(
                                onClick = {
                                    days = days.filterIndexed { idx, _ -> idx != safeDayIdx }
                                    selectedDayIndex = (safeDayIdx - 1).coerceAtLeast(0)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Eliminar día",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }

                if (currentDay.exercises.isEmpty()) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Este día aún no tiene ejercicios",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Elige entre los ${allExercises.size} ejercicios animados del catálogo.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    itemsIndexed(
                        items = currentDay.exercises,
                        key = { idx, item -> "${currentDay.id}_${item.exerciseId}_$idx" }
                    ) { idx, routineEx ->
                        val ex = exerciseMap[routineEx.exerciseId]
                        if (ex != null) {
                            BuilderExerciseItemCard(
                                exercise = ex,
                                routineExercise = routineEx,
                                canMoveUp = idx > 0,
                                canMoveDown = idx < currentDay.exercises.lastIndex,
                                repPresets = repPresets,
                                restPresets = restPresets,
                                onMoveUp = {
                                    updateCurrentDay { d ->
                                        val mutable = d.exercises.toMutableList()
                                        val tmp = mutable[idx - 1]
                                        mutable[idx - 1] = mutable[idx]
                                        mutable[idx] = tmp
                                        d.copy(exercises = mutable)
                                    }
                                },
                                onMoveDown = {
                                    updateCurrentDay { d ->
                                        val mutable = d.exercises.toMutableList()
                                        val tmp = mutable[idx + 1]
                                        mutable[idx + 1] = mutable[idx]
                                        mutable[idx] = tmp
                                        d.copy(exercises = mutable)
                                    }
                                },
                                onUpdate = { updated ->
                                    updateCurrentDay { d ->
                                        d.copy(
                                            exercises = d.exercises.mapIndexed { i, it ->
                                                if (i == idx) updated else it
                                            }
                                        )
                                    }
                                },
                                onRemove = {
                                    updateCurrentDay { d ->
                                        d.copy(exercises = d.exercises.filterIndexed { i, _ -> i != idx })
                                    }
                                }
                            )
                        }
                    }
                }

                item {
                    Button(
                        onClick = { showExercisePicker = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("add_exercise_to_day_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Añadir ejercicio al día ${safeDayIdx + 1}")
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (showExercisePicker && currentDay != null) {
        ExercisePickerDialog(
            allExercises = allExercises,
            alreadyAddedIds = currentDay.exercises.map { it.exerciseId }.toSet(),
            onDismiss = { showExercisePicker = false },
            onPick = { picked ->
                updateCurrentDay { d ->
                    d.copy(
                        exercises = d.exercises + RoutineExercise(
                            exerciseId = picked.id,
                            targetSets = 3,
                            targetReps = "8-12",
                            restSeconds = 90,
                            rirTarget = "RIR 1-2",
                            coachCue = picked.hypertrophyTip
                        )
                    )
                }
                showExercisePicker = false
            }
        )
    }
}

@Composable
private fun BuilderExerciseItemCard(
    exercise: Exercise,
    routineExercise: RoutineExercise,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    repPresets: List<String>,
    restPresets: List<Int>,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onUpdate: (RoutineExercise) -> Unit,
    onRemove: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                RoundedCornerShape(18.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${exercise.primaryMuscle.labelEs} · ${exercise.equipment.labelEs}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onMoveUp, enabled = canMoveUp, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = "Subir", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onMoveDown, enabled = canMoveDown, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = "Bajar", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Quitar",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Sets stepper
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Series efectivas",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (routineExercise.targetSets > 1) {
                                onUpdate(routineExercise.copy(targetSets = routineExercise.targetSets - 1))
                            }
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Menos series", modifier = Modifier.size(18.dp))
                    }
                    Text(
                        text = "${routineExercise.targetSets}",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(
                        onClick = {
                            if (routineExercise.targetSets < 10) {
                                onUpdate(routineExercise.copy(targetSets = routineExercise.targetSets + 1))
                            }
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Más series", modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Reps chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Reps:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                repPresets.forEach { range ->
                    FilterChip(
                        selected = routineExercise.targetReps == range,
                        onClick = { onUpdate(routineExercise.copy(targetReps = range)) },
                        label = { Text(range, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            // Rest chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Descanso:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                restPresets.forEach { secs ->
                    FilterChip(
                        selected = routineExercise.restSeconds == secs,
                        onClick = { onUpdate(routineExercise.copy(restSeconds = secs)) },
                        label = { Text("${secs}s", style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ExercisePickerDialog(
    allExercises: List<Exercise>,
    alreadyAddedIds: Set<String>,
    onDismiss: () -> Unit,
    onPick: (Exercise) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedMuscle by remember { mutableStateOf<MuscleGroup?>(null) }

    val filtered = remember(allExercises, query, selectedMuscle) {
        val q = query.trim()
        allExercises.filter { ex ->
            val matchMuscle = selectedMuscle == null || ex.primaryMuscle == selectedMuscle
            val matchQuery = q.isEmpty() ||
                ex.name.contains(q, ignoreCase = true) ||
                ex.primaryMuscle.labelEs.contains(q, ignoreCase = true) ||
                ex.equipment.labelEs.contains(q, ignoreCase = true)
            matchMuscle && matchQuery
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Elegir ejercicio (${filtered.size})") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 440.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Buscar por nombre o equipo...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Limpiar")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedMuscle == null,
                        onClick = { selectedMuscle = null },
                        label = { Text("Todos") }
                    )
                    MuscleGroup.entries.forEach { m ->
                        FilterChip(
                            selected = selectedMuscle == m,
                            onClick = { selectedMuscle = if (selectedMuscle == m) null else m },
                            label = { Text(m.shortLabel) }
                        )
                    }
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered.take(60), key = { it.id }) { ex ->
                        val added = alreadyAddedIds.contains(ex.id)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (added) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPick(ex) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ex.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${ex.primaryMuscle.labelEs} · ${ex.equipment.labelEs}${if (added) " · Ya añadido" else ""}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Añadir",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}
