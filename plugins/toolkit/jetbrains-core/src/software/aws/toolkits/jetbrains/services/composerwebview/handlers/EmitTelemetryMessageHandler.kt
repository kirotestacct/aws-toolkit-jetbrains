// Copyright 2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0

package software.aws.toolkits.jetbrains.services.composerwebview.handlers

import software.aws.toolkit.core.utils.getLogger
import software.aws.toolkit.core.utils.info
import software.aws.toolkits.jetbrains.services.composerwebview.InfrastructureComposerMessage

class EmitTelemetryMessageHandler {
    fun handle(message: InfrastructureComposerMessage.EmitTelemetry) {
        val metricName = message.metricName ?: "unknown"
        val metricData = message.metricData ?: emptyMap()
        LOG.info { "[InfrastructureComposer Telemetry] $metricName: $metricData" }
    }

    companion object {
        private val LOG = getLogger<EmitTelemetryMessageHandler>()
    }
}
