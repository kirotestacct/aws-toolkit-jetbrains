// Copyright 2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0

package software.aws.toolkits.jetbrains.ui.feedback

import com.intellij.openapi.project.Project
import software.aws.toolkit.jetbrains.ui.feedback.FeedbackDialog
import software.aws.toolkits.jetbrains.feedback.sendFeedbackWithExperimentsMetadata
import software.aws.toolkits.resources.message

class InfrastructureComposerFeedbackDialog(project: Project) : FeedbackDialog(project) {
    override fun productName() = "Infrastructure Composer"
    override fun notificationTitle() = message("infrastructure_composer.feedback.title")

    override suspend fun sendFeedback() {
        sendFeedbackWithExperimentsMetadata(sentiment, commentText)
    }
}
