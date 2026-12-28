# 개인정보처리방침 — NockTune

**시행일:** 2026년 12월 28일  
**개발사:** Northfield Software LTD (`support@northfieldsoftware.co.uk`)  
**주소:** 89 Queens Head Road, Birmingham, UK

## 1. 오프라인 우선 로컬 저장소
NockTune은 사용자의 활 세팅, 화살 빌드, 표적 세션 및 보정 환경설정을 Android Room과 DataStore를 사용하여 기기 내부에 로컬로 저장합니다. 계정 생성이나 인터넷 연결 없이 핵심 계산기, 표적 플로터, 조준 테이프 생성기를 사용할 수 있습니다.

## 2. 광고 제로 & 추적 SDK 제로
NockTune에는 제3자 광고 네트워크나 행동 분석 트래커가 일절 포함되어 있지 않습니다.

## 3. 선택적 클라우드 동기화 & AI 페이퍼 튜닝 코치
- **선택적 Google 로그인 및 Cloud Firestore 동기화:** 사용자가 장비고 화면에서 직접 Google 로그인을 선택한 경우에만 NockTune이 Firebase Auth(테넌트 `nock-tune-cyh9o`)를 통해 인증하고, 활 세팅, 화살 빌드, 표적 세션을 사용자의 비공개 `/users/{uid}/` Cloud Firestore 문서(`nock-tune` 데이터베이스)에 백업합니다.
- **AI 페이퍼 튜닝 코치:** 저장소 권한이 필요 없는 Android Photo Picker를 통해 표적 또는 페이퍼 티어 사진을 제출하면, 기계적 활 튜닝 가이드를 생성하기 위해 해당 이미지만 Firebase AI Logic(`gemini-2.5-flash`)으로 전송됩니다. 오프라인 상태에서는 온디바이스 탄도 규칙 엔진을 사용합니다.

## 4. Google Play 결제
인앱 구독 및 평생 잠금 해제는 Google Play Billing(`com.android.billingclient:billing-ktx:8.0.0`)을 통해 안전하게 처리됩니다. Northfield Software LTD는 사용자의 결제 카드 정보를 절대 수신하거나 저장하지 않습니다.

## 5. 데이터 삭제
언제든지 앱 내에서 로컬 세팅과 세션을 삭제하거나 JSON 백업을 내보내기/가져오기할 수 있으며, 선택적 클라우드 백업 기록의 삭제를 요청하려면 `support@northfieldsoftware.co.uk`으로 문의하실 수 있습니다.
