# プライバシーポリシー — NockTune

**施行日:** 2026年12月28日  
**開発者:** Northfield Software LTD (`support@northfieldsoftware.co.uk`)  
**所在地:** 89 Queens Head Road, Birmingham, UK

## 1. オフラインファーストのローカル保存
NockTune は、弓セットアップ、矢ビルド、射撃セッション、校正設定を Android Room および DataStore を用いて端末内にローカル保存します。アカウント作成やインターネット接続なしで、主要な計算機能、的プロッター、サイトテープ生成機能を利用できます。

## 2. 広告ゼロ & 追跡 SDK ゼロ
NockTune にはサードパーティ製広告ネットワークや行動分析トラッカーは一切含まれていません。

## 3. 任意のクラウド同期 & AI ペーパーチューンコーチ
- **任意の Google ログイン & Cloud Firestore 同期:** ガレージ画面で明示的に Google ログインを行った場合にのみ、NockTune は Firebase Auth（テナント `nock-tune-cyh9o`）で認証し、弓セットアップ・矢ビルド・射撃記録をユーザー専用の Cloud Firestore ドキュメント `/users/{uid}/`（`nock-tune` データベース）にバックアップします。
- **AI ペーパーチューンコーチ:** 権限不要の Android Photo Picker から的またはペーパー破れ写真を送信した場合のみ、画像が Firebase AI Logic (`gemini-2.5-flash`) に送信され、機械的な弓チューニング指針を生成します。オフライン時は端末内の弾道ルールエンジンを使用します。

## 4. Google Play Billing
アプリ内定期購入および買い切りロック解除は Google Play Billing (`com.android.billingclient:billing-ktx:8.0.0`) によって安全に処理されます。Northfield Software LTD がお客様の決済カード情報を受け取ったり保存したりすることはありません。

## 5. データの削除
アプリ内からいつでもローカルのビルドや記録を削除でき、JSON バックアップの書き出し・読み込みが可能です。任意のクラウドバックアップ記録の削除を希望される場合は `support@northfieldsoftware.co.uk` までご連絡ください。