// Copyright 2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0

package software.aws.toolkits.jetbrains.services.composerwebview

import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo
import com.fasterxml.jackson.annotation.JsonValue

enum class MessageType(@JsonValue val value: String) {
    REQUEST("request"),
    RESPONSE("response"),
    BROADCAST("broadcast")
}

enum class Command(@JsonValue val value: String) {
    INIT("INIT"),
    LOAD_FILE("LOAD_FILE"),
    SAVE_FILE("SAVE_FILE"),
    ADD_FILE_WATCH("ADD_FILE_WATCH"),
    DEPLOY("DEPLOY"),
    FILE_CHANGED("FILE_CHANGED"),
    GENERATE_RESOURCE("GENERATE_RESOURCE"),
    LOG("LOG"),
    EMIT_TELEMETRY("EMIT_TELEMETRY"),
    OPEN_FEEDBACK("OPEN_FEEDBACK")
}

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "command"
)
@JsonSubTypes(
    JsonSubTypes.Type(value = InfrastructureComposerMessage.Init::class, name = "INIT"),
    JsonSubTypes.Type(value = InfrastructureComposerMessage.LoadFile::class, name = "LOAD_FILE"),
    JsonSubTypes.Type(value = InfrastructureComposerMessage.SaveFile::class, name = "SAVE_FILE"),
    JsonSubTypes.Type(value = InfrastructureComposerMessage.AddFileWatch::class, name = "ADD_FILE_WATCH"),
    JsonSubTypes.Type(value = InfrastructureComposerMessage.Deploy::class, name = "DEPLOY"),
    JsonSubTypes.Type(value = InfrastructureComposerMessage.FileChanged::class, name = "FILE_CHANGED"),
    JsonSubTypes.Type(value = InfrastructureComposerMessage.GenerateResource::class, name = "GENERATE_RESOURCE"),
    JsonSubTypes.Type(value = InfrastructureComposerMessage.Log::class, name = "LOG"),
    JsonSubTypes.Type(value = InfrastructureComposerMessage.EmitTelemetry::class, name = "EMIT_TELEMETRY"),
    JsonSubTypes.Type(value = InfrastructureComposerMessage.OpenFeedback::class, name = "OPEN_FEEDBACK")
)
sealed interface InfrastructureComposerMessage {
    val messageType: MessageType

    data class Init(
        override val messageType: MessageType = MessageType.REQUEST
    ) : InfrastructureComposerMessage

    data class LoadFile(
        override val messageType: MessageType = MessageType.REQUEST,
        @JsonProperty("fileName") val fileName: String? = null
    ) : InfrastructureComposerMessage

    data class SaveFile(
        override val messageType: MessageType = MessageType.REQUEST,
        @JsonProperty("fileName") val fileName: String? = null,
        @JsonProperty("filePath") val filePath: String? = null,
        @JsonProperty("fileContents") val fileContents: String? = null
    ) : InfrastructureComposerMessage

    data class AddFileWatch(
        override val messageType: MessageType = MessageType.REQUEST,
        @JsonProperty("fileName") val fileName: String? = null
    ) : InfrastructureComposerMessage

    data class Deploy(
        override val messageType: MessageType = MessageType.REQUEST
    ) : InfrastructureComposerMessage

    data class FileChanged(
        override val messageType: MessageType = MessageType.BROADCAST,
        @JsonProperty("fileName") val fileName: String? = null,
        @JsonProperty("fileContents") val fileContents: String? = null
    ) : InfrastructureComposerMessage

    data class GenerateResource(
        override val messageType: MessageType = MessageType.REQUEST,
        @JsonProperty("resourceType") val resourceType: String? = null,
        @JsonProperty("cfnType") val cfnType: String? = null
    ) : InfrastructureComposerMessage

    data class Log(
        override val messageType: MessageType = MessageType.REQUEST,
        @JsonProperty("logMessage") val logMessage: String? = null,
        @JsonProperty("logType") val logType: String? = null
    ) : InfrastructureComposerMessage

    data class EmitTelemetry(
        override val messageType: MessageType = MessageType.REQUEST,
        @JsonProperty("metricName") val metricName: String? = null,
        @JsonProperty("metricData") val metricData: Map<String, Any>? = null
    ) : InfrastructureComposerMessage

    data class OpenFeedback(
        override val messageType: MessageType = MessageType.REQUEST
    ) : InfrastructureComposerMessage
}

/**
 * Response messages sent from the IDE back to the webview
 */
data class InfrastructureComposerResponse(
    val command: Command,
    val messageType: MessageType = MessageType.RESPONSE,
    val payload: Map<String, Any?> = emptyMap(),
    val isSuccess: Boolean = true,
    val error: String? = null
)
