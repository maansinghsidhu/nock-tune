# NockTune — オフライン対応 矢 FOC・スパインチューナー・1:1 サイトテープ & 的プロッター

**NockTune** (`com.northfield.nocktune`) は、Kotlin、Jetpack Compose、Material 3、Room、DataStore、Jetpack Glance、Android `PrintManager`、Google Play Billing v8、Firebase AI Logic (`gemini-2.5-flash`) で構築されたオフラインファーストのアーチェリー弾道・チューニングアプリです。

## 主な機能
- **矢 FOC & 動的スパインラボ**: 正確な `%FOC = 100 * ((BalancePoint - L/2) / L)`、総グレイン質量、`KE = mv^2 / 450240`、運動量、動的スパイン適合 (`硬め` / `最適` / `柔らかめ`)、および対話型 Compose `Canvas` バランスビームを表示。
- **パン＆ズーム対応ターゲットプロッター**: WA 10リング、NFAA 5スポット、3リングベガス的へのタップ記録・照準微調整に加え、ライブ平均半径リング、CEP 50%、最大広がり、仮想サイトクリック補正を算出。
- **1:1 実寸固定サイトテープスタジオ**: 2点基準 (`20 yd` と `60 yd` から `100 yd` まで、またはメートル `18 m`–`90 m`) による二次関数補間と、50 mm / 2.00 in 実寸検証定規を備えた **72-DPI `PrintManager` PDF 出力**。
- **AI ペーパーチューン & ブロードヘッドコーチ (Pro)**: 権限不要の Android Photo Picker と Firebase AI Logic (`gemini-2.5-flash`) を使用し、オフライン時は決定論的ルールエンジンへ自動フォールバックしてレスト・ノック・カムリーン調整を提案。
- **Android ネイティブ機能**: 屋外高コントラスト太陽モードのクイック設定タイル、Jetpack Glance ホーム画面リグカードウィジェット、アプリショートカット。

## プライバシー & オフラインファースト保証
- コアの弾道計算、的プロッター、ローカル Room/CSV/JSON 保存はアカウント登録不要・広告ゼロで 100% オフライン動作します。
- 詳細は [PRIVACY_POLICY.md](../../PRIVACY_POLICY.md) または [PRIVACY_POLICY.ja.md](PRIVACY_POLICY.ja.md) をご覧ください。

## ソースからのビルド
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```