# termp

Kotlin과 Firebase로 만든 Android 커뮤니티 앱입니다. 로그인·회원가입, 게시판, 댓글, 학과 공지사항 조회, 마이페이지 기능을 제공합니다. 부산대학교 컴퓨터공학과(cse.pusan.ac.kr) 공지사항을 가져와 보여줍니다.

## 기능

### 회원
- **회원가입 / 로그인**: Firebase Authentication(이메일·비밀번호) 기반
- **이메일·닉네임 중복 확인**: 로컬 SQLite에 저장된 사용자 정보로 확인
- **비밀번호 6자리 이상**, 비밀번호 확인 입력 검증

### 홈
- 하단 탭(홈·게시판·공지·마이페이지)으로 화면 이동
- 최근 게시글 3개를 요약해서 표시
- 로그아웃

### 게시판
- 글 목록 조회, 글 작성(제목·내용·이미지 첨부)
- 글 상세 보기, 작성자 본인은 측면 메뉴(Drawer)에서 **수정·삭제**
- Firebase Realtime Database에 글 저장, Firebase Storage에 이미지 저장

### 댓글
- 게시글 상세 화면에서 댓글 작성 및 목록 조회

### 공지사항
- **Jsoup으로 학과 홈페이지를 크롤링**해 공지 제목·링크를 가져옴
- 공지를 선택하면 **WebView**로 해당 페이지를 열어 확인
- 관리자 계정에게만 공지 작성 버튼 노출

### 마이페이지
- 닉네임 변경(중복 확인 포함)
- 비밀번호 변경

## 기술 스택

| 구분 | 사용 기술 |
|------|-----------|
| 언어 | Kotlin |
| 인증 | Firebase Authentication |
| 데이터 | Firebase Realtime Database, Firebase Storage |
| 로컬 DB | SQLite (사용자 닉네임·uid·email) |
| 크롤링 | Jsoup |
| 화면 전환 | Jetpack Navigation Component (Fragment) |
| UI | ViewBinding, DataBinding, Material Components, Glide |
| 빌드 | Gradle (Kotlin DSL), minSdk 24 / targetSdk 34 |

## 프로젝트 구조

```
app/src/main/java/com/example/termp/
├─ auth/        인트로, 로그인, 회원가입, 로그아웃
├─ board/       게시판 목록·작성·상세·수정, 공지 작성, 어댑터, 모델
├─ comment/     댓글 어댑터·모델
├─ fragment/    홈, 게시판, 공지, 마이페이지 화면
├─ utils/       FBAuth(인증·시간), FBRef·NoticeRef(DB 참조)
├─ MainActivity.kt
├─ WebViewActivity.kt       공지 상세 WebView
└─ MyDatabaseHelper.kt      로컬 SQLite 헬퍼
```

## 실행 방법

1. Android Studio에서 프로젝트를 엽니다.
2. [Firebase 콘솔](https://console.firebase.google.com)에서 프로젝트를 만들고 **Authentication(이메일/비밀번호)**, **Realtime Database**, **Storage**를 활성화합니다.
3. 패키지명 `com.example.termp`로 Android 앱을 등록한 뒤 `google-services.json`을 내려받아 `app/` 폴더에 넣습니다. (저장소에는 예시 파일 `app/google-services.json.example`만 포함되어 있습니다.)
4. 앱을 빌드해 에뮬레이터나 기기에서 실행합니다.

> `google-services.json`은 API 키를 포함하므로 `.gitignore`로 저장소에서 제외되어 있습니다.
