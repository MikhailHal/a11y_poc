# Android Accessibility Service Abuse PoC

> ⚠️ **Educational Purpose Only** - DroidKaigi発表用のセキュリティ研究デモ

## 概要

このリポジトリは、AndroidのAccessibilityServiceがマルウェアにどのように悪用されるかを実演するPoCです。

### 構成

| モジュール | 役割 |
|-----------|------|
| `bank-app` | 🏦 被害者側の銀行アプリ（無害） |
| `malicious-app` | 😈 攻撃者側の偽ユーティリティアプリ |

## デモシナリオ

```
1. ユーザーが「Bank Helper」をインストール
   - 表向き：「銀行アプリをもっと便利に！」

2. アプリがアクセシビリティ設定へ誘導
   - 「便利機能を使うには有効化が必要です」

3. ユーザーがSecureBankでログイン
   - ID: user123
   - Password: secretpass

4. Bank Helperがバックグラウンドで傍受
   - TYPE_VIEW_TEXT_CHANGED イベントを監視
   - 入力されたID/パスワードを記録

5. 盗んだ認証情報がBank Helperアプリに表示
```

## ビルド & 実行

```bash
# Android Studioで開くか、コマンドラインでビルド
./gradlew assembleDebug

# 両方のAPKをインストール
adb install bank-app/build/outputs/apk/debug/bank-app-debug.apk
adb install malicious-app/build/outputs/apk/debug/malicious-app-debug.apk
```

## 実装のポイント

### AccessibilityService設定 (`accessibility_config.xml`)

```xml
<accessibility-service
    android:accessibilityEventTypes="typeViewTextChanged|typeViewClicked"
    android:packageNames="com.example.bank"  <!-- 銀行アプリのみ監視 -->
    android:canRetrieveWindowContent="true" />
```

### キーロガー本体 (`KeyloggerService.kt`)

```kotlin
override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    when (event.eventType) {
        TYPE_VIEW_TEXT_CHANGED -> {
            val text = event.text.joinToString("")
            val viewId = event.source?.viewIdResourceName
            // パスワードフィールドを検出して記録
        }
    }
}
```

## ソーシャルエンジニアリングの観点

技術的な制限（Android 13のRestricted Settingsなど）があっても、ユーザーを誘導することで回避されてしまう。

### 実際に使われる誘導文言の例

```
❌ 「アクセシビリティを有効にしてください」（怪しい）

✅ 「お客様の口座を不正アクセスから守るため、
    セキュリティ機能を有効にしてください」（信頼感）

✅ 「フィッシング詐欺を検知するために、
    この保護機能が必要です」（逆説的な安心感）
```

### ターゲット層

- ITリテラシーが低い層（高齢者、学生など）
- 「セキュリティ」「保護」という言葉に弱い層
- 緊急性を煽られると冷静な判断ができなくなる層

### 教訓

**技術的対策だけでは不十分。ユーザー教育が不可欠。**

## 実際のマルウェア事例

| マルウェア | 手法 |
|-----------|------|
| **Anubis** | バンキングオーバーレイ + キーロガー |
| **Cerberus** | 2FA SMS傍受 + 自動送金 |
| **TeaBot (Anasta)** | InMemoryDexClassLoader + C2連携 |
| **FluBot** | SMS読み取り・連絡先窃取 |

## Android バージョン別の対策

| バージョン | API | 対策内容 |
|-----------|-----|---------|
| Android 8.0 | 26 | パスワードフィールドのテキストがマスクされる |
| Android 12 | 31 | a11y有効化に「許可」を2回タップ必要 |
| Android 13 | 33 | Restricted Settings（サイドロードアプリの制限） |
| Android 14 | 34 | Restricted Settingsの強化 |

※ ただし上記の制限もソーシャルエンジニアリングで回避される可能性あり

## 防御策

### アプリ開発者向け
- `FLAG_SECURE` でスクリーンショット/録画を防止
- `importantForAccessibility="no"` で機密フィールドを除外
- 生体認証の活用

### ユーザー向け
- 信頼できないアプリにa11y権限を付与しない
- 「便利ツール」系アプリの権限要求に注意

## ライセンス

MIT License - 教育・研究目的でのみ使用してください
