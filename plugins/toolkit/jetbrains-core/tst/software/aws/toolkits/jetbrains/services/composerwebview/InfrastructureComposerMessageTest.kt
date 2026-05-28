// Copyright 2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0

package software.aws.toolkits.jetbrains.services.composerwebview

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

class InfrastructureComposerMessageTest {
    private val objectMapper = jacksonObjectMapper()

    @Test
    fun `can deserialize INIT message`() {
        val json = """{"command":"INIT","messageType":"request"}"""
        val message = objectMapper.readValue<InfrastructureComposerMessage>(json)
        assertThat(message).isInstanceOf(InfrastructureComposerMessage.Init::class.java)
        assertThat(message.messageType).isEqualTo(MessageType.REQUEST)
    }

    @Test
    fun `can deserialize LOAD_FILE message`() {
        val json = """{"command":"LOAD_FILE","messageType":"request","fileName":"template.yaml"}"""
        val message = objectMapper.readValue<InfrastructureComposerMessage>(json)
        assertThat(message).isInstanceOf(InfrastructureComposerMessage.LoadFile::class.java)
        val loadFile = message as InfrastructureComposerMessage.LoadFile
        assertThat(loadFile.fileName).isEqualTo("template.yaml")
        assertThat(loadFile.messageType).isEqualTo(MessageType.REQUEST)
    }

    @Test
    fun `can deserialize LOAD_FILE message with empty fileName`() {
        val json = """{"command":"LOAD_FILE","messageType":"request","fileName":""}"""
        val message = objectMapper.readValue<InfrastructureComposerMessage>(json)
        assertThat(message).isInstanceOf(InfrastructureComposerMessage.LoadFile::class.java)
        val loadFile = message as InfrastructureComposerMessage.LoadFile
        assertThat(loadFile.fileName).isEmpty()
    }

    @Test
    fun `can deserialize SAVE_FILE message`() {
        val json = """{"command":"SAVE_FILE","messageType":"request","fileName":"template.yaml","filePath":"path/to/file","fileContents":"AWSTemplateFormatVersion: 2010-09-09"}"""
        val message = objectMapper.readValue<InfrastructureComposerMessage>(json)
        assertThat(message).isInstanceOf(InfrastructureComposerMessage.SaveFile::class.java)
        val saveFile = message as InfrastructureComposerMessage.SaveFile
        assertThat(saveFile.fileName).isEqualTo("template.yaml")
        assertThat(saveFile.filePath).isEqualTo("path/to/file")
        assertThat(saveFile.fileContents).isEqualTo("AWSTemplateFormatVersion: 2010-09-09")
    }

    @Test
    fun `can deserialize ADD_FILE_WATCH message`() {
        val json = """{"command":"ADD_FILE_WATCH","messageType":"request","fileName":"template.yaml"}"""
        val message = objectMapper.readValue<InfrastructureComposerMessage>(json)
        assertThat(message).isInstanceOf(InfrastructureComposerMessage.AddFileWatch::class.java)
    }

    @Test
    fun `can deserialize DEPLOY message`() {
        val json = """{"command":"DEPLOY","messageType":"request"}"""
        val message = objectMapper.readValue<InfrastructureComposerMessage>(json)
        assertThat(message).isInstanceOf(InfrastructureComposerMessage.Deploy::class.java)
    }

    @Test
    fun `can deserialize FILE_CHANGED message`() {
        val json = """{"command":"FILE_CHANGED","messageType":"broadcast","fileName":"template.yaml","fileContents":"content"}"""
        val message = objectMapper.readValue<InfrastructureComposerMessage>(json)
        assertThat(message).isInstanceOf(InfrastructureComposerMessage.FileChanged::class.java)
        val fileChanged = message as InfrastructureComposerMessage.FileChanged
        assertThat(fileChanged.messageType).isEqualTo(MessageType.BROADCAST)
        assertThat(fileChanged.fileName).isEqualTo("template.yaml")
        assertThat(fileChanged.fileContents).isEqualTo("content")
    }

    @Test
    fun `can deserialize GENERATE_RESOURCE message`() {
        val json = """{"command":"GENERATE_RESOURCE","messageType":"request","resourceType":"lambda","cfnType":"AWS::Lambda::Function"}"""
        val message = objectMapper.readValue<InfrastructureComposerMessage>(json)
        assertThat(message).isInstanceOf(InfrastructureComposerMessage.GenerateResource::class.java)
        val generateResource = message as InfrastructureComposerMessage.GenerateResource
        assertThat(generateResource.cfnType).isEqualTo("AWS::Lambda::Function")
    }

    @Test
    fun `can deserialize LOG message`() {
        val json = """{"command":"LOG","messageType":"request","logMessage":"test log","logType":"INFO"}"""
        val message = objectMapper.readValue<InfrastructureComposerMessage>(json)
        assertThat(message).isInstanceOf(InfrastructureComposerMessage.Log::class.java)
        val log = message as InfrastructureComposerMessage.Log
        assertThat(log.logMessage).isEqualTo("test log")
        assertThat(log.logType).isEqualTo("INFO")
    }

    @Test
    fun `can deserialize EMIT_TELEMETRY message`() {
        val json = """{"command":"EMIT_TELEMETRY","messageType":"request","metricName":"test_metric","metricData":{"key":"value"}}"""
        val message = objectMapper.readValue<InfrastructureComposerMessage>(json)
        assertThat(message).isInstanceOf(InfrastructureComposerMessage.EmitTelemetry::class.java)
        val telemetry = message as InfrastructureComposerMessage.EmitTelemetry
        assertThat(telemetry.metricName).isEqualTo("test_metric")
        assertThat(telemetry.metricData).containsEntry("key", "value")
    }

    @Test
    fun `can deserialize OPEN_FEEDBACK message`() {
        val json = """{"command":"OPEN_FEEDBACK","messageType":"request"}"""
        val message = objectMapper.readValue<InfrastructureComposerMessage>(json)
        assertThat(message).isInstanceOf(InfrastructureComposerMessage.OpenFeedback::class.java)
    }

    @Test
    fun `can serialize InfrastructureComposerResponse`() {
        val response = InfrastructureComposerResponse(
            command = Command.INIT,
            messageType = MessageType.RESPONSE,
            payload = mapOf(
                "templateFileName" to "template.yaml",
                "templateFilePath" to "/path/template.yaml",
                "isConnectedToCodeWhisperer" to false
            ),
            isSuccess = true
        )
        val json = objectMapper.writeValueAsString(response)
        assertThat(json).contains("\"command\":\"INIT\"")
        assertThat(json).contains("\"messageType\":\"response\"")
        assertThat(json).contains("\"templateFileName\":\"template.yaml\"")
        assertThat(json).contains("\"isSuccess\":true")
    }

    @Test
    fun `MessageType enum values serialize correctly`() {
        assertThat(objectMapper.writeValueAsString(MessageType.REQUEST)).isEqualTo("\"request\"")
        assertThat(objectMapper.writeValueAsString(MessageType.RESPONSE)).isEqualTo("\"response\"")
        assertThat(objectMapper.writeValueAsString(MessageType.BROADCAST)).isEqualTo("\"broadcast\"")
    }

    @Test
    fun `Command enum values serialize correctly`() {
        assertThat(objectMapper.writeValueAsString(Command.INIT)).isEqualTo("\"INIT\"")
        assertThat(objectMapper.writeValueAsString(Command.LOAD_FILE)).isEqualTo("\"LOAD_FILE\"")
        assertThat(objectMapper.writeValueAsString(Command.SAVE_FILE)).isEqualTo("\"SAVE_FILE\"")
        assertThat(objectMapper.writeValueAsString(Command.FILE_CHANGED)).isEqualTo("\"FILE_CHANGED\"")
        assertThat(objectMapper.writeValueAsString(Command.GENERATE_RESOURCE)).isEqualTo("\"GENERATE_RESOURCE\"")
    }
}
