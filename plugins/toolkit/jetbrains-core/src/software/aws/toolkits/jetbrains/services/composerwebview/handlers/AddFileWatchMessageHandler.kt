// Copyright 2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0

package software.aws.toolkits.jetbrains.services.composerwebview.handlers

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFileEvent
import com.intellij.openapi.vfs.VirtualFileListener
import com.intellij.openapi.vfs.VirtualFileManager
import software.aws.toolkit.core.utils.getLogger
import software.aws.toolkit.core.utils.warn
import software.aws.toolkits.jetbrains.services.composerwebview.Command
import software.aws.toolkits.jetbrains.services.composerwebview.InfrastructureComposerMessage
import software.aws.toolkits.jetbrains.services.composerwebview.InfrastructureComposerResponse
import software.aws.toolkits.jetbrains.services.composerwebview.InfrastructureComposerVirtualFile
import software.aws.toolkits.jetbrains.services.composerwebview.MessageType

class AddFileWatchMessageHandler(
    private val project: Project,
    private val templateFile: InfrastructureComposerVirtualFile,
    private val postMessageToWebview: (String) -> Unit
) {
    private val objectMapper = jacksonObjectMapper()
    private var fileListener: VirtualFileListener? = null
    private var disposed = false

    fun handle(message: InfrastructureComposerMessage.AddFileWatch): InfrastructureComposerResponse {
        setupFileWatcher()
        return InfrastructureComposerResponse(
            command = Command.ADD_FILE_WATCH,
            messageType = MessageType.RESPONSE,
            isSuccess = true
        )
    }

    private fun setupFileWatcher() {
        if (fileListener != null) return

        fileListener = object : VirtualFileListener {
            override fun contentsChanged(event: VirtualFileEvent) {
                if (event.file.path == templateFile.templateFilePath) {
                    val contents = String(event.file.contentsToByteArray(), Charsets.UTF_8)
                    val response = InfrastructureComposerResponse(
                        command = Command.FILE_CHANGED,
                        messageType = MessageType.BROADCAST,
                        payload = mapOf(
                            "fileName" to event.file.name,
                            "fileContents" to contents
                        )
                    )
                    postMessageToWebview(objectMapper.writeValueAsString(response))
                }
            }
        }
        VirtualFileManager.getInstance().addVirtualFileListener(fileListener!!)
    }

    fun dispose() {
        disposed = true
        fileListener?.let {
            VirtualFileManager.getInstance().removeVirtualFileListener(it)
            fileListener = null
        }
    }

    @Suppress("unused")
    protected fun finalize() {
        if (!disposed && fileListener != null) {
            LOG.warn { "AddFileWatchMessageHandler was not disposed properly - file listener may be leaked" }
        }
    }

    companion object {
        private val LOG = getLogger<AddFileWatchMessageHandler>()
    }
}
