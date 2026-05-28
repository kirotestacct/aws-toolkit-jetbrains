// Copyright 2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0

package software.aws.toolkits.jetbrains.services.composerwebview.handlers

import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.project.Project
import software.aws.toolkits.jetbrains.services.composerwebview.Command
import software.aws.toolkits.jetbrains.services.composerwebview.InfrastructureComposerMessage
import software.aws.toolkits.jetbrains.services.composerwebview.InfrastructureComposerResponse
import software.aws.toolkits.jetbrains.services.composerwebview.MessageType
import software.aws.toolkits.resources.message

class DeployMessageHandler(
    private val project: Project
) {
    fun handle(message: InfrastructureComposerMessage.Deploy): InfrastructureComposerResponse {
        NotificationGroupManager.getInstance()
            .getNotificationGroup("aws.toolkit_sticky")
            .createNotification(
                message("infrastructure_composer.deploy.requested.title"),
                message("infrastructure_composer.deploy.requested.message"),
                NotificationType.INFORMATION
            )
            .notify(project)

        return InfrastructureComposerResponse(
            command = Command.DEPLOY,
            messageType = MessageType.RESPONSE,
            isSuccess = true
        )
    }
}
