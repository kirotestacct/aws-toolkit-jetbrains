// Copyright 2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0

package software.aws.toolkits.jetbrains.services.composerwebview.handlers

import software.aws.toolkits.jetbrains.services.composerwebview.Command
import software.aws.toolkits.jetbrains.services.composerwebview.InfrastructureComposerMessage
import software.aws.toolkits.jetbrains.services.composerwebview.InfrastructureComposerResponse
import software.aws.toolkits.jetbrains.services.composerwebview.InfrastructureComposerVirtualFile
import software.aws.toolkits.jetbrains.services.composerwebview.MessageType

class InitMessageHandler(
    private val templateFile: InfrastructureComposerVirtualFile
) {
    fun handle(message: InfrastructureComposerMessage.Init): InfrastructureComposerResponse =
        InfrastructureComposerResponse(
            command = Command.INIT,
            messageType = MessageType.RESPONSE,
            payload = mapOf(
                "templateFileName" to templateFile.templateFileName,
                "templateFilePath" to templateFile.templateFilePath,
                "isConnectedToCodeWhisperer" to false
            )
        )
}
