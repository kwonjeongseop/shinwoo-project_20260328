/* ============================================================
   신우회 홈페이지 - 메인 JavaScript
   ============================================================ */

document.addEventListener('DOMContentLoaded', function () {

  /* ── 모바일 메뉴 ── */
  initMobileMenu();

  /* ── 헤더 스크롤 효과 ── */
  initHeaderScroll();

  /* ── 서브메뉴 접근성 ── */
  initDropdown();

  /* ── 페이지 진입 애니메이션 ── */
  initFadeIn();

  /* ── 플래시 메시지 자동 닫기 ── */
  initAlertAutoClose();

});

/* 모바일 메뉴 토글 */
function toggleMenu() {
  const nav = document.getElementById('mainNav');
  if (nav) nav.classList.toggle('open');
}

function initMobileMenu() {
  // 메뉴 외부 클릭 시 닫기
  document.addEventListener('click', function (e) {
    const nav = document.getElementById('mainNav');
    const btn = document.querySelector('.mobile-menu-btn');
    if (nav && nav.classList.contains('open')) {
      if (!nav.contains(e.target) && !btn.contains(e.target)) {
        nav.classList.remove('open');
      }
    }
  });
}

function initHeaderScroll() {
  const header = document.querySelector('.site-header');
  if (!header) return;
  window.addEventListener('scroll', function () {
    if (window.scrollY > 60) {
      header.classList.add('scrolled');
    } else {
      header.classList.remove('scrolled');
    }
  });
}

function initDropdown() {
  const items = document.querySelectorAll('.has-sub');
  items.forEach(function (item) {
    item.addEventListener('keydown', function (e) {
      if (e.key === 'Escape') {
        const sub = item.querySelector('.sub-menu');
        if (sub) sub.style.display = '';
      }
    });
  });
}

function initFadeIn() {
  const els = document.querySelectorAll('.hero-content, .hero-stats, .stat-card, .board-box, .quick-item');
  if (!('IntersectionObserver' in window)) return;

  const observer = new IntersectionObserver(function (entries) {
    entries.forEach(function (entry) {
      if (entry.isIntersecting) {
        entry.target.classList.add('visible');
        observer.unobserve(entry.target);
      }
    });
  }, { threshold: 0.15 });

  els.forEach(function (el, i) {
    el.style.opacity = '0';
    el.style.transform = 'translateY(20px)';
    el.style.transition = 'opacity .5s ease ' + (i * 0.07) + 's, transform .5s ease ' + (i * 0.07) + 's';
    observer.observe(el);
  });

  // 가시 클래스 CSS
  const style = document.createElement('style');
  style.textContent = '.visible { opacity: 1 !important; transform: none !important; }';
  document.head.appendChild(style);
}

function initAlertAutoClose() {
  const alerts = document.querySelectorAll('.alert');
  alerts.forEach(function (alert) {
    setTimeout(function () {
      alert.style.transition = 'opacity .5s';
      alert.style.opacity = '0';
      setTimeout(function () { alert.remove(); }, 500);
    }, 4000);
  });
}

/* 숫자 카운트업 애니메이션 */
function countUp(el, target, duration) {
  let start = 0;
  const step = target / (duration / 16);
  const timer = setInterval(function () {
    start = Math.min(start + step, target);
    el.textContent = Math.floor(start).toLocaleString();
    if (start >= target) clearInterval(timer);
  }, 16);
}

// 통계 숫자 애니메이션
document.querySelectorAll('.stat-number').forEach(function (el) {
  const raw = el.textContent.replace(/[^0-9]/g, '');
  const suffix = el.querySelector('span') ? el.querySelector('span').outerHTML : '';
  const num = parseInt(raw, 10);
  if (!isNaN(num) && num > 0) {
    el.innerHTML = '0' + suffix;
    setTimeout(function () { countUp(el, num, 1200); }, 300);
  }
});
