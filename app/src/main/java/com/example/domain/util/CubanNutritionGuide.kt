package com.example.domain.util

import com.example.domain.model.TrainingGoal

data class CubanMealSlot(
    val timeWindow: String,
    val hour24: Int,
    val minute: Int,
    val mealName: String,
    val foods: List<String>,
    val portionNote: String
)

data class CubanGoldenTip(
    val title: String,
    val detail: String
)

data class CubanProteinEquivalent(
    val foodName: String,
    val proteinPer100OrUnit: String,
    val baseUnitAmountPer25gProtein: Float,
    val unitLabel: String,
    val extraNote: String
) {
    fun portionForGrams(targetProteinGrams: Int): String {
        val scaled = baseUnitAmountPer25gProtein * (targetProteinGrams / 25f)
        val formatted = if (scaled >= 20f) {
            (kotlin.math.round(scaled / 5f) * 5f).toInt().toString()
        } else if (scaled % 1f < 0.2f || scaled % 1f > 0.8f) {
            kotlin.math.round(scaled).toInt().toString()
        } else {
            String.format(java.util.Locale.US, "%.1f", scaled)
        }
        return "$formatted $unitLabel"
    }
}

data class GoalMealPlan(
    val goal: TrainingGoal,
    val calorieSummary: String,
    val proteinPerKg: String,
    val mealsPerDayLabel: String,
    val hydrationLabel: String,
    val timingRule: String,
    val mealSlots: List<CubanMealSlot>,
    val goldenTips: List<CubanGoldenTip>
)

object CubanNutritionGuide {

    val proteinEquivalents: List<CubanProteinEquivalent> = listOf(
        CubanProteinEquivalent(
            foodName = "Huevos enteros",
            proteinPer100OrUnit = "~6.2 g / huevo",
            baseUnitAmountPer25gProtein = 4f,
            unitLabel = "huevos",
            extraNote = "Hervidos, tortilla o revoltillo con poco aceite"
        ),
        CubanProteinEquivalent(
            foodName = "Pechuga de pollo cocida",
            proteinPer100OrUnit = "~30 g / 100 g",
            baseUnitAmountPer25gProtein = 85f,
            unitLabel = "g cocidos",
            extraNote = "≈ 115 g en crudo sin piel"
        ),
        CubanProteinEquivalent(
            foodName = "Muslo / contramuslo sin piel",
            proteinPer100OrUnit = "~24 g / 100 g",
            baseUnitAmountPer25gProtein = 105f,
            unitLabel = "g cocidos",
            extraNote = "Más jugoso y económico; quita la piel al definir"
        ),
        CubanProteinEquivalent(
            foodName = "Picadillo (res o pollo)",
            proteinPer100OrUnit = "~21 g / 100 g",
            baseUnitAmountPer25gProtein = 120f,
            unitLabel = "g cocidos",
            extraNote = "Escurre el exceso de grasa si estás en definición"
        ),
        CubanProteinEquivalent(
            foodName = "Sardina o jurel en conserva",
            proteinPer100OrUnit = "~22 g / 100 g",
            baseUnitAmountPer25gProtein = 115f,
            unitLabel = "g escurridos",
            extraNote = "Rico en omega-3 y fácil de llevar"
        ),
        CubanProteinEquivalent(
            foodName = "Cerdo magro (lomo / pierna)",
            proteinPer100OrUnit = "~26 g / 100 g",
            baseUnitAmountPer25gProtein = 95f,
            unitLabel = "g cocidos",
            extraNote = "Asado o a la plancha, retirando grasa visible"
        ),
        CubanProteinEquivalent(
            foodName = "Queso blanco fresco",
            proteinPer100OrUnit = "~18 g / 100 g",
            baseUnitAmountPer25gProtein = 140f,
            unitLabel = "g",
            extraNote = "Aporta calcio; cuenta también sus grasas"
        ),
        CubanProteinEquivalent(
            foodName = "Soya texturizada seca",
            proteinPer100OrUnit = "~50 g / 100 g",
            baseUnitAmountPer25gProtein = 50f,
            unitLabel = "g en seco",
            extraNote = "Hidrátala con agua caliente y sazona bien"
        ),
        CubanProteinEquivalent(
            foodName = "Hígado (pollo o res)",
            proteinPer100OrUnit = "~24 g / 100 g",
            baseUnitAmountPer25gProtein = 105f,
            unitLabel = "g cocidos",
            extraNote = "Muy denso en hierro y vitamina B12"
        ),
        CubanProteinEquivalent(
            foodName = "Arroz congrí / arroz + frijoles",
            proteinPer100OrUnit = "~8.5 g / taza cocida",
            baseUnitAmountPer25gProtein = 3f,
            unitLabel = "tazas cocidas",
            extraNote = "Proteína completa; añade 1-2 huevos para reducir volumen"
        ),
        CubanProteinEquivalent(
            foodName = "Leche en polvo entera",
            proteinPer100OrUnit = "~25 g / 100 g",
            baseUnitAmountPer25gProtein = 100f,
            unitLabel = "g (~6 cdas colmadas)",
            extraNote = "Útil en batidos de volumen con avena y plátano"
        )
    )

    fun applyTimeOverrides(
        goal: TrainingGoal,
        slots: List<CubanMealSlot>,
        overrides: Map<String, Pair<Int, Int>>
    ): List<CubanMealSlot> {
        if (overrides.isEmpty()) return slots
        return slots.mapIndexed { idx, slot ->
            val override = overrides[MealTimeOverridesCodec.keyFor(goal, idx)]
            if (override == null) {
                slot
            } else {
                val (h, m) = override
                slot.copy(
                    hour24 = h.coerceIn(0, 23),
                    minute = m.coerceIn(0, 59),
                    timeWindow = MealTimeOverridesCodec.formatClock12h(h, m)
                )
            }
        }
    }

    fun getPlanForGoal(goal: TrainingGoal): GoalMealPlan = when (goal) {
        TrainingGoal.MUSCLE_GAIN -> GoalMealPlan(
            goal = goal,
            calorieSummary = "Superávit ligero (+250 a +350 kcal)",
            proteinPerKg = "1.6 – 2.0 g proteína/kg",
            mealsPerDayLabel = "4–5 comidas",
            hydrationLabel = "2.5 – 3 L agua/día",
            timingRule = "No entrenes en ayunas largas: mete arroz, vianda o avena 60–90 min antes, y asegura proteína + carbohidrato dentro de las 2 h después de entrenar.",
            mealSlots = listOf(
                CubanMealSlot(
                    timeWindow = "7:00 – 8:00 AM",
                    hour24 = 7,
                    minute = 30,
                    mealName = "Desayuno fuerte",
                    foods = listOf(
                        "3–4 huevos (revoltillo, tortilla o hervidos)",
                        "Pan suave o 1 taza de avena cocida con leche o yogur",
                        "1 plátano fruta o mango + café con poca azúcar"
                    ),
                    portionNote = "Arranca el día con proteína real y energía para evitar catabolismo."
                ),
                CubanMealSlot(
                    timeWindow = "10:30 – 11:00 AM",
                    hour24 = 10,
                    minute = 30,
                    mealName = "Merienda de media mañana",
                    foods = listOf(
                        "Pan con tortilla de 2 huevos o queso blanco",
                        "O 1 trozo de boniato / plátano maduro hervido con yogur"
                    ),
                    portionNote = "Si entrenas al mediodía o tarde, te llena el tanque sin pesadez."
                ),
                CubanMealSlot(
                    timeWindow = "12:30 – 2:00 PM",
                    hour24 = 13,
                    minute = 0,
                    mealName = "Almuerzo criollo completo",
                    foods = listOf(
                        "Arroz blanco o congrí (porción generosa)",
                        "1 taza de frijoles (negros, colorados o chícharos)",
                        "Pollo (pechuga o muslo sin piel), picadillo o pescado",
                        "Ensalada fresca de col, tomate o pepino"
                    ),
                    portionNote = "Arroz + frijoles juntos forman proteína completa y suman calorías limpias."
                ),
                CubanMealSlot(
                    timeWindow = "4:30 – 5:30 PM",
                    hour24 = 16,
                    minute = 30,
                    mealName = "Pre o Post-entreno",
                    foods = listOf(
                        "Antes: boniato, yuca o malanga hervida + café solo",
                        "Después: 2–3 huevos hervidos, pollo desmenuzado o sardina/jurel + arroz o pan"
                    ),
                    portionNote = "Usa vianda hervida antes de entrenar para rendir fuerte en cada serie."
                ),
                CubanMealSlot(
                    timeWindow = "7:30 – 8:30 PM",
                    hour24 = 19,
                    minute = 45,
                    mealName = "Comida / Cena de recuperación",
                    foods = listOf(
                        "Pollo asado/hervido, cerdo magro o 3 huevos",
                        "Arroz moderado con frijoles o vianda hervida",
                        "Ensalada de pepino, tomate o aguacate de temporada"
                    ),
                    portionNote = "Cena completo para recuperar músculo durante el sueño."
                )
            ),
            goldenTips = listOf(
                CubanGoldenTip(
                    title = "Arroz + frijoles: tu dúo de hierro",
                    detail = "Cuando falte carne o pollo, combinar frijoles con arroz aporta todos los aminoácidos esenciales y buena energía."
                ),
                CubanGoldenTip(
                    title = "El huevo es el rey accesible",
                    detail = "Hervido o en revoltillo con poquito aceite es la proteína más barata, rápida y biodisponible para ganar masa."
                ),
                CubanGoldenTip(
                    title = "Vianda hervida > vianda frita",
                    detail = "El boniato, la yuca y la malanga hervidos te dan energía limpia; freírlos dispara el aceite sin ayudarte a crecer mejor."
                )
            )
        )

        TrainingGoal.DEFINITION -> GoalMealPlan(
            goal = goal,
            calorieSummary = "Déficit suave (-300 a -400 kcal)",
            proteinPerKg = "1.8 – 2.2 g proteína/kg",
            mealsPerDayLabel = "4 comidas ordenadas",
            hydrationLabel = "2.5 – 3 L agua/día",
            timingRule = "Sube la proteína en cada plato para no perder músculo y concentra la mayor parte del arroz o la vianda en las horas cercanas al entreno.",
            mealSlots = listOf(
                CubanMealSlot(
                    timeWindow = "7:30 – 8:30 AM",
                    hour24 = 7,
                    minute = 45,
                    mealName = "Desayuno alto en proteína",
                    foods = listOf(
                        "2 huevos enteros + 2–3 claras (tortilla o revoltillo con mínimo aceite)",
                        "1 fruta fresca (guayaba, fruta bomba o naranja)",
                        "Café sin azúcar (o muy poca) · Pan solo si entrenas temprano"
                    ),
                    portionNote = "Mantiene la saciedad toda la mañana sin pico de azúcar."
                ),
                CubanMealSlot(
                    timeWindow = "12:30 – 1:30 PM",
                    hour24 = 12,
                    minute = 45,
                    mealName = "Almuerzo medido",
                    foods = listOf(
                        "Mitad del plato: ensalada de col, pepino, tomate o habichuela",
                        "Pollo sin piel a la plancha/hervido, pescado blanco o picadillo escurrido",
                        "1 cucharón de frijoles + 1/2 taza de arroz blanco o congrí"
                    ),
                    portionNote = "Mide el arroz a la mitad de lo habitual y llena el plato con ensalada."
                ),
                CubanMealSlot(
                    timeWindow = "4:30 – 5:30 PM",
                    hour24 = 16,
                    minute = 45,
                    mealName = "Merienda / Pre-entreno",
                    foods = listOf(
                        "1 trozo mediano de boniato o plátano burro hervido",
                        "1–2 huevos hervidos o yogur natural",
                        "Café solo 30 min antes de entrenar"
                    ),
                    portionNote = "Energía justa para levantar pesado y sostener tu masa muscular."
                ),
                CubanMealSlot(
                    timeWindow = "7:30 – 8:30 PM",
                    hour24 = 19,
                    minute = 45,
                    mealName = "Cena limpia para definir",
                    foods = listOf(
                        "Pechuga/muslo sin piel, pescado o tortilla de 3 huevos con cebolla y ají",
                        "Plato grande de ensalada fresca con limón y pizca de sal",
                        "Un poco de aguacate de temporada si no usaste aceite al cocinar"
                    ),
                    portionNote = "En la noche evita arroz abundante, pan y frituras; prioriza proteína y vegetales."
                )
            ),
            goldenTips = listOf(
                CubanGoldenTip(
                    title = "Controla el aceite al cocinar",
                    detail = "Una cucharada de aceite suma ~120 kcal. Usa sartén bien caliente, agua/caldo para ablandar o cocina hervido y asado."
                ),
                CubanGoldenTip(
                    title = "No quites toda la comida de golpe",
                    detail = "Si cortas demasiado rápido pierdes músculo y fuerza. Baja primero el exceso de arroz, pan y dulces, manteniendo huevos y pollo."
                ),
                CubanGoldenTip(
                    title = "Ensalada de col y pepino como truco",
                    detail = "Da mucho volumen en el estómago con casi cero calorías para que no pases hambre en definición."
                )
            )
        )

        TrainingGoal.WEIGHT_LOSS -> GoalMealPlan(
            goal = goal,
            calorieSummary = "Déficit constante (-400 a -500 kcal)",
            proteinPerKg = "1.5 – 1.8 g proteína/kg",
            mealsPerDayLabel = "3–4 comidas fijas",
            hydrationLabel = "2.5 – 3 L agua/día",
            timingRule = "Respeta horarios fijos para evitar picoteos nocturnos. Toma 1–2 vasos de agua antes de cada comida principal y evita calorías líquidas.",
            mealSlots = listOf(
                CubanMealSlot(
                    timeWindow = "7:30 – 8:30 AM",
                    hour24 = 7,
                    minute = 45,
                    mealName = "Desayuno sin harinas pesadas",
                    foods = listOf(
                        "2–3 huevos hervidos o en tortilla con tomate y cebolla",
                        "1 porción de fruta bomba, guayaba o toronja",
                        "Café o té sin azúcar (evitar refrescos y pan dulce)"
                    ),
                    portionNote = "Evita empezar el día con pan con mantequilla o jugo azucarado."
                ),
                CubanMealSlot(
                    timeWindow = "12:30 – 1:30 PM",
                    hour24 = 12,
                    minute = 45,
                    mealName = "Almuerzo saciante y económico",
                    foods = listOf(
                        "Gran porción de ensalada fresca (col, pepino, lechuga, tomate)",
                        "Pollo hervido/asado, pescado, sardina o huevo",
                        "1 taza de frijoles + 4–5 cucharadas de arroz o 1 trozo pequeño de malanga/boniato hervido"
                    ),
                    portionNote = "Come primero la ensalada y la proteína; deja el arroz para el final."
                ),
                CubanMealSlot(
                    timeWindow = "4:30 PM",
                    hour24 = 16,
                    minute = 30,
                    mealName = "Merienda anti-ansiedad",
                    foods = listOf(
                        "Pepino o tomate picado con limón y sal",
                        "O 1 fruta de temporada (guayaba, naranja) + 1 huevo hervido si hay mucha hambre"
                    ),
                    portionNote = "Corta la ansiedad de la tarde para no llegar devorando a la cena."
                ),
                CubanMealSlot(
                    timeWindow = "7:00 – 8:00 PM",
                    hour24 = 19,
                    minute = 15,
                    mealName = "Cena temprana y ligera",
                    foods = listOf(
                        "Tortilla de huevo con vegetales o pollo/pescado a la plancha",
                        "Sopa/caldo casero desgrasado o ensalada abundante",
                        "Si entrenaste en la tarde: 1 trocito de boniato o malanga hervida"
                    ),
                    portionNote = "Cena al menos 2 horas antes de acostarte; evita pan y arroz de noche."
                )
            ),
            goldenTips = listOf(
                CubanGoldenTip(
                    title = "Cero refrescos ni jugos con azúcar",
                    detail = "Eliminar refrescos, maltas y jugos azucarados suele bajar 300–500 kcal al día sin cambiar tu plato principal."
                ),
                CubanGoldenTip(
                    title = "Malanga y boniato mejor que pan",
                    detail = "La vianda hervida llena mucho más que el pan de trigo y aporta fibra para aguantar horas sin hambre."
                ),
                CubanGoldenTip(
                    title = "Camina + entrena fuerza",
                    detail = "Combina tus rutinas metabólicas con 20–30 min de caminata diaria para acelerar la pérdida de peso sin agotarte."
                )
            )
        )
    }
}
