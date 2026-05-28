// Copyright 2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0

package software.aws.toolkits.jetbrains.services.composerwebview

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.vfs.VirtualFile
import software.aws.toolkits.resources.message

class OpenInInfrastructureComposerAction : AnAction(
    message("infrastructure_composer.action.open"),
    message("infrastructure_composer.action.open.description"),
    null
) {
    override fun getActionUpdateThread() = ActionUpdateThread.BGT

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val file = e.getData(CommonDataKeys.VIRTUAL_FILE) ?: return

        val composerFile = InfrastructureComposerVirtualFile(file)
        FileEditorManager.getInstance(project).openFile(composerFile, true)
    }

    override fun update(e: AnActionEvent) {
        val file = e.getData(CommonDataKeys.VIRTUAL_FILE)
        e.presentation.isEnabledAndVisible = file != null && isTemplateFile(file)
    }

    companion object {
        private val TEMPLATE_EXTENSIONS = setOf("yaml", "yml", "json", "template")

        fun isTemplateFile(file: VirtualFile): Boolean {
            if (file.isDirectory) return false
            val extension = file.extension?.lowercase() ?: return false
            if (extension !in TEMPLATE_EXTENSIONS) return false

            // Check if file name suggests it is a SAM/CFN template
            val name = file.nameWithoutExtension.lowercase()
            return name == "template" ||
                name == "samtemplate" ||
                name.contains("sam") ||
                name.contains("cloudformation") ||
                name.contains("cfn") ||
                extension == "template" ||
                hasCloudFormationContent(file)
        }

        private fun hasCloudFormationContent(file: VirtualFile): Boolean =
            try {
                val content = String(file.contentsToByteArray(), Charsets.UTF_8).take(2048)
                content.contains("AWSTemplateFormatVersion") ||
                    content.contains("Transform") && content.contains("AWS::Serverless") ||
                    content.contains("Resources") && (content.contains("Type:") || content.contains("\"Type\""))
            } catch (e: Exception) {
                false
            }
    }
}
