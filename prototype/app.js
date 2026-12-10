/* ============================================================
   واصل الآن — Arriving Now
   Interactive unified prototype (merchant + courier)
   ============================================================ */

const $ = (s, r = document) => r.querySelector(s);
const $$ = (s, r = document) => Array.from(r.querySelectorAll(s));

const app = $('#app');
const panel = $('#sidePanel');
const statusbar = $('#statusbar');
const phone = $('#phone');
const toastEl = $('#toast');
const sheetLayer = $('#sheetLayer');
const sheet = $('#sheet');

/* ---------------- icons ---------------- */
const PATHS = {
  store:'<path d="M4.5 10.3 3.6 8.5V5h16.8v3.5l-.9 1.8V20H4.5v-9.7Z"/><path d="M3.6 8.5h16.8M8.5 20v-6h7v6"/><path d="M4.5 12.5h15"/>',
  scooter:'<circle cx="5.8" cy="17.5" r="3"/><circle cx="18.2" cy="17.5" r="3"/><path d="M8.8 17.5h6.4l-2.2-9h-3.1M15.2 8.5h2.6l2.6 7M5.8 9.5h3.2"/>',
  bell:'<path d="M18 8.6a6 6 0 1 0-12 0c0 6-2.5 7.2-2.5 7.2h17S18 14.6 18 8.6Z"/><path d="M10.2 19a2 2 0 0 0 3.6 0"/>',
  back:'<path d="M14 5.5 7.5 12l6.5 6.5"/>',
  chev:'<path d="m9.5 5.5 6.5 6.5-6.5 6.5"/>',
  home:'<path d="M4 10.6 12 4l8 6.6V20H4v-9.4Z"/><path d="M9.5 20v-5.5h5V20"/>',
  list:'<path d="M4 6.5h16M4 12h16M4 17.5h10"/>',
  chart:'<path d="M4 19.5V10m5 9.5V5m5 14.5v-6m5 6V8"/>',
  user:'<circle cx="12" cy="8" r="3.6"/><path d="M4.8 20c.9-4 3.6-5.8 7.2-5.8S18.3 16 19.2 20"/>',
  settings:'<circle cx="12" cy="12" r="3"/><path d="M12 2.8v2.4M12 18.8v2.4M4.6 7l2 1.2M17.4 15.8l2 1.2M4.6 17l2-1.2M17.4 8.2l2-1.2"/>',
  menu:'<path d="M5 6h14M5 12h14M5 18h14"/>',
  tag:'<path d="M11 3.5H4.5V10l9 9a2 2 0 0 0 2.8 0l3.7-3.7a2 2 0 0 0 0-2.8l-9-9Z"/><circle cx="8" cy="7" r="1.2"/>',
  wallet:'<rect x="3" y="6" width="18" height="13" rx="3"/><path d="M3.5 10h17M16 14.5h2"/>',
  doc:'<path d="M6 3.5h8l4 4V20H6V3.5Z"/><path d="M14 3.5v4h4M9 12h6M9 16h6"/>',
  logout:'<path d="M10 3.5H5.5v17H10M14 8l4 4-4 4M18 12H9"/>',
  phone:'<path d="M6.6 3.6h2.6l1.5 4-2 1.4a12.4 12.4 0 0 0 6.3 6.3l1.4-2 4 1.5v2.6c0 1.2-1 2.1-2.2 2A17 17 0 0 1 4.6 5.8c-.1-1.2.8-2.2 2-2.2Z"/>',
  chat:'<path d="M20 12c0 4-3.6 7-8 7-1 0-2-.2-2.9-.6L5 20l1.2-3.3A6.6 6.6 0 0 1 4 12c0-3.9 3.6-7 8-7s8 3.1 8 7Z"/>',
  pin:'<path d="M12 21s7-6.4 7-11.2A7 7 0 1 0 5 9.8C5 14.6 12 21 12 21Z"/><circle cx="12" cy="9.8" r="2.5"/>',
  check:'<path d="m4.5 12.5 5 5 10-11"/>',
  close:'<path d="M6 6l12 12M18 6 6 18"/>',
  plus:'<path d="M12 5v14M5 12h14"/>',
  search:'<circle cx="10.5" cy="10.5" r="6.5"/><path d="m15.5 15.5 4.5 4.5"/>',
  clock:'<circle cx="12" cy="12" r="9"/><path d="M12 7v5.5l3.5 2"/>',
  star:'<path d="m12 3 2.7 5.6 6.1.9-4.4 4.3 1 6.2-5.4-2.9-5.4 2.9 1-6.2L3.2 9.5l6.1-.9L12 3Z"/>',
  shield:'<path d="M12 2.5 20 5.7v4.6c0 4.4-3.2 7.3-8 9.2-4.8-1.9-8-4.8-8-9.2V5.7l8-3.2Z"/><path d="m8.5 12 2.3 2.3 4.7-5"/>',
  help:'<circle cx="12" cy="12" r="9"/><path d="M9.6 9.2a2.6 2.6 0 1 1 4.3 2c-1.1.9-1.9 1.4-1.9 2.8M12 17h.01"/>',
  edit:'<path d="M4 20h4l10-10-4-4L4 16v4Z"/><path d="m13.5 6.5 4 4"/>',
  trash:'<path d="M4.5 7h15M9.5 7V4.5h5V7M6.5 7l.8 13h9.4l.8-13M10 10.5v6M14 10.5v6"/>',
  camera:'<path d="M4 8h3l1.5-2h7L17 8h3v11H4V8Z"/><circle cx="12" cy="13" r="3.4"/>',
  calendar:'<rect x="3.5" y="5.5" width="17" height="15" rx="2.5"/><path d="M3.5 10h17M8 3.5v4M16 3.5v4"/>',
  trend:'<path d="M3.5 17 9 11.5l3.5 3.5 7-7"/><path d="M15 8h4.5v4.5"/>',
  package:'<path d="m12 3 8 4.5v9L12 21l-8-4.5v-9L12 3Z"/><path d="M4 7.5 12 12l8-4.5M12 12v9"/>',
  cash:'<rect x="2.5" y="6" width="19" height="12" rx="2.5"/><circle cx="12" cy="12" r="2.6"/><path d="M6 9.5h.01M18 14.5h.01"/>',
  card:'<rect x="2.5" y="5" width="19" height="14" rx="3"/><path d="M2.5 10h19M6 15h4"/>',
  headset:'<path d="M4 13v-1a8 8 0 0 1 16 0v1"/><rect x="2.8" y="13" width="3.6" height="6" rx="1.6"/><rect x="17.6" y="13" width="3.6" height="6" rx="1.6"/><path d="M19.4 19c-.8 1.4-2.6 2-5 2h-1.5"/>',
  more:'<circle cx="5" cy="12" r="1.3"/><circle cx="12" cy="12" r="1.3"/><circle cx="19" cy="12" r="1.3"/>',
  lock:'<rect x="5" y="10.5" width="14" height="10" rx="2.5"/><path d="M8 10.5V8a4 4 0 0 1 8 0v2.5"/>',
  spark:'<path d="m12 3 1.7 5.3L19 10l-5.3 1.7L12 17l-1.7-5.3L5 10l5.3-1.7L12 3Z"/><path d="m19 16 .7 2.3L22 19l-2.3.7L19 22l-.7-2.3L16 19l2.3-.7L19 16Z"/>',
  globe:'<circle cx="12" cy="12" r="9"/><path d="M3 12h18M12 3c2.5 2.5 3.6 5.6 3.6 9S14.5 18.5 12 21c-2.5-2.5-3.6-5.6-3.6-9S9.5 5.5 12 3Z"/>',
  truck:'<path d="M3 6.5h11v10H3v-10ZM14 10h3.5l3 3.5v3H14v-10Z"/><circle cx="7" cy="17.5" r="2"/><circle cx="17.5" cy="17.5" r="2"/>',
  gift:'<rect x="3" y="9" width="18" height="11" rx="2"/><path d="M3 13h18M12 9v11M12 9C9.5 9 8 8 8 6.5S9.8 4.5 11 5.5c.8.7 1 3.5 1 3.5ZM12 9c2.5 0 4-1 4-2.5S14.2 4.5 13 5.5c-.8.7-1 3.5-1 3.5Z"/>',
  info:'<circle cx="12" cy="12" r="9"/><path d="M12 11v5M12 8h.01"/>',
  refresh:'<path d="M20 7v4h-4M4 17v-4h4"/><path d="M19 11a7 7 0 0 0-12.5-3L4 11M5 13a7 7 0 0 0 12.5 3L20 13"/>',
  nav:'<path d="m4 10.5 16-6.5-6.5 16-2.2-7.3L4 10.5Z"/>',
  scan:'<path d="M4 9V5.5A1.5 1.5 0 0 1 5.5 4H9M15 4h3.5A1.5 1.5 0 0 1 20 5.5V9M20 15v3.5a1.5 1.5 0 0 1-1.5 1.5H15M9 20H5.5A1.5 1.5 0 0 1 4 18.5V15M4 12h16"/>',
  eye:'<path d="M2.5 12S6 6 12 6s9.5 6 9.5 6-3.5 6-9.5 6-9.5-6-9.5-6Z"/><circle cx="12" cy="12" r="2.7"/>',
  copy:'<rect x="8" y="8" width="12" height="12" rx="2"/><path d="M16 8V6a2 2 0 0 0-2-2H6a2 2 0 0 0-2 2v8a2 2 0 0 0 2 2h2"/>'
};
function ic(n, s = 22, extra = '') {
  return `<svg width="${s}" height="${s}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" ${extra} aria-hidden="true">${PATHS[n] || ''}</svg>`;
}
function esc(v) {
  return String(v ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}
const fmt = n => String(n).replace(/\B(?=(\d{3})+(?!\d))/g, ',');
const ROLE_LABEL = { merchant: 'صاحب متجر أو مطعم', courier: 'مندوب توصيل' };

/* ---------------- state ---------------- */
let S = {};
function seedDemo() {
  S = {
    role: null,
    phone: '',
    code: '',
    step: 0,
    mTab: 'all',
    cTab: 'all',
    reportPeriod: 'week',
    earnPeriod: 'week',
    walletBalance: 4820,
    courierOnline: true,
    activeStage: 0,
    activeAccepted: false,
    newOrderSeq: 1046,
    faqOpen: 0,
    orders: [
      { id: '1042', age: 'الآن', title: 'برجر مزدوج + بطاطس', customer: 'محمد العتيبي', items: 3, total: 84, dist: '2.4 كم', status: 'new', address: 'حي النرجس، مبنى 14، الدور 2', phone: '05 4123 7788', note: 'بدون بصل · صوص إضافي', courier: 'عبدالله السالم' },
      { id: '1041', age: '4 د', title: 'شاورما دجاج × 2', customer: 'سارة الحربي', items: 2, total: 46, dist: '1.8 كم', status: 'preparing', address: 'شارع الأمير سلطان، عمارة 7', phone: '05 5334 1190', note: 'توصيل قبل المغرب', courier: 'عبدالله السالم' },
      { id: '1038', age: '18 د', title: 'بيتزا خضار + عصير', customer: 'فهد القحطاني', items: 4, total: 112, dist: '3.1 كم', status: 'done', address: 'حي الروضة، شارع 9', phone: '05 2771 4402', note: '', courier: 'ماجد الحربي' },
      { id: '1037', age: '32 د', title: 'وجبة مشاوي مشكلة', customer: 'نورة العتيبي', items: 5, total: 138, dist: '2.7 كم', status: 'done', address: 'حي الملقا، مبنى 22', phone: '05 4880 3316', note: '', courier: 'عبدالله السالم' }
    ],
    menu: [
      { id: 'm1', name: 'برجر مزدوج', price: 42, cat: 'وجبات رئيسية', available: true, desc: 'لحم مزدوج، جبن، خضار وصوص خاص' },
      { id: 'm2', name: 'شاورما دجاج', price: 23, cat: 'وجبات رئيسية', available: true, desc: 'خبز عربي، دجاج متبل، ثوم' },
      { id: 'm3', name: 'بيتزا خضار', price: 56, cat: 'بيتزا', available: true, desc: 'بastern جبنة موتزاريلا وخضار طازج' },
      { id: 'm4', name: 'عصير مانجو', price: 12, cat: 'مشروبات', available: false, desc: 'كوب 300 مل، بدون سكر مضاف' }
    ],
    offers: [
      { id: 'o1', title: 'خصم 20% على الطلبات فوق 100 ر.س', desc: 'ساري حتى نهاية الشهر', active: true, tag: 'خصم' },
      { id: 'o2', title: 'توصيل مجاني للطلبات فوق 80 ر.س', desc: 'كل الأيام من 11 صباحًا حتى 11 مساءً', active: true, tag: 'توصيل' },
      { id: 'o3', title: 'عرض نهاية الأسبوع', desc: 'انتهى في 12 من الشهر', active: false, tag: 'منتهي' }
    ],
    offersList: [
      { id: '1043', from: 'مطعم النخيل', to: 'حي الصناعة', fee: 18, dist: '2.1 كم', time: '12 دقيقة', items: 'سلطات ومشروبات' },
      { id: '1044', from: 'مركز المدينة', to: 'حي النرجس', fee: 26, dist: '3.4 كم', time: '20 دقيقة', items: 'طلب سوبر ماركت' },
      { id: '1045', from: 'مطعم البيت الشامي', to: 'حي الروضة', fee: 15, dist: '1.6 كم', time: '9 دقائق', items: 'كباب مشوي' }
    ],
    notifs: [
      { id: 'n1', title: 'طلب جديد #1042', text: 'لديك طلب جديد بانتظار تأكيدك من مطعم البيت الشامي.', time: 'الآن', type: 'new', read: false },
      { id: 'n2', title: 'المندوب في الطريق', text: 'عبدالله السالم استلم الطلب #1041 وهو في طريقه إليك.', time: 'قبل 6 د', type: 'onway', read: false },
      { id: 'n3', title: 'تم التسليم', text: 'تم تسليم الطلب #1038 بنجاح.', time: 'قبل 18 د', type: 'done', read: true },
      { id: 'n4', title: 'تحديث التطبيق', text: 'أضفنا عروضًا جديدة لتتابعها من شاشة العروض.', time: 'أمس', type: 'info', read: true }
    ],
    docs: [
      { id: 'd1', name: 'الهوية الوطنية', status: 'done', hint: 'تم التحقق منها' },
      { id: 'd2', name: 'رخصة القيادة', status: 'done', hint: 'تم التحقق منها' },
      { id: 'd3', name: 'صورة المركبة', status: 'done', hint: 'تم التحقق منها' },
      { id: 'd4', name: 'شهادة الخبرة', status: 'pending', hint: 'بانتظار المراجعة' }
    ],
    txns: [
      { id: 't1', title: 'طلب #1038', date: 'اليوم، 12:40', amount: 112, type: 'in' },
      { id: 't2', title: 'طلب #1037', date: 'اليوم، 12:12', amount: 138, type: 'in' },
      { id: 't3', title: 'سحب إلى الحساب البنكي', date: 'أمس، 18:05', amount: -800, type: 'out' },
      { id: 't4', title: 'طلب #1032', date: 'أمس، 14:22', amount: 96, type: 'in' }
    ],
    earnTxns: [
      { id: 'e1', title: 'توصيل #1042', date: 'اليوم', amount: 18 },
      { id: 'e2', title: 'توصيل #1041', date: 'اليوم', amount: 15 },
      { id: 'e3', title: 'مكافأة اليوم', date: 'اليوم', amount: 10 },
      { id: 'e4', title: 'توصيل #1038', date: 'أمس', amount: 22 }
    ]
  };
}
seedDemo();

/* ---------------- screen map ---------------- */
const SCREEN_MAP = [
  { title: 'البداية', items: [
    ['الشاشة الافتتاحية', '/splash'], ['نصوص الاستقبال', '/onboarding'],
    ['اختيار نوع الحساب', '/role'], ['تسجيل الدخول', '/login'], ['رمز التحقق', '/otp']
  ]},
  { title: 'صاحب متجر أو مطعم', items: [
    ['الرئيسية', '/merchant/home'], ['الطلبات', '/merchant/orders'],
    ['تفاصيل الطلب #1042', '/merchant/order/1042'], ['تتبع الطلب', '/merchant/track/1041'],
    ['القائمة', '/merchant/menu'], ['إضافة صنف', '/merchant/menu/new'],
    ['العروض', '/merchant/offers'], ['المحفظة', '/merchant/wallet'],
    ['التقارير', '/merchant/reports'], ['الحساب', '/merchant/account'],
    ['إعدادات المتجر', '/merchant/store'], ['الإشعارات', '/merchant/notifications'],
    ['الدعم والمساعدة', '/merchant/support']
  ]},
  { title: 'مندوب توصيل', items: [
    ['الرئيسية', '/courier/home'], ['عروض التوصيل', '/courier/available'],
    ['التوصيل النشط', '/courier/active'], ['الأرباح', '/courier/earnings'],
    ['الحساب', '/courier/account'], ['الوثائق', '/courier/documents'],
    ['الإشعارات', '/courier/notifications'], ['الدعم والمساعدة', '/courier/support']
  ]},
  { title: 'النظام', items: [['دليل الهوية البصرية', '/styleguide']] }
];

function renderPanel(route) {
  panel.innerHTML = `
    <h2>خريطة الشاشات</h2>
    <p class="sub">نموذج واحد يجمع تطبيقَي «توصيل ون» في تجربة موحّدة. اختر أي شاشة للانتقال إليها مباشرة.</p>
    ${SCREEN_MAP.map(g => `
      <div class="map-group">
        <div class="g-title">${g.title}</div>
        ${g.items.map(([label, r]) => `<button class="map-link ${route === r || (r !== '/' && route.startsWith(r + '/')) ? 'on' : ''}" data-route="${r}"><span>${label}</span><span class="route">${r.replace('#/', '')}</span></button>`).join('')}
      </div>`).join('')}
    <div class="side-foot">
      <div class="row" style="justify-content:space-between"><b>واصل الآن</b><span class="blue">Arriving Now</span></div>
      <div class="mt8">طلباتك من مكان واحد. · النسخة التجريبية التفاعلية</div>
      <button class="btn btn-ghost btn-sm btn-block mt12" data-action="reset-demo">${ic('refresh', 15)} إعادة تعيين العرض</button>
    </div>`;
}

/* ---------------- routing ---------------- */
function go(route) { location.hash = '#' + route; }
function currentRoute() { return (location.hash || '#/splash').slice(1) || '/splash'; }

function render() {
  const route = currentRoute();
  closeSheet();
  let html = '';
  if (route === '/splash') html = splashView();
  else if (route === '/onboarding') html = onboardingView();
  else if (route === '/role') html = roleView();
  else if (route === '/login') html = loginView();
  else if (route === '/otp') html = otpView();
  else if (route.startsWith('/merchant/')) html = merchantView(route);
  else if (route.startsWith('/courier/')) html = courierView(route);
  else if (route === '/styleguide') html = styleGuideView();
  else html = splashView();

  app.innerHTML = html;
  const scroll = $('.scroll', app);
  if (scroll) scroll.scrollTop = 0;

  const blueTop = route === '/splash' || route === '/courier/home' || route === '/courier/active';
  statusbar.classList.toggle('light', blueTop);
  phone.style.background = blueTop ? 'var(--blue)' : 'var(--mist)';
  renderPanel(route);
}
window.addEventListener('hashchange', render);

/* ---------------- shared pieces ---------------- */
const LOGO = 'assets/arriving_now_logo.png';
function brandHeader() {
  return `<div class="brand-header">
    <div class="brand-lockup">
      <div><div class="ar">واصل الآن</div><div class="en ltr">ARRIVING NOW</div></div>
      <div class="brand-mark"><img src="${LOGO}" alt="شعار واصل الآن"></div>
    </div>
    <button class="help-pill" data-action="support">مساعدة</button>
  </div>`;
}
function topbar(title, sub, opts = {}) {
  return `<div class="topbar">
    ${opts.noBack ? '<span style="width:40px"></span>' : `<button class="back" data-action="${opts.back || 'back'}" aria-label="رجوع">${ic('back', 19)}</button>`}
    <div class="title-wrap"><b>${title}</b><span>${sub || ''}</span></div>
    <div class="end">
      ${opts.bell ? `<button class="icon-btn" data-action="notifications" aria-label="الإشعارات">${ic('bell', 19)}<span class="notif-dot"></span></button>` : ''}
      ${opts.more ? `<button class="icon-btn" data-action="more-menu" aria-label="المزيد">${ic('more', 19)}</button>` : ''}
    </div>
  </div>`;
}
function nav(role, active) {
  const items = role === 'merchant' ? [
    ['home', 'الرئيسية', '/merchant/home'],
    ['list', 'الطلبات', '/merchant/orders'],
    ['chart', 'التقارير', '/merchant/reports'],
    ['user', 'الحساب', '/merchant/account']
  ] : [
    ['home', 'الرئيسية', '/courier/home'],
    ['tag', 'العروض', '/courier/available'],
    ['scooter', 'التوصيل', '/courier/active'],
    ['wallet', 'الأرباح', '/courier/earnings'],
    ['user', 'الحساب', '/courier/account']
  ];
  return `<nav class="bottom-nav">${items.map(([i, label, r]) => `
    <button class="nav-item ${active === r ? 'on' : ''}" data-route="${r}">${ic(i, 21)}<span>${label}</span></button>`).join('')}</nav>`;
}
function statusChip(s) {
  const map = {
    new: ['chip-new', 'جديد'], preparing: ['chip-preparing', 'قيد التجهيز'],
    onway: ['chip-onway', 'في الطريق'], done: ['chip-done', 'تم التسليم']
  };
  const [c, t] = map[s] || map.new;
  return `<span class="chip ${c}"><span class="dot"></span>${t}</span>`;
}
function itemIcon(s) {
  return `<span class="li-icon ${s === 'new' || s === 'danger' ? 'red' : s === 'done' || s === 'green' ? 'green' : s === 'amber' ? 'amber' : ''}">${ic({ new: 'bell', done: 'check', onway: 'scooter', preparing: 'clock', info: 'info', green: 'check', amber: 'tag', danger: 'help' }[s] || 'info', 19)}</span>`;
}
function timeline(states) {
  return `<div class="timeline">${states.map(([label, state], i) => `
    <div class="tl ${state}"><div class="b">${state === 'done' ? '✓' : state === 'now' ? '●' : i + 1}</div>${label}</div>`).join('')}</div>`;
}
function mapSVG(kind = 'courier') {
  const w = kind === 'cust' ? 386 : 430, h = kind === 'cust' ? 196 : 262;
  const path = kind === 'cust' ? 'M120 160 C 150 120, 220 120, 258 66' : 'M150 210 C 170 150, 250 150, 275 96';
  return `<svg viewBox="0 0 ${w} ${h}" preserveAspectRatio="none">
    <rect width="${w}" height="${h}" fill="#eef2f8"/>
    <g stroke="#e2e8f2" stroke-width="9"><path d="M-10 60h${w + 20}M-10 190h${w + 20}M120 -10v${h + 20}M300 -10v${h + 20}"/></g>
    <g stroke="#f7f9fc" stroke-width="2"><path d="M-10 60h${w + 20}M-10 190h${w + 20}M120 -10v${h + 20}M300 -10v${h + 20}"/></g>
    <rect x="0" y="70" width="110" height="110" fill="#e6ecf6"/><rect x="130" y="70" width="160" height="110" fill="#e6ecf6"/><rect x="310" y="200" width="120" height="62" fill="#e6ecf6"/>
    <path d="${path}" stroke="#3D5AFE" stroke-width="5" fill="none" stroke-linecap="round"/>
    <path d="${path}" stroke="#ffffff" stroke-width="2" fill="none" stroke-dasharray="8 10" opacity=".9"/>
    <circle cx="${kind === 'cust' ? 120 : 150}" cy="${kind === 'cust' ? 160 : 210}" r="11" fill="#3D5AFE" stroke="#fff" stroke-width="4"/>
    <circle cx="${kind === 'cust' ? 258 : 275}" cy="${kind === 'cust' ? 66 : 96}" r="12" fill="#D8273F" stroke="#fff" stroke-width="4"/>
    <circle cx="${kind === 'cust' ? 190 : 212}" cy="${kind === 'cust' ? 116 : 150}" r="17" fill="#3D5AFE" opacity=".16"/>
    <circle cx="${kind === 'cust' ? 190 : 212}" cy="${kind === 'cust' ? 116 : 150}" r="9" fill="#3D5AFE" stroke="#fff" stroke-width="3"/>
  </svg>`;
}

/* ---------------- intro screens ---------------- */
function splashView() {
  return `<div class="screen splash">
    <div class="splash-mark"><img src="${LOGO}" alt="شعار واصل الآن"></div>
    <div class="splash-ar">واصل الآن</div>
    <div class="splash-en ltr">Arriving Now</div>
    <div class="splash-promise">طلباتك من مكان واحد.</div>
    <div class="splash-loader"><i></i></div>
    <button class="btn btn-link mt20" data-action="splash-next" style="color:#fff">تخطي العرض</button>
  </div>`;
}
const ONBOARD = [
  { eyebrow: 'من أول طلب… حتى باب العميل', title: 'متجرك ومطعمك أقرب لعملائك', text: 'اعرض نشاطك واستقبل طلبات عملائك وتابعها من مكان واحد.', art: 'store', cta: 'التالي' },
  { eyebrow: 'كل طلب له طريق', title: 'لكل طلب طريق واضح', text: 'تابع حالة الطلب، وتواصل مع المندوب حتى يكتمل التوصيل.', art: 'route', cta: 'التالي' },
  { eyebrow: 'اختر دورك، وواصل طريقك', title: 'اختر دورك وابدأ الآن', text: 'سجّل بصفتك صاحب متجر أو مطعم، أو انضم كمندوب توصيل.', art: 'roles', cta: 'اختيار نوع الحساب', secondary: true }
];
function onboardArt(kind) {
  if (kind === 'store') return `<svg viewBox="0 0 320 220" fill="none">
    <rect x="70" y="60" width="180" height="130" rx="14" fill="#fff" stroke="#c9d2ff" stroke-width="2"/>
    <path d="M62 60h196l-14-34H76L62 60Z" fill="#3D5AFE"/><path d="M86 26 92 60M134 26l4 34M186 26l-4 34M234 26l-6 34" stroke="#fff" stroke-width="3" opacity=".7"/>
    <rect x="95" y="92" width="130" height="98" rx="9" fill="#EEF1FF"/>
    <path d="M110 118h100M110 138h76M110 158h88" stroke="#3D5AFE" stroke-width="7" stroke-linecap="round" opacity=".55"/>
    <circle cx="250" cy="52" r="26" fill="#3046D4"/><path d="m240 52 7 7 14-15" stroke="#fff" stroke-width="4" stroke-linecap="round" stroke-linejoin="round"/>
    <circle cx="60" cy="170" r="19" fill="#fff" stroke="#c9d2ff" stroke-width="2"/><path d="M52 170h16M60 162v16" stroke="#3D5AFE" stroke-width="3" stroke-linecap="round"/>
  </svg>`;
  if (kind === 'route') return `<svg viewBox="0 0 320 220" fill="none">
    <rect x="24" y="24" width="272" height="172" rx="18" fill="#fff" stroke="#c9d2ff" stroke-width="2"/>
    <g stroke="#e6ebf6" stroke-width="8"><path d="M24 90h272M24 150h272M120 24v172M220 24v172"/></g>
    <path d="M80 164 C 100 110, 190 120, 232 62" stroke="#3D5AFE" stroke-width="7" stroke-linecap="round" fill="none"/>
    <path d="M80 164 C 100 110, 190 120, 232 62" stroke="#fff" stroke-width="2.5" stroke-dasharray="9 11" fill="none"/>
    <circle cx="80" cy="164" r="14" fill="#3D5AFE" stroke="#fff" stroke-width="4"/>
    <circle cx="232" cy="62" r="15" fill="#D8273F" stroke="#fff" stroke-width="4"/>
    <circle cx="156" cy="118" r="21" fill="#3D5AFE" opacity=".16"/><circle cx="156" cy="118" r="11" fill="#3D5AFE" stroke="#fff" stroke-width="3"/>
  </svg>`;
  return `<svg viewBox="0 0 320 220" fill="none">
    <rect x="26" y="42" width="268" height="62" rx="16" fill="#fff" stroke="#3D5AFE" stroke-width="2"/>
    <rect x="42" y="57" width="34" height="34" rx="10" fill="#EEF1FF"/>${ic('store', 22).replace('<svg', '<g transform="translate(48,63)"').replace('</svg>', '</g>')}
    <path d="M96 66h150M96 84h110" stroke="#c9d2ff" stroke-width="8" stroke-linecap="round"/>
    <rect x="26" y="120" width="268" height="62" rx="16" fill="#fff" stroke="#E5E9F2" stroke-width="2"/>
    <rect x="42" y="135" width="34" height="34" rx="10" fill="#F6F8FC"/>
    <path d="M96 144h150M96 162h120" stroke="#e5e9f2" stroke-width="8" stroke-linecap="round"/>
    <circle cx="276" cy="73" r="13" fill="#3D5AFE"/><path d="m270 73 4 4 8-9" stroke="#fff" stroke-width="3" stroke-linecap="round"/>
  </svg>`;
}
function onboardingView() {
  const s = ONBOARD[S.step];
  return `<div class="screen screen-white">
    ${brandHeader()}
    <div class="progress"><i style="width:${((S.step + 1) / 3) * 100}%"></i></div>
    <div class="scroll pad">
      <div class="eyebrow mt20"><span class="red-dot"></span>${s.eyebrow}</div>
      <h1 class="h1 mt12" style="font-size:27px">${s.title}</h1>
      <p class="desc mt12">${s.text}</p>
      <div class="illus">${onboardArt(s.art)}</div>
      <div class="dots">${ONBOARD.map((_, i) => `<i class="${i === S.step ? 'on' : ''}"></i>`).join('')}</div>
    </div>
    <div style="padding:10px 22px 22px;background:#fff;flex:none">
      <button class="btn btn-primary btn-lg btn-block" data-action="${s.secondary ? 'onboard-role' : 'onboard-next'}">${s.cta} <span class="arrow">←</span></button>
      <div class="row-between mt12">
        ${S.step > 0 ? `<button class="btn-link" data-action="onboard-prev">السابق</button>` : '<span></span>'}
        <button class="btn-link" data-action="onboard-skip">تخطي</button>
      </div>
      ${s.secondary ? `<p class="small center mt8">لدي حساب؟ <button class="btn-link" data-action="onboard-login" style="font-size:12px">تسجيل الدخول</button></p>` : ''}
    </div>
  </div>`;
}
function roleView() {
  const card = (key, icon, title, text) => `
    <div class="role-card ${S.role === key ? 'selected' : ''}" data-action="select-role" data-role="${key}" role="button" tabindex="0">
      <div class="role-icon">${ic(icon, 30)}</div>
      <div class="role-body"><b>${title}</b><span>${text}</span></div>
      <div class="role-check">${ic('check', 15)}</div>
    </div>`;
  return `<div class="screen screen-white">
    ${brandHeader()}
    <div class="progress"><i style="width:70%"></i></div>
    <div class="scroll pad">
      <div class="eyebrow mt20"><span class="red-dot"></span>ابدأ رحلتك مع واصل الآن</div>
      <h1 class="h1 mt12" style="font-size:27px">كيف تريد استخدام التطبيق؟</h1>
      <p class="desc mt8">اختر نوع حسابك لنجهّز لك التجربة المناسبة.</p>
      <div class="col mt20">
        ${card('merchant', 'store', 'صاحب متجر أو مطعم', 'استقبل الطلبات وأدر نشاطك من مكان واحد.')}
        ${card('courier', 'scooter', 'مندوب توصيل', 'تابع الطلبات واستلم فرص التوصيل بسهولة.')}
      </div>
    </div>
    <div style="padding:10px 22px 20px;background:#fff;flex:none">
      <button class="btn btn-primary btn-lg btn-block" data-action="role-continue" ${S.role ? '' : 'disabled'}>متابعة <span class="arrow">←</span></button>
      <p class="small center mt8">يمكنك اختيار الدور المناسب لك ومتابعة التسجيل بخطوات بسيطة.</p>
    </div>
  </div>`;
}
function loginView() {
  const icon = S.role === 'courier' ? 'scooter' : 'store';
  return `<div class="screen screen-white">
    ${brandHeader()}
    <div class="progress"><i style="width:100%"></i></div>
    <div class="scroll pad">
      <div class="eyebrow mt20"><span class="red-dot"></span>أهلاً بعودتك</div>
      <h1 class="h1 mt12" style="font-size:29px">سجّل دخولك وواصل</h1>
      <p class="desc mt8">أدخل رقم جوالك لنرسل لك رمز تحقق آمن.</p>
      <div class="row mt20" style="justify-content:flex-start">
        <button class="btn btn-soft btn-sm" data-action="change-role">${ic(icon, 16)} <span>${ROLE_LABEL[S.role] || 'اختر الدور'}</span> · تغيير</button>
      </div>
      <div class="row" style="justify-content:flex-start;margin-top:14px">
        <div class="brand-mark" style="width:92px;height:92px;border-radius:26px"><img src="${LOGO}" alt=""></div>
      </div>
      <div class="field mt20">
        <label>رقم الجوال</label>
        <div class="input-wrap" id="phoneWrap">
          <span class="ltr" style="color:#9aa4b7">${ic('phone', 19)}</span>
          <input id="phoneInput" type="tel" inputmode="numeric" placeholder="05X XXX XXXX" value="${esc(S.phone)}" maxlength="14" aria-label="رقم الجوال">
          <span class="cc">${ic('globe', 15)}<select id="countryCode" aria-label="رمز الدولة" style="border:0;background:transparent;outline:0;font-weight:700;color:var(--muted);font-size:12.5px"><option value="+967">+967 🇾🇪</option><option value="+966">+966 🇸🇦</option><option value="+971">+971 🇦🇪</option><option value="+20">+20 🇪🇬</option></select></span>
        </div>
        <p class="field-hint" id="phoneErr">تحقق من رقم الجوال ورمز الدولة.</p>
      </div>
      <p class="small center mt12">بالمتابعة، أنت توافق على <button class="btn-link" data-action="terms" style="font-size:11.5px">الشروط والأحكام</button> و<button class="btn-link" data-action="privacy" style="font-size:11.5px">سياسة الخصوصية</button>.</p>
      <button class="btn btn-primary btn-lg btn-block mt20" data-action="send-code">إرسال رمز التحقق <span class="arrow">←</span></button>
      <p class="small center mt16">ليس لديك حساب؟ <button class="btn-link" data-action="create-account">إنشاء حساب جديد</button></p>
      <p class="tiny center mt20 row" style="justify-content:center">${ic('shield', 15)} بياناتك محمية وتسجيلك بسيط</p>
    </div>
  </div>`;
}
function otpView() {
  return `<div class="screen screen-white">
    ${topbar('التحقق من رقمك', 'خطوة واحدة للدخول', { back: 'otp-back' })}
    <div class="scroll pad">
      <div class="eyebrow mt12"><span class="red-dot"></span>رمز التحقق</div>
      <h1 class="h1 mt12" style="font-size:26px">أدخل الرمز المرسل إليك</h1>
      <p class="desc mt8">أرسلنا رمزًا مكوّنًا من 4 أرقام إلى <span class="ltr strong" dir="ltr">${esc(S.code || '777 123 456')}</span>.</p>
      <div class="otp-row mt24">
        ${[0, 1, 2, 3].map(i => `<input class="otp-box" data-otp="${i}" type="text" inputmode="numeric" maxlength="1" aria-label="رقم ${i + 1}">`).join('')}
      </div>
      <p class="field-hint mt12" id="otpErr" style="text-align:center">الرمز غير صحيح. جرّب مرة أخرى.</p>
      <p class="tiny center mt16">للعرض التجريبي استخدم الرمز <b class="ltr blue">1234</b></p>
      <button class="btn btn-primary btn-lg btn-block mt20" data-action="otp-verify">تأكيد الدخول <span class="arrow">←</span></button>
      <div class="row-between mt16">
        <button class="btn-link" data-action="otp-resend">إعادة إرسال الرمز</button>
        <button class="btn-link" data-action="otp-back">تعديل الرقم</button>
      </div>
    </div>
  </div>`;
}

/* ---------------- merchant screens ---------------- */
function merchantView(route) {
  const sub = route.split('/')[2] || 'home';
  switch (sub) {
    case 'home': return merchantHome();
    case 'orders': return merchantOrders();
    case 'order': return merchantOrderDetail(route.split('/')[3] || '1042');
    case 'track': return merchantTrack(route.split('/')[3] || '1041');
    case 'menu': return merchantMenu();
    case 'menu-new': return merchantMenuNew();
    case 'offers': return merchantOffers();
    case 'wallet': return merchantWallet();
    case 'reports': return merchantReports();
    case 'account': return merchantAccount();
    case 'store': return merchantStore();
    case 'notifications': return notificationsView('merchant');
    case 'support': return supportView('merchant');
    default: return merchantHome();
  }
}
function merchantHome() {
  const quick = [
    ['menu', 'القائمة', '/merchant/menu'], ['tag', 'العروض', '/merchant/offers'],
    ['wallet', 'المحفظة', '/merchant/wallet'], ['settings', 'إعدادات المتجر', '/merchant/store']
  ];
  return `<div class="screen screen-bg">
    <div class="scroll pad">
      <div class="topbar" style="padding:4px 0 10px">
        <div class="brand-lockup">
          <div class="brand-mark" style="width:42px;height:42px;border-radius:13px"><img src="${LOGO}" alt=""></div>
          <div><b style="font-size:14px;font-weight:800">مطعم البيت الشامي</b><span class="small">صاحب متجر أو مطعم · مفتوح الآن</span></div>
        </div>
        <button class="icon-btn" data-action="notifications" aria-label="الإشعارات">${ic('bell', 19)}<span class="notif-dot"></span></button>
      </div>
      <h1 class="h2 mt8">أهلاً، خالد</h1>
      <p class="desc mt4">لديك 8 طلبات جديدة تحتاج تأكيدك.</p>
      <div class="kpis">
        <div class="kpi hero" data-action="go-orders" data-tab="new"><span class="tag">اليوم</span><b>8</b><span>طلبات جديدة</span></div>
        <div class="kpi" data-action="go-orders" data-tab="preparing"><span class="tag">قيد العمل</span><b>3</b><span>قيد التجهيز</span></div>
        <div class="kpi" data-action="go-orders" data-tab="done"><b>42</b><span>طلب مكتمل اليوم</span></div>
        <div class="kpi" data-action="route" data-route="/merchant/wallet"><b>1,840 <span class="unit">ر.س</span></b><span>إيرادات اليوم</span></div>
      </div>
      <div class="section-head"><h3>وصول سريع</h3></div>
      <div class="row" style="gap:8px">
        ${quick.map(([i, l, r]) => `<button class="btn btn-grow btn-ghost btn-sm col" data-route="${r}" style="flex:1;gap:6px;height:64px">${ic(i, 20)}<span style="font-size:10.5px">${l}</span></button>`).join('')}
      </div>
      <div class="section-head"><h3>الطلبات الجارية</h3><button class="more" data-route="/merchant/orders">عرض الكل ←</button></div>
      <div class="tabs" data-tabs="m">
        ${[['all', 'الكل'], ['new', 'جديدة'], ['preparing', 'قيد التجهيز'], ['done', 'مكتملة']].map(([k, l]) => `<button class="tab ${S.mTab === k ? 'on' : ''}" data-action="m-tab" data-tab="${k}">${l}</button>`).join('')}
      </div>
      <div class="order-list">${orderRows(S.mTab)}</div>
    </div>
    ${nav('merchant', '/merchant/home')}
  </div>`;
}
function orderRows(tab) {
  const list = tab === 'all' ? S.orders : S.orders.filter(o => o.status === tab);
  if (!list.length) return `<div class="card center muted" style="padding:28px">لا توجد طلبات في هذا التصنيف.</div>`;
  return list.map(o => `<article class="order" data-action="open-order" data-id="${o.id}">
    <div class="oid">#${o.id}<br>${o.age}</div>
    <div class="body"><div class="row1"><strong>${esc(o.title)}</strong>${statusChip(o.status)}</div>
    <p>${esc(o.customer)} · ${o.items} أصناف · ${o.total} ر.س · ${o.dist}</p></div>
  </article>`).join('');
}
function merchantOrders() {
  return `<div class="screen screen-bg">
    <div class="scroll pad">
      ${topbar('الطلبات', `${S.orders.length} طلب اليوم`, { noBack: true, bell: true })}
      <button class="btn btn-soft btn-sm btn-block" data-action="simulate-order">${ic('plus', 15)} محاكاة طلب وارد جديد</button>
      <div class="tabs mt16" data-tabs="m">
        ${[['all', 'الكل'], ['new', 'جديدة'], ['preparing', 'قيد التجهيز'], ['onway', 'في الطريق'], ['done', 'مكتملة']].map(([k, l]) => `<button class="tab ${S.mTab === k ? 'on' : ''}" data-action="m-tab" data-tab="${k}">${l}</button>`).join('')}
      </div>
      <div class="order-list">${orderRows(S.mTab)}</div>
      <p class="tiny center mt20">اضغط على أي طلب لعرض تفاصيله واتخاذ الإجراء المناسب.</p>
    </div>
    ${nav('merchant', '/merchant/orders')}
  </div>`;
}
function merchantOrderDetail(id) {
  const o = S.orders.find(x => x.id === id) || S.orders[0];
  const stage = o.status === 'new' ? 0 : o.status === 'preparing' ? 1 : 2;
  const action = o.status === 'new'
    ? `<button class="btn btn-primary btn-lg btn-block" data-action="order-next" data-id="${o.id}">قبول الطلب ${ic('check', 18)}</button>`
    : o.status === 'preparing'
      ? `<button class="btn btn-primary btn-lg btn-block" data-action="order-next" data-id="${o.id}">جهّزت الطلب · أرسل للمندوب ${ic('scooter', 18)}</button>`
      : `<button class="btn btn-soft btn-lg btn-block" data-action="route" data-route="/merchant/track/${o.id}">تتبّع الطلب على الخريطة ${ic('nav', 18)}</button>`;
  return `<div class="screen screen-bg">
    <div class="scroll">
      <div class="detail-hero">
        ${topbar('تفاصيل الطلب', `طلب #${o.id}`)}
        <div class="row-between mt12"><div><div class="num">#${o.id}</div><div class="sub">${esc(o.title)}</div></div>${statusChip(o.status)}</div>
      </div>
      <div class="detail-section pad-lg" style="padding-top:16px">
        <div class="kpis" style="margin-top:0;grid-template-columns:1fr 1fr">
          <div class="card pad-lg" style="padding:12px"><b style="font-size:18px">${o.total} <span class="unit">ر.س</span></b><span class="small">قيمة الطلب</span></div>
          <div class="card pad-lg" style="padding:12px"><b style="font-size:18px">${o.dist}</b><span class="small">مسافة التوصيل</span></div>
        </div>
        <h4 class="mt20">بيانات العميل</h4>
        <div class="info-line"><span>الاسم</span><b>${esc(o.customer)}</b></div>
        <div class="info-line"><span>الجوال</span><b class="ltr" dir="ltr">${esc(o.phone)}</b></div>
        <div class="info-line"><span>العنوان</span><b>${esc(o.address)}</b></div>
        ${o.note ? `<div class="info-line"><span>ملاحظات</span><b>${esc(o.note)}</b></div>` : ''}
        <h4 class="mt20">الأصناف</h4>
        <div class="item-line"><span>${esc(o.title)}</span><b>${o.total} ر.س</b></div>
        <div class="total-line"><span>الإجمالي</span><span class="blue">${o.total} ر.س</span></div>
        <h4 class="mt20">حالة الطلب</h4>
        ${timeline([['تم الاستلام', stage >= 0 ? 'done' : ''], ['قيد التجهيز', stage >= 1 ? (stage === 1 ? 'now' : 'done') : ''], ['في الطريق', stage >= 2 ? 'now' : ''], ['تم التسليم', '']])}
        <div class="row mt16" style="gap:8px">
          <button class="btn btn-ghost btn-sm grow" data-action="contact-customer">${ic('phone', 16)} اتصال بالعميل</button>
          <button class="btn btn-ghost btn-sm grow" data-action="route" data-route="/merchant/track/${o.id}">${ic('pin', 16)} التتبع</button>
        </div>
      </div>
    </div>
    <div style="padding:12px 22px 18px;background:#fff;border-top:1px solid var(--line);flex:none">${action}</div>
  </div>`;
}
function merchantTrack(id) {
  const o = S.orders.find(x => x.id === id) || S.orders[1];
  return `<div class="screen screen-white">
    ${topbar('تتبّع الطلب', `طلب #${o.id} · ${esc(o.title)}`)}
    <div class="scroll" style="padding-bottom:18px">
      <div class="cust-status" style="padding:16px 22px 0">
        <h2 class="h2" style="font-size:21px">${o.status === 'done' ? 'تم تسليم الطلب' : 'المندوب في الطريق إليك'}</h2>
        <p class="desc mt4">المندوب ${esc(o.courier)} استلم طلبك وهو الآن في طريقه إلى عنوان العميل.</p>
        <div class="eta-big row" style="align-items:flex-end;gap:7px;margin-top:14px"><b style="font-size:32px;font-weight:800;color:var(--blue)">8</b><span class="small" style="padding-bottom:4px">دقائق متبقية تقريبًا</span></div>
      </div>
      <div class="map cust-map" style="height:196px;margin:16px 22px 0;border-radius:18px">${mapSVG('cust')}</div>
      <div style="margin:16px 22px 0">${timeline([['تم الاستلام', 'done'], ['قيد التجهيز', 'done'], ['في الطريق', 'now'], ['تم التسليم', '']])}</div>
      <div class="card" style="margin:18px 22px 0;display:flex;align-items:center;gap:11px">
        <div class="avatar solid">ع</div>
        <div class="who grow"><b>${esc(o.courier)}</b><small>مندوب توصيل · دراجة</small><span class="chip chip-preparing mt4">★ 4.9 · 1,240 توصيل</span></div>
        <div class="row" style="gap:7px">
          <button class="icon-btn soft" data-action="contact-courier" aria-label="اتصال">${ic('phone', 17)}</button>
          <button class="icon-btn soft" data-action="chat-courier" aria-label="محادثة">${ic('chat', 17)}</button>
        </div>
      </div>
    </div>
    <div style="padding:12px 22px 18px;background:#fff;border-top:1px solid var(--line);flex:none">
      <button class="btn btn-primary btn-lg btn-block" data-action="confirm-receipt">تأكيد الاستلام عند الوصول</button>
      <p class="tiny center mt8 row" style="justify-content:center">${ic('shield', 14)} موقعك مشترك فقط أثناء التوصيل</p>
    </div>
  </div>`;
}
function merchantMenu() {
  const cats = ['الكل', 'وجبات رئيسية', 'بيتزا', 'مشروبات'];
  return `<div class="screen screen-bg">
    <div class="scroll pad">
      ${topbar('قائمة الطعام', `${S.menu.length} أصناف`, { noBack: true, more: true })}
      <button class="btn btn-primary btn-block mt12" data-action="route" data-route="/merchant/menu/new">${ic('plus', 18)} إضافة صنف جديد</button>
      <div class="tabs mt16">${cats.map((c, i) => `<button class="tab ${i === 0 ? 'on' : ''}" data-action="menu-cat" data-cat="${c}">${c}</button>`).join('')}</div>
      <div class="col">
        ${S.menu.map(m => `<div class="card row-between">
          <div class="row grow">
            <div class="avatar" style="border-radius:13px">${ic('package', 19)}</div>
            <div class="grow"><b style="font-size:13px">${esc(m.name)}</b><span class="small">${m.price} ر.س · ${esc(m.cat)}</span></div>
          </div>
          <div class="col" style="gap:6px;align-items:flex-end">
            <button class="chip ${m.available ? 'chip-done' : 'chip-muted'}" data-action="toggle-menu" data-id="${m.id}">${m.available ? 'متاح' : 'غير متاح'}</button>
            <div class="row" style="gap:5px"><button class="icon-btn soft" style="width:32px;height:32px" data-action="edit-menu" data-id="${m.id}">${ic('edit', 15)}</button><button class="icon-btn" style="width:32px;height:32px" data-action="delete-menu" data-id="${m.id}">${ic('trash', 15)}</button></div>
          </div>
        </div>`).join('')}
      </div>
    </div>
    ${nav('merchant', '/merchant/menu')}
  </div>`;
}
function menuForm(m = {}) {
  return `<h3>${m.id ? 'تعديل الصنف' : 'إضافة صنف جديد'}</h3>
    <p class="small mb16">أدخل بيانات الصنف كما تظهر للعملاء.</p>
    <div class="field"><label>اسم الصنف</label><div class="input-wrap"><input id="fName" value="${esc(m.name || '')}" placeholder="مثال: برجر مزدوج"></div></div>
    <div class="field"><label>السعر (ر.س)</label><div class="input-wrap"><input id="fPrice" type="number" inputmode="numeric" value="${m.price || ''}" placeholder="0"></div></div>
    <div class="field"><label>التصنيف</label><div class="input-wrap"><input id="fCat" value="${esc(m.cat || '')}" placeholder="وجبات رئيسية"></div></div>
    <div class="field"><label>الوصف</label><div class="input-wrap"><input id="fDesc" value="${esc(m.desc || '')}" placeholder="وصف مختصر"></div></div>
    <button class="btn btn-primary btn-lg btn-block mt20" data-action="save-menu" data-id="${m.id || ''}">حفظ الصنف</button>`;
}
function merchantMenuNew() {
  return `<div class="screen screen-bg"><div class="scroll pad">
    ${topbar('إضافة صنف', 'قائمة الطعام')}
    <div class="card pad-lg mt16">${menuForm()}</div>
  </div></div>`;
}
function merchantOffers() {
  return `<div class="screen screen-bg"><div class="scroll pad">
    ${topbar('العروض', 'عروض مطعم البيت الشامي', { noBack: true, bell: true })}
    <button class="btn btn-primary btn-block mt12" data-action="new-offer">${ic('plus', 18)} إنشاء عرض جديد</button>
    <div class="col mt16">
      ${S.offers.map(o => `<div class="card">
        <div class="row-between"><div class="row"><div class="avatar" style="border-radius:13px">${ic('gift', 19)}</div><div><b style="font-size:13px">${esc(o.title)}</b><span class="small">${esc(o.desc)}</span></div></div><span class="chip ${o.active ? 'chip-done' : 'chip-muted'}">${o.active ? 'نشط' : 'غير نشط'}</span></div>
        <div class="row mt12" style="gap:8px"><button class="btn btn-ghost btn-sm grow" data-action="toggle-offer" data-id="${o.id}">${o.active ? 'إيقاف مؤقت' : 'تفعيل العرض'}</button><button class="icon-btn" data-action="delete-offer" data-id="${o.id}">${ic('trash', 16)}</button></div>
      </div>`).join('')}
    </div>
    <p class="tiny center mt20">تظهر العروض النشطة للعملاء في صفحة المتجر.</p>
  </div></div>`;
}
function merchantWallet() {
  return `<div class="screen screen-bg"><div class="scroll pad">
    ${topbar('المحفظة', 'أرباحك وسحوباتك', { noBack: true })}
    <div class="earn-hero mt12"><span class="small" style="opacity:.85">الرصيد المتاح</span><div class="big ltr" dir="ltr">${fmt(S.walletBalance)} <span style="font-size:15px">ر.س</span></div><span class="small" style="opacity:.85">قابل للسحب في أي وقت</span></div>
    <div class="row mt12" style="gap:8px">
      <button class="btn btn-primary grow" data-action="withdraw">${ic('cash', 18)} سحب الرصيد</button>
      <button class="btn btn-ghost grow" data-action="route" data-route="/merchant/reports">${ic('chart', 18)} التقارير</button>
    </div>
    <div class="section-head"><h3>آخر العمليات</h3></div>
    <div class="card">
      ${S.txns.map(t => `<div class="list-row"><span class="li-icon ${t.type === 'in' ? 'green' : 'amber'}">${ic(t.type === 'in' ? 'cash' : 'card', 18)}</span><div class="li-body"><b>${esc(t.title)}</b><span>${esc(t.date)}</span></div><div class="li-end ${t.type === 'in' ? 'green' : 'red'} extra" style="font-size:13px">${t.type === 'in' ? '+' : ''}${t.amount} ر.س</div></div>`).join('')}
    </div>
  </div></div>`;
}
function merchantReports() {
  const periods = [['day', 'اليوم'], ['week', 'الأسبوع'], ['month', 'الشهر']];
  const data = { day: [42, 30, 26, 18, 22, 14, 10], week: [58, 72, 64, 80, 74, 90, 68], month: [70, 62, 88, 76, 94, 82, 100] }[S.reportPeriod];
  const max = Math.max(...data);
  return `<div class="screen screen-bg"><div class="scroll pad">
    ${topbar('التقارير', 'نظرة على أداء المتجر', { noBack: true })}
    <div class="tabs mt16">${periods.map(([k, l]) => `<button class="tab ${S.reportPeriod === k ? 'on' : ''}" data-action="report-period" data-period="${k}">${l}</button>`).join('')}</div>
    <div class="kpis" style="margin-top:4px">
      <div class="kpi hero"><b>${S.reportPeriod === 'day' ? '42' : S.reportPeriod === 'week' ? '286' : '1,140'}</b><span>إجمالي الطلبات</span></div>
      <div class="kpi"><b>${S.reportPeriod === 'day' ? '1,840' : S.reportPeriod === 'week' ? '12,460' : '49,800'}</b><span>الإيرادات (ر.س)</span></div>
      <div class="kpi"><b>94%</b><span>طلبات مكتملة</span></div>
      <div class="kpi"><b>11 د</b><span>متوسط التحضير</span></div>
    </div>
    <div class="card mt16"><div class="row-between mb8"><h3 class="h3" style="font-size:14px">الطلبات خلال الفترة</h3><span class="small">${ic('trend', 15)} +12%</span></div>
      <div class="row" style="align-items:flex-end;gap:7px;height:120px;margin-top:12px">
        ${data.map((v, i) => `<div class="col grow" style="gap:6px;align-items:center"><div style="width:100%;height:${(v / max) * 88}px;background:${i === 5 ? 'var(--blue)' : 'var(--blue-soft)'};border-radius:8px 8px 4px 4px"></div><span class="tiny">${['س', 'أ', 'ث', 'ر', 'خ', 'ج', 'س'][i]}</span></div>`).join('')}
      </div>
    </div>
    <div class="section-head"><h3>الأصناف الأكثر طلبًا</h3></div>
    <div class="card">
      ${[['برجر مزدوج', 128], ['شاورما دجاج', 96], ['بيتزا خضار', 74], ['عصير مانجو', 51]].map(([n, c], i) => `<div class="list-row"><span class="li-icon">${i + 1}</span><div class="li-body"><b>${n}</b><span>${c} طلب</span></div><div class="li-end blue strong">${Math.round(c / 128 * 100)}%</div></div>`).join('')}
    </div>
  </div></div>`;
}
function merchantAccount() {
  return `<div class="screen screen-bg"><div class="scroll pad">
    ${topbar('الحساب', 'بياناتك وإعداداتك', { noBack: true, bell: true })}
    <div class="card row mt12"><div class="avatar solid" style="width:52px;height:52px;font-size:16px">خ</div><div class="grow"><b style="font-size:15px">خالد العتيبي</b><span class="small">${ROLE_LABEL.merchant} · مطعم البيت الشامي</span></div><button class="icon-btn soft" data-action="edit-profile">${ic('edit', 17)}</button></div>
    <div class="card mt16">
      <button class="list-row" data-route="/merchant/store"><span class="li-icon">${ic('store', 19)}</span><div class="li-body"><b>بيانات المتجر</b><span>الاسم، العنوان، ساعات العمل</span></div><span class="chev">‹</span></button>
      <button class="list-row" data-route="/merchant/notifications"><span class="li-icon amber">${ic('bell', 19)}</span><div class="li-body"><b>الإشعارات</b><span>تنبيهات الطلبات والتوصيل</span></div><span class="chev">‹</span></button>
      <button class="list-row" data-route="/merchant/support"><span class="li-icon green">${ic('headset', 19)}</span><div class="li-body"><b>الدعم والمساعدة</b><span>الأسئلة الشائعة والتواصل معنا</span></div><span class="chev">‹</span></button>
      <button class="list-row" data-action="change-role"><span class="li-icon">${ic('refresh', 19)}</span><div class="li-body"><b>تغيير نوع الحساب</b><span>العودة إلى اختيار الدور</span></div><span class="chev">‹</span></button>
      <button class="list-row" data-action="logout"><span class="li-icon red">${ic('logout', 19)}</span><div class="li-body"><b>تسجيل الخروج</b><span>العودة إلى شاشة الدخول</span></div><span class="chev">‹</span></button>
    </div>
    <p class="tiny center mt20">واصل الآن · طلباتك من مكان واحد.<br>Arriving Now</p>
  </div></div>`;
}
function merchantStore() {
  return `<div class="screen screen-bg"><div class="scroll pad">
    ${topbar('إعدادات المتجر', 'مطعم البيت الشامي')}
    <div class="card pad-lg mt16">
      <div class="field"><label>اسم المتجر</label><div class="input-wrap"><input id="sName" value="مطعم البيت الشامي"></div></div>
      <div class="field"><label>رقم الجوال</label><div class="input-wrap"><input id="sPhone" class="ltr" dir="ltr" value="05 4123 7788"></div></div>
      <div class="field"><label>العنوان</label><div class="input-wrap"><input id="sAddr" value="شارع الأمير سلطان، صنعاء"></div></div>
      <div class="field"><label>ساعات العمل</label><div class="input-wrap"><input id="sHours" value="11:00 صباحًا — 11:00 مساءً"></div></div>
      <div class="field"><label>وصف المتجر</label><div class="input-wrap"><input id="sDesc" value="مطاعم شامية ومشاوي طازجة يوميًا"></div></div>
      <div class="row-between mt16"><div><b style="font-size:13px">استقبال الطلبات</b><span class="small">السماح بالطلبات الجديدة</span></div><button class="chip chip-done" data-action="toggle-store">مفعّل</button></div>
      <button class="btn btn-primary btn-lg btn-block mt20" data-action="save-store">حفظ التغييرات</button>
    </div>
  </div></div>`;
}

/* ---------------- courier screens ---------------- */
function courierView(route) {
  const sub = route.split('/')[2] || 'home';
  switch (sub) {
    case 'home': return courierHome();
    case 'available': return courierAvailable();
    case 'active': return courierActive();
    case 'earnings': return courierEarnings();
    case 'account': return courierAccount();
    case 'documents': return courierDocuments();
    case 'notifications': return notificationsView('courier');
    case 'support': return supportView('courier');
    default: return courierHome();
  }
}
function courierHome() {
  return `<div class="screen screen-bg">
    <div class="scroll" style="padding-bottom:18px">
      <div class="courier-hero">
        <div class="hero-title"><div><h2>أهلاً، عبدالله</h2><span>مندوب توصيل · صنعاء</span></div><button class="icon-btn" style="background:#ffffff24;border-color:transparent;color:#fff" data-action="notifications">${ic('bell', 19)}<span class="notif-dot"></span></button></div>
        <div class="eta-pill"><div><b>${S.courierOnline ? 'متاح للطلبات' : 'غير متاح'}</b><small>${S.courierOnline ? 'ستصلك فرص التوصيل فور توفرها' : 'اضغط للعودة إلى العمل'}</small></div><button class="go" data-action="courier-toggle">${S.courierOnline ? 'إيقاف مؤقت' : 'بدء العمل'}</button></div>
      </div>
      <div class="pad">
        <div class="kpis" style="margin-top:16px">
          <div class="kpi hero"><b>7</b><span>توصيلات اليوم</span></div>
          <div class="kpi"><b>156 <span class="unit">ر.س</span></b><span>أرباح اليوم</span></div>
          <div class="kpi"><b>★ 4.9</b><span>تقييمك</span></div>
          <div class="kpi"><b>1,240</b><span>إجمالي التوصيلات</span></div>
        </div>
        ${S.activeAccepted ? `<div class="card mt16" style="border-color:var(--blue);background:var(--blue-soft)">
          <div class="row-between"><div class="row"><div class="avatar solid">${ic('scooter', 18)}</div><div><b>لديك توصيل نشط</b><span class="small">الطلب #${S.activeStage >= 2 ? '1042' : '1042'} · في الطريق</span></div></div></div>
          <button class="btn btn-primary btn-block mt12" data-route="/courier/active">متابعة التوصيل ${ic('chev', 16)}</button>
        </div>` : ''}
        <div class="section-head"><h3>فرص توصيل قريبة</h3><button class="more" data-route="/courier/available">عرض الكل ←</button></div>
        <div class="col">
          ${S.offersList.slice(0, 2).map(o => `<div class="offer-card">
            <div class="row-between"><b style="font-size:13px">${esc(o.from)}</b><span class="chip chip-onway">${o.fee} ر.س</span></div>
            <p class="small mt4">${esc(o.items)} · إلى ${esc(o.to)}</p>
            <div class="row-between mt12"><span class="small row" style="gap:5px">${ic('pin', 14)} ${o.dist} · ${o.time}</span><button class="btn btn-primary btn-sm" data-action="accept-offer" data-id="${o.id}">قبول</button></div>
          </div>`).join('')}
        </div>
      </div>
    </div>
    ${nav('courier', '/courier/home')}
  </div>`;
}
function courierAvailable() {
  return `<div class="screen screen-bg"><div class="scroll pad" style="padding-bottom:18px">
    ${topbar('فرص التوصيل', 'طلبات قريبة منك', { noBack: true, bell: true })}
    <div class="row-between mt12"><span class="small">${S.offersList.length} فرص متاحة</span><button class="btn btn-ghost btn-sm" data-action="courier-toggle">${S.courierOnline ? 'متاح · إيقاف مؤقت' : 'غير متاح · بدء العمل'}</button></div>
    <div class="tabs mt12">${[['all', 'الكل'], ['near', 'الأقرب'], ['high', 'الأعلى أجرًا']].map(([k, l]) => `<button class="tab ${S.cTab === k ? 'on' : ''}" data-action="c-tab" data-tab="${k}">${l}</button>`).join('')}</div>
    <div class="col">
      ${(() => {
        let list = [...S.offersList];
        if (S.cTab === 'high') list.sort((a, b) => b.fee - a.fee);
        if (S.cTab === 'near') list.sort((a, b) => parseFloat(a.dist) - parseFloat(b.dist));
        return list.map(o => `<div class="offer-card">
          <div class="row-between"><div><b style="font-size:14px">${esc(o.from)}</b><span class="small">${esc(o.items)}</span></div><div class="fee">${o.fee} <span style="font-size:11px">ر.س</span></div></div>
          <div class="info-line mt12" style="padding:6px 0"><span>التسليم إلى</span><b>${esc(o.to)}</b></div>
          <div class="info-line" style="padding:6px 0"><span>المسافة والوقت</span><b>${o.dist} · ${o.time}</b></div>
          <button class="btn btn-primary btn-block mt12" data-action="accept-offer" data-id="${o.id}">قبول الطلب ${ic('chev', 16)}</button>
        </div>`).join('');
      })()}
    </div>
  </div></div>`;
}
function courierActive() {
  const stages = [
    { title: 'طلب نشط #1042', sub: 'الطلب: برجر مزدوج + بطاطس', cta: 'وصلت إلى موقع الاستلام' },
    { title: 'تم استلام الطلب #1042', sub: 'في طريقك إلى العميل', cta: 'وصلت إلى موقع التسليم' },
    { title: 'في موقع التسليم #1042', sub: 'أكّد التسليم للعميل', cta: 'تأكيد التسليم' },
    { title: 'تم التسليم بنجاح', sub: 'أحسنت! طلب مكتمل', cta: 'العودة للرئيسية' }
  ];
  const st = stages[S.activeStage];
  return `<div class="screen screen-bg">
    <div class="scroll" style="padding-bottom:0">
      <div class="courier-hero">
        <div class="hero-title"><div><h2>${st.title}</h2><span>${st.sub} · ${S.activeStage < 3 ? '8 دقائق متبقية' : 'تم الإكمال'}</span></div><button class="icon-btn" style="background:#ffffff24;border-color:transparent;color:#fff" data-action="more-menu">${ic('more', 19)}</button></div>
        <div class="eta-pill"><div><b>${S.activeStage < 3 ? '8 دقائق' : '0 دقيقة'}</b><small>${S.activeStage < 3 ? 'الوقت المتوقع للوصول' : 'اكتمل التوصيل'}</small></div><button class="go" data-action="open-nav">فتح الملavigation ←</button></div>
      </div>
      <div class="map courier-map" style="height:248px">${mapSVG('courier')}</div>
      <div class="courier-sheet">
        <div class="route-stops">
          <div class="stop ${S.activeStage >= 1 ? '' : ''}"><span class="stop-dot"></span><div><b>استلام من: مطعم البيت الشامي</b><span>شارع الأمير سلطان · 1.2 كم · ${S.activeStage >= 1 ? 'تم الاستلام' : 'بانتظار الوصول'}</span></div></div>
          <div class="stop drop"><span class="stop-dot"></span><div><b>التسليم إلى: محمد العتيبي</b><span>حي النرجس، مبنى 14، الدور 2 · 2.4 كم · ${S.activeStage >= 3 ? 'تم التسليم' : 'في الطريق'}</span></div></div>
        </div>
        <div class="customer-strip"><div class="avatar">م ع</div><div class="who"><b>محمد العتيبي</b><small>العميل · يفضّل الاتصال قبل الوصول</small></div><button class="icon-btn soft" data-action="contact-customer">${ic('phone', 17)}</button><button class="icon-btn soft" data-action="chat-courier">${ic('chat', 17)}</button></div>
        <div class="courier-actions">
          <button class="btn btn-primary grow" data-action="active-next">${st.cta}</button>
          <button class="btn btn-ghost btn-icon" data-action="open-nav" aria-label="الموقع">${ic('pin', 20)}</button>
        </div>
      </div>
    </div>
  </div>`;
}
function courierEarnings() {
  const periods = [['day', 'اليوم'], ['week', 'الأسبوع'], ['month', 'الشهر']];
  const total = { day: 156, week: 984, month: 4120 }[S.earnPeriod];
  return `<div class="screen screen-bg"><div class="scroll pad">
    ${topbar('الأرباح', 'أرباحك وتفاصيلها', { noBack: true })}
    <div class="earn-hero mt12"><span class="small" style="opacity:.85">إجمالي الأرباح</span><div class="big ltr" dir="ltr">${fmt(total)} <span style="font-size:15px">ر.س</span></div><span class="small" style="opacity:.85">${S.earnPeriod === 'day' ? '7 توصيلات' : S.earnPeriod === 'week' ? '43 توصيلًا' : '186 توصيلًا'}</span></div>
    <div class="tabs mt16">${periods.map(([k, l]) => `<button class="tab ${S.earnPeriod === k ? 'on' : ''}" data-action="earn-period" data-period="${k}">${l}</button>`).join('')}</div>
    <div class="row mt12" style="gap:8px"><button class="btn btn-primary grow" data-action="withdraw">سحب الأرباح</button><button class="btn btn-ghost grow" data-action="route" data-route="/courier/documents">الوثائق</button></div>
    <div class="section-head"><h3>تفاصيل الأرباح</h3></div>
    <div class="card">${S.earnTxns.map(t => `<div class="list-row"><span class="li-icon green">${ic('cash', 18)}</span><div class="li-body"><b>${esc(t.title)}</b><span>${esc(t.date)}</span></div><div class="li-end green extra" style="font-size:13px">+${t.amount} ر.س</div></div>`).join('')}</div>
  </div></div>`;
}
function courierAccount() {
  return `<div class="screen screen-bg"><div class="scroll pad">
    ${topbar('الحساب', 'بياناتك وإعداداتك', { noBack: true, bell: true })}
    <div class="card row mt12"><div class="avatar solid" style="width:52px;height:52px;font-size:16px">ع</div><div class="grow"><b style="font-size:15px">عبدالله السالم</b><span class="small">${ROLE_LABEL.courier} · ★ 4.9</span></div><span class="chip chip-done">متاح</span></div>
    <div class="card mt16">
      <button class="list-row" data-route="/courier/documents"><span class="li-icon">${ic('doc', 19)}</span><div class="li-body"><b>الوثائق</b><span>الهوية، الرخصة، صورة المركبة</span></div><span class="chev">‹</span></button>
      <button class="list-row" data-route="/courier/earnings"><span class="li-icon green">${ic('wallet', 19)}</span><div class="li-body"><b>الأرباح والمحفظة</b><span>سحب الأرباح والعمليات</span></div><span class="chev">‹</span></button>
      <button class="list-row" data-route="/courier/notifications"><span class="li-icon amber">${ic('bell', 19)}</span><div class="li-body"><b>الإشعارات</b><span>فرص التوصيل والتحديثات</span></div><span class="chev">‹</span></button>
      <button class="list-row" data-route="/courier/support"><span class="li-icon green">${ic('headset', 19)}</span><div class="li-body"><b>الدعم والمساعدة</b><span>الأسئلة الشائعة والتواصل</span></div><span class="chev">‹</span></button>
      <button class="list-row" data-action="change-role"><span class="li-icon">${ic('refresh', 19)}</span><div class="li-body"><b>تغيير نوع الحساب</b><span>العودة إلى اختيار الدور</span></div><span class="chev">‹</span></button>
      <button class="list-row" data-action="logout"><span class="li-icon red">${ic('logout', 19)}</span><div class="li-body"><b>تسجيل الخروج</b><span>العودة إلى شاشة الدخول</span></div><span class="chev">‹</span></button>
    </div>
  </div></div>`;
}
function courierDocuments() {
  return `<div class="screen screen-bg"><div class="scroll pad">
    ${topbar('الوثائق', 'تحقق من هوية المندوب')}
    <div class="card mt16">
      ${S.docs.map(d => `<div class="list-row">
        <span class="li-icon ${d.status === 'done' ? 'green' : 'amber'}">${ic(d.status === 'done' ? 'check' : 'clock', 18)}</span>
        <div class="li-body"><b>${esc(d.name)}</b><span>${esc(d.hint)}</span></div>
        <button class="chip ${d.status === 'done' ? 'chip-done' : 'chip-preparing'}" data-action="upload-doc" data-id="${d.id}">${d.status === 'done' ? 'محدثة' : 'رفع الملف'}</button>
      </div>`).join('')}
    </div>
    <p class="small mt16 row" style="gap:7px;align-items:flex-start">${ic('info', 16)} وثائقك مطلوبة لتفعيل حسابك واستلام فرص التوصيل. جميع الملفات محفوظة بأمان.</p>
  </div></div>`;
}

/* ---------------- shared utility screens ---------------- */
function notificationsView(role) {
  return `<div class="screen screen-bg"><div class="scroll pad">
    ${topbar('الإشعارات', 'كل تنبيهاتك في مكان واحد', { noBack: true })}
    <div class="row-between mt12"><span class="small">${S.notifs.filter(n => !n.read).length} إشعارات غير مقروءة</span><button class="btn-link" data-action="mark-all-read">تعليم الكل كمقروء</button></div>
    <div class="col mt12">
      ${S.notifs.map(n => `<div class="card ${n.read ? '' : 'card-click'}" data-action="open-notif" data-id="${n.id}" style="${n.read ? 'opacity:.7' : 'border-color:#c9d2ff'}">
        <div class="row">${itemIcon(n.type)}<div class="grow"><div class="row-between"><b style="font-size:12.5px">${esc(n.title)}</b><span class="tiny">${esc(n.time)}</span></div><p class="small mt4">${esc(n.text)}</p></div></div>
      </div>`).join('')}
    </div>
  </div>
  ${nav(role, `/${role}/notifications`)}
  </div>`;
}
const FAQ = [
  ['كيف أقبل طلبًا جديدًا؟', 'تظهر الطلبات الجديدة في شاشة الطلبات. اضغط على الطلب ثم «قبول الطلب» للبدء بتجهيزه.'],
  ['كيف أتابع المندوب؟', 'افتح تفاصيل الطلب ثم «تتبّع الطلب على الخريطة» لمتابعة الموقع وللاتصال بالمندوب.'],
  ['متى أستلم أرباحي؟', 'تُضاف الأرباح إلى محفظتك فور اكتمال التوصيل، ويمكنك سحبها في أي وقت من شاشة المحفظة.'],
  ['كيف أغيّر نوع الحساب؟', 'من الحساب اختر «تغيير نوع الحساب» ثم اختر الدور المناسب لك.']
];
function supportView(role) {
  return `<div class="screen screen-bg"><div class="scroll pad" style="padding-bottom:20px">
    ${topbar('الدعم والمساعدة', 'نحن هنا لمساعدتك')}
    <div class="row mt12" style="gap:8px">
      <button class="btn btn-primary grow" data-action="contact-chat">${ic('chat', 18)} محادثة</button>
      <button class="btn btn-ghost grow" data-action="contact-call">${ic('phone', 18)} اتصال</button>
    </div>
    <div class="section-head"><h3>الأسئلة الشائعة</h3></div>
    <div class="card" style="padding:0 14px">
      ${FAQ.map(([q, a], i) => `<div style="border-bottom:1px solid var(--line);padding:12px 0">
        <button class="row-between" style="width:100%;background:none;border:0;text-align:start" data-action="faq" data-id="${i}"><b style="font-size:12.5px">${q}</b><span class="chev" style="transform:rotate(${S.faqOpen === i ? 90 : 0}deg);transition:.2s">‹</span></button>
        ${S.faqOpen === i ? `<p class="small mt8">${a}</p>` : ''}
      </div>`).join('')}
    </div>
    <div class="card mt16 center" style="background:var(--blue-soft);border-color:transparent">
      <div class="row" style="justify-content:center">${ic('shield', 22)}</div>
      <b class="mt8">بياناتك محمية</b>
      <p class="small mt4">لا نشارك بياناتك أو موقعك إلا أثناء التوصيل وبموافقتك.</p>
    </div>
    <p class="tiny center mt16">واصل الآن — طلباتك من مكان واحد.</p>
  </div></div>`;
}
function styleGuideView() {
  const colors = [
    ['#3D5AFE', 'الأزرق الرئيسي'], ['#3046D4', 'أزرق داكن'], ['#EEF1FF', 'أزرق فاتح'], ['#F6F8FC', 'خلفية فاتحة'],
    ['#111827', 'الحبر الداكن'], ['#657089', 'النص الثانوي'], ['#D8273F', 'الأحمر المساعد'], ['#176B52', 'النجاح'], ['#9A5A00', 'التحذير'], ['#E5E9F2', 'الحدود']
  ];
  return `<div class="screen screen-bg"><div class="scroll pad">
    ${topbar('دليل الهوية', 'واصل الآن · Arriving Now')}
    <div class="card row mt12"><div class="brand-mark" style="width:64px;height:64px;border-radius:18px"><img src="${LOGO}" alt=""></div><div><b style="font-size:16px">واصل الآن</b><span class="small">طلباتك من مكان واحد.</span></div></div>
    <div class="section-head"><h3>الألوان</h3></div>
    <div class="swatch-grid">${colors.map(([hex, name]) => `<div class="swatch"><div class="fill" style="background:${hex}"></div><div class="meta"><b>${name}</b><span class="ltr">${hex}</span></div></div>`).join('')}</div>
    <div class="section-head"><h3>الخطوط</h3></div>
    <div class="card"><div style="font-size:26px;font-weight:800">Cairo 800 — واصل الآن</div><div class="mt8" style="font-size:18px;font-weight:700">Cairo 700 — العناوين والأزرار</div><div class="mt8 small" style="font-weight:600">Cairo 600 — النصوص الأساسية والشروح</div></div>
    <div class="section-head"><h3>الأزرار</h3></div>
    <div class="col"><button class="btn btn-primary">زر أساسي</button><button class="btn btn-secondary">زر ثانوي</button><button class="btn btn-ghost">زر هادئ</button></div>
    <div class="section-head"><h3>أسماء الأدوار</h3></div>
    <div class="card"><div class="list-row"><span class="li-icon">${ic('store', 18)}</span><div class="li-body"><b>صاحب متجر أو مطعم</b></div></div><div class="list-row"><span class="li-icon">${ic('scooter', 18)}</span><div class="li-body"><b>مندوب توصيل</b></div></div></div>
  </div></div>`;
}

/* ---------------- overlays ---------------- */
let toastTimer;
function toast(msg) {
  toastEl.innerHTML = `<span class="tick">✓</span><span>${esc(msg)}</span>`;
  toastEl.classList.add('show');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => toastEl.classList.remove('show'), 2400);
}
function openSheet(html) {
  sheet.innerHTML = `<div class="grab"></div>` + html;
  sheetLayer.hidden = false;
}
function closeSheet() { sheetLayer.hidden = true; }

/* ---------------- actions ---------------- */
function handle(action, el) {
  const d = el.dataset;
  switch (action) {
    case 'splash-next': go('/onboarding'); break;

    case 'onboard-next': S.step = Math.min(2, S.step + 1); render(); break;
    case 'onboard-prev': S.step = Math.max(0, S.step - 1); render(); break;
    case 'onboard-skip': S.step = 2; render(); break;
    case 'onboard-role': go('/role'); break;
    case 'onboard-login': go('/role'); break;

    case 'select-role':
      S.role = d.role;
      $$('.role-card').forEach(c => c.classList.toggle('selected', c.dataset.role === S.role));
      const cont = $('[data-action="role-continue"]');
      if (cont) cont.disabled = false;
      break;
    case 'role-continue':
      if (!S.role) { toast('اختر نوع الحساب للمتابعة'); break; }
      go('/login'); break;
    case 'change-role': go('/role'); break;
    case 'create-account': go('/otp'); break;

    case 'send-code': {
      const v = ($('#phoneInput')?.value || '').replace(/\D/g, '');
      if (v.length < 9) {
        $('#phoneWrap')?.classList.add('error');
        $('#phoneErr')?.classList.add('show');
        toast('تحقق من رقم الجوال ورمز الدولة.');
        break;
      }
      S.phone = v;
      S.code = ($('#countryCode')?.value || '+967') + ' ' + v;
      go('/otp');
      break;
    }
    case 'otp-back': go('/login'); break;
    case 'otp-resend': toast('أرسلنا رمز التحقق إلى رقمك.'); break;
    case 'otp-verify': {
      const code = $$('[data-otp]').map(i => i.value).join('');
      if (code !== '1234') {
        $('#otpErr')?.classList.add('show');
        toast('الرمز غير صحيح. استخدم 1234 للتجربة.');
        break;
      }
      S.activeAccepted = false;
      S.activeStage = 0;
      go(S.role === 'courier' ? '/courier/home' : '/merchant/home');
      toast('تم تسجيل الدخول بنجاح');
      break;
    }

    case 'route': go(d.route); break;
    case 'back': history.length > 1 ? history.back() : go('/merchant/home'); break;
    case 'notifications': go(`/${S.role || 'merchant'}/notifications`); break;
    case 'support': go(`/${S.role || 'merchant'}/support`); break;
    case 'more-menu': openSheet(`<h3>خيارات سريعة</h3><p class="small mb16">ما الذي تريد فعله؟</p>
      <button class="list-row" data-action="close-sheet" data-route="/merchant/orders"><span class="li-icon">${ic('list', 18)}</span><div class="li-body"><b>الطلبات</b></div></button>
      <button class="list-row" data-action="close-sheet" data-route="/merchant/reports"><span class="li-icon">${ic('chart', 18)}</span><div class="li-body"><b>التقارير</b></div></button>
      <button class="list-row" data-action="close-sheet" data-route="/styleguide"><span class="li-icon">${ic('spark', 18)}</span><div class="li-body"><b>دليل الهوية</b></div></button>`); break;

    case 'terms': openSheet(`<h3>الشروط والأحكام</h3><p class="small mt8">باستخدامك واصل الآن، توافق على استخدام التطبيق وفق القواعد المعلنة، وأن تقدم بيانات صحيحة عن متجرك أو حسابك كمندوب توصيل.</p><button class="btn btn-primary btn-block mt20" data-action="close-sheet">حسنًا</button>`); break;
    case 'privacy': openSheet(`<h3>سياسة الخصوصية</h3><p class="small mt8">تحمي واصل الآن بياناتك. لا تُشارك مواقع التوصيل إلا أثناء تنفيذ الطلب وبموافقتك، وتُحفظ بيانات الحساب بأمان.</p><button class="btn btn-primary btn-block mt20" data-action="close-sheet">حسنًا</button>`); break;

    case 'm-tab': S.mTab = d.tab; render(); break;
    case 'c-tab': S.cTab = d.tab; render(); break;
    case 'go-orders': S.mTab = d.tab || 'all'; go('/merchant/orders'); break;
    case 'report-period': S.reportPeriod = d.period; render(); break;
    case 'earn-period': S.earnPeriod = d.period; render(); break;

    case 'open-order': go(`/merchant/order/${d.id}`); break;
    case 'order-next': {
      const o = S.orders.find(x => x.id === d.id);
      if (!o) break;
      if (o.status === 'new') { o.status = 'preparing'; toast('تم قبول الطلب وجاري تجهيزه'); }
      else if (o.status === 'preparing') { o.status = 'onway'; toast('أُرسل الطلب إلى المندوب'); }
      render(); break;
    }
    case 'simulate-order': {
      const id = String(S.newOrderSeq++);
      S.orders.unshift({ id, age: 'الآن', title: 'وجبة مشاوي + عصير', customer: 'عبدالعزيز الشمري', items: 3, total: 78, dist: '2.0 كم', status: 'new', address: 'حي النرجس، مبنى 3', phone: '05 6123 9876', note: 'بدون فلفل', courier: 'عبدالله السالم' });
      S.mTab = 'all'; render(); toast(`وصل طلب جديد #${id}`);
      break;
    }
    case 'contact-customer': toast('جارٍ فتح وسيلة الاتصال بالعميل'); break;
    case 'contact-courier': toast('جارٍ الاتصال بالمندوب عبدالله'); break;
    case 'chat-courier': openSheet(`<h3>محادثة الطلب</h3><p class="small mb16">تواصل مع المندوب بخصوص الطلب.</p><div class="card card-flat">المندوب: مرحبًا، أنا في الطريق إليك.</div><div class="field mt12"><div class="input-wrap"><input placeholder="اكتب رسالتك..."></div></div><button class="btn btn-primary btn-block mt12" data-action="send-chat">إرسال الرسالة</button>`); break;
    case 'send-chat': closeSheet(); toast('تم إرسال الرسالة'); break;
    case 'confirm-receipt': toast('تم تأكيد الاستلام'); break;

    case 'toggle-menu': {
      const m = S.menu.find(x => x.id === d.id);
      if (m) m.available = !m.available;
      render(); toast(m?.available ? 'الصنف متاح الآن' : 'تم إيقاف الصنف'); break;
    }
    case 'edit-menu': {
      const m = S.menu.find(x => x.id === d.id);
      openSheet(menuForm(m)); break;
    }
    case 'delete-menu': {
      S.menu = S.menu.filter(x => x.id !== d.id);
      render(); toast('تم حذف الصنف'); break;
    }
    case 'save-menu': {
      const name = $('#fName')?.value.trim();
      const price = Number($('#fPrice')?.value || 0);
      if (!name || !price) { toast('أدخل اسم الصنف والسعر'); break; }
      if (d.id) {
        const m = S.menu.find(x => x.id === d.id);
        Object.assign(m, { name, price, cat: $('#fCat')?.value.trim() || 'عام', desc: $('#fDesc')?.value.trim() || '' });
      } else {
        S.menu.push({ id: 'm' + Date.now(), name, price, cat: $('#fCat')?.value.trim() || 'عام', desc: $('#fDesc')?.value.trim() || '', available: true });
      }
      closeSheet(); go('/merchant/menu'); toast('تم حفظ الصنف بنجاح'); break;
    }
    case 'menu-cat': toast(`عرض تصنيف: ${d.cat}`); break;

    case 'toggle-offer': {
      const o = S.offers.find(x => x.id === d.id);
      if (o) o.active = !o.active;
      render(); toast(o?.active ? 'تم تفعيل العرض' : 'تم إيقاف العرض'); break;
    }
    case 'delete-offer': S.offers = S.offers.filter(x => x.id !== d.id); render(); toast('تم حذف العرض'); break;
    case 'new-offer': openSheet(`<h3>عرض جديد</h3><p class="small mb16">أنشئ عرضًا للعملاء.</p>
      <div class="field"><label>عنوان العرض</label><div class="input-wrap"><input id="oTitle" placeholder="مثال: خصم 15%"></div></div>
      <div class="field"><label>الوصف</label><div class="input-wrap"><input id="oDesc" placeholder="تفاصيل العرض"></div></div>
      <button class="btn btn-primary btn-block mt20" data-action="save-offer">إنشاء العرض</button>`); break;
    case 'save-offer': {
      const title = $('#oTitle')?.value.trim();
      if (!title) { toast('أدخل عنوان العرض'); break; }
      S.offers.unshift({ id: 'o' + Date.now(), title, desc: $('#oDesc')?.value.trim() || 'عرض خاص', active: true, tag: 'جديد' });
      closeSheet(); render(); toast('تم إنشاء العرض'); break;
    }
    case 'withdraw': openSheet(`<h3>سحب الرصيد</h3><p class="small mb16">أدخل مبلغ السحب وبيانات الحساب البنكي.</p>
      <div class="field"><label>المبلغ (ر.س)</label><div class="input-wrap"><input id="wAmount" type="number" inputmode="numeric" placeholder="0"></div></div>
      <div class="field"><label>رقم الحساب</label><div class="input-wrap"><input id="wBank" class="ltr" dir="ltr" placeholder="SA00 0000 0000 0000"></div></div>
      <button class="btn btn-primary btn-block mt20" data-action="do-withdraw">تأكيد السحب</button>`); break;
    case 'do-withdraw': {
      const amt = Number($('#wAmount')?.value || 0);
      if (!amt || amt > S.walletBalance) { toast('المبلغ غير صالح'); break; }
      S.walletBalance -= amt;
      S.txns.unshift({ id: 't' + Date.now(), title: 'سحب إلى الحساب البنكي', date: 'الآن', amount: -amt, type: 'out' });
      closeSheet(); render(); toast('تم تقديم طلب السحب'); break;
    }
    case 'toggle-store': toast('تم تحديث حالة استقبال الطلبات'); break;
    case 'save-store': closeSheet(); toast('تم حفظ بيانات المتجر'); break;
    case 'edit-profile': openSheet(`<h3>تعديل الملف الشخصي</h3>
      <div class="field"><label>الاسم</label><div class="input-wrap"><input value="خالد العتيبي"></div></div>
      <div class="field"><label>رقم الجوال</label><div class="input-wrap"><input class="ltr" dir="ltr" value="05 4123 7788"></div></div>
      <button class="btn btn-primary btn-block mt20" data-action="close-sheet">حفظ التغييرات</button>`); break;

    case 'courier-toggle':
      S.courierOnline = !S.courierOnline;
      render(); toast(S.courierOnline ? 'أنت متاح لاستلام الطلبات' : 'تم الإيقاف المؤقت'); break;
    case 'accept-offer': {
      if (!S.courierOnline) { toast('ابدأ العمل أولًا لاستلام الطلبات'); break; }
      S.activeAccepted = true; S.activeStage = 0;
      const offer = S.offersList.find(o => o.id === d.id);
      S.offersList = S.offersList.filter(o => o.id !== d.id);
      render(); toast(`تم قبول الطلب #${d.id}`); break;
    }
    case 'active-next': {
      if (S.activeStage < 3) { S.activeStage++; toast(['تم الوصول لموقع الاستلام', 'تم استلام الطلب', 'وصلت إلى العميل', 'تم التسليم'][S.activeStage]); }
      else { S.activeAccepted = false; S.activeStage = 0; go('/courier/home'); toast('أحسنت! تم إنهاء التوصيل'); }
      render(); break;
    }
    case 'open-nav': toast('تم فتح مسار الملاحة'); break;

    case 'upload-doc': {
      const doc = S.docs.find(x => x.id === d.id);
      openSheet(`<h3>${esc(doc?.name || '')}</h3><p class="small mb16">ارفع صورة واضحة من الوثيقة لل تحقق.</p>
        <div class="card card-flat center" style="padding:26px">${ic('camera', 34)}<div class="small mt8">اضغط لاختيار صورة</div></div>
        <button class="btn btn-primary btn-block mt20" data-action="save-doc" data-id="${d.id}">رفع الوثيقة</button>`); break;
    }
    case 'save-doc': {
      const doc = S.docs.find(x => x.id === d.id);
      if (doc) { doc.status = 'done'; doc.hint = 'تم التحقق منها'; }
      closeSheet(); render(); toast('تم رفع الوثيقة بنجاح'); break;
    }

    case 'mark-all-read': S.notifs.forEach(n => n.read = true); render(); toast('تم تعليم الإشعارات كمقروءة'); break;
    case 'open-notif': {
      const n = S.notifs.find(x => x.id === d.id);
      if (n) { n.read = true; openSheet(`<h3>${esc(n.title)}</h3><p class="small mt8">${esc(n.text)}</p><p class="tiny mt12">${esc(n.time)}</p><button class="btn btn-primary btn-block mt20" data-action="close-sheet">حسنًا</button>`); render(); }
      break;
    }
    case 'faq': S.faqOpen = S.faqOpen === Number(d.id) ? -1 : Number(d.id); render(); break;
    case 'contact-chat': openSheet(`<h3>الدعم الفني</h3><p class="small mb16">كيف يمكننا مساعدتك؟</p><div class="card card-flat">المرحبًا بك في دعم واصل الآن. سنرد عليك خلال دقائق.</div><div class="field mt12"><div class="input-wrap"><input placeholder="اكتب رسالتك..."></div></div><button class="btn btn-primary btn-block mt12" data-action="send-chat">إرسال</button>`); break;
    case 'contact-call': toast('جارٍ الاتصال بدعم واصل الآن'); break;

    case 'logout': openSheet(`<h3>تسجيل الخروج</h3><p class="small mt8">هل تريد العودة إلى شاشة تسجيل الدخول؟</p><div class="row mt20" style="gap:8px"><button class="btn btn-ghost grow" data-action="close-sheet">إلغاء</button><button class="btn btn-danger-solid grow" data-action="do-logout">تسجيل الخروج</button></div>`); break;
    case 'do-logout': S.role = null; S.phone = ''; go('/role'); toast('تم تسجيل الخروج'); break;
    case 'reset-demo': seedDemo(); go('/splash'); toast('تمت إعادة تعيين العرض'); break;
    case 'close-sheet': closeSheet(); break;
  }
}

/* ---------------- event wiring ---------------- */
document.addEventListener('click', e => {
  const el = e.target.closest('[data-action],[data-route]');
  if (!el) return;
  if (el.dataset.route && !el.dataset.action) { go(el.dataset.route); return; }
  if (el.dataset.action === 'close-sheet' && el.dataset.route) { closeSheet(); go(el.dataset.route); return; }
  handle(el.dataset.action, el);
});
sheetLayer.addEventListener('click', e => { if (e.target.classList.contains('sheet-backdrop')) closeSheet(); });
document.addEventListener('keydown', e => {
  if (e.key === 'Escape') closeSheet();
  const el = e.target.closest('.role-card');
  if (el && (e.key === 'Enter' || e.key === ' ')) { e.preventDefault(); handle('select-role', el); }
});
document.addEventListener('input', e => {
  if (!e.target.matches('[data-otp]')) return;
  e.target.value = e.target.value.replace(/\D/g, '').slice(0, 1);
  $('#otpErr')?.classList.remove('show');
  if (e.target.value && Number(e.target.dataset.otp) < 3) {
    $(`[data-otp="${Number(e.target.dataset.otp) + 1}"]`)?.focus();
  }
});
document.addEventListener('paste', e => {
  if (!e.target.matches('[data-otp]')) return;
  const txt = (e.clipboardData || window.clipboardData).getData('text').replace(/\D/g, '').slice(0, 4);
  if (!txt) return;
  e.preventDefault();
  $$('[data-otp]').forEach((box, i) => { box.value = txt[i] || ''; });
  $$('[data-otp]')[Math.min(txt.length, 3) - 1]?.focus();
});
$('#phoneInput')?.addEventListener('input', () => {
  $('#phoneWrap')?.classList.remove('error');
  $('#phoneErr')?.classList.remove('show');
});

/* splash auto-advance */
let splashStarted = false;
window.addEventListener('hashchange', () => {
  if (currentRoute() === '/splash' && !splashStarted) {
    splashStarted = true;
    setTimeout(() => { if (currentRoute() === '/splash') go('/onboarding'); }, 1800);
  }
});

/* ---------------- boot ---------------- */
if (!location.hash) location.hash = '#/splash';
render();
