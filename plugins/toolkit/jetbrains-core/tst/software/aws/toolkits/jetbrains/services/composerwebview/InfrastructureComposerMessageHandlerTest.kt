// Copyright 2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0

package software.aws.toolkits.jetbrains.services.composerwebview

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.intellij.testFramework.LightVirtualFile
import com.intellij.testFramework.ProjectRule
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test

class InfrastructureComposerMessageHandlerTest {
    @Rule
    @JvmField
    val projectRule = ProjectRule()

    private val objectMapper = jacksonObjectMapper()

    @Test
    fun `handleMessage routes INIT to InitHandler and posts response`() {
        val responses = mutableListOf<String>()
        val templateFile = LightVirtualFile("template.yaml", "AWSTemplateFormatVersion: 2010-09-09")
        val composerFile = InfrastructureComposerVirtualFile(templateFile)
        val handler = InfrastructureComposerMessageHandler(projectRule.project, composerFile) { json ->
            responses.add(json)
        }

        handler.handleMessage("""{"command":"INIT","messageType":"request"}""")

        assertThat(responses).hasSize(1)
        val response = objectMapper.readValue<InfrastructureComposerResponse>(responses[0])
        assertThat(response.command).isEqualTo(Command.INIT)
        assertThat(response.messageType).isEqualTo(MessageType.RESPONSE)
        assertThat(response.isSuccess).isTrue()
        assertThat(response.payload["templateFileName"]).isEqualTo("template.yaml")

        handler.dispose()
    }

    @Test
    fun `handleMessage routes LOG without posting response`() {
        val responses = mutableListOf<String>()
        val templateFile = LightVirtualFile("template.yaml", "AWSTemplateFormatVersion: 2010-09-09")
        val composerFile = InfrastructureComposerVirtualFile(templateFile)
        val handler = InfrastructureComposerMessageHandler(projectRule.project, composerFile) { json ->
            responses.add(json)
        }

        handler.handleMessage("""{"command":"LOG","messageType":"request","logMessage":"test","logType":"INFO"}""")

        assertThat(responses).isEmpty()

        handler.dispose()
    }

    @Test
    fun `handleMessage routes EMIT_TELEMETRY without posting response`() {
        val responses = mutableListOf<String>()
        val templateFile = LightVirtualFile("template.yaml", "AWSTemplateFormatVersion: 2010-09-09")
        val composerFile = InfrastructureComposerVirtualFile(templateFile)
        val handler = InfrastructureComposerMessageHandler(projectRule.project, composerFile) { json ->
            responses.add(json)
        }

        handler.handleMessage("""{"command":"EMIT_TELEMETRY","messageType":"request","metricName":"test","metricData":{}}""")

        assertThat(responses).isEmpty()

        handler.dispose()
    }

    @Test
    fun `handleMessage ignores invalid JSON gracefully`() {
        val responses = mutableListOf<String>()
        val templateFile = LightVirtualFile("template.yaml", "AWSTemplateFormatVersion: 2010-09-09")
        val composerFile = InfrastructureComposerVirtualFile(templateFile)
        val handler = InfrastructureComposerMessageHandler(projectRule.project, composerFile) { json ->
            responses.add(json)
        }

        handler.handleMessage("not valid json")

        assertThat(responses).isEmpty()

        handler.dispose()
    }

    @Test
    fun `handleMessage routes ADD_FILE_WATCH and posts response`() {
        val responses = mutableListOf<String>()
        val templateFile = LightVirtualFile("template.yaml", "AWSTemplateFormatVersion: 2010-09-09")
        val composerFile = InfrastructureComposerVirtualFile(templateFile)
        val handler = InfrastructureComposerMessageHandler(projectRule.project, composerFile) { json ->
            responses.add(json)
        }

        handler.handleMessage("""{"command":"ADD_FILE_WATCH","messageType":"request","fileName":"template.yaml"}""")

        assertThat(responses).hasSize(1)
        val response = objectMapper.readValue<InfrastructureComposerResponse>(responses[0])
        assertThat(response.command).isEqualTo(Command.ADD_FILE_WATCH)
        assertThat(response.isSuccess).isTrue()

        handler.dispose()
    }
}
