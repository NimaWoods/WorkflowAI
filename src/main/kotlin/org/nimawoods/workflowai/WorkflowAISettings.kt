package org.nimawoods.workflowai

import com.intellij.openapi.components.*

@Service(Service.Level.APP)
@State(name = "WorkflowAISettings", storages = [Storage("workflow_ai_settings.xml")])
class WorkflowAISettings : PersistentStateComponent<WorkflowAISettings.State> {
    data class State(
        var provider: String = "Ollama", // "Ollama" oder "OpenAI"
        var ollamaUrl: String = "http://localhost:11434",
        var ollamaModel: String = "llama3",
        var openAiApiKey: String = "",
        var openAiModel: String = "gpt-4o"
    )

    private var myState = State()

    override fun getState(): State = myState

    override fun loadState(state: State) {
        myState = state
    }

    companion object {
        fun getInstance(): WorkflowAISettings = service()
    }
}
