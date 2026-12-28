# NockTune — 오프라인 양궁 FOC, 스파인 튜너, 1:1 조준 테이프 & 표적 플로터

**NockTune** (`com.northfield.nocktune`)은 Kotlin, Jetpack Compose, Material 3, Room, DataStore, Jetpack Glance, Android `PrintManager`, Google Play Billing v8, Firebase AI Logic (`gemini-2.5-flash`)으로 구축된 오프라인 우선 안드로이드 양궁 탄도 및 튜닝 작업실입니다.

## 핵심 기능
- **화살 FOC & 동적 스파인 연구실**: 정확한 `%FOC = 100 * ((BalancePoint - L/2) / L)`, 총 화살 그레인 질량, `KE = mv^2 / 450240`, 운동량, 동적 스파인 적합성(`강함` / `최적` / `약함`), 그리고 대화형 Compose `Canvas` 화살 균형 빔을 제공합니다.
- **대화형 표적지 팬/줌 플로터**: WA 10링, NFAA 5스팟, 3링 베가스 표적지에서 탭 플로팅과 조준선 미세 이동 채점을 지원하며, 실시간 캘리퍼 탄착군 반경 링, CEP 50%, 최대 산포, 가상 조준기 클릭 보정 값을 계산합니다.
- **배율 고정 1:1 조준 테이프 스튜디오**: 2핀 2차 탄도 보간(`20 yd` 및 `60 yd` 기준점으로 `100 yd`까지, 또는 미터법 `18 m`–`90 m`)과 50 mm / 2.00 in 실물 확인자가 포함된 **72-DPI `PrintManager` PDF 생성기**를 제공합니다.
- **AI 페이퍼 튜닝 & 브로드헤드 코치 (Pro)**: 저장소 권한이 필요 없는 Android Photo Picker와 Firebase AI Logic (`gemini-2.5-flash`)을 사용하며, 오프라인 시 결정론적 규칙 엔진으로 대체되어 레스트, 노크, 캠 린 조정 가이드를 제공합니다.
- **네이티브 안드로이드 부가 기능**: 야외 고대비 태양 모드 빠른 설정 타일, Jetpack Glance 홈 화면 장비 카드 위젯, 앱 바로가기를 지원합니다.

## 개인정보 보호 및 오프라인 우선 보장
- 핵심 탄도 계산, 표적 플로팅, 로컬 Room/CSV/JSON 저장소는 필수 회원가입이나 광고 없이 100% 오프라인으로 동작합니다.
- 자세한 내용은 [PRIVACY_POLICY.ko.md](PRIVACY_POLICY.ko.md) 및 [PRIVACY_POLICY.md](../../PRIVACY_POLICY.md)를 참조하세요.

## 소스에서 빌드하기
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
./gradlew assembleDebug
```
