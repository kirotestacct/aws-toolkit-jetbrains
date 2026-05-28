// Copyright 2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0

package software.aws.toolkits.jetbrains.services.composerwebview.handlers

import software.aws.toolkit.core.utils.error
import software.aws.toolkit.core.utils.getLogger
import software.aws.toolkit.core.utils.info
import software.aws.toolkit.core.utils.warn
import software.aws.toolkits.jetbrains.services.composerwebview.InfrastructureComposerMessage

class LogMessageHandler {
    fun handle(message: InfrastructureComposerMessage.Log) {
        val logMessage = message.logMessage ?: return
        when (message.logType?.uppercase()) {
            "ERROR" -> LOG.error { "[InfrastructureComposer] $logMessage" }
            "WARNING", "WARN" -> LOG.warn { "[InfrastructureComposer] $logMessage" }
            else -> LOG.info { "[InfrastructureComposer] $logMessage" }
        }
    }

    companion object {
        private val LOG = getLogger<LogMessageHandler>()
    }
}
