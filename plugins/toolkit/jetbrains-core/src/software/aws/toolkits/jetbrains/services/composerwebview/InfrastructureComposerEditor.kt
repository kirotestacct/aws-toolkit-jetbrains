// Copyright 2024 Amazon.com, Inc. or its affiliates. All Rights Reserved.
// SPDX-License-Identifier: Apache-2.0

package software.aws.toolkits.jetbrains.services.composerwebview

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.fileEditor.FileEditor
import com.intellij.openapi.fileEditor.FileEditorState
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.UserDataHolderBase
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.ui.JBColor
import com.intellij.ui.jcef.JBCefApp
import com.intellij.ui.jcef.JBCefBrowserBase
import com.intellij.ui.jcef.JBCefBrowserBuilder
import com.intellij.ui.jcef.JBCefClient
import com.intellij.ui.jcef.JBCefJSQuery
import software.aws.toolkit.core.utils.error
import software.aws.toolkit.core.utils.getLogger
import java.beans.PropertyChangeListener
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.util.Base64
import javax.swing.JComponent
import javax.swing.JLabel

class InfrastructureComposerEditor(
    private val project: Project,
    private val file: InfrastructureComposerVirtualFile
) : UserDataHolderBase(), FileEditor {

    private val component: JComponent
    private var jcefBrowser: JBCefBrowserBase? = null
    private var messageHandler: InfrastructureComposerMessageHandler? = null

    init {
        component = if (JBCefApp.isSupported()) {
            createWebviewComponent()
        } else {
            JLabel("JCEF is not supported in this environment. Infrastructure Composer requires a Chromium-based webview.")
        }
    }

    private fun createWebviewComponent(): JComponent {
        val client = JBCefApp.getInstance().createClient().apply {
            setProperty(JBCefClient.Properties.JS_QUERY_POOL_SIZE, 5)
        }
        val browser = JBCefBrowserBuilder()
            .setClient(client)
            .setOffScreenRendering(true)
            .build()
        jcefBrowser = browser

        val query = JBCefJSQuery.create(browser)
        val postMessageToJavaJsCode = query.inject("JSON.stringify(message)")

        val handler = InfrastructureComposerMessageHandler(project, file) { jsonResponse ->
            val encoded = Base64.getEncoder().encodeToString(jsonResponse.toByteArray(Charsets.UTF_8))
            browser.cefBrowser.executeJavaScript(
                "window.postMessage(JSON.parse(atob('$encoded')), '*')",
                browser.cefBrowser.url,
                0
            )
        }
        messageHandler = handler

        query.addHandler { messageJson ->
            handler.handleMessage(messageJson)
            JBCefJSQuery.Response(null)
        }

        // Load a placeholder while fetching CDN content in background
        val fallbackHtml = buildFallbackHtml(postMessageToJavaJsCode)
        browser.loadHTML(fallbackHtml)

        // Fetch CDN content on a background thread to avoid blocking the EDT
        ApplicationManager.getApplication().executeOnPooledThread {
            val cdnHtml = fetchCdnHtml()
            if (cdnHtml != null) {
                val html = injectMetaTags(cdnHtml, postMessageToJavaJsCode)
                ApplicationManager.getApplication().invokeLater {
                    browser.loadHTML(html)
                }
            }
        }

        return browser.component
    }

    private fun fetchCdnHtml(): String? =
        try {
            val client = HttpClient.newBuilder()
                .connectTimeout(java.time.Duration.ofSeconds(10))
                .build()
            val request = HttpRequest.newBuilder()
                .uri(URI.create(CDN_URL))
                .timeout(java.time.Duration.ofSeconds(30))
                .GET()
                .build()
            val response = client.send(request, HttpResponse.BodyHandlers.ofString())
            if (response.statusCode() == 200) response.body() else null
        } catch (e: Exception) {
            LOG.error(e) { "Failed to fetch Infrastructure Composer CDN content" }
            null
        }

    private fun injectMetaTags(html: String, postMessageToJavaJsCode: String): String {
        val colorMode = if (JBColor.isBright()) "light" else "dark"

        val baseTag = """<base href="$CDN_BASE_URL/">"""
        val darkModeMeta = """<meta name="color-mode" content="$colorMode">"""
        val localeMeta = """<meta name="locale" content="en">"""
        val featureFlagsMeta = """<meta name="feature-flags" content="ide-only,anything-resource,sfnV2,starling">"""

        val ideApiScript = """
            <script>
                (function() {
                    window.ideApi = {
                        postMessage: function(message) {
                            $postMessageToJavaJsCode
                        }
                    };
                }());
            </script>
        """.trimIndent()

        var result = html
        val headCloseIndex = result.indexOf("</head>")
        if (headCloseIndex >= 0) {
            val injection = "$baseTag\n$darkModeMeta\n$localeMeta\n$featureFlagsMeta\n$ideApiScript\n"
            result = result.substring(0, headCloseIndex) + injection + result.substring(headCloseIndex)
        } else {
            result = "<html><head>$baseTag\n$darkModeMeta\n$localeMeta\n$featureFlagsMeta\n$ideApiScript\n</head><body>$result</body></html>"
        }

        return result
    }

    private fun buildFallbackHtml(postMessageToJavaJsCode: String): String {
        val colorMode = if (JBColor.isBright()) "light" else "dark"
        return """
            <!DOCTYPE html>
            <html>
                <head>
                    <base href="$CDN_BASE_URL/">
                    <meta name="color-mode" content="$colorMode">
                    <meta name="locale" content="en">
                    <meta name="feature-flags" content="ide-only,anything-resource,sfnV2,starling">
                    <script>
                        (function() {
                            window.ideApi = {
                                postMessage: function(message) {
                                    $postMessageToJavaJsCode
                                }
                            };
                        }());
                    </script>
                </head>
                <body>
                    <p>Loading Infrastructure Composer...</p>
                </body>
            </html>
        """.trimIndent()
    }

    override fun dispose() {
        messageHandler?.dispose()
    }

    override fun getComponent(): JComponent = component

    override fun getFile(): VirtualFile = file

    override fun getName(): String = file.name

    override fun getPreferredFocusedComponent(): JComponent? = component

    override fun setState(state: FileEditorState) {}

    override fun isModified(): Boolean = false

    override fun isValid(): Boolean = true

    override fun addPropertyChangeListener(listener: PropertyChangeListener) {}

    override fun removePropertyChangeListener(listener: PropertyChangeListener) {}

    companion object {
        private const val CDN_BASE_URL = "https://ide-toolkits.app-composer.aws.dev"
        private const val CDN_URL = "$CDN_BASE_URL/index.html"
        private val LOG = getLogger<InfrastructureComposerEditor>()
    }
}
