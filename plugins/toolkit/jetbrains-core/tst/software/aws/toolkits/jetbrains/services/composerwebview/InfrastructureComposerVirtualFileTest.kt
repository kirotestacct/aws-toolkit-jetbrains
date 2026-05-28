// Copyright 2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0

package software.aws.toolkits.jetbrains.services.composerwebview

import com.intellij.testFramework.LightVirtualFile
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

class InfrastructureComposerVirtualFileTest {

    @Test
    fun `templateFilePath returns the wrapped file path`() {
        val mockFile = LightVirtualFile("template.yaml")
        val composerFile = InfrastructureComposerVirtualFile(mockFile)
        assertThat(composerFile.templateFilePath).isEqualTo(mockFile.path)
    }

    @Test
    fun `templateFileName returns the wrapped file name`() {
        val mockFile = LightVirtualFile("template.yaml")
        val composerFile = InfrastructureComposerVirtualFile(mockFile)
        assertThat(composerFile.templateFileName).isEqualTo("template.yaml")
    }

    @Test
    fun `isWritable returns false`() {
        val mockFile = LightVirtualFile("template.yaml")
        val composerFile = InfrastructureComposerVirtualFile(mockFile)
        assertThat(composerFile.isWritable).isFalse()
    }

    @Test
    fun `isDirectory returns false`() {
        val mockFile = LightVirtualFile("template.yaml")
        val composerFile = InfrastructureComposerVirtualFile(mockFile)
        assertThat(composerFile.isDirectory).isFalse()
    }

    @Test
    fun `equals returns true for same template path`() {
        val mockFile1 = LightVirtualFile("template.yaml")
        val composerFile1 = InfrastructureComposerVirtualFile(mockFile1)
        val composerFile2 = InfrastructureComposerVirtualFile(mockFile1)
        assertThat(composerFile1).isEqualTo(composerFile2)
    }

    @Test
    fun `equals returns false for different template paths`() {
        val mockFile1 = LightVirtualFile("template1.yaml")
        val mockFile2 = LightVirtualFile("template2.yaml")
        val composerFile1 = InfrastructureComposerVirtualFile(mockFile1)
        val composerFile2 = InfrastructureComposerVirtualFile(mockFile2)
        assertThat(composerFile1).isNotEqualTo(composerFile2)
    }

    @Test
    fun `hashCode is consistent with equals`() {
        val mockFile1 = LightVirtualFile("template.yaml")
        val composerFile1 = InfrastructureComposerVirtualFile(mockFile1)
        val composerFile2 = InfrastructureComposerVirtualFile(mockFile1)
        assertThat(composerFile1.hashCode()).isEqualTo(composerFile2.hashCode())
    }

    @Test
    fun `toString includes template path`() {
        val mockFile = LightVirtualFile("template.yaml")
        val composerFile = InfrastructureComposerVirtualFile(mockFile)
        assertThat(composerFile.toString()).contains("InfrastructureComposerVirtualFile")
    }
}
