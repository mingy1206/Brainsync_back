# 🧠 BrainSync: AI 기반 회의록 자동 생성 및 브레인스토밍 서비스

> **"회의는 짧게, 기록은 명확하게."** > 실시간 타이머와 AI 요약 기능을 통해 회의의 효율성을 극대화하는 웹 서비스입니다.

<br>

## 📅 프로젝트 개요
* **개발 기간:** 202X.XX.XX ~ 202X.XX.XX (2주)
* **개발 인원:** 2명 (Backend & Frontend)
* **주요 목적:** * 학부 시절 미완성했던 **WebSocket 채팅 시스템**의 안정적 구현
    * **Generative AI(OpenAI API)**를 활용한 서비스 로직 구축
    * 제한된 시간(Time-boxing) 내 효율적인 아이디어 도출 프로세스 경험

<br>

## 💡 기획 배경 및 문제 해결
**"회의가 길어지면 배가 산으로 간다."** 브레인스토밍을 하다 보면 잡담이 섞이고, 핵심 아이디어가 휘발되는 문제가 있었습니다. 이를 해결하기 위해 **시간 제한**과 **AI 자동 정리** 시스템을 기획했습니다.

### 🚧 Key Challenge & Solution (핵심 기술적 의사결정)
**Q. 모든 채팅 로그를 AI에게 보내면 토큰 비용이 과다하고, 요약 정확도가 떨어지지 않을까?**

> **Solution: "Dual-Mode Messaging Protocol" 설계** > 저희는 채팅 메시지를 두 가지 타입(`GENERAL` vs `INSIGHT`)으로 분리하는 전략을 선택했습니다.
> 1. 사용자는 잡담은 일반 모드로, 중요한 아이디어는 **'전구 모드(Insight Mode)'**를 켜고 입력합니다.
> 2. 백엔드에서 AI에게 요청을 보낼 때, DB에서 **`INSIGHT` 타입의 메시지만 필터링**하여 프롬프트에 주입합니다.
> 3. 결과적으로 **API 토큰 비용을 절감**하고, **AI 환각(Hallucination)을 최소화**하여 양질의 기획안을 얻을 수 있었습니다.

<br>

## 🛠 사용 기술 (Tech Stack)

### Backend
* **Java 17**
* **Spring Boot 3.x**
* **Spring WebSocket (STOMP)**: 실시간 양방향 통신
* **H2 / MySQL**: 데이터 영속성 관리

### Frontend
* **JavaScript (ES6)**: 클라이언트 로직 및 소켓 이벤트 처리
* **Bootstrap**: UI 프레임워크

### AI & API
* **OpenAI API (gpt-4.5-turbo)**: 회의록 요약 및 마크다운 변환
