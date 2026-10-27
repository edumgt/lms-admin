/*
 * AI LMS - gives legacy JSP buttons a consistent role from their label, because the btn-* classes
 * are used inconsistently across screens (목록 is btn-primary on one page and btn-gray on another).
 * Sets data-ui="primary|secondary|danger"; ui-modern.css styles those (Tailwind tone & manner).
 */
(function () {
    var ROLES = [
        { role: 'danger', words: ['삭제', '취소처리', '탈퇴', '초기화(삭제)'] },
        // primary before secondary so compound labels such as "취소저장" count as a save
        { role: 'primary', words: ['저장', '등록', '수정', '신규', '확인', '검색', '추가', 'add', '적용', '발송', '업로드', '완료', '생성', '대행'] },
        { role: 'secondary', words: ['목록', '취소', '닫기', 'close', '이전', '뒤로', '초기화', '주소찾기', '복사', '미리보기', '다운로드', '엑셀', 'excel'] }
    ];

    function labelOf(el) {
        var text = el.tagName === 'INPUT' ? el.value : el.textContent;
        return (text || '').replace(/\s+/g, '').toLowerCase();
    }

    function roleOf(label) {
        if (!label) return null;
        for (var i = 0; i < ROLES.length; i++) {
            for (var j = 0; j < ROLES[i].words.length; j++) {
                if (label.indexOf(ROLES[i].words[j]) !== -1) return ROLES[i].role;
            }
        }
        return null;
    }

    function tag(root) {
        var buttons = (root || document).querySelectorAll('.btn, #main-content input[type="button"]:not([class]), #main-content input[type="submit"]:not([class])');
        for (var i = 0; i < buttons.length; i++) {
            var role = roleOf(labelOf(buttons[i]));
            if (role) buttons[i].setAttribute('data-ui', role);
        }
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', function () { tag(); });
    } else {
        tag();
    }
    window.uiModernTagButtons = tag; // for screens that inject buttons later
})();
