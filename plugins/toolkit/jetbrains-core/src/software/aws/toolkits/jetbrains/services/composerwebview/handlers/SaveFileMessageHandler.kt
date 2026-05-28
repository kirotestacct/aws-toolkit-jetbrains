// Copyright 2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0

package software.aws.toolkits.jetbrains.services.composerwebview.handlers

import com.intellij.openapi.application.runWriteAction
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.LocalFileSystem
import software.aws.toolkit.core.utils.error
import software.aws.toolkit.core.utils.getLogger
import software.aws.toolkit.core.utils.warn
import software.aws.toolkits.jetbrains.services.composerwebview.Command
import software.aws.toolkits.jetbrains.services.composerwebview.InfrastructureComposerMessage
import software.aws.toolkits.jetbrains.services.composerwebview.InfrastructureComposerResponse
import software.aws.toolkits.jetbrains.services.composerwebview.InfrastructureComposerVirtualFile
import software.aws.toolkits.jetbrains.services.composerwebview.MessageType
import java.io.File

class SaveFileMessageHandler(
    private val project: Project,
    private val templateFile: InfrastructureComposerVirtualFile
) {
    fun handle(message: InfrastructureComposerMessage.SaveFile): InfrastructureComposerResponse {
        val fileContents = message.fileContents ?: return InfrastructureComposerResponse(
            command = Command.SAVE_FILE,
            messageType = MessageType.RESPONSE,
            isSuccess = false,
            error = "No file contents provided"
        )

        val filePath = message.filePath
        val targetFile = if (filePath.isNullOrEmpty()) {
            templateFile.templateFile
        } else {
            val basePath = project.basePath ?: templateFile.templateFile.parent?.path
            val resolvedPath = if (basePath != null) {
                val resolved = File(basePath, filePath).canonicalPath
                val baseCanonical = File(basePath).canonicalPath
                if (!resolved.startsWith(baseCanonical + File.separator) && resolved != baseCanonical) {
                    LOG.warn { "Path traversal attempt blocked: $filePath resolves outside project directory" }
                    return InfrastructureComposerResponse(
                        command = Command.SAVE_FILE,
                        messageType = MessageType.RESPONSE,
                        isSuccess = false,
                        error = "Access denied: path resolves outside project directory"
                    )
                }
                resolved
            } else {
                filePath
            }
            LocalFileSystem.getInstance().findFileByPath(resolvedPath)
        }

        return try {
            if (targetFile != null) {
                runWriteAction {
                    targetFile.setBinaryContent(fileContents.toByteArray(Charsets.UTF_8))
                }
                InfrastructureComposerResponse(
                    command = Command.SAVE_FILE,
                    messageType = MessageType.RESPONSE,
                    isSuccess = true
                )
            } else {
                InfrastructureComposerResponse(
                    command = Command.SAVE_FILE,
                    messageType = MessageType.RESPONSE,
                    isSuccess = false,
                    error = "Target file not found: $filePath"
                )
            }
        } catch (e: Exception) {
            LOG.error(e) { "Failed to save file: $filePath" }
            InfrastructureComposerResponse(
                command = Command.SAVE_FILE,
                messageType = MessageType.RESPONSE,
                isSuccess = false,
                error = "Failed to save file: ${e.message}"
            )
        }
    }

    companion object {
        private val LOG = getLogger<SaveFileMessageHandler>()
    }
}
