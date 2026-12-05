package com.example.data.catalog

import com.example.domain.model.DifficultyLevel
import com.example.domain.model.EquipmentType
import com.example.domain.model.Exercise
import com.example.domain.model.ExerciseAnimationType
import com.example.domain.model.HypertrophyProgram
import com.example.domain.model.MuscleGroup
import com.example.domain.model.RoutineExercise
import com.example.domain.model.TrainingGoal
import com.example.domain.model.WorkoutDay

object HypertrophyCatalog {

    val exercises: List<Exercise> = listOf(
        Exercise(
            id = "bench_press",
            name = "Press de Banca Plano",
            primaryMuscle = MuscleGroup.CHEST,
            secondaryMuscles = listOf(MuscleGroup.SHOULDERS, MuscleGroup.ARMS),
            equipment = EquipmentType.BARBELL,
            animationType = ExerciseAnimationType.BENCH_PRESS,
            hypertrophyTip = "Retrae las escápulas contra el banco y realiza una pausa de 1 segundo rozando el esternón inferior para maximizar la tensión mecánica.",
            executionSteps = listOf(
                "Apoya pies firmes en el suelo, junta escápulas y crea un arco torácico natural.",
                "Agarra la barra ligeramente más ancho que los hombros con muñecas neutras.",
                "Desciende controlado en 2-3 segundos con codos a 45° respecto al torso.",
                "Empuja explosivamente hacia arriba y ligeramente atrás sin despegar glúteos."
            ),
            commonMistakes = listOf(
                "Abrir los codos a 90° sobrecargando el hombro anterior.",
                "Rebotar la barra en el pecho perdiendo tensión en el pectoral."
            ),
            defaultWeightKg = 60f,
            eccentricNote = "Desciende barra al pecho (3s)",
            concentricNote = "Empuje explosivo vertical"
        ),
        Exercise(
            id = "incline_db_press",
            name = "Press Inclinado Mancuernas",
            primaryMuscle = MuscleGroup.CHEST,
            secondaryMuscles = listOf(MuscleGroup.SHOULDERS, MuscleGroup.ARMS),
            equipment = EquipmentType.DUMBBELL,
            animationType = ExerciseAnimationType.INCLINE_DUMBBELL_PRESS,
            hypertrophyTip = "Ajusta el banco a 30° (no a 45°) para priorizar la porción clavicular del pectoral sin que el deltoides anterior robe el trabajo.",
            executionSteps = listOf(
                "Inclina el banco a 30 grados y apoya firmemente la parte alta de la espalda.",
                "Baja las mancuernas profundo hasta sentir estiramiento en el pecho superior.",
                "Empuja convergiendo suavemente sin chocar las mancuernas arriba."
            ),
            commonMistakes = listOf(
                "Usar inclinación excesiva (>45°) convirtiéndolo en press de hombro.",
                "Acortar el recorrido inferior donde el estímulo hipertrófico es mayor."
            ),
            defaultWeightKg = 24f,
            eccentricNote = "Estira pectoral superior (3s)",
            concentricNote = "Converge arriba con control"
        ),
        Exercise(
            id = "cable_fly",
            name = "Cruce en Poleas para Pecho",
            primaryMuscle = MuscleGroup.CHEST,
            secondaryMuscles = listOf(MuscleGroup.SHOULDERS),
            equipment = EquipmentType.CABLE,
            animationType = ExerciseAnimationType.CABLE_FLY,
            hypertrophyTip = "Las poleas mantienen tensión constante tanto en el estiramiento como en la contracción máxima del pectoral.",
            executionSteps = listOf(
                "Coloca las poleas a la altura de los hombros y da un paso al frente.",
                "Mantén una semiflexión fija en los codos durante todo el movimiento.",
                "Abre brazos hasta sentir estiramiento y cruza ligeramente al centro."
            ),
            commonMistakes = listOf(
                "Doblar y estirar los codos convirtiendo la apertura en un press.",
                "Encoger los trapecios hacia las orejas."
            ),
            defaultWeightKg = 15f,
            eccentricNote = "Abre controlado sintiendo pecho",
            concentricNote = "Aprieta 1s en el centro"
        ),
        Exercise(
            id = "dips",
            name = "Fondos en Paralelas",
            primaryMuscle = MuscleGroup.CHEST,
            secondaryMuscles = listOf(MuscleGroup.ARMS, MuscleGroup.SHOULDERS),
            equipment = EquipmentType.BODYWEIGHT,
            animationType = ExerciseAnimationType.DIPS,
            hypertrophyTip = "Inclina el torso unos 20° hacia adelante para enfatizar el pectoral inferior y mantén las piernas ligeramente adelantadas.",
            executionSteps = listOf(
                "Sujeta las barras paralelas con hombros deprimidos y lejos de las orejas.",
                "Inclina el pecho hacia adelante y desciende hasta que el hombro baje del codo.",
                "Empuja extendiendo brazos sin bloquear bruscamente la articulación."
            ),
            commonMistakes = listOf(
                "Bajar demasiado rápido sin control escapular.",
                "Quedarse en repeticiones parciales altas."
            ),
            defaultWeightKg = 0f,
            eccentricNote = "Baja profundo con torso inclinado",
            concentricNote = "Sube firme sin balanceo"
        ),
        Exercise(
            id = "pull_up",
            name = "Dominadas Pronas",
            primaryMuscle = MuscleGroup.BACK,
            secondaryMuscles = listOf(MuscleGroup.ARMS),
            equipment = EquipmentType.BODYWEIGHT,
            animationType = ExerciseAnimationType.PULL_UP,
            hypertrophyTip = "Piensa en llevar los codos hacia tus bolsillos traseros en lugar de tirar con las manos; así activas el dorsal ancho al máximo.",
            executionSteps = listOf(
                "Agarra la barra un poco más ancho que los hombros con palmas al frente.",
                "Inicia deprimiendo escápulas y sacando pecho hacia la barra.",
                "Sube hasta pasar la barbilla y baja en 3 segundos hasta estirar dorsales."
            ),
            commonMistakes = listOf(
                "Impulsarse con las piernas (kipping) restando carga al dorsal.",
                "No extender completamente los brazos en la parte baja."
            ),
            defaultWeightKg = 0f,
            eccentricNote = "Baja en 3s estirando dorsales",
            concentricNote = "Codos hacia las caderas"
        ),
        Exercise(
            id = "barbell_row",
            name = "Remo con Barra Inclinado",
            primaryMuscle = MuscleGroup.BACK,
            secondaryMuscles = listOf(MuscleGroup.ARMS, MuscleGroup.CORE),
            equipment = EquipmentType.BARBELL,
            animationType = ExerciseAnimationType.BARBELL_ROW,
            hypertrophyTip = "Mantén el torso estable a unos 35-45° y dirige la barra hacia el ombligo para grosor de espalda media y dorsal.",
            executionSteps = listOf(
                "Bisagra de cadera firme con espalda neutra y rodillas semiflexionadas.",
                "Tira de la barra hacia la parte baja del abdomen retrayendo escápulas.",
                "Pausa breve arriba apretando espalda media y baja controlado."
            ),
            commonMistakes = listOf(
                "Levantar el torso en cada repetición usando impulso lumbar.",
                "Redondear la espalda baja bajo carga."
            ),
            defaultWeightKg = 55f,
            eccentricNote = "Extiende brazos controlando torso",
            concentricNote = "Tira barra al ombligo"
        ),
        Exercise(
            id = "lat_pulldown",
            name = "Jalón al Pecho en Polea",
            primaryMuscle = MuscleGroup.BACK,
            secondaryMuscles = listOf(MuscleGroup.ARMS),
            equipment = EquipmentType.CABLE,
            animationType = ExerciseAnimationType.LAT_PULLDOWN,
            hypertrophyTip = "Usa agarre neutro o prono medio y estira completamente los dorsales arriba dejando subir suavemente las escápulas.",
            executionSteps = listOf(
                "Ajusta los rodillos en los muslos y inclina el torso apenas 10° atrás.",
                "Baja la barra hacia la clavícula superior liderando con los codos.",
                "Controla el retorno hasta extensión completa sin soltar tensión."
            ),
            commonMistakes = listOf(
                "Llevar la barra detrás de la nuca comprometiendo el hombro.",
                "Balancearse hacia atrás casi quedando horizontal."
            ),
            defaultWeightKg = 50f,
            eccentricNote = "Sube controlado estirando dorsal",
            concentricNote = "Barra a la clavícula"
        ),
        Exercise(
            id = "seated_cable_row",
            name = "Remo Sentado en Polea Baja",
            primaryMuscle = MuscleGroup.BACK,
            secondaryMuscles = listOf(MuscleGroup.ARMS),
            equipment = EquipmentType.CABLE,
            animationType = ExerciseAnimationType.SEATED_CABLE_ROW,
            hypertrophyTip = "Permite que tus escápulas se separen al final de la fase excéntrica para estirar romboides y trapecio medio antes de remar.",
            executionSteps = listOf(
                "Siéntate erguido con pecho alto y rodillas ligeramente flexionadas.",
                "Tira del agarre hacia el abdomen juntando escápulas atrás.",
                "Mantén 1 segundo de contracción y devuelve el peso sin encorvarte."
            ),
            commonMistakes = listOf(
                "Encoger hombros hacia arriba al finalizar el tirón.",
                "Flexionar la columna lumbar hacia adelante."
            ),
            defaultWeightKg = 50f,
            eccentricNote = "Protrae escápulas al estirar",
            concentricNote = "Junta escápulas en abdomen"
        ),
        Exercise(
            id = "barbell_squat",
            name = "Sentadilla Trasera con Barra",
            primaryMuscle = MuscleGroup.LEGS,
            secondaryMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.CORE),
            equipment = EquipmentType.BARBELL,
            animationType = ExerciseAnimationType.BARBELL_SQUAT,
            hypertrophyTip = "Prioriza máxima flexión de rodilla rompiendo el paralelo para estimular al máximo los cuádriceps con carga progresiva.",
            executionSteps = listOf(
                "Coloca la barra sobre trapecios, toma aire al abdomen (bracing).",
                "Desciende doblando rodillas y cadera manteniendo el pecho firme.",
                "Baja hasta romper el paralelo y empuja el suelo con todo el pie."
            ),
            commonMistakes = listOf(
                "Colapsar las rodillas hacia adentro (valgo) al subir.",
                "Despegar los talones del suelo por falta de dorsiflexión."
            ),
            defaultWeightKg = 80f,
            eccentricNote = "Desciende profundo controlado (3s)",
            concentricNote = "Empuja el suelo explosivo"
        ),
        Exercise(
            id = "romanian_deadlift",
            name = "Peso Muerto Rumano",
            primaryMuscle = MuscleGroup.LEGS,
            secondaryMuscles = listOf(MuscleGroup.GLUTES, MuscleGroup.BACK),
            equipment = EquipmentType.BARBELL,
            animationType = ExerciseAnimationType.ROMANIAN_DEADLIFT,
            hypertrophyTip = "Detén el descenso justo cuando tu cadera deje de ir hacia atrás (normalmente bajo la rodilla) para mantener máxima tensión en isquios.",
            executionSteps = listOf(
                "Sostén la barra pegada a los muslos con escápulas activas.",
                "Empuja la cadera hacia atrás manteniendo rodillas casi fijas (15°).",
                "Cuando sientas tensión máxima en isquiotibiales, extiende la cadera adelante."
            ),
            commonMistakes = listOf(
                "Bajar hasta el suelo doblando la zona lumbar.",
                "Alejar la barra de las piernas."
            ),
            defaultWeightKg = 70f,
            eccentricNote = "Cadera atrás pegada la barra",
            concentricNote = "Extiende cadera con glúteos"
        ),
        Exercise(
            id = "leg_press",
            name = "Prensa de Piernas 45°",
            primaryMuscle = MuscleGroup.LEGS,
            secondaryMuscles = listOf(MuscleGroup.GLUTES),
            equipment = EquipmentType.MACHINE,
            animationType = ExerciseAnimationType.LEG_PRESS,
            hypertrophyTip = "Coloca los pies en la parte baja de la plataforma para aumentar el recorrido de rodilla y aislar aún más los cuádriceps.",
            executionSteps = listOf(
                "Apoya espalda y glúteos completamente contra el respaldo sin despegarlos.",
                "Desbloquea seguros y baja la plataforma hasta máxima flexión segura.",
                "Empuja sin bloquear completamente las rodillas arriba."
            ),
            commonMistakes = listOf(
                "Despegar el sacro del asiento al bajar demasiado.",
                "Bloquear las rodillas con hiperextensión."
            ),
            defaultWeightKg = 120f,
            eccentricNote = "Baja profundo sin despegar glúteo",
            concentricNote = "Empuje continuo sin bloqueo"
        ),
        Exercise(
            id = "leg_curl",
            name = "Curl Femoral en Máquina",
            primaryMuscle = MuscleGroup.LEGS,
            secondaryMuscles = listOf(MuscleGroup.GLUTES),
            equipment = EquipmentType.MACHINE,
            animationType = ExerciseAnimationType.LEG_CURL,
            hypertrophyTip = "Realizar el curl sentado estira el isquiotibial en la cadera, produciendo mayor hipertrofia que hacerlo tumbado.",
            executionSteps = listOf(
                "Alinea el eje de la máquina exactamente con tus rodillas.",
                "Flexiona llevando talones hacia glúteos de forma explosiva.",
                "Controla el retorno en 3 segundos hasta extender casi por completo."
            ),
            commonMistakes = listOf(
                "Levantar la cadera del banco para ganar impulso.",
                "Soltar el peso de golpe en el retorno."
            ),
            defaultWeightKg = 40f,
            eccentricNote = "Extiende lento en 3 segundos",
            concentricNote = "Contrae fuerte isquiotibial"
        ),
        Exercise(
            id = "calf_raise",
            name = "Elevación de Talones de Pie",
            primaryMuscle = MuscleGroup.LEGS,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.MACHINE,
            animationType = ExerciseAnimationType.CALF_RAISE,
            hypertrophyTip = "Haz una pausa real de 2 segundos en el estiramiento inferior para eliminar el rebote del tendón de Aquiles.",
            executionSteps = listOf(
                "Apoya el antepié en el escalón dejando los talones libres.",
                "Baja profundo estirando el gemelo durante 2 segundos completos.",
                "Sube lo más alto posible apretando arriba 1 segundo."
            ),
            commonMistakes = listOf(
                "Rebotar rápido aprovechando la elasticidad del tendón.",
                "Doblar las rodillas quitando énfasis al gastrocnemio."
            ),
            defaultWeightKg = 60f,
            eccentricNote = "Pausa de 2s estirado abajo",
            concentricNote = "Sube al máximo de puntillas"
        ),
        Exercise(
            id = "overhead_press",
            name = "Press Militar con Barra",
            primaryMuscle = MuscleGroup.SHOULDERS,
            secondaryMuscles = listOf(MuscleGroup.ARMS, MuscleGroup.CORE),
            equipment = EquipmentType.BARBELL,
            animationType = ExerciseAnimationType.OVERHEAD_PRESS,
            hypertrophyTip = "Aprieta glúteos y abdomen para evitar hiperextender la espalda baja y mete la cabeza suavemente al pasar la barra.",
            executionSteps = listOf(
                "Saca la barra desde clavículas con codos ligeramente adelantados.",
                "Empuja verticalmente pasando cerca del rostro hasta alinear sobre la cabeza.",
                "Desciende controlado tocando la parte superior del pecho."
            ),
            commonMistakes = listOf(
                "Arquear excesivamente la zona lumbar.",
                "Abrir los codos hacia afuera en el inicio."
            ),
            defaultWeightKg = 40f,
            eccentricNote = "Baja controlado a clavícula",
            concentricNote = "Empuje vertical con core firme"
        ),
        Exercise(
            id = "lateral_raise",
            name = "Elevaciones Laterales Mancuernas",
            primaryMuscle = MuscleGroup.SHOULDERS,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.DUMBBELL,
            animationType = ExerciseAnimationType.LATERAL_RAISE,
            hypertrophyTip = "Eleva los brazos en el plano escapular (30° hacia adelante) pensando en alejar las mancuernas hacia las paredes laterales.",
            executionSteps = listOf(
                "Inclina el torso 10° adelante con mancuernas a los lados.",
                "Sube los codos hasta la altura de los hombros liderando el movimiento.",
                "Desciende en 2-3 segundos manteniendo tensión constante."
            ),
            commonMistakes = listOf(
                "Usar demasiado peso balanceando la espalda.",
                "Subir más allá de los hombros activando en exceso el trapecio."
            ),
            defaultWeightKg = 10f,
            eccentricNote = "Desciende lento resistiendo gravedad",
            concentricNote = "Lleva mancuernas lejos del cuerpo"
        ),
        Exercise(
            id = "face_pull",
            name = "Face Pull en Polea Alta",
            primaryMuscle = MuscleGroup.SHOULDERS,
            secondaryMuscles = listOf(MuscleGroup.BACK),
            equipment = EquipmentType.CABLE,
            animationType = ExerciseAnimationType.FACE_PULL,
            hypertrophyTip = "Fundamental para redondear el deltoides posterior y blindar la salud del manguito rotador.",
            executionSteps = listOf(
                "Coloca la cuerda a la altura de la frente y da dos pasos atrás.",
                "Tira separando los extremos de la cuerda hacia las orejas.",
                "Rota externamente terminando con pulgares apuntando atrás."
            ),
            commonMistakes = listOf(
                "Tirar hacia el pecho en lugar de hacia la cara.",
                "Permitir que los codos caigan por debajo de los hombros."
            ),
            defaultWeightKg = 20f,
            eccentricNote = "Extiende brazos controlando polea",
            concentricNote = "Abre cuerda hacia las orejas"
        ),
        Exercise(
            id = "barbell_curl",
            name = "Curl de Bíceps con Barra Z",
            primaryMuscle = MuscleGroup.ARMS,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.BARBELL,
            animationType = ExerciseAnimationType.BARBELL_CURL,
            hypertrophyTip = "Mantén los codos pegados a los costados sin adelantarlos en exceso; controla la bajada para estimular microlesión hipertrófica.",
            executionSteps = listOf(
                "Sujeta la barra Z en el agarre cómodo manteniendo hombros atrás.",
                "Flexiona los codos llevando la barra hacia los hombros sin balancearte.",
                "Baja en 3 segundos hasta extensión completa de bíceps."
            ),
            commonMistakes = listOf(
                "Impulsarse con la cadera desde la primera repetición.",
                "Cortar el recorrido antes de estirar el brazo abajo."
            ),
            defaultWeightKg = 28f,
            eccentricNote = "Baja en 3s hasta brazo recto",
            concentricNote = "Flexión limpia sin mover codos"
        ),
        Exercise(
            id = "hammer_curl",
            name = "Curl Martillo con Mancuernas",
            primaryMuscle = MuscleGroup.ARMS,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.DUMBBELL,
            animationType = ExerciseAnimationType.HAMMER_CURL,
            hypertrophyTip = "El agarre neutro activa fuertemente el braquial y braquiorradial, dando mayor grosor visual al brazo y antebrazo.",
            executionSteps = listOf(
                "Sostén las mancuernas con palmas enfrentadas hacia tu cuerpo.",
                "Eleva manteniendo muñecas firmes y codos fijos al costado.",
                "Controla el descenso sin dejar caer el peso."
            ),
            commonMistakes = listOf(
                "Rotar la muñeca a supinación perdiendo el foco braquial.",
                "Balancear el torso."
            ),
            defaultWeightKg = 14f,
            eccentricNote = "Baja controlado con agarre neutro",
            concentricNote = "Sube firme hacia el hombro"
        ),
        Exercise(
            id = "triceps_pushdown",
            name = "Extensión de Tríceps en Polea",
            primaryMuscle = MuscleGroup.ARMS,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.CABLE,
            animationType = ExerciseAnimationType.TRICEPS_PUSHDOWN,
            hypertrophyTip = "Bloquea los codos a los costados y abre ligeramente la cuerda abajo para exprimir las tres cabezas del tríceps.",
            executionSteps = listOf(
                "Inclina ligeramente el torso y fija codos junto a las costillas.",
                "Extiende los antebrazos hacia abajo hasta extensión completa.",
                "Sube controlado dejando que el antebrazo toque el bíceps."
            ),
            commonMistakes = listOf(
                "Despegar los codos hacia adelante y atrás en cada rep.",
                "Cargar peso excesivo usando el pecho para bajar."
            ),
            defaultWeightKg = 25f,
            eccentricNote = "Flexiona codos al máximo arriba",
            concentricNote = "Extiende y separa cuerda abajo"
        ),
        Exercise(
            id = "skull_crusher",
            name = "Press Francés en Banco",
            primaryMuscle = MuscleGroup.ARMS,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.BARBELL,
            animationType = ExerciseAnimationType.SKULL_CRUSHER,
            hypertrophyTip = "Inclina los brazos unos 15° hacia atrás (detrás de la cabeza) para mantener tensión continua en la cabeza larga del tríceps.",
            executionSteps = listOf(
                "Túmbate en banco plano y lleva la barra Z ligeramente detrás de la vertical.",
                "Flexiona codos llevando la barra detrás de la coronilla.",
                "Extiende codos sin abrirlos lateralmente."
            ),
            commonMistakes = listOf(
                "Abrir los codos hacia los lados reduciendo tensión.",
                "Bajar directamente a la nariz perdiendo el ángulo de estiramiento."
            ),
            defaultWeightKg = 25f,
            eccentricNote = "Lleva barra detrás de coronilla",
            concentricNote = "Extiende codos hacia el techo"
        ),
        Exercise(
            id = "hip_thrust",
            name = "Hip Thrust con Barra",
            primaryMuscle = MuscleGroup.GLUTES,
            secondaryMuscles = listOf(MuscleGroup.LEGS),
            equipment = EquipmentType.BARBELL,
            animationType = ExerciseAnimationType.HIP_THRUST,
            hypertrophyTip = "Mira hacia adelante (mentón al pecho) y realiza retroversión pélvica arriba manteniendo 1 segundo de contracción máxima.",
            executionSteps = listOf(
                "Apoya la parte inferior de las escápulas en el banco con barra sobre la cadera.",
                "Coloca pies de modo que las tibias queden verticales arriba.",
                "Empuja con talones hasta alinear torso y muslos, pausa 1s y baja controlado."
            ),
            commonMistakes = listOf(
                "Hiperextender la zona lumbar en la parte alta.",
                "Colocar los pies demasiado lejos (carga isquios) o muy cerca (carga cuádriceps)."
            ),
            defaultWeightKg = 90f,
            eccentricNote = "Baja cadera en bloque controlado",
            concentricNote = "Pausa 1s apretando glúteos arriba"
        ),
        Exercise(
            id = "ab_crunch",
            name = "Crunch Abdominal en Polea / Suelo",
            primaryMuscle = MuscleGroup.CORE,
            secondaryMuscles = emptyList(),
            equipment = EquipmentType.CABLE,
            animationType = ExerciseAnimationType.AB_WHEEL_CRUNCH,
            hypertrophyTip = "El abdomen crece con sobrecarga progresiva igual que cualquier músculo: flexiona la columna acercando costillas a la pelvis, no dobles solo la cadera.",
            executionSteps = listOf(
                "De rodillas frente a polea alta o en colchoneta, fija la cadera.",
                "Exhala fuerte mientras enrollas las costillas hacia la pelvis.",
                "Sube lento controlando la extensión abdominal."
            ),
            commonMistakes = listOf(
                "Tirar con los brazos o flexionar solo las caderas.",
                "Hacer 50 repeticiones rápidas sin tensión real."
            ),
            defaultWeightKg = 25f,
            eccentricNote = "Extiende columna con control",
            concentricNote = "Enrolla costillas hacia pelvis"
        )
    )

    private val exerciseMap: Map<String, Exercise> = exercises.associateBy { it.id }

    fun getExerciseById(id: String): Exercise? = exerciseMap[id]

    val programs: List<HypertrophyProgram> = listOf(
        HypertrophyProgram(
            id = "ppl_6",
            name = "Push / Pull / Legs",
            subtitle = "Estándar de oro para hipertrofia · Frecuencia 2",
            daysPerWeek = 6,
            level = DifficultyLevel.INTERMEDIATE,
            goalBadge = "MÁXIMO VOLUMEN",
            scientificRationale = "Divide los patrones de empuje, tracción y pierna permitiendo 12-18 series semanales por grupo muscular con recuperación óptima cada 72 horas.",
            weeklyMuscleSets = mapOf(
                MuscleGroup.CHEST to 14,
                MuscleGroup.BACK to 16,
                MuscleGroup.LEGS to 16,
                MuscleGroup.SHOULDERS to 14,
                MuscleGroup.ARMS to 12,
                MuscleGroup.GLUTES to 8
            ),
            days = listOf(
                WorkoutDay(
                    id = "ppl_push_a",
                    title = "Empuje A · Pecho, Hombro y Tríceps",
                    focusSummary = "Pectoral clavicular/medio, deltoides lateral y tríceps",
                    estimatedMinutes = 55,
                    exercises = listOf(
                        RoutineExercise("bench_press", 4, "6-8", 120, "RIR 1-2", "Prioriza carga progresiva"),
                        RoutineExercise("incline_db_press", 3, "8-12", 90, "RIR 1", "Banco a 30° y bajada profunda"),
                        RoutineExercise("cable_fly", 3, "12-15", 60, "RIR 0-1", "Aprieta 1s al centro"),
                        RoutineExercise("lateral_raise", 4, "12-15", 60, "RIR 0-1", "Controla la bajada 2s"),
                        RoutineExercise("triceps_pushdown", 3, "10-12", 75, "RIR 1", "Codos fijos al torso")
                    )
                ),
                WorkoutDay(
                    id = "ppl_pull_a",
                    title = "Tirón A · Espalda, Posterior y Bíceps",
                    focusSummary = "Amplitud dorsal, densidad media y flexores de codo",
                    estimatedMinutes = 55,
                    exercises = listOf(
                        RoutineExercise("pull_up", 3, "6-10", 120, "RIR 1-2", "Pecho hacia la barra"),
                        RoutineExercise("barbell_row", 4, "8-10", 120, "RIR 1-2", "Torso firme a 40°"),
                        RoutineExercise("seated_cable_row", 3, "10-12", 90, "RIR 1", "Estira escápulas adelante"),
                        RoutineExercise("face_pull", 3, "15-20", 60, "RIR 1", "Rota pulgares atrás"),
                        RoutineExercise("barbell_curl", 3, "8-12", 75, "RIR 0-1", "Sin balanceo lumbar"),
                        RoutineExercise("hammer_curl", 3, "10-12", 60, "RIR 1", "Enfoque braquial")
                    )
                ),
                WorkoutDay(
                    id = "ppl_legs_a",
                    title = "Pierna A · Cuádriceps, Femoral y Gemelo",
                    focusSummary = "Fuerza base de sentadilla + aislamiento de pierna",
                    estimatedMinutes = 60,
                    exercises = listOf(
                        RoutineExercise("barbell_squat", 4, "6-8", 150, "RIR 2", "Profundidad paralela o más"),
                        RoutineExercise("romanian_deadlift", 3, "8-10", 120, "RIR 1-2", "Máximo estiramiento femoral"),
                        RoutineExercise("leg_press", 3, "10-12", 90, "RIR 1", "Pies bajos para cuádriceps"),
                        RoutineExercise("leg_curl", 3, "10-15", 75, "RIR 0-1", "Excéntrica de 3s"),
                        RoutineExercise("calf_raise", 4, "12-15", 60, "RIR 0-1", "Pausa 2s abajo")
                    )
                ),
                WorkoutDay(
                    id = "ppl_push_b",
                    title = "Empuje B · Hombro Militar y Pecho Superior",
                    focusSummary = "Énfasis en deltoides anterior/lateral y tríceps largo",
                    estimatedMinutes = 50,
                    exercises = listOf(
                        RoutineExercise("overhead_press", 4, "6-8", 120, "RIR 1-2", "Abdomen y glúteos firmes"),
                        RoutineExercise("incline_db_press", 4, "8-10", 90, "RIR 1", "Estiramiento pectoral superior"),
                        RoutineExercise("dips", 3, "8-12", 90, "RIR 1", "Torso inclinado 20°"),
                        RoutineExercise("lateral_raise", 4, "15-20", 60, "RIR 0", "Series al fallo técnico"),
                        RoutineExercise("skull_crusher", 3, "10-12", 75, "RIR 1", "Brazos 15° hacia atrás")
                    )
                ),
                WorkoutDay(
                    id = "ppl_pull_b",
                    title = "Tirón B · Densidad Dorsal y Brazos",
                    focusSummary = "Jalón vertical + remos controlados y bíceps",
                    estimatedMinutes = 50,
                    exercises = listOf(
                        RoutineExercise("lat_pulldown", 4, "8-12", 90, "RIR 1", "Estira arriba por completo"),
                        RoutineExercise("seated_cable_row", 4, "10-12", 90, "RIR 1", "Pausa 1s en abdomen"),
                        RoutineExercise("face_pull", 4, "15-20", 60, "RIR 1", "Control escapular"),
                        RoutineExercise("barbell_curl", 3, "10-12", 75, "RIR 0-1", "Bajada de 3 segundos"),
                        RoutineExercise("ab_crunch", 3, "12-15", 60, "RIR 1", "Enrolla costillas a pelvis")
                    )
                ),
                WorkoutDay(
                    id = "ppl_legs_b",
                    title = "Pierna B · Glúteo, Isquios y Cuádriceps",
                    focusSummary = "Cadena posterior dominante + prensa de alto volumen",
                    estimatedMinutes = 55,
                    exercises = listOf(
                        RoutineExercise("romanian_deadlift", 4, "8-10", 120, "RIR 1-2", "Barra pegada al muslo"),
                        RoutineExercise("leg_press", 4, "10-12", 120, "RIR 1", "Controla la bajada"),
                        RoutineExercise("hip_thrust", 3, "8-12", 90, "RIR 1", "Pausa 1s arriba"),
                        RoutineExercise("leg_curl", 3, "12-15", 75, "RIR 0-1", "Sin levantar cadera"),
                        RoutineExercise("calf_raise", 4, "12-15", 60, "RIR 0-1", "Rango completo")
                    )
                )
            )
        ),
        HypertrophyProgram(
            id = "upper_lower_4",
            name = "Torso / Pierna 4 Días",
            subtitle = "Balance perfecto entre fuerza, volumen y recuperación",
            daysPerWeek = 4,
            level = DifficultyLevel.INTERMEDIATE,
            goalBadge = "MÁS EFICIENTE",
            scientificRationale = "Ideal para trabajar 4 días por semana con frecuencia 2 en cada grupo muscular, permitiendo días de descanso entre sesiones pesadas.",
            weeklyMuscleSets = mapOf(
                MuscleGroup.CHEST to 10,
                MuscleGroup.BACK to 12,
                MuscleGroup.LEGS to 14,
                MuscleGroup.SHOULDERS to 10,
                MuscleGroup.ARMS to 10,
                MuscleGroup.GLUTES to 8
            ),
            days = listOf(
                WorkoutDay(
                    id = "ul_upper_a",
                    title = "Torso A · Fuerza e Hipertrofia",
                    focusSummary = "Compuestos pesados de pecho, espalda y hombro",
                    estimatedMinutes = 55,
                    exercises = listOf(
                        RoutineExercise("bench_press", 4, "6-8", 120, "RIR 1-2", "Técnica explosiva"),
                        RoutineExercise("barbell_row", 4, "6-8", 120, "RIR 1-2", "Retracción escapular firme"),
                        RoutineExercise("overhead_press", 3, "8-10", 90, "RIR 1", "Core bloqueado"),
                        RoutineExercise("lat_pulldown", 3, "10-12", 90, "RIR 1", "Codos hacia abajo"),
                        RoutineExercise("barbell_curl", 3, "10-12", 60, "RIR 1", "Control excéntrico"),
                        RoutineExercise("triceps_pushdown", 3, "10-12", 60, "RIR 1", "Extensión completa")
                    )
                ),
                WorkoutDay(
                    id = "ul_lower_a",
                    title = "Pierna A · Cuádriceps Dominante",
                    focusSummary = "Sentadilla pesada + prensa, femoral y gemelos",
                    estimatedMinutes = 55,
                    exercises = listOf(
                        RoutineExercise("barbell_squat", 4, "6-8", 150, "RIR 2", "Profundidad consistente"),
                        RoutineExercise("romanian_deadlift", 3, "8-10", 120, "RIR 1-2", "Bisagra limpia"),
                        RoutineExercise("leg_press", 3, "12-15", 90, "RIR 1", "Tensión continua"),
                        RoutineExercise("calf_raise", 4, "12-15", 60, "RIR 0-1", "Pausa abajo 2s"),
                        RoutineExercise("ab_crunch", 3, "12-15", 60, "RIR 1", "Sobrecarga progresiva")
                    )
                ),
                WorkoutDay(
                    id = "ul_upper_b",
                    title = "Torso B · Volumen y Estética",
                    focusSummary = "Pecho inclinado, amplitud dorsal, laterales y brazos",
                    estimatedMinutes = 55,
                    exercises = listOf(
                        RoutineExercise("incline_db_press", 4, "8-12", 90, "RIR 1", "Banco 30°"),
                        RoutineExercise("pull_up", 3, "8-10", 120, "RIR 1", "Rango completo"),
                        RoutineExercise("cable_fly", 3, "12-15", 60, "RIR 0-1", "Contracción pico"),
                        RoutineExercise("lateral_raise", 4, "12-15", 60, "RIR 0", "Plano escapular"),
                        RoutineExercise("face_pull", 3, "15-20", 60, "RIR 1", "Salud de hombros"),
                        RoutineExercise("hammer_curl", 3, "10-12", 60, "RIR 1", "Braquial y antebrazo"),
                        RoutineExercise("skull_crusher", 3, "10-12", 60, "RIR 1", "Cabeza larga tríceps")
                    )
                ),
                WorkoutDay(
                    id = "ul_lower_b",
                    title = "Pierna B · Cadena Posterior y Glúteo",
                    focusSummary = "Peso muerto rumano + hip thrust y curl femoral",
                    estimatedMinutes = 55,
                    exercises = listOf(
                        RoutineExercise("romanian_deadlift", 4, "6-8", 120, "RIR 1-2", "Control lumbar"),
                        RoutineExercise("hip_thrust", 4, "8-12", 90, "RIR 1", "Pausa arriba 1s"),
                        RoutineExercise("leg_press", 3, "10-12", 90, "RIR 1", "Rango profundo"),
                        RoutineExercise("leg_curl", 4, "10-12", 75, "RIR 0-1", "Bajada lenta"),
                        RoutineExercise("calf_raise", 4, "12-15", 60, "RIR 0-1", "Sin rebote")
                    )
                )
            )
        ),
        HypertrophyProgram(
            id = "fullbody_3",
            name = "Full Body Hipertrofia",
            subtitle = "Máxima síntesis proteica en 3 sesiones semanales",
            daysPerWeek = 3,
            level = DifficultyLevel.BEGINNER,
            goalBadge = "BASE SÓLIDA",
            scientificRationale = "Estimula todos los grupos musculares 3 veces por semana con ejercicios multiarticulares clave y bajo volumen por sesión para principiantes e intermedios.",
            weeklyMuscleSets = mapOf(
                MuscleGroup.CHEST to 9,
                MuscleGroup.BACK to 10,
                MuscleGroup.LEGS to 12,
                MuscleGroup.SHOULDERS to 9,
                MuscleGroup.ARMS to 8,
                MuscleGroup.CORE to 6
            ),
            days = listOf(
                WorkoutDay(
                    id = "fb_a",
                    title = "Sesión A · Compuestos Principales",
                    focusSummary = "Sentadilla, press plano, remo y bíceps",
                    estimatedMinutes = 50,
                    exercises = listOf(
                        RoutineExercise("barbell_squat", 3, "8-10", 120, "RIR 2", "Prioriza técnica"),
                        RoutineExercise("bench_press", 3, "8-10", 120, "RIR 1-2", "Pausa breve abajo"),
                        RoutineExercise("barbell_row", 3, "8-10", 90, "RIR 1-2", "Espalda neutra"),
                        RoutineExercise("lateral_raise", 3, "12-15", 60, "RIR 1", "Subida controlada"),
                        RoutineExercise("barbell_curl", 2, "10-12", 60, "RIR 1", "Sin impulso")
                    )
                ),
                WorkoutDay(
                    id = "fb_b",
                    title = "Sesión B · Tracción y Cadena Posterior",
                    focusSummary = "Peso muerto rumano, press militar, jalón y tríceps",
                    estimatedMinutes = 50,
                    exercises = listOf(
                        RoutineExercise("romanian_deadlift", 3, "8-10", 120, "RIR 2", "Cadera atrás"),
                        RoutineExercise("overhead_press", 3, "8-10", 90, "RIR 1-2", "Trayectoria vertical"),
                        RoutineExercise("lat_pulldown", 3, "10-12", 90, "RIR 1", "Estira dorsales"),
                        RoutineExercise("dips", 3, "8-12", 90, "RIR 1", "Pecho y tríceps"),
                        RoutineExercise("ab_crunch", 3, "12-15", 60, "RIR 1", "Contracción real")
                    )
                ),
                WorkoutDay(
                    id = "fb_c",
                    title = "Sesión C · Hipertrofia Completa",
                    focusSummary = "Prensa, press inclinado, remo sentado y brazos",
                    estimatedMinutes = 50,
                    exercises = listOf(
                        RoutineExercise("leg_press", 3, "10-12", 90, "RIR 1", "Rango profundo"),
                        RoutineExercise("incline_db_press", 3, "10-12", 90, "RIR 1", "Banco 30°"),
                        RoutineExercise("seated_cable_row", 3, "10-12", 90, "RIR 1", "Junta escápulas"),
                        RoutineExercise("leg_curl", 3, "10-12", 75, "RIR 1", "Control femoral"),
                        RoutineExercise("hammer_curl", 2, "10-12", 60, "RIR 1", "Brazo completo"),
                        RoutineExercise("triceps_pushdown", 2, "10-12", 60, "RIR 1", "Tríceps estricto")
                    )
                )
            )
        ),
        HypertrophyProgram(
            id = "arnold_5",
            name = "Arnold Split Estético",
            subtitle = "Pecho/Espalda · Hombros/Brazos · Piernas",
            daysPerWeek = 5,
            level = DifficultyLevel.ADVANCED,
            goalBadge = "ESTÉTICA CLÁSICA",
            scientificRationale = "Empareja músculos antagonistas (pecho con espalda) y dedica un día completo a deltoides y brazos para máxima congestión e hipertrofia.",
            weeklyMuscleSets = mapOf(
                MuscleGroup.CHEST to 14,
                MuscleGroup.BACK to 14,
                MuscleGroup.SHOULDERS to 15,
                MuscleGroup.ARMS to 16,
                MuscleGroup.LEGS to 12
            ),
            days = listOf(
                WorkoutDay(
                    id = "arnold_chest_back",
                    title = "Día 1 · Pecho y Espalda (Antagonistas)",
                    focusSummary = "Alternancia pecho/espalda de alto rendimiento",
                    estimatedMinutes = 60,
                    exercises = listOf(
                        RoutineExercise("bench_press", 4, "6-8", 120, "RIR 1", "Base de fuerza"),
                        RoutineExercise("pull_up", 4, "8-10", 120, "RIR 1", "Amplitud dorsal"),
                        RoutineExercise("incline_db_press", 3, "8-12", 90, "RIR 1", "Pecho superior"),
                        RoutineExercise("barbell_row", 4, "8-10", 90, "RIR 1", "Densidad media"),
                        RoutineExercise("cable_fly", 3, "12-15", 60, "RIR 0", "Bombeo final")
                    )
                ),
                WorkoutDay(
                    id = "arnold_shoulders_arms",
                    title = "Día 2 · Hombros y Brazos 3D",
                    focusSummary = "Deltoides completo + bíceps y tríceps",
                    estimatedMinutes = 55,
                    exercises = listOf(
                        RoutineExercise("overhead_press", 4, "6-8", 120, "RIR 1", "Empuje estricto"),
                        RoutineExercise("lateral_raise", 4, "12-15", 60, "RIR 0", "Anchura de hombros"),
                        RoutineExercise("face_pull", 3, "15-20", 60, "RIR 1", "Deltoides posterior"),
                        RoutineExercise("barbell_curl", 4, "8-12", 75, "RIR 0-1", "Bíceps completo"),
                        RoutineExercise("skull_crusher", 4, "8-12", 75, "RIR 0-1", "Cabeza larga"),
                        RoutineExercise("hammer_curl", 3, "10-12", 60, "RIR 1", "Grosor braquial")
                    )
                ),
                WorkoutDay(
                    id = "arnold_legs",
                    title = "Día 3 · Piernas Completas",
                    focusSummary = "Cuádriceps, isquiotibiales, glúteos y gemelos",
                    estimatedMinutes = 60,
                    exercises = listOf(
                        RoutineExercise("barbell_squat", 4, "6-8", 150, "RIR 2", "Profundidad total"),
                        RoutineExercise("romanian_deadlift", 4, "8-10", 120, "RIR 1", "Estiramiento femoral"),
                        RoutineExercise("leg_press", 3, "10-12", 90, "RIR 1", "Sobrecarga segura"),
                        RoutineExercise("leg_curl", 3, "12-15", 75, "RIR 0-1", "Aislamiento"),
                        RoutineExercise("calf_raise", 4, "15-20", 60, "RIR 0", "Pausa abajo")
                    )
                )
            )
        ),
        HypertrophyProgram(
            id = "def_upper_lower_4",
            name = "Torso / Pierna Definición",
            subtitle = "Retén fuerza y músculo mientras bajas grasa · 4 días",
            daysPerWeek = 4,
            level = DifficultyLevel.INTERMEDIATE,
            goal = TrainingGoal.DEFINITION,
            goalBadge = "DEFINICIÓN PRO",
            scientificRationale = "Mantiene compuestos pesados (6-10 reps) para enviar la señal de conservar masa muscular en déficit calórico, combinados con accesorios a 12-15 reps y descansos de 60s.",
            weeklyMuscleSets = mapOf(
                MuscleGroup.CHEST to 10,
                MuscleGroup.BACK to 12,
                MuscleGroup.LEGS to 12,
                MuscleGroup.SHOULDERS to 10,
                MuscleGroup.ARMS to 8,
                MuscleGroup.CORE to 6
            ),
            days = listOf(
                WorkoutDay(
                    id = "def_ul_upper_a",
                    title = "Torso A · Fuerza Retentiva",
                    focusSummary = "Cargas firmes en banca y remo + bombeo metabólico",
                    estimatedMinutes = 50,
                    exercises = listOf(
                        RoutineExercise("bench_press", 3, "6-8", 120, "RIR 1-2", "Mantén tus pesos"),
                        RoutineExercise("barbell_row", 3, "8-10", 90, "RIR 1-2", "Espalda firme"),
                        RoutineExercise("incline_db_press", 3, "10-12", 75, "RIR 1", "Descanso controlado"),
                        RoutineExercise("lat_pulldown", 3, "12-15", 60, "RIR 1", "Ritmo constante"),
                        RoutineExercise("lateral_raise", 3, "15-20", 45, "RIR 0-1", "Descanso corto"),
                        RoutineExercise("triceps_pushdown", 3, "12-15", 45, "RIR 1", "Sin pausa larga")
                    )
                ),
                WorkoutDay(
                    id = "def_ul_lower_a",
                    title = "Pierna A · Tensión y Gasto",
                    focusSummary = "Sentadilla + prensa y abdomen con poco descanso",
                    estimatedMinutes = 50,
                    exercises = listOf(
                        RoutineExercise("barbell_squat", 3, "6-8", 120, "RIR 2", "Profundidad real"),
                        RoutineExercise("romanian_deadlift", 3, "8-10", 90, "RIR 1-2", "Control femoral"),
                        RoutineExercise("leg_press", 3, "12-15", 75, "RIR 1", "Tensión continua"),
                        RoutineExercise("calf_raise", 3, "15-20", 45, "RIR 0-1", "Pausa abajo"),
                        RoutineExercise("ab_crunch", 3, "15-20", 45, "RIR 1", "Abdomen firme")
                    )
                ),
                WorkoutDay(
                    id = "def_ul_upper_b",
                    title = "Torso B · Densidad y Corte",
                    focusSummary = "Dominadas, press militar y aislamiento rápido",
                    estimatedMinutes = 48,
                    exercises = listOf(
                        RoutineExercise("overhead_press", 3, "8-10", 90, "RIR 1-2", "Sostén la fuerza"),
                        RoutineExercise("pull_up", 3, "8-12", 90, "RIR 1", "Rango completo"),
                        RoutineExercise("cable_fly", 3, "12-15", 45, "RIR 0-1", "Aprieta 1s al centro"),
                        RoutineExercise("seated_cable_row", 3, "12-15", 60, "RIR 1", "Escápulas atrás"),
                        RoutineExercise("face_pull", 3, "15-20", 45, "RIR 1", "Postura y hombro"),
                        RoutineExercise("barbell_curl", 3, "12-15", 45, "RIR 1", "Ritmo ágil")
                    )
                ),
                WorkoutDay(
                    id = "def_ul_lower_b",
                    title = "Pierna B · Glúteo e Isquios",
                    focusSummary = "Cadena posterior + densidad metabólica",
                    estimatedMinutes = 48,
                    exercises = listOf(
                        RoutineExercise("romanian_deadlift", 3, "8-10", 90, "RIR 1-2", "Barra pegada"),
                        RoutineExercise("hip_thrust", 3, "10-12", 75, "RIR 1", "Pausa arriba"),
                        RoutineExercise("leg_curl", 3, "12-15", 60, "RIR 0-1", "Excéntrica 3s"),
                        RoutineExercise("leg_press", 3, "12-15", 75, "RIR 1", "Sin bloqueo"),
                        RoutineExercise("ab_crunch", 3, "15-20", 45, "RIR 1", "Exhala al subir")
                    )
                )
            )
        ),
        HypertrophyProgram(
            id = "def_ppl_density_5",
            name = "Corte Estético 5 Días",
            subtitle = "Alto ritmo metabólico sin perder tamaño muscular",
            daysPerWeek = 5,
            level = DifficultyLevel.ADVANCED,
            goal = TrainingGoal.DEFINITION,
            goalBadge = "MARCAJE Y TONO",
            scientificRationale = "Combina tensión mecánica al inicio de cada sesión con series de 12-15 repeticiones y descansos de 45-60s para maximizar el gasto energético preservando el músculo.",
            weeklyMuscleSets = mapOf(
                MuscleGroup.CHEST to 12,
                MuscleGroup.BACK to 12,
                MuscleGroup.LEGS to 12,
                MuscleGroup.SHOULDERS to 12,
                MuscleGroup.ARMS to 10,
                MuscleGroup.CORE to 6
            ),
            days = listOf(
                WorkoutDay(
                    id = "def_ppl_push",
                    title = "Día 1 · Pecho y Tríceps Definición",
                    focusSummary = "Press inclinado, fondos y poleas de alto ritmo",
                    estimatedMinutes = 45,
                    exercises = listOf(
                        RoutineExercise("incline_db_press", 4, "8-10", 90, "RIR 1", "Base clavicular"),
                        RoutineExercise("dips", 3, "10-12", 75, "RIR 1", "Control profundo"),
                        RoutineExercise("cable_fly", 3, "15", 45, "RIR 0-1", "Pausa en contracción"),
                        RoutineExercise("triceps_pushdown", 3, "12-15", 45, "RIR 1", "Descanso corto"),
                        RoutineExercise("skull_crusher", 3, "12-15", 60, "RIR 1", "Codos fijos")
                    )
                ),
                WorkoutDay(
                    id = "def_ppl_pull",
                    title = "Día 2 · Espalda y Bíceps",
                    focusSummary = "Dorsal ancho, postura y brazos marcados",
                    estimatedMinutes = 45,
                    exercises = listOf(
                        RoutineExercise("pull_up", 3, "8-12", 90, "RIR 1", "Pecho a barra"),
                        RoutineExercise("seated_cable_row", 4, "10-12", 60, "RIR 1", "Aprieta atrás"),
                        RoutineExercise("lat_pulldown", 3, "12-15", 60, "RIR 1", "Estira arriba"),
                        RoutineExercise("face_pull", 3, "15-20", 45, "RIR 1", "Hombro posterior"),
                        RoutineExercise("hammer_curl", 3, "12-15", 45, "RIR 1", "Sin balanceo")
                    )
                ),
                WorkoutDay(
                    id = "def_ppl_legs",
                    title = "Día 3 · Pierna y Core Metabólico",
                    focusSummary = "Cuádriceps, femoral y cintura fuerte",
                    estimatedMinutes = 50,
                    exercises = listOf(
                        RoutineExercise("barbell_squat", 4, "8-10", 120, "RIR 2", "Profundidad limpia"),
                        RoutineExercise("romanian_deadlift", 3, "10-12", 90, "RIR 1", "Isquios firmes"),
                        RoutineExercise("leg_curl", 3, "12-15", 60, "RIR 1", "Control total"),
                        RoutineExercise("calf_raise", 4, "15-20", 45, "RIR 0", "Rango completo"),
                        RoutineExercise("ab_crunch", 3, "15-20", 45, "RIR 1", "Contracción real")
                    )
                ),
                WorkoutDay(
                    id = "def_ppl_shoulders",
                    title = "Día 4 · Hombros 3D y Brazos",
                    focusSummary = "Deltoides lateral/posterior para cintura más estrecha",
                    estimatedMinutes = 45,
                    exercises = listOf(
                        RoutineExercise("overhead_press", 4, "8-10", 90, "RIR 1", "Core apretado"),
                        RoutineExercise("lateral_raise", 5, "15-20", 45, "RIR 0", "Bombeo lateral"),
                        RoutineExercise("face_pull", 4, "15-20", 45, "RIR 1", "Control escapular"),
                        RoutineExercise("barbell_curl", 3, "12-15", 45, "RIR 1", "Bajada lenta"),
                        RoutineExercise("triceps_pushdown", 3, "12-15", 45, "RIR 1", "Extensión total")
                    )
                ),
                WorkoutDay(
                    id = "def_ppl_full_cut",
                    title = "Día 5 · Circuito Torso/Pierna",
                    focusSummary = "Gasto calórico final de la semana",
                    estimatedMinutes = 42,
                    exercises = listOf(
                        RoutineExercise("leg_press", 3, "12-15", 60, "RIR 1", "Ritmo constante"),
                        RoutineExercise("bench_press", 3, "8-10", 75, "RIR 1-2", "Empuje limpio"),
                        RoutineExercise("barbell_row", 3, "10-12", 60, "RIR 1", "Torso estable"),
                        RoutineExercise("hip_thrust", 3, "12-15", 60, "RIR 1", "Glúteo activo"),
                        RoutineExercise("ab_crunch", 3, "15-20", 45, "RIR 1", "Cierre metabólico")
                    )
                )
            )
        ),
        HypertrophyProgram(
            id = "loss_circuit_3",
            name = "Full Body Quema Grasa",
            subtitle = "Circuito de cuerpo completo · 3 días de alto gasto",
            daysPerWeek = 3,
            level = DifficultyLevel.BEGINNER,
            goal = TrainingGoal.WEIGHT_LOSS,
            goalBadge = "QUEMA GRASA",
            scientificRationale = "Prioriza ejercicios globales que involucran grandes masas musculares con descansos breves (45-60s) para elevar el consumo calórico mientras fortaleces todo el cuerpo.",
            weeklyMuscleSets = mapOf(
                MuscleGroup.LEGS to 12,
                MuscleGroup.BACK to 10,
                MuscleGroup.CHEST to 9,
                MuscleGroup.GLUTES to 8,
                MuscleGroup.SHOULDERS to 6,
                MuscleGroup.CORE to 9
            ),
            days = listOf(
                WorkoutDay(
                    id = "loss_fb_a",
                    title = "Circuito A · Pierna, Pecho y Remo",
                    focusSummary = "Movimientos grandes para máximo gasto calórico",
                    estimatedMinutes = 40,
                    exercises = listOf(
                        RoutineExercise("barbell_squat", 3, "10-12", 75, "RIR 2", "Ritmo constante"),
                        RoutineExercise("bench_press", 3, "10-12", 60, "RIR 2", "Respiración fluida"),
                        RoutineExercise("lat_pulldown", 3, "12-15", 60, "RIR 1", "Descanso breve"),
                        RoutineExercise("hip_thrust", 3, "12-15", 60, "RIR 1", "Activa glúteos"),
                        RoutineExercise("ab_crunch", 3, "15-20", 45, "RIR 1", "Sin descanso largo")
                    )
                ),
                WorkoutDay(
                    id = "loss_fb_b",
                    title = "Circuito B · Cadena Posterior y Hombro",
                    focusSummary = "Peso muerto rumano, press militar y remo",
                    estimatedMinutes = 40,
                    exercises = listOf(
                        RoutineExercise("romanian_deadlift", 3, "10-12", 75, "RIR 2", "Espalda recta"),
                        RoutineExercise("overhead_press", 3, "10-12", 60, "RIR 1-2", "De pie para más gasto"),
                        RoutineExercise("seated_cable_row", 3, "12-15", 60, "RIR 1", "Ritmo continuo"),
                        RoutineExercise("dips", 3, "8-12", 60, "RIR 1", "O flexiones si prefieres"),
                        RoutineExercise("ab_crunch", 3, "15-20", 45, "RIR 1", "Cintura firme")
                    )
                ),
                WorkoutDay(
                    id = "loss_fb_c",
                    title = "Circuito C · Metabólico Completo",
                    focusSummary = "Prensa, mancuernas, dominadas/jalón y core",
                    estimatedMinutes = 42,
                    exercises = listOf(
                        RoutineExercise("leg_press", 4, "12-15", 60, "RIR 1", "Sin parar arriba"),
                        RoutineExercise("incline_db_press", 3, "12-15", 60, "RIR 1", "Controlado"),
                        RoutineExercise("barbell_row", 3, "10-12", 60, "RIR 1", "Postura firme"),
                        RoutineExercise("lateral_raise", 3, "15", 45, "RIR 1", "Hombros activos"),
                        RoutineExercise("ab_crunch", 3, "15-20", 45, "RIR 1", "Final metabólico")
                    )
                )
            )
        ),
        HypertrophyProgram(
            id = "loss_metabolic_4",
            name = "Metabólico 4 Días · Fuerza + Gasto",
            subtitle = "Alterna tren superior e inferior con descansos cortos",
            daysPerWeek = 4,
            level = DifficultyLevel.INTERMEDIATE,
            goal = TrainingGoal.WEIGHT_LOSS,
            goalBadge = "BAJAR DE PESO",
            scientificRationale = "Combina ejercicios básicos multiarticulares a 10-15 repeticiones con pausas de 45-60 segundos para mantener el metabolismo activo 4 días por semana.",
            weeklyMuscleSets = mapOf(
                MuscleGroup.LEGS to 14,
                MuscleGroup.BACK to 12,
                MuscleGroup.CHEST to 10,
                MuscleGroup.SHOULDERS to 9,
                MuscleGroup.GLUTES to 8,
                MuscleGroup.CORE to 8
            ),
            days = listOf(
                WorkoutDay(
                    id = "loss_m_upper_a",
                    title = "Día 1 · Tren Superior Dinámico",
                    focusSummary = "Empuje y tirón alternados con poca pausa",
                    estimatedMinutes = 42,
                    exercises = listOf(
                        RoutineExercise("bench_press", 3, "10-12", 60, "RIR 1-2", "Buen ritmo"),
                        RoutineExercise("barbell_row", 3, "10-12", 60, "RIR 1-2", "Sin balanceo"),
                        RoutineExercise("overhead_press", 3, "10-12", 60, "RIR 1", "De pie"),
                        RoutineExercise("lat_pulldown", 3, "12-15", 45, "RIR 1", "Descanso corto"),
                        RoutineExercise("ab_crunch", 3, "15-20", 45, "RIR 1", "Abdomen activo")
                    )
                ),
                WorkoutDay(
                    id = "loss_m_lower_a",
                    title = "Día 2 · Pierna y Glúteo Activo",
                    focusSummary = "Máximo consumo energético con tren inferior",
                    estimatedMinutes = 45,
                    exercises = listOf(
                        RoutineExercise("barbell_squat", 4, "10-12", 75, "RIR 2", "Profundidad segura"),
                        RoutineExercise("hip_thrust", 3, "12-15", 60, "RIR 1", "Empuje de cadera"),
                        RoutineExercise("leg_curl", 3, "12-15", 45, "RIR 1", "Ritmo continuo"),
                        RoutineExercise("calf_raise", 3, "15-20", 45, "RIR 0", "Sin pausa larga")
                    )
                ),
                WorkoutDay(
                    id = "loss_m_upper_b",
                    title = "Día 3 · Torso Metabólico",
                    focusSummary = "Mancuernas, poleas y hombros sin pausas largas",
                    estimatedMinutes = 40,
                    exercises = listOf(
                        RoutineExercise("incline_db_press", 3, "12-15", 60, "RIR 1", "Subida ágil"),
                        RoutineExercise("seated_cable_row", 3, "12-15", 60, "RIR 1", "Junta escápulas"),
                        RoutineExercise("dips", 3, "10-12", 60, "RIR 1", "Rango completo"),
                        RoutineExercise("lateral_raise", 3, "15-20", 45, "RIR 0-1", "Sin impulso"),
                        RoutineExercise("face_pull", 3, "15-20", 45, "RIR 1", "Postura firme")
                    )
                ),
                WorkoutDay(
                    id = "loss_m_lower_b",
                    title = "Día 4 · Pierna Posterior y Core",
                    focusSummary = "Peso muerto rumano, prensa y abdomen",
                    estimatedMinutes = 45,
                    exercises = listOf(
                        RoutineExercise("romanian_deadlift", 4, "10-12", 75, "RIR 1-2", "Bisagra firme"),
                        RoutineExercise("leg_press", 4, "12-15", 60, "RIR 1", "Tensión continua"),
                        RoutineExercise("hip_thrust", 3, "12-15", 60, "RIR 1", "Aprieta arriba"),
                        RoutineExercise("ab_crunch", 4, "15-20", 45, "RIR 1", "Cierre intenso")
                    )
                )
            )
        )
    )
}
