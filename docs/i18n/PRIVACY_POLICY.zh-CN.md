# 隐私政策 — NockTune

**生效日期：** 2026 年 12 月 28 日  
**开发者：** Northfield Software LTD (`support@northfieldsoftware.co.uk`)  
**地址：** 89 Queens Head Road, Birmingham, UK

## 1. 离线优先本地存储
NockTune 使用 Android Room 和 DataStore 将您的弓具设置、箭矢配置、靶面记录及校准偏好保存在您的设备本地。您无需创建账户或连接互联网，即可使用核心计算器、靶面落点绘图仪和瞄准尺带生成器。

## 2. 零广告与零追踪 SDK
NockTune 不包含任何第三方广告网络或行为分析追踪器。

## 3. 可选云同步与 AI 穿纸调弓教练
- **可选 Google 登录与 Cloud Firestore 同步：** 仅当您在“装备库”界面主动选择使用 Google 登录时，NockTune 才会通过 Firebase Auth（租户 `nock-tune-cyh9o`）进行身份验证，并将您的弓具设置、箭矢配置与靶面记录备份至您私有的 `/users/{uid}/` Cloud Firestore 文档（`nock-tune` 数据库）。
- **AI 穿纸调弓教练：** 当您通过免存储权限的 Android 照片选择器提交靶面或穿纸照片时，该图像仅会发送至 Firebase AI Logic (`gemini-2.5-flash`) 以生成机械调弓建议。处于离线状态时，NockTune 会使用设备端弹道规则引擎。

## 4. Google Play 结算
应用内订阅和终身解锁均通过 Google Play Billing (`com.android.billingclient:billing-ktx:8.0.0`) 安全处理。Northfield Software LTD 绝不会接收或存储您的支付卡信息。

## 5. 数据删除
您可以随时在应用内删除本地配置与记录、导出/导入您的 JSON 备份，或联系 `support@northfieldsoftware.co.uk` 请求删除可选的云备份记录。
