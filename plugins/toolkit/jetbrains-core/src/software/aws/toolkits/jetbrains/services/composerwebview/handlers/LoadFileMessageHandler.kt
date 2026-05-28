// Copyright 2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0

package software.aws.toolkits.jetbrains.services.composerwebview.handlers

import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.LocalFileSystem
import software.aws.toolkit.core.utils.getLogger
import software.aws.toolkit.core.utils.warn
import software.aws.toolkits.jetbrains.services.composerwebview.Command
import software.aws.toolkits.jetbrains.services.composerwebview.InfrastructureComposerMessage
import software.aws.toolkits.jetbrains.services.composerwebview.InfrastructureComposerResponse
import software.aws.toolkits.jetbrains.services.composerwebview.InfrastructureComposerVirtualFile
import software.aws.toolkits.jetbrains.services.composerwebview.MessageType
import java.io.File

class LoadFileMessageHandler(
    private val project: Project,
    private val templateFile: InfrastructureComposerVirtualFile
) {
    fun handle(message: InfrastructureComposerMessage.LoadFile): InfrastructureComposerResponse {
        val fileName = message.fileName
        val targetFile = if (fileName.isNullOrEmpty()) {
            templateFile.templateFile
        } else {
            val basePath = project.basePath ?: templateFile.templateFile.parent?.path
            val resolvedPath = if (basePath != null) {
                val resolved = File(basePath, fileName).canonicalPath
                val baseCanonical = File(basePath).canonicalPath
                if (!resolved.startsWith(baseCanonical + File.separator) && resolved != baseCanonical) {
                    LOG.warn { "Path traversal attempt blocked: $fileName resolves outside project directory" }
                    return InfrastructureComposerResponse(
                        command = Command.LOAD_FILE,
                        messageType = MessageType.RESPONSE,
                        isSuccess = false,
                        error = "Access denied: path resolves outside project directory"
                    )
                }
                resolved
            } else {
                fileName
            }
            LocalFileSystem.getInstance().findFileByPath(resolvedPath)
        }

        return if (targetFile != null && targetFile.exists()) {
            val contents = String(targetFile.contentsToByteArray(), Charsets.UTF_8)
            InfrastructureComposerResponse(
                command = Command.LOAD_FILE,
                messageType = MessageType.RESPONSE,
                payload = mapOf(
                    "fileContents" to contents,
                    "fileName" to targetFile.name
                ),
                isSuccess = true
            )
        } else {
            LOG.warn { "File not found: $fileName" }
            InfrastructureComposerResponse(
                command = Command.LOAD_FILE,
                messageType = MessageType.RESPONSE,
                isSuccess = false,
                error = "File not found: $fileName"
            )
        }
    }

    companion object {
        private val LOG = getLogger<LoadFileMessageHandler>()
    }
}
