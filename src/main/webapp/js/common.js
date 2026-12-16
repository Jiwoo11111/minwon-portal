/* 우리동네 민원창구 공통 스크립트 */
(function ($) {
    'use strict';

    /** 페이징 태그(ui:pagination jsFunction="fn_link_page")에서 호출 */
    window.fn_link_page = function (pageNo) {
        var f = document.getElementById('searchForm');
        f.pageIndex.value = pageNo;
        f.submit();
    };

    /** AJAX 요청에도 CSRF 토큰 자동 첨부 */
    $.ajaxSetup({
        beforeSend: function (xhr, settings) {
            if (settings.type && settings.type.toUpperCase() === 'POST') {
                xhr.setRequestHeader('X-CSRF-TOKEN', $('meta[name="csrf-token"]').attr('content'));
            }
        }
    });

    $(function () {
        // 처리 결과 메시지
        var msg = $('#flashMsg').data('msg');
        if (msg) { alert(msg); }

        // data-confirm 속성이 있는 폼은 제출 전 확인
        $(document).on('submit', 'form[data-confirm]', function (e) {
            if (!confirm($(this).data('confirm'))) { e.preventDefault(); }
        });

        // 첨부파일 개수/확장자 사전 체크 (최종 검증은 서버에서 다시 함)
        $(document).on('change', 'input[type=file][data-max]', function () {
            var max = parseInt($(this).data('max'), 10);
            var allow = String($(this).data('allow') || '').split(',');
            var files = this.files, i, ext;
            if (files.length > max) {
                alert('첨부파일은 최대 ' + max + '개까지 선택할 수 있습니다.');
                this.value = ''; return;
            }
            for (i = 0; i < files.length; i++) {
                ext = files[i].name.split('.').pop().toLowerCase();
                if (allow.indexOf(ext) < 0) {
                    alert('첨부할 수 없는 형식입니다: ' + files[i].name);
                    this.value = ''; return;
                }
                if (files[i].size > 10 * 1024 * 1024) {
                    alert('파일당 10MB 이하만 첨부할 수 있습니다: ' + files[i].name);
                    this.value = ''; return;
                }
            }
        });

        // 글자수 표시
        $('textarea[maxlength]').each(function () {
            var $t = $(this), $c = $('<div class="counter"></div>').insertAfter($t);
            var upd = function () { $c.text($t.val().length + ' / ' + $t.attr('maxlength') + '자'); };
            $t.on('input', upd); upd();
        });
    });
})(jQuery);
