package com.example.remotecomposesample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.remote.player.compose.ExperimentalRemotePlayerApi
import androidx.compose.remote.player.compose.RemoteDocumentPlayer
import androidx.compose.remote.player.core.RemoteDocument
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


/**
 * Remote Compose APIを使用したデモ画面
 * 
 * 公式サンプルを基に実際のRemote Compose APIを使用してドキュメントを生成・表示します。
 */

@Composable
fun RemoteComposeDemo() {
    val creator = remember { RemoteComposeCreator() }
    var documentBuffer by remember { mutableStateOf<ByteArray?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "🎯 Remote Compose デモ",
            style = MaterialTheme.typography.headlineMedium
        )
        
        // ドキュメント作成ボタン
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    try {
                        errorMessage = null
                        val writer = creator.createSimpleDocument()
                        // Writerからバイナリデータを取得
                        documentBuffer = writer.buffer.buffer.cloneBytes()
                    } catch (e: Exception) {
                        errorMessage = "Error: ${e.message}\n${e.stackTraceToString()}"
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("シンプル", maxLines = 1)
            }
            
            Button(
                onClick = {
                    try {
                        errorMessage = null
                        val writer = creator.createCanvasDemo()
                        // Writerからバイナリデータを取得
                        documentBuffer = writer.buffer.buffer.cloneBytes()
                    } catch (e: Exception) {
                        errorMessage = "Error: ${e.message}\n${e.stackTraceToString()}"
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Canvas", maxLines = 1)
            }
        }
        
        // エラー表示
        if (errorMessage != null) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "❌ エラーが発生しました",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
        
        // ドキュメント情報表示とPlayer表示
        if (documentBuffer != null) {
            // ドキュメント情報
            Card {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "✅ ドキュメント生成成功",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Document size: ${documentBuffer!!.size} bytes",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                    Text(
                        text = "Preview: ${documentBuffer!!.toList().take(20).joinToString(" ") { byte -> String.format("%02x", byte) }}...",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                }
            }
            
            // Player表示
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📺 レンダリング結果",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    // RemoteComposePlayerで表示
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        RemoteComposePlayerView(
                            documentBuffer = documentBuffer!!,
                            modifier = Modifier.size(400.dp, 400.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalRemotePlayerApi::class)
@Composable
private fun RemoteComposePlayerView(
    documentBuffer: ByteArray,
    modifier: Modifier = Modifier,
    onIdAction: (id: Int, metadata: String?) -> Unit = { _, _ -> }
) {
    val remoteDocument = remember(documentBuffer) {
        RemoteDocument(documentBuffer)
    }
    
    // remote-player-composeのComposable関数を直接使用
    RemoteDocumentPlayer(
        document = remoteDocument.document,
        documentWidth = 400,
        documentHeight = 400,
        modifier = modifier,
        debugMode = 0,
        onNamedAction = { _, _, _ -> },
        onAction = { id, metadata ->
            // クリックイベントを処理
            println("🖱️ Remote Compose Click Event: ID=$id, Metadata=$metadata")
            onIdAction(id, metadata)
        }
    )
}

