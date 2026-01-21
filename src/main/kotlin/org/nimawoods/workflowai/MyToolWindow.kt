package org.nimawoods.workflowai

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import kotlinx.coroutines.launch
import org.jetbrains.jewel.bridge.addComposeTab
import org.jetbrains.jewel.ui.Orientation
import org.jetbrains.jewel.ui.component.*

class MyToolWindowFactory : ToolWindowFactory {
    override fun shouldBeAvailable(project: Project) = true

    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        toolWindow.addComposeTab("AI Chat", focusOnClickInside = true) {
            MyToolWindowContent()
        }
    }
}

@Composable
private fun MyToolWindowContent() {
    val settings = WorkflowAISettings.getInstance().state
    var showSettings by remember { mutableStateOf(false) }
    val messages = remember { mutableStateListOf<ChatMessage>() }
    val inputState = rememberTextFieldState("")
    val scope = rememberCoroutineScope()
    val client = remember { AIClient() }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Workflow AI Chat", style = Typography.h3TextStyle())
            IconButton(onClick = { showSettings = !showSettings }) {
                Text(if (showSettings) "Chat" else "Settings")
            }
        }

        Divider(Orientation.Horizontal)

        if (showSettings) {
            SettingsView(settings)
        } else {
            ChatView(messages, inputState) {
                val input = inputState.text.toString()
                if (input.isNotBlank()) {
                    val userMsg = ChatMessage("user", input)
                    messages.add(userMsg)
                    inputState.setTextAndPlaceCursorAtEnd("")
                    scope.launch {
                        val response = client.sendMessage(messages.toList(), settings)
                        messages.add(ChatMessage("assistant", response))
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsView(state: WorkflowAISettings.State) {
    Column(Modifier.padding(16.dp).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("AI Provider", style = Typography.h4TextStyle())
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = state.provider == "Ollama",
                onClick = { state.provider = "Ollama" }
            )
            Text("Ollama", Modifier.padding(start = 4.dp))
            Spacer(Modifier.width(16.dp))
            RadioButton(
                selected = state.provider == "OpenAI",
                onClick = { state.provider = "OpenAI" }
            )
            Text("OpenAI (API Key)", Modifier.padding(start = 4.dp))
        }

        if (state.provider == "Ollama") {
            Text("Ollama URL")
            val urlState = rememberTextFieldState(state.ollamaUrl)
            TextField(urlState, modifier = Modifier.fillMaxWidth())
            LaunchedEffect(urlState.text) { state.ollamaUrl = urlState.text.toString() }

            Text("Model")
            val modelState = rememberTextFieldState(state.ollamaModel)
            TextField(modelState, modifier = Modifier.fillMaxWidth())
            LaunchedEffect(modelState.text) { state.ollamaModel = modelState.text.toString() }
        } else {
            Text("OpenAI API Key")
            val keyState = rememberTextFieldState(state.openAiApiKey)
            TextField(keyState, modifier = Modifier.fillMaxWidth())
            LaunchedEffect(keyState.text) { state.openAiApiKey = keyState.text.toString() }

            Text("Model")
            val modelState = rememberTextFieldState(state.openAiModel)
            TextField(modelState, modifier = Modifier.fillMaxWidth())
            LaunchedEffect(modelState.text) { state.openAiModel = modelState.text.toString() }
        }
    }
}

@Composable
fun ChatView(
    messages: List<ChatMessage>,
    inputState: TextFieldState,
    onSend: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.weight(1f).padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(messages) { msg ->
                ChatBubble(msg)
            }
        }

        Divider(Orientation.Horizontal)

        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextField(
                inputState,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )
            DefaultButton(onClick = onSend) {
                Text("Send")
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val isUser = message.role == "user"
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .background(if (isUser) Color(0xFF2D5A88) else Color(0xFF45494A), RoundedCornerShape(8.dp))
                .padding(8.dp)
        ) {
            Text(
                message.content,
                color = Color.White
            )
        }
    }
}