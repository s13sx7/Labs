package com.sample.lab6

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sample.lab6.ui.theme.Lab6Theme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab6Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    GeoQuizApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

// --- Модель данных ---
data class Question(val text: String, val answer: Boolean)

// --- Главный хост приложения ---
@Preview
@Composable
fun GeoQuizApp(modifier: Modifier = Modifier) {
    // Список вопросов
    val questions = remember {
        listOf(
            Question("Canberra is the capital of Australia.", true),
            Question("The Pacific Ocean is larger than the Atlantic Ocean.", true),
            Question("The Suez Canal connects the Red Sea and the Indian Ocean.", false),
            Question("The source of the Nile River is in Egypt.", false),
            Question("The Amazon River is the longest river in the Americas.", true),
            Question("Lake Baikal is the world's oldest and deepest freshwater lake.", true)
        )
    }

    var currentQuestionIndex by remember { mutableStateOf(0) }
    var userAnswers by remember { mutableStateOf(List(questions.size) { null as Boolean? }) }
    var correctAnswersCount by remember { mutableStateOf(0) }
    var showResult by remember { mutableStateOf(false) }


    //new
    // Эффект для показа ФИНАЛЬНОГО результата после последнего вопроса
    LaunchedEffect(currentQuestionIndex, userAnswers[currentQuestionIndex]) {
        // Срабатывает, когда мы на последнем вопросе и на него только что ответили
        if (currentQuestionIndex == questions.size - 1 && userAnswers[currentQuestionIndex] != null) {
            showResult = true
        }
    }

    if (showResult) {
        ResultScreen(
            correctAnswers = correctAnswersCount,
            totalQuestions = questions.size,
            onRetry = {
                // Сброс состояния для новой игры
                currentQuestionIndex = 0
                userAnswers = List(questions.size) { null }
                correctAnswersCount = 0
                showResult = false
            }
        )
    } else {
        QuizScreen(
            question = questions[currentQuestionIndex],
            hasAnswered = userAnswers[currentQuestionIndex] != null,
            isLastQuestion = currentQuestionIndex == questions.size - 1,
            onAnswer = { userAnswer ->
                // Проверяем ответ и сохраняем его
                if (userAnswer == questions[currentQuestionIndex].answer) {
                    correctAnswersCount++
                }
                userAnswers = userAnswers.toMutableList().also { it[currentQuestionIndex] = userAnswer }
            },
            onNext = {
                if (currentQuestionIndex < questions.size - 1) {
                    currentQuestionIndex++
                }
            },
        )
    }
}

@Composable
fun QuizScreen(
    question: Question,
    hasAnswered: Boolean,
    isLastQuestion: Boolean,
    onAnswer: (Boolean) -> Unit,
    onNext: () -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = question.text,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = { onAnswer(true) },
                    modifier = Modifier.alpha(if (hasAnswered) 0f else 1f)
                ) {
                    Text("TRUE")
                }

                Button(
                    onClick = { onAnswer(false) },
                    modifier = Modifier.alpha(if (hasAnswered) 0f else 1f)
                ) {
                    Text("FALSE")
                }
            }

            val nextButtonAlpha = if (hasAnswered && isLastQuestion) 0f else 1f
            Button(
                onClick = onNext,
                enabled = hasAnswered && !isLastQuestion,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(nextButtonAlpha)
            ) {
                Text("NEXT")
            }
        }
    }
}


@Composable
fun ResultScreen(
    correctAnswers: Int,
    totalQuestions: Int,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Тест завершён!",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            Text(
                text = "Правильных ответов: $correctAnswers из $totalQuestions",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 32.dp)
            )
            Button(onClick = onRetry) {
                Text("Пройти ещё раз")
            }
        }
    }
}