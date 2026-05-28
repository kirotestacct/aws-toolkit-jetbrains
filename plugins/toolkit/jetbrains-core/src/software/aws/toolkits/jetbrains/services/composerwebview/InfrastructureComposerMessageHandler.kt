// Copyright 2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0

package software.aws.toolkits.jetbrains.services.composerwebview

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.intellij.openapi.project.Project
import org.slf4j.event.Level
import software.aws.toolkit.core.utils.getLogger
import software.aws.toolkit.core.utils.tryOrNull
import software.aws.toolkits.jetbrains.services.composerwebview.handlers.AddFileWatchMessageHandler
import software.aws.toolkits.jetbrains.services.composerwebview.handlers.DeployMessageHandler
import software.aws.toolkits.jetbrains.services.composerwebview.handlers.EmitTelemetryMessageHandler
import software.aws.toolkits.jetbrains.services.composerwebview.handlers.GenerateResourceHandler
import software.aws.toolkits.jetbrains.services.composerwebview.handlers.InitMessageHandler
import software.aws.toolkits.jetbrains.services.composerwebview.handlers.LoadFileMessageHandler
import software.aws.toolkits.jetbrains.services.composerwebview.handlers.LogMessageHandler
import software.aws.toolkits.jetbrains.services.composerwebview.handlers.OpenFeedbackMessageHandler
import software.aws.toolkits.jetbrains.services.composerwebview.handlers.SaveFileMessageHandler

class InfrastructureComposerMessageHandler(
    private val project: Project,
    private val templateFile: InfrastructureComposerVirtualFile,
    private val postMessageToWebview: (String) -> Unit
) {
    private val objectMapper = jacksonObjectMapper()

    private val initHandler = InitMessageHandler(templateFile)
    private val loadFileHandler = LoadFileMessageHandler(project, templateFile)
    private val saveFileHandler = SaveFileMessageHandler(project, templateFile)
    private val addFileWatchHandler = AddFileWatchMessageHandler(project, templateFile, postMessageToWebview)
    private val deployHandler = DeployMessageHandler(project)
    private val generateResourceHandler = GenerateResourceHandler(postMessageToWebview)
    private val logMessageHandler = LogMessageHandler()
    private val emitTelemetryHandler = EmitTelemetryMessageHandler()
    private val openFeedbackHandler = OpenFeedbackMessageHandler(project)

    fun handleMessage(jsonMessage: String) {
        val message = LOG.tryOrNull("Unable to deserialize Infrastructure Composer message: $jsonMessage", Level.ERROR) {
            objectMapper.readValue<InfrastructureComposerMessage>(jsonMessage)
        } ?: return

        val response = when (message) {
            is InfrastructureComposerMessage.Init -> initHandler.handle(message)
            is InfrastructureComposerMessage.LoadFile -> loadFileHandler.handle(message)
            is InfrastructureComposerMessage.SaveFile -> saveFileHandler.handle(message)
            is InfrastructureComposerMessage.AddFileWatch -> addFileWatchHandler.handle(message)
            is InfrastructureComposerMessage.Deploy -> deployHandler.handle(message)
            is InfrastructureComposerMessage.GenerateResource -> generateResourceHandler.handle(message)
            is InfrastructureComposerMessage.Log -> {
                logMessageHandler.handle(message)
                null
            }
            is InfrastructureComposerMessage.EmitTelemetry -> {
                emitTelemetryHandler.handle(message)
                null
            }
            is InfrastructureComposerMessage.OpenFeedback -> {
                openFeedbackHandler.handle(message)
                null
            }
            is InfrastructureComposerMessage.FileChanged -> null
        }

        if (response != null) {
            val json = objectMapper.writeValueAsString(response)
            postMessageToWebview(json)
        }
    }

    fun dispose() {
        addFileWatchHandler.dispose()
    }

    companion object {
        private val LOG = getLogger<InfrastructureComposerMessageHandler>()
    }
}
