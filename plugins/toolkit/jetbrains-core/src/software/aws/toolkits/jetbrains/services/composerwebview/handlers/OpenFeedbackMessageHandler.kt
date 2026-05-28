// Copyright 2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0

package software.aws.toolkits.jetbrains.services.composerwebview.handlers

import com.intellij.openapi.application.runInEdt
import com.intellij.openapi.project.Project
import software.aws.toolkits.jetbrains.services.composerwebview.InfrastructureComposerMessage
import software.aws.toolkits.jetbrains.ui.feedback.InfrastructureComposerFeedbackDialog

class OpenFeedbackMessageHandler(
    private val project: Project
) {
    fun handle(message: InfrastructureComposerMessage.OpenFeedback) {
        runInEdt {
            InfrastructureComposerFeedbackDialog(project).show()
        }
    }
}
