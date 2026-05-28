// Copyright 2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0

package software.aws.toolkits.jetbrains.services.composerwebview

import com.intellij.openapi.vfs.VirtualFile
import com.intellij.testFramework.LightVirtualFile
import software.aws.toolkits.resources.message

class InfrastructureComposerVirtualFile(val templateFile: VirtualFile) : LightVirtualFile(
    message("infrastructure_composer.editor.title")
) {
    val templateFilePath: String get() = templateFile.path
    val templateFileName: String get() = templateFile.name

    override fun toString() = "InfrastructureComposerVirtualFile[${templateFile.path}]"
    override fun getPath() = getName()
    override fun isWritable() = false
    override fun isDirectory() = false

    override fun hashCode() = templateFile.path.hashCode()
    override fun equals(other: Any?) = other is InfrastructureComposerVirtualFile && templateFile.path == other.templateFile.path
}
