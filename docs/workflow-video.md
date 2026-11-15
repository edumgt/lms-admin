# 사용법 영상

관리자 GNB의 "사용법 영상" 배지가 재생하는 영상이다. 화면이 바뀌는 작업을 운영에 반영하면 바뀐 장면을 다시 녹화해 이 영상도 함께 교체한다.

- 재생: https://www.edumgt.co.kr/sample.mp4
- CloudFront 배포: `EWR0TS02XHGPK` (`dd42oimf8aq6r.cloudfront.net`)
- S3 원본: `s3://www.edumgt.co.kr/sample.mp4`

## 현재 영상: 학생 학습 포털 개편 안내 (2026-11-15)

- 로컬 원본과 안내문: `output/lms-student-portal-guide-20261115.mp4`, `.md`, `.srt`
- 편집 원본: `output/portal-source/` — `chapters.json`(장면 제목·자막·내레이션), `record.py`(운영 사이트를 Playwright로 녹화), `render.py`(제목 카드·자막 바·gTTS 내레이션·ffmpeg 합성)
- 운영 `stu.edumgt.co.kr`을 테스트 계정 홍길동(`leens1`)으로, 관리자 장면은 `lms.edumgt.co.kr`을 `admin1111`로 촬영한다. 녹화 중 저장·제출은 하지 않는다.

### 다시 만드는 순서

1. `chapters.json`에서 바뀐 장면의 제목·자막·내레이션을 고치고(새 화면이면 장면 추가), `record.py`에 그 장면의 동작을 맞춘다. 내레이션을 바꾼 장면은 `audio/<장면>.mp3`를 지운다.
2. `python3 record.py <장면 id>…`로 바뀐 장면만 다시 녹화한다(인자를 생략하면 전체).
3. `python3 render.py`로 합성하고 몇 장면의 프레임을 뽑아 확인한다.
4. `aws s3 cp <mp4> s3://www.edumgt.co.kr/sample.mp4 --content-type video/mp4 --content-disposition inline` 후 배포 `EWR0TS02XHGPK`의 `/sample.mp4`를 무효화한다.
5. CloudFront URL의 HTTP 200, `video/mp4`, 구간 요청 206, 내려받은 파일의 SHA-256이 로컬과 같은지 확인한다.

`output/`은 Git에서 제외한다. 버킷의 웹사이트 원본은 공개 접근이며, 링크를 가진 사람이 영상을 볼 수 있다.

## 이전 영상: 상담부터 학부모 리포트까지 (2026-11-12)

- 로컬 원본과 안내문: `output/lms-workflow-tutorial-20261112.mp4`, `output/lms-workflow-guide-20261112.md`, `output/lms-workflow-tutorial-20261112.srt`, 편집 원본 `output/workflow-source/`
- 관리자·학생 운영 사이트를 2026-11-12에 촬영한 교육용 시연. 가상 학생 #1011의 상담, 채점, 진단, 반 배정, 숙제, 리포트 기록을 따라간다. 2026-11-15에 위 영상으로 교체되어 지금은 공개 주소에 없다. 다시 게시하려면 4~5번 순서로 올린다.
