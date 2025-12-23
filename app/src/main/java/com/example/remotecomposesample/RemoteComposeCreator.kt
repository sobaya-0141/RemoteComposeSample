package com.example.remotecomposesample

import android.graphics.Paint
import androidx.compose.remote.creation.RemoteComposeContextAndroid
import androidx.compose.remote.creation.RemoteComposeWriter
import androidx.compose.remote.creation.platform.AndroidxRcPlatformServices
import androidx.compose.remote.creation.modifiers.RecordingModifier
import androidx.compose.remote.core.RcProfiles
import androidx.compose.remote.core.operations.layout.managers.BoxLayout
import androidx.compose.remote.creation.actions.HostAction
import androidx.compose.ui.graphics.Color

/**
 * Remote Compose Creator の実装
 * 
 * 実際のRemote Compose APIを使用してドキュメントを作成します。
 * 
 * 参考: https://android.googlesource.com/platform/frameworks/support/+/afb358495e650368dee2c805c3505b6ddfec388e/compose/remote/
 */
class RemoteComposeCreator {
    
    companion object {
        /**
         * クリック可能なボックスのアクションID
         * Player側でこのIDを使ってイベントをリッスンします
         */
        const val ACTION_SIMPLE_BOX_CLICK = 1001
    }
    
    /**
     * シンプルなRemote Composeドキュメントを作成
     */
    fun createSimpleDocument(): RemoteComposeWriter {
        return RemoteComposeContextAndroid(
            width = 400,
            height = 400,
            contentDescription = "Simple Remote Compose Example",
            apiLevel = 6,
            profiles = RcProfiles.PROFILE_ANDROIDX,
            platform = AndroidxRcPlatformServices(),
        ) {
            root {
                column(RecordingModifier().fillMaxSize()) {
                    text(
                        string = "SAMPLE",
                    )
                    box(
                        modifier = Modifier
                            .size(200, 200)
                            .background(0xFFDDDDDD.toInt())
                            .onClick(
                                HostAction(ACTION_SIMPLE_BOX_CLICK)
                            )
                    )
                }
            }
        }.writer
    }
    
    /**
     * Canvasを使用した描画デモ
     * 公式サンプルのDemo.ktを参考にした実装
     */
    fun createCanvasDemo(): RemoteComposeWriter {
        return RemoteComposeContextAndroid(
            width = 600,
            height = 600,
            contentDescription = "Canvas Demo",
            apiLevel = 6,
            profiles = RcProfiles.PROFILE_ANDROIDX,
            platform = AndroidxRcPlatformServices(),
        ) {
            // グローバルカラーの定義
            beginGlobal()
            val backgroundId = writer.addThemedColor(
                "color.system_accent2_10",
                0xFFDDDDDD.toInt(),
                "color.system_accent2_900",
                0xFF222222.toInt(),
            )
            val titleId = writer.addThemedColor(
                "color.system_neutral1_900",
                0xFF111111.toInt(),
                "color.system_neutral1_50",
                0xFFEEEEEE.toInt(),
            )
            endGlobal()
            
            root {
                // Boxレイアウトを使用
                box(RecordingModifier().fillMaxSize(), BoxLayout.START, BoxLayout.START) {
                    // Canvas描画
                    canvas(RecordingModifier().fillMaxSize().background(0xFF99AAFF.toInt())) {
                        // 背景の矩形
                        painter.setColorId(backgroundId.toInt()).setTextSize(64f).commit()
                        drawRect(
                            20f,
                            20f,
                            (ComponentWidth() - 20f).toFloat(),
                            (ComponentHeight() - 20f).toFloat(),
                        )
                        
                        // タイトルテキスト
                        painter.setColorId(titleId.toInt()).setTextSize(48f).commit()
                        drawTextAnchored(
                            createTextFromFloat(42.0f, 0, 0, 0),
                            ComponentWidth() / 2f,
                            100f,
                            0,
                            0,
                            0
                        )
                        
                        // 円の描画
                        painter.setColor(0xFF6200EE.toInt())
                            .setStyle(Paint.Style.FILL)
                            .commit()
                        drawCircle(
                            (ComponentWidth() / 2f).toFloat(),
                            (ComponentHeight() / 2f).toFloat(),
                            100f
                        )
                    }
                }
            }
        }.writer
    }
}

