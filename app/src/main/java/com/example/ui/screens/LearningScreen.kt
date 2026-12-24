package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items as lazyItems
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.foundation.layout.width
import com.example.data.catalog.UniversalLibrarySearch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.MemorizationProgressEntity
import com.example.data.preferences.UserSettings
import com.example.ui.RafiqViewModel
import com.example.ui.components.ProvenancePill

private data class LearningStep(
    val number: Int,
    val title: String,
    val titleAr: String,
    val detail: String,
    val reference: String,
)

private data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val reference: String,
)

private val wuduSteps = listOf(
    LearningStep(1, "Intention & Bismillah", "النية والتسمية", "Formuler l'intention dans le cœur et prononcer Bismillah.", "Sahih Al-Bukhari 1 · Coran 5:6"),
    LearningStep(2, "Lavage des mains (3×)", "غسل الكفين ثلاثًا", "Laver les deux mains jusqu'aux poignets en passant entre les doigts.", "Sahih Al-Bukhari 159"),
    LearningStep(3, "Rinçage bouche & nez (3×)", "المضمضة والاستنشاق", "Se rincer la bouche puis inspirer et expirer l'eau par le nez.", "Sahih Al-Bukhari 159"),
    LearningStep(4, "Lavage du visage (3×)", "غسل الوجه", "Des racines des cheveux au menton, d'une oreille à l'autre.", "Coran 5:6"),
    LearningStep(5, "Avant-bras jusqu'aux coudes (3×)", "غسل اليدين إلى المرفقين", "Commencer par le bras droit puis le gauche, coudes inclus.", "Coran 5:6"),
    LearningStep(6, "Essuyage de la tête & oreilles", "مسح الرأس والأذنين", "Passer les mains humides sur la tête puis les oreilles.", "Coran 5:6 · Sahih Al-Bukhari 185"),
    LearningStep(7, "Lavage des pieds jusqu'aux chevilles (3×)", "غسل الرجلين إلى الكعبين", "Pied droit puis gauche en vérifiant les talons et entre les orteils.", "Coran 5:6 · Sahih Al-Bukhari 163"),
)

private val salahSteps = listOf(
    LearningStep(1, "Orientation vers la Qibla & Intention", "القبلة والنية", "Se tourner vers la Kaaba et formuler l'intention de la prière concernée.", "Coran 2:144 · Sahih Al-Bukhari 1"),
    LearningStep(2, "Takbirat al-Ihram", "تكبيرة الإحرام", "Lever les mains et prononcer « Allahu Akbar » pour entrer en prière.", "Sahih Al-Bukhari 757"),
    LearningStep(3, "Lecture de Sourate Al-Fatiha", "قراءة الفاتحة", "Pilier de chaque rak'a (suivie d'une sourate ou de versets dans les 2 premières).", "Sahih Al-Bukhari 756"),
    LearningStep(4, "Inclinaison (Ruku')", "الركوع", "S'incliner avec sérénité en prononçant « Subhana Rabbiyal 'Adhim ».", "Sahih Al-Bukhari 757 · Muslim 772"),
    LearningStep(5, "Redressement (I'tidal)", "الاعتدال", "Se relever droit : « Sami'Allahu liman hamidah, Rabbana wa lakal hamd ».", "Sahih Al-Bukhari 789"),
    LearningStep(6, "Deux prosternations (Sujud)", "السجدتان", "Se prosterner sur les 7 membres en prononçant « Subhana Rabbiyal A'la ».", "Sahih Al-Bukhari 812"),
    LearningStep(7, "Tachahhud final & Taslim", "التشهد والتسليم", "S'asseoir pour le Tachahhud et la prière ibrahimique, puis saluer à droite (et à gauche selon l'école).", "Sahih Al-Bukhari 831 · Muslim 402"),
)

private val verifiedQuiz = listOf(
    QuizQuestion("Combien de sourates compte le Saint Coran ?", listOf("110", "112", "114", "120"), 2, "Consensus du Mushaf (114 sourates)"),
    QuizQuestion("Quelle sourate ne commence pas par la Basmala ?", listOf("Al-Fatiha (1)", "At-Tawbah (9)", "Al-Kahf (18)", "An-Nas (114)"), 1, "Mushaf Uthmani — Sourate 9"),
    QuizQuestion("Quelle est la première sourate révélée (début de révélation) ?", listOf("Al-Fatiha", "Al-'Alaq (96:1-5)", "Al-Muzzammil", "Al-Ikhlas"), 1, "Sahih Al-Bukhari 3"),
    QuizQuestion("Combien de versets contient Sourate Al-Fatiha ?", listOf("5", "6", "7", "8"), 2, "Coran 15:87 (As-Sab' al-Mathani)"),
    QuizQuestion("Quel est le pilier obligatoire dans chaque rak'a de la prière ?", listOf("Sourate Al-Ikhlas", "Sourate Al-Fatiha", "Sourate Al-Mulk", "Ayat al-Kursi"), 1, "Sahih Al-Bukhari 756"),
    QuizQuestion("Dans quel mois lunaire le Coran a-t-il commencé à être révélé ?", listOf("Mouharram", "Rajab", "Ramadan", "Dhou al-Hijja"), 2, "Coran 2:185"),
    QuizQuestion("Quel est l'auteur du célèbre recueil « Al-Muwatta » ?", listOf("Imam Al-Bukhari", "Imam Malik", "Imam Muslim", "Imam An-Nawawi"), 1, "Patrimoine classique — École malikite"),
    QuizQuestion("Quel jour le jeûne est-il interdit selon la Sunna authentique ?", listOf("Le jour d'Arafat", "Le 10 Mouharram", "Les jours d'Aïd", "Le jeudi"), 2, "Sahih Al-Bukhari 1991"),
)

@Composable
fun LearningScreen(
    viewModel: RafiqViewModel,
    settings: UserSettings,
    memorization: List<MemorizationProgressEntity>,
    onOpenMemorization: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }
    var tabIndex by remember { mutableIntStateOf(0) }
    var levelFilter by remember { mutableStateOf("Tous") }
    var flashcardIdx by remember { mutableIntStateOf(0) }
    var flashcardFlipped by remember { mutableStateOf(false) }
    var quizIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(4.dp)) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("learning_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
            }
            Text("Apprentissage islamique", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        PrimaryScrollableTabRow(selectedTabIndex = tabIndex, edgePadding = 16.dp) {
            Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("Parcours (9)") })
            Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("Ablutions") })
            Tab(selected = tabIndex == 2, onClick = { tabIndex = 2 }, text = { Text("Prière") })
            Tab(selected = tabIndex == 3, onClick = { tabIndex = 3 }, text = { Text("Fiches") })
            Tab(selected = tabIndex == 4, onClick = { tabIndex = 4 }, text = { Text("Quiz") })
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (tabIndex) {
                0 -> {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val levels = listOf("Tous", "Débutant", "Intermédiaire", "Avancé", "Enfants")
                            lazyItems(levels) { lvl ->
                                FilterChip(
                                    selected = levelFilter == lvl,
                                    onClick = { levelFilter = lvl },
                                    label = { Text(lvl) }
                                )
                            }
                        }
                    }
                    val filteredPaths = UniversalLibrarySearch.learningPaths.filter {
                        levelFilter == "Tous" || it.level.equals(levelFilter, ignoreCase = true)
                    }
                    items(filteredPaths, key = { it.id }) { lp ->
                        val completedCount = lp.steps.indices.count { i -> "${lp.id}_$i" in settings.completedLearningSteps }
                        val pct = completedCount.toFloat() / lp.steps.size.coerceAtLeast(1)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(lp.titleAr, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                        Text(lp.titleFr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    }
                                    ProvenancePill(text = "${lp.level} · $completedCount/${lp.steps.size}")
                                }
                                LinearProgressIndicator(
                                    progress = { pct },
                                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(5.dp))
                                )
                                lp.steps.forEachIndexed { i, stepLabel ->
                                    val key = "${lp.id}_$i"
                                    val isDone = key in settings.completedLearningSteps
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.toggleLearningStepCompleted(key) }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            if (isDone) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(stepLabel, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Text(
                            "Support éducatif progressif — ne constitue pas une fatwa officielle.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                1 -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        ) {
                            Text(
                                "Étapes essentielles des ablutions (Wudu) fondées sur le Coran et la Sunna. Pour les divergences détaillées d'école (ex. malikite / chaféite), consultez un ouvrage de Fiqh ou un savant qualifié.",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    items(wuduSteps, key = { it.number }) { step -> StepCard(step) }
                }

                2 -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        ) {
                            Text(
                                "Repères fondamentaux de la prière quotidienne (Salah). En cas de question particulière, référez-vous aux savants reconnus.",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    items(salahSteps, key = { it.number }) { step -> StepCard(step) }
                    item {
                        Spacer(Modifier.height(4.dp))
                        OutlinedButton(onClick = onOpenMemorization, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(8.dp))
                            Text("Ouvrir la mémorisation (${memorization.size} sourates suivies)")
                        }
                    }
                }

                3 -> {
                    val cards = listOf(
                        Triple("ما هو الركن الأعظم في الصلاة؟", "Lire Sourate Al-Fatiha dans chaque rak'a (pilier obligatoire selon la majorité).", "Sahih Al-Bukhari 756"),
                        Triple("الأيام البيض (Jours blancs)", "Les 13e, 14e et 15e jours de chaque mois lunaire — jeûne recommandé.", "Sahih Al-Bukhari 1981"),
                        Triple("أول ما نزل من القرآن", "Les 5 premiers versets de Sourate Al-'Alaq (96:1-5).", "Sahih Al-Bukhari 3"),
                        Triple("الفرق بين حفص وورش", "Deux riwayat authentiques et distinctes de lecture du Coran — jamais mélangées.", "Sciences du Coran (Qira'at)"),
                        Triple("الموطأ — Al-Muwatta", "Recueil fondateur de l'Imam Malik ibn Anas, référence majeure de l'école malikite.", "Patrimoine classique"),
                    )
                    val safeIdx = flashcardIdx.coerceIn(0, cards.lastIndex)
                    val (front, back, ref) = cards[safeIdx]
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { flashcardFlipped = !flashcardFlipped }
                                .testTag("learning_flashcard"),
                            shape = RoundedCornerShape(22.dp),
                            color = if (flashcardFlipped) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ProvenancePill(text = "${safeIdx + 1} / ${cards.size} · ${if (flashcardFlipped) "Réponse" else "Question"}")
                                Text(
                                    text = if (flashcardFlipped) back else front,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                if (flashcardFlipped) {
                                    Text("Référence : $ref", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                } else {
                                    Text("Touchez pour révéler la réponse", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            OutlinedButton(
                                onClick = { flashcardIdx = (safeIdx - 1 + cards.size) % cards.size; flashcardFlipped = false },
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("Précédente") }
                            Button(
                                onClick = { flashcardIdx = (safeIdx + 1) % cards.size; flashcardFlipped = false },
                                shape = RoundedCornerShape(12.dp)
                            ) { Text("Suivante") }
                        }
                    }
                }

                4 -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text("Quiz vérifié avec références", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            ProvenancePill(text = "Record : ${settings.quizBestScore}/${verifiedQuiz.size}")
                        }
                    }
                    if (finished) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.School, contentDescription = null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
                                    Text("Score : $score / ${verifiedQuiz.size}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                    Text("Chaque réponse était appuyée par sa référence exacte.", style = MaterialTheme.typography.bodySmall)
                                    Button(onClick = {
                                        quizIndex = 0
                                        score = 0
                                        selectedOption = null
                                        finished = false
                                    }, shape = RoundedCornerShape(12.dp)) {
                                        Text("Recommencer")
                                    }
                                }
                            }
                        }
                    } else {
                        val q = verifiedQuiz[quizIndex]
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Question ${quizIndex + 1} / ${verifiedQuiz.size}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                    Text(q.question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    q.options.forEachIndexed { idx, opt ->
                                        val isPicked = selectedOption == idx
                                        val isRight = idx == q.correctIndex
                                        val bg = when {
                                            selectedOption == null -> MaterialTheme.colorScheme.surface
                                            isRight -> MaterialTheme.colorScheme.primaryContainer
                                            isPicked -> MaterialTheme.colorScheme.errorContainer
                                            else -> MaterialTheme.colorScheme.surface
                                        }
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(enabled = selectedOption == null) {
                                                    selectedOption = idx
                                                    if (idx == q.correctIndex) score++
                                                },
                                            shape = RoundedCornerShape(12.dp),
                                            color = bg,
                                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(opt, style = MaterialTheme.typography.bodyMedium)
                                                if (selectedOption != null && isRight) {
                                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }
                                    if (selectedOption != null) {
                                        Text(
                                            "Référence : ${q.reference}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Button(
                                            onClick = {
                                                if (quizIndex + 1 < verifiedQuiz.size) {
                                                    quizIndex++
                                                    selectedOption = null
                                                } else {
                                                    viewModel.updateQuizBestScore(score)
                                                    finished = true
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text(if (quizIndex + 1 < verifiedQuiz.size) "Question suivante" else "Voir le résultat")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepCard(step: LearningStep) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("${step.number}. ${step.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                ProvenancePill(text = step.titleAr)
            }
            Text(step.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Source : ${step.reference}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
        }
    }
}
