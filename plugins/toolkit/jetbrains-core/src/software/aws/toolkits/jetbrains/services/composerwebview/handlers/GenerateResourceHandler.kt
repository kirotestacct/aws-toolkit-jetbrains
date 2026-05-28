// Copyright 2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0

package software.aws.toolkits.jetbrains.services.composerwebview.handlers

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.intellij.openapi.application.ApplicationManager
import software.aws.toolkit.core.utils.getLogger
import software.aws.toolkit.core.utils.warn
import software.aws.toolkits.jetbrains.services.composerwebview.Command
import software.aws.toolkits.jetbrains.services.composerwebview.InfrastructureComposerMessage
import software.aws.toolkits.jetbrains.services.composerwebview.InfrastructureComposerResponse
import software.aws.toolkits.jetbrains.services.composerwebview.MessageType
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

class GenerateResourceHandler(
    private val postMessageToWebview: (String) -> Unit
) {
    private val objectMapper = jacksonObjectMapper()

    fun handle(message: InfrastructureComposerMessage.GenerateResource): InfrastructureComposerResponse? {
        val cfnType = message.cfnType ?: return InfrastructureComposerResponse(
            command = Command.GENERATE_RESOURCE,
            messageType = MessageType.RESPONSE,
            isSuccess = false,
            error = "No resource type specified"
        )

        val resourcePath = cfnType.replace("::", "_")
        val url = "$CDN_BASE_URL/examples/$resourcePath.json"

        // Perform HTTP call on a background thread to avoid blocking the EDT
        ApplicationManager.getApplication().executeOnPooledThread {
            val response = try {
                val client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build()
                val request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(30))
                    .GET()
                    .build()
                val httpResponse = client.send(request, HttpResponse.BodyHandlers.ofString())

                if (httpResponse.statusCode() == 200) {
                    InfrastructureComposerResponse(
                        command = Command.GENERATE_RESOURCE,
                        messageType = MessageType.RESPONSE,
                        payload = mapOf(
                            "chatResponse" to httpResponse.body(),
                            "references" to emptyList<Any>(),
                            "metadata" to emptyMap<String, Any>()
                        ),
                        isSuccess = true
                    )
                } else {
                    LOG.warn { "Failed to fetch resource example from $url: HTTP ${httpResponse.statusCode()}" }
                    InfrastructureComposerResponse(
                        command = Command.GENERATE_RESOURCE,
                        messageType = MessageType.RESPONSE,
                        isSuccess = false,
                        error = "Failed to fetch resource example: HTTP ${httpResponse.statusCode()}"
                    )
                }
            } catch (e: Exception) {
                LOG.warn { "Error fetching resource example from $url: ${e.message}" }
                InfrastructureComposerResponse(
                    command = Command.GENERATE_RESOURCE,
                    messageType = MessageType.RESPONSE,
                    isSuccess = false,
                    error = "Error fetching resource: ${e.message}"
                )
            }
            postMessageToWebview(objectMapper.writeValueAsString(response))
        }

        // Return null since the response will be posted asynchronously
        return null
    }

    companion object {
        private const val CDN_BASE_URL = "https://ide-toolkits.app-composer.aws.dev"
        private val LOG = getLogger<GenerateResourceHandler>()
    }
}
