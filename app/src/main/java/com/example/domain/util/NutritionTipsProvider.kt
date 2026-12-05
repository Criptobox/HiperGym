package com.example.domain.util

import com.example.domain.model.EquipmentType
import com.example.domain.model.Exercise
import com.example.domain.model.MuscleGroup
import com.example.domain.model.TrainingGoal

data class QuickNutritionTip(
    val timingLabel: String,
    val title: String,
    val detail: String
)

data class ExerciseNutritionGuide(
    val focusTag: String,
    val dailyProteinTarget: String,
    val tips: List<QuickNutritionTip>
)

object NutritionTipsProvider {

    fun getGuideForExercise(
        exercise: Exercise,
        goal: TrainingGoal = TrainingGoal.MUSCLE_GAIN
    ): ExerciseNutritionGuide {
        val isHighDemandCompound = exercise.equipment == EquipmentType.BARBELL ||
            exercise.primaryMuscle == MuscleGroup.LEGS ||
            exercise.primaryMuscle == MuscleGroup.BACK ||
            exercise.primaryMuscle == MuscleGroup.GLUTES

        val focusTag = when (goal) {
            TrainingGoal.MUSCLE_GAIN -> if (isHighDemandCompound) {
                "Volumen · Energía con vianda/arroz"
            } else {
                "Hipertrofia · Proteína constante"
            }
            TrainingGoal.DEFINITION -> "Definir · Proteína alta, carbos medidos"
            TrainingGoal.WEIGHT_LOSS -> "Adelgazar · Saciedad y cero frituras"
        }

        val dailyProteinTarget = when (goal) {
            TrainingGoal.MUSCLE_GAIN -> "1.6–2.0 g prot/kg"
            TrainingGoal.DEFINITION -> "1.8–2.2 g prot/kg"
            TrainingGoal.WEIGHT_LOSS -> "1.5–1.8 g prot/kg"
        }

        val preWorkoutTip = when (goal) {
            TrainingGoal.MUSCLE_GAIN -> if (exercise.primaryMuscle == MuscleGroup.LEGS || exercise.primaryMuscle == MuscleGroup.GLUTES) {
                QuickNutritionTip(
                    timingLabel = "Pre-entreno",
                    title = "Boniato, yuca o plátano + 2 huevos",
                    detail = "Come vianda hervida o avena 60–90 min antes para rendir al máximo en ${exercise.name}."
                )
            } else {
                QuickNutritionTip(
                    timingLabel = "Pre-entreno",
                    title = "Arroz con frijoles o pan con tortilla",
                    detail = "Energía estable 60–90 min antes para empujar fuerte en ${exercise.primaryMuscle.labelEs.lowercase()}."
                )
            }

            TrainingGoal.DEFINITION -> QuickNutritionTip(
                timingLabel = "Pre-entreno",
                title = "Boniato o plátano burro mediano + café",
                detail = "Carbohidrato justo para no perder fuerza en ${exercise.name} sin pasarte de calorías."
            )

            TrainingGoal.WEIGHT_LOSS -> QuickNutritionTip(
                timingLabel = "Pre-entreno",
                title = "1 trozo pequeño de vianda o fruta + café solo",
                detail = "Ligero 45–60 min antes; evita pan dulce o grasas pesadas antes de entrenar."
            )
        }

        val postWorkoutTip = when (goal) {
            TrainingGoal.MUSCLE_GAIN -> QuickNutritionTip(
                timingLabel = "Post-entreno",
                title = "Pollo, huevos o picadillo + arroz/frijoles",
                detail = "Asegura buena porción de proteína y carbohidrato dentro de las 2 h siguientes."
            )
            TrainingGoal.DEFINITION -> QuickNutritionTip(
                timingLabel = "Post-entreno",
                title = "3 huevos o pollo a la plancha + ensalada",
                detail = "Prioriza proteína magra y ensalada de col/pepino; mide el arroz a media ración."
            )
            TrainingGoal.WEIGHT_LOSS -> QuickNutritionTip(
                timingLabel = "Post-entreno",
                title = "Pollo hervido, pescado o huevo + ensalada",
                detail = "Mucha saciedad con ensalada fresca y proteína limpia sin aceite añadido."
            )
        }

        val hydrationTip = when {
            exercise.primaryMuscle == MuscleGroup.LEGS || exercise.primaryMuscle == MuscleGroup.BACK -> QuickNutritionTip(
                timingLabel = "Hidratación",
                title = "600 ml de agua + pizca de sal y limón",
                detail = "Con el calor de Cuba reponer líquidos y sales evita fatiga temprana en series pesadas."
            )
            else -> QuickNutritionTip(
                timingLabel = "Clave diaria",
                title = "Agua fresca + huevos/frijoles constantes",
                detail = "Evita refrescos azucarados y frituras diarias; cocina hervido, asado o a la plancha."
            )
        }

        return ExerciseNutritionGuide(
            focusTag = focusTag,
            dailyProteinTarget = dailyProteinTarget,
            tips = listOf(preWorkoutTip, postWorkoutTip, hydrationTip)
        )
    }
}
