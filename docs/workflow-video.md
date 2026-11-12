# 상담부터 학부모 리포트까지: 사용 안내 영상

- 재생: https://www.edumgt.co.kr/sample.mp4
- CloudFront 배포: `EWR0TS02XHGPK` (`dd42oimf8aq6r.cloudfront.net`)
- S3 원본: `s3://www.edumgt.co.kr/sample.mp4`
- 로컬 원본과 안내문: `output/lms-workflow-tutorial-20261112.mp4`, `output/lms-workflow-guide-20261112.md`, `output/lms-workflow-tutorial-20261112.srt`

영상은 관리자·학생 운영 사이트를 2026-11-12에 촬영한 교육용 시연이다. 상담 신청 입력과 미응시 레벨테스트 화면에서는 저장·응시를 실행하지 않는다. 이후에는 가상 학생 #1011의 저장된 상담, 채점, 진단, 반 배정, 숙제, 리포트 기록을 보여 준다. 단계별 입력과 출력, 영상 탐색 시각은 `output/lms-workflow-guide-20261112.md`에 있다.

`output/`은 Git에서 제외한다. 영상을 교체할 때 S3의 `sample.mp4`에 `Content-Type: video/mp4`, `Content-Disposition: inline`으로 업로드하고 배포 `EWR0TS02XHGPK`의 `/sample.mp4`를 무효화한 뒤 CloudFront URL의 HTTP 200, 콘텐츠 형식, 파일 크기, 재생을 확인한다. 현재 버킷의 웹사이트 원본은 공개 접근이며, 링크를 가진 사람이 영상을 볼 수 있다.
