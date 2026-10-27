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

    /*
     * Fit the page to one screen (no page scrollbar):
     *  1. shrink flexible parts (rich-text editors, textareas) proportionally, down to a minimum height;
     *  2. if the content is still taller than the window, scroll inside the main card body instead of the
     *     page, so the top bar, menu and the card's buttons area stay in view.
     * Re-run on resize. Only applies to admin pages (those with #main-content).
     */
    var SHRINKABLE = '#main-content #editor-container, #main-content .w-e-text-container, #main-content .cke_contents, #main-content textarea';
    var MIN_HEIGHT = 140;

    function visible(el) {
        return el.offsetParent !== null && el.offsetHeight > 0;
    }

    function overflow() {
        return document.documentElement.scrollHeight - window.innerHeight;
    }

    function fitPage() {
        if (!document.getElementById('main-content')) return;

        // reset to the page's own sizes so the window can also grow back
        var parts = Array.prototype.filter.call(document.querySelectorAll(SHRINKABLE), visible);
        parts.forEach(function (el) {
            if (el.dataset.uiH === undefined) el.dataset.uiH = String(el.offsetHeight);
            el.style.height = el.dataset.uiH + 'px';
        });
        var body = document.querySelector('#main-content .box > .content-body');
        if (body) { body.style.maxHeight = ''; body.style.overflowY = ''; }
        var wrapper = document.querySelector('#main-content .wrapper');
        if (wrapper) { wrapper.style.maxHeight = ''; wrapper.style.overflowY = ''; }

        var over = overflow();
        if (over <= 0) return;

        // 1. shrink editors / textareas
        var room = parts.reduce(function (sum, el) { return sum + Math.max(0, Number(el.dataset.uiH) - MIN_HEIGHT); }, 0);
        if (room > 0) {
            var ratio = Math.min(1, over / room);
            parts.forEach(function (el) {
                var h = Number(el.dataset.uiH);
                var cut = Math.max(0, h - MIN_HEIGHT) * ratio;
                el.style.height = Math.floor(h - cut) + 'px';
            });
            over = overflow();
        }

        // 2. still too tall: scroll inside the card body
        if (over > 0 && body) {
            body.style.maxHeight = Math.max(160, body.offsetHeight - over) + 'px';
            body.style.overflowY = 'auto';
            over = overflow();
        }

        // 3. pages without a single card body (several cards, custom layouts): scroll the content area
        if (over > 0 && wrapper) {
            var footer = document.querySelector('.app-footer');
            var top = wrapper.getBoundingClientRect().top + window.scrollY;
            var maxH = Math.max(200, window.innerHeight - top - (footer ? footer.offsetHeight : 0));
            wrapper.style.maxHeight = maxH + 'px';
            wrapper.style.overflowY = 'auto';
            var rest = overflow(); // padding / page margins are not part of max-height
            if (rest > 0) wrapper.style.maxHeight = Math.max(200, maxH - rest) + 'px';
        }
    }

    var fitTimer = null;
    function scheduleFit(delay) {
        clearTimeout(fitTimer);
        fitTimer = setTimeout(fitPage, delay);
    }
    window.addEventListener('load', function () {
        scheduleFit(50);
        setTimeout(fitPage, 600); // editors (wangEditor/CKEditor) finish building after load
    });
    window.addEventListener('resize', function () { scheduleFit(150); });
    window.uiModernFitPage = fitPage; // for screens that change their content dynamically
})();
