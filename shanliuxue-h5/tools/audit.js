// 全站页面审计（DEMO READY 验收工具）
// 用法：node tools/audit.js [--url http://127.0.0.1:5299/index.html] [--port 9581] [--shots <dir>] [--only student/] [--json out.json] [--vp 390x844]
// 输出：逐路由 × 双视口（390×844 / 375×812）的 JS 错误 / 裂图 / 横向溢出 / 元素越界 / undefined 文案 / 残留「演示」占位入口
//
// 图片/图标专项（IMGFAIL，每个路由每个视口都跑；JSON 里 imgDetail 保留完整明细）：
//   A 校徽/老师头像/排名徽章映射正确且唯一（data-uni / data-teacher / .rk-plate；旧素材 ex-logo-*、school-*、
//     home-rank-badge、ex-the-logo、quiz-teacher、ex-teacher-avatar 越界使用；同一 uid 多处一致）
//   B 图片渲染质量：fill 模式拉伸偏差 >8%；小图（自然宽<200）被放大 >2.5 倍
//   C 图标+文案垂直居中：行向 flex/inline 容器内「1 图标+1 单行文本」，中心偏差 >1.25px（保守探针，多行/绝对定位/负缩进跳过）
//   D 底部 Tab：图标/文案水平居中、图标高度 26±2px、非选中图标等高、间距一致、文案不换行、数量 student5/teacher4
//   E 列表多实体共用同一大图（直接子项≥3、每项最大图≥1600px²、同 src 重复；九宫格图集/ tabbar 排除）
//   F 封面唯一性：student/lectures 按 data-lid 校验 cover-lecture-*；teacher/home 与 student/community 封面去重
//   W 仅警告（不判 FAIL）：大尺寸（≥110px）老师素材疑似详情 hero/装饰位，需人工确认
const { spawn } = require('child_process');
const http = require('http');
const fs = require('fs');
const path = require('path');

const args = process.argv.slice(2);
const arg = (k, d) => { const i = args.indexOf('--' + k); return i >= 0 ? args[i + 1] : d; };
const BASE = arg('url', 'http://127.0.0.1:5299/index.html');
const PORT = +arg('port', 9500 + Math.floor(Math.random() * 400));
const SHOTS = arg('shots', '');
const ONLY = arg('only', '');
const ONLY_VP = arg('vp', '');
const JSONOUT = arg('json', '');
const CHROME = '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome';
const VIEWPORTS = [{ w: 390, h: 844, name: '390x844' }, { w: 375, h: 812, name: '375x812' }].filter((v) => !ONLY_VP || v.name === ONLY_VP);
// 仅作用于含 :id 的路由 key；无参 key（如 student/topic）本身就是有效路由，直接访问
const SAMPLE = {
  'student/university/:id': 'u1', 'student/major/:id': 'm1', 'student/case/:id': 'c1',
  'student/project/:id': 'p1', 'student/teacher/:id': 't1', 'student/teacher-info/:id': 't1',
  'student/booking/:id': 't1', 'student/booking-picker/:id': 't1', 'student/lecture/:id': 'l1',
  'student/post/:id': 'po1', 'student/topic/:id': 't1', 'student/chat/:id': 'ch1',
  'teacher/student/:id': 's1', 'teacher/chat/:id': 'ch1', 'teacher/appt/:id': 'a1'
};

const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
const getJSON = (url) => new Promise((res, rej) => http.get(url, (r) => { let d = ''; r.on('data', (c) => (d += c)); r.on('end', () => res(JSON.parse(d))); }).on('error', rej));

/* ============ 页面内图片/图标检查器（一次性注入，window.__slxImgCheck(routeKey)） ============ */
const CHECKER = `
window.__slxImgCheck = function (routeKey) {
  var R = { A: [], B: [], C: [], D: [], E: [], F: [], W: [], counts: {} };
  R._codes = {};
  function add(cat, code, msg, el) {
    if (R._codes[cat + '|' + code]) return;
    R._codes[cat + '|' + code] = 1;
    var where = '';
    if (el && el.tagName) {
      var s = el.tagName.toLowerCase();
      if (el.id) s += '#' + el.id;
      var c = (typeof el.className === 'string' ? el.className : '').trim().split(/\\s+/).filter(Boolean).slice(0, 2).join('.');
      if (c) s += '.' + c;
      where = ' @' + s;
    }
    R[cat].push(msg + where);
  }
  function vis(el) {
    if (!el || !el.getBoundingClientRect) return false;
    var cs = getComputedStyle(el);
    if (cs.display === 'none' || cs.visibility === 'hidden' || parseFloat(cs.opacity) === 0) return false;
    var r = el.getBoundingClientRect();
    return r.width >= 1 && r.height >= 1;
  }
  var SLX = window.SLX || {};
  var AS = window.SLX_ASSETS || {};
  var rev = {};
  Object.keys(AS).forEach(function (n) { rev[AS[n]] = n; });
  function nameOf(src) {
    if (!src) return '';
    if (rev[src]) return rev[src];
    for (var n in AS) { if (src.indexOf(AS[n]) === 0) return n; }
    return '';
  }
  function uniName(uid) {
    var nm = (SLX.UNI_NAMES && SLX.UNI_NAMES[uid]) || '';
    if (!nm && window.SLX_DATA) {
      var u = (window.SLX_DATA.universities || []).filter(function (x) { return x.id === uid; })[0];
      if (u) nm = u.name || '';
    }
    return nm;
  }
  function tchName(id) {
    if (window.SLX_DATA) {
      var t = (window.SLX_DATA.teachers || []).filter(function (x) { return x.id === id; })[0];
      if (t) return t.name || '';
    }
    return '';
  }

  try {
    /* ---------- A：校徽 / 老师头像 / 排名徽章 ---------- */
    var UNI_LOGOS = SLX.UNI_LOGOS || {}, UNI_MARKS = SLX.UNI_MARKS || {};
    var REAL_NAMES = {};
    Object.keys(UNI_LOGOS).forEach(function (k) { REAL_NAMES[UNI_LOGOS[k]] = 1; });

    var uniState = {};
    document.querySelectorAll('[data-uni]').forEach(function (el) {
      var uid = el.getAttribute('data-uni') || '';
      var logo = el.getAttribute('data-logo') || '';
      var realAsset = UNI_LOGOS[uid] || '';
      var exp = realAsset ? 'real' : 'mono';
      if (logo !== exp) add('A', 'type-' + uid, '校徽类型错误：' + uid + ' data-logo=' + logo + '，应为 ' + exp, el);
      if (realAsset) {
        if (el.getAttribute('data-asset') !== realAsset)
          add('A', 'asset-' + uid, '真校徽 data-asset 错误：「' + el.getAttribute('data-asset') + '」应为「' + realAsset + '」', el);
        var im = el.querySelector('img');
        var want = SLX.img ? SLX.img(realAsset) : '';
        if (!im || im.src !== want)
          add('A', 'imgsrc-' + uid, '真校徽 img src 与映射不一致（' + realAsset + '）', el);
        var nm = uniName(uid);
        if (nm && im && (im.alt || '').indexOf(nm) < 0)
          add('A', 'alt-' + uid, '真校徽 alt 缺校名「' + nm + '」：' + (im.alt || ''), el);
      } else {
        var mark = UNI_MARKS[uid] || '校';
        if (el.getAttribute('data-mark') !== mark)
          add('A', 'mark-' + uid, '字母徽章 data-mark 错误：「' + el.getAttribute('data-mark') + '」应为「' + mark + '」', el);
        var nm2 = uniName(uid);
        var al = el.getAttribute('aria-label') || '';
        if (nm2 && al.indexOf(nm2) < 0)
          add('A', 'aria-' + uid, 'mono 校徽 aria-label 缺校名「' + nm2 + '」：' + al, el);
        var tx = el.querySelector('svg text');
        if (tx && (tx.textContent || '').trim() !== mark)
          add('A', 'svgtext-' + uid, 'mono 校徽 svg 文本错误：「' + (tx.textContent || '').trim() + '」应为「' + mark + '」', el);
      }
      // A5：同一 uid 多处必须一致
      var cur = { logo: logo, asset: el.getAttribute('data-asset') || '', mark: el.getAttribute('data-mark') || '' };
      if (uniState[uid]) {
        var p = uniState[uid];
        if (p.logo !== cur.logo || p.asset !== cur.asset || p.mark !== cur.mark)
          add('A', 'consist-' + uid, '同一院校 ' + uid + ' 多处校徽不一致：' + JSON.stringify(p) + ' vs ' + JSON.stringify(cur), el);
      } else uniState[uid] = cur;
    });

    // A2：真校徽/旧校徽素材的归属
    document.querySelectorAll('img').forEach(function (img) {
      var nm = nameOf(img.src);
      var inUni = img.closest('[data-uni]');
      if (REAL_NAMES[nm]) {
        if (!inUni || inUni.getAttribute('data-asset') !== nm) {
          add('A', 'orphanreal-' + nm + '-' + (inUni ? inUni.getAttribute('data-uni') : 'none'),
            '真校徽图未挂在正确 [data-uni]（' + nm + '）' + (inUni ? '，当前 uid=' + inUni.getAttribute('data-uni') + ' asset=' + inUni.getAttribute('data-asset') : '，无 data-uni 祖先'), img);
        }
      } else if (nm.indexOf('ex-logo-') === 0 || nm.indexOf('school-') === 0) {
        if (!inUni) add('A', 'legacy-' + nm, '旧校徽素材未迁移为 [data-uni]：' + nm, img);
      }
    });

    // A3：老师头像
    document.querySelectorAll('[data-teacher]').forEach(function (el) {
      var id = el.getAttribute('data-teacher') || '';
      var logo = el.getAttribute('data-logo') || '';
      if (id === 't1') {
        if (logo !== 'real') add('A', 't1type', 't1 头像应为 real，实际 ' + logo, el);
        if (el.getAttribute('data-asset') !== 'quiz-teacher')
          add('A', 't1asset', 't1 data-asset 应为 quiz-teacher，实际 ' + el.getAttribute('data-asset'), el);
        var im = el.querySelector('img');
        if (!im || (SLX.img && im.src !== SLX.img('quiz-teacher')))
          add('A', 't1img', 't1 头像 img src 与 quiz-teacher 不一致', el);
        var nm = tchName('t1');
        // alt 可能被业务缩略图覆盖（如订单商品名），映射本身正确；文案可读性仅警告
        if (nm && im && (im.alt || '').indexOf(nm) < 0) add('W', 't1alt', 't1 头像 alt 未含姓名「' + nm + '」（可能是商品/场景缩略图覆盖）：' + (im.alt || ''), el);
      } else {
        if (logo !== 'mono') add('A', 'tchtype-' + id, id + ' 头像应为 mono，实际 ' + logo, el);
        var nm2 = tchName(id);
        var expCh = nm2 ? nm2.slice(0, 1) : ((el.getAttribute('aria-label') || '').slice(0, 1));
        if (el.getAttribute('data-mark') !== expCh)
          add('A', 'tchmark-' + id, id + ' mono data-mark 应为首字「' + expCh + '」，实际「' + el.getAttribute('data-mark') + '」', el);
        var al = el.getAttribute('aria-label') || '';
        if (nm2 && al.indexOf(nm2) < 0) add('W', 'tcharia-' + id, id + ' aria-label 未含姓名（可能被业务文案覆盖）：' + al, el);
        var tx = el.querySelector('svg text');
        if (tx && (tx.textContent || '').trim() !== expCh)
          add('A', 'tchsvg-' + id, id + ' svg 文本应为「' + expCh + '」，实际「' + (tx.textContent || '').trim() + '」', el);
      }
    });
    // A3 越界老师素材（小尺寸=列表/头像位；大尺寸=疑似 hero 装饰，降级 W 人工确认）
    var AVATAR_ASSETS = { 'quiz-teacher': 1, 'ex-teacher-avatar': 1 };
    document.querySelectorAll('img').forEach(function (img) {
      var nm = nameOf(img.src);
      if (!AVATAR_ASSETS[nm]) return;
      if (img.closest('[data-teacher="t1"]')) return;
      var r = img.getBoundingClientRect();
      var big = r.width >= 110 || r.height >= 110;
      var msg = (big ? '大尺寸老师素材（疑似详情大图/装饰，需人工确认）：' : '非 t1 头像位出现老师头像素材：') + nm + ' ' + Math.round(r.width) + 'x' + Math.round(r.height);
      add(big ? 'W' : 'A', 'avatar-' + nm + (big ? '-big' : ''), msg, img);
    });

    // A4：排名徽章
    var RANK_TXT = { qs: 'QS', the: 'THE', usn: 'USN' };
    var bgByRank = {};
    document.querySelectorAll('.rk-plate').forEach(function (p) {
      var rank = p.getAttribute('data-rank') || '';
      if (!RANK_TXT[rank]) { add('A', 'rankbad-' + rank, '排名徽章 data-rank 非法：' + rank, p); return; }
      var b = p.querySelector('b');
      if ((b ? (b.textContent || '').trim() : '') !== RANK_TXT[rank])
        add('A', 'ranktxt-' + rank, '排名徽章文本应为 ' + RANK_TXT[rank] + '，实际「' + (b ? b.textContent : '无 b') + '」', p);
      var bg = getComputedStyle(p).backgroundImage.replace(/\\s+/g, '');
      if (bg && bg !== 'none') { bgByRank[rank] = bgByRank[rank] || {}; bgByRank[rank][bg] = 1; }
    });
    var rks = Object.keys(bgByRank);
    for (var i = 0; i < rks.length; i++) for (var j = i + 1; j < rks.length; j++) {
      for (var bgk in bgByRank[rks[i]]) if (bgByRank[rks[j]][bgk])
        add('A', 'rankbg-' + rks[i] + '-' + rks[j], '不同排名徽章背景图相同：' + rks[i] + ' 与 ' + rks[j], null);
    }
    document.querySelectorAll('img').forEach(function (img) {
      var nm = nameOf(img.src);
      if (nm === 'home-rank-badge' || nm === 'ex-the-logo')
        add('A', 'oldrank-' + nm, '旧排名徽章素材未清除：' + nm, img);
    });

    /* ---------- B：图片质量 ---------- */
    document.querySelectorAll('img').forEach(function (img) {
      var r = img.getBoundingClientRect();
      if (r.width < 2 || r.height < 2) return;
      if (!img.naturalWidth || !img.naturalHeight) return;
      var fit = getComputedStyle(img).objectFit || 'fill';
      if (fit === 'fill') {
        var drift = (r.width / r.height) / (img.naturalWidth / img.naturalHeight) - 1;
        if (Math.abs(drift) > 0.08)
          add('B', 'stretch-' + nameOf(img.src) + '-' + Math.round(r.width) + 'x' + Math.round(r.height),
            '图片拉伸变形：渲染 ' + Math.round(r.width) + 'x' + Math.round(r.height) + '，自然 ' + img.naturalWidth + 'x' + img.naturalHeight + '，偏差 ' + Math.round(drift * 100) + '%', img);
      }
      if (r.width > img.naturalWidth * 2.5 && img.naturalWidth < 200)
        add('B', 'upscale-' + nameOf(img.src), '小图放大：自然宽 ' + img.naturalWidth + 'px，渲染宽 ' + Math.round(r.width) + 'px', img);
    });

    /* ---------- C：图标+文案垂直居中 ---------- */
    function iconOf(child) {
      if (!child || child.nodeType !== 1) return null;
      var tag = (child.tagName || '').toLowerCase(); // SVG 元素 tagName 为小写 svg
      var r = child.getBoundingClientRect();
      if (tag === 'svg') {
        if ((child.classList && child.classList.contains('ic')) || (r.width <= 28 && r.height <= 28))
          return { el: child, r: r };
        return null;
      }
      if (tag === 'img') {
        if (r.width <= 32 && r.height <= 32) return { el: child, r: r };
        return null;
      }
      if (/^(span|i|b|em|a)$/.test(tag)) {
        if ((child.textContent || '').trim()) return null;
        var sv = child.querySelectorAll('svg'), im = child.querySelectorAll('img');
        if (sv.length + im.length === 1 && child.children.length <= 1) {
          var ic = sv[0] || im[0];
          var ir = ic.getBoundingClientRect();
          if (ir.width <= 32 && ir.height <= 32) return { el: ic, r: ir };
        }
      }
      return null;
    }
    var frameC = document.querySelector('.frame') || document.body;
    var allC = frameC.querySelectorAll('*');
    for (var ci = 0; ci < allC.length; ci++) {
      var el = allC[ci];
      if (!vis(el)) continue;
      if (el.closest('.tabbar')) continue;
      var cs = getComputedStyle(el);
      var disp = cs.display;
      var rowFlex = disp.indexOf('flex') >= 0 && cs.flexDirection !== 'column';
      var inlineIcon = (disp === 'inline' || disp === 'inline-block') && el.querySelector(':scope > svg');
      if (!rowFlex && !inlineIcon) continue;
      R.counts.cCand = (R.counts.cCand || 0) + 1;

      var iconUnit = null, textUnit = null, textKids = 0;
      var nodes = el.childNodes;
      for (var ni = 0; ni < nodes.length; ni++) {
        var nd = nodes[ni];
        if (nd.nodeType === 3) {
          if (nd.nodeValue.trim()) { textKids++; if (!textUnit) textUnit = { node: nd, isText: true }; }
          continue;
        }
        if (nd.nodeType !== 1) continue;
        var ccs = getComputedStyle(nd);
        if (ccs.display === 'none' || ccs.visibility === 'hidden') continue;
        var icn = iconOf(nd);
        if (icn && !iconUnit) iconUnit = { el: nd, icon: icn };
        if ((nd.innerText || nd.textContent || '').trim().length > 0) {
          textKids++;
          if (!textUnit) textUnit = { node: nd, isText: false };
        }
      }
      if (!iconUnit || textKids !== 1 || !textUnit) continue;
      if (getComputedStyle(iconUnit.icon.el).position === 'absolute') continue;
      var ir = iconUnit.icon.r;
      if (ir.width < 2 || ir.height < 2) continue;

      var tr = null;
      try {
        var rg = document.createRange();
        rg.selectNodeContents(textUnit.node);
        tr = rg.getBoundingClientRect();
      } catch (e) { tr = null; }
      if (!tr || tr.width < 1 || tr.height < 1) continue;
      if (!textUnit.isText) {
        var tcs = getComputedStyle(textUnit.node);
        var lh = parseFloat(tcs.lineHeight);
        if (!isFinite(lh) || lh <= 0) lh = parseFloat(tcs.fontSize) * 1.2;
        if (tr.height > lh * 1.6) continue; // 多行文本（title+desc）跳过
        if (parseFloat(tcs.textIndent) < 0) continue; // 负缩进等特殊排版
      }
      R.counts.cPair = (R.counts.cPair || 0) + 1;
      var diff = Math.abs(((ir.top + ir.bottom) / 2) - ((tr.top + tr.bottom) / 2));
      if (diff > 1.25) {
        var snippet = ((textUnit.node.innerText || textUnit.node.nodeValue) || '').replace(/\\s+/g, ' ').trim().slice(0, 16);
        add('C', 'align-' + el.tagName + '-' + snippet, '图标文案垂直偏移 ' + diff.toFixed(1) + 'px（' + snippet + '）', el);
      }
    }

    /* ---------- D：底部 Tab ---------- */
    var tabbar = document.querySelector('.tabbar');
    if (tabbar) {
      var tabs = Array.prototype.slice.call(tabbar.querySelectorAll('.tab'));
      var expectTab = routeKey.indexOf('teacher/') === 0 ? 4 : 5;
      if (tabs.length !== expectTab) add('D', 'count', 'Tab 数量应为 ' + expectTab + '，实际 ' + tabs.length, tabbar);
      var offH = [], gaps = [];
      tabs.forEach(function (tab) {
        var tr = tab.getBoundingClientRect();
        var ic = tab.querySelector('img,svg');
        var sp = null;
        var spans = tab.querySelectorAll('span');
        for (var si = 0; si < spans.length; si++) if ((spans[si].textContent || '').trim()) { sp = spans[si]; break; }
        if (!ic) { add('D', 'noicon-' + (sp ? sp.textContent : ''), 'Tab 缺图标：' + (sp ? sp.textContent : '?'), tab); return; }
        if (!sp) { add('D', 'notext', 'Tab 缺文案', tab); return; }
        var ir = ic.getBoundingClientRect(), sr = sp.getBoundingClientRect();
        var tcx = tr.left + tr.width / 2;
        var icx = ir.left + ir.width / 2, tx = sr.left + sr.width / 2;
        if (Math.abs(icx - tcx) > 1.0)
          add('D', 'iconx-' + sp.textContent, '图标水平中心偏差 ' + Math.abs(icx - tcx).toFixed(1) + 'px：' + sp.textContent, tab);
        if (Math.abs(tx - tcx) > 1.0)
          add('D', 'textx-' + sp.textContent, '文案水平中心偏差 ' + Math.abs(tx - tcx).toFixed(1) + 'px：' + sp.textContent, tab);
        if ((ic.tagName || '').toLowerCase() === 'img' && (ir.height < 24 || ir.height > 28))
          add('D', 'iconh-' + sp.textContent, 'Tab 图标高度 ' + ir.height.toFixed(0) + 'px（应 26±2）：' + sp.textContent, tab);
        if (!tab.classList.contains('on')) offH.push(ir.height);
        gaps.push({ t: sp.textContent || '', g: sr.top - ir.bottom });
        if (sp.getClientRects().length > 1 || sp.scrollHeight > sp.clientHeight + 2)
          add('D', 'wrap-' + sp.textContent, 'Tab 文案换行：' + sp.textContent, tab);
      });
      if (offH.length >= 2 && Math.max.apply(null, offH) - Math.min.apply(null, offH) > 1)
        add('D', 'hagediff', '非选中 Tab 图标高度不一致：' + offH.map(function (h) { return h.toFixed(1); }).join('/') + 'px', tabbar);
      if (gaps.length >= 2) {
        var gs = gaps.map(function (x) { return x.g; });
        if (Math.max.apply(null, gs) - Math.min.apply(null, gs) > 1)
          add('D', 'gapdiff', 'Tab 图标文案间距不一致：' + gaps.map(function (x) { return x.t + '=' + x.g.toFixed(1); }).join(', '), tabbar);
      }
    }

    /* ---------- E：列表共用大图 ---------- */
    var frameE = document.querySelector('.frame') || document.body;
    var containers = frameE.querySelectorAll('*');
    for (var ei = 0; ei < containers.length; ei++) {
      var box = containers[ei];
      if (box.closest('.tabbar')) continue;
      var kids = Array.prototype.slice.call(box.children);
      if (kids.length < 3) continue;
      var imgKids = 0, entries = [];
      for (var ki = 0; ki < kids.length; ki++) {
        var ch = kids[ki];
        if ((ch.tagName || '').toLowerCase() === 'img') imgKids++;
        if (!vis(ch)) continue;
        var ims = ch.querySelectorAll('img');
        var best = null, bestArea = 0;
        for (var ii = 0; ii < ims.length; ii++) {
          var ir2 = ims[ii].getBoundingClientRect();
          if (ir2.width < 2 || ir2.height < 2) continue;
          var area = ir2.width * ir2.height;
          if (area > bestArea) { bestArea = area; best = ims[ii]; }
        }
        if (best && bestArea >= 1600) entries.push({ name: nameOf(best.src) || best.src });
      }
      if (entries.length < 3) continue;
      if (imgKids / kids.length > 0.5) continue; // 图集/九宫格（直接子项本身就是 img）
      var freq = {};
      entries.forEach(function (e) { var k = e.name; freq[k] = (freq[k] || 0) + 1; });
      var dups = Object.keys(freq).filter(function (k) { return freq[k] >= 2; });
      if (dups.length) {
        var desc = dups.slice(0, 3).map(function (k) { return (nameOf(k) || k.slice(-32)) + '×' + freq[k]; }).join(', ');
        add('E', 'dup-' + desc.slice(0, 60), '列表 ' + entries.length + ' 个条目存在共用图片：' + desc, box);
      }
    }

    /* ---------- F：指定页面封面唯一性 / 映射 ---------- */
    if (routeKey === 'student/lectures') {
      var cards = document.querySelectorAll('.ex-lec-card');
      var lecSeen = {};
      cards.forEach(function (card) {
        var lid = card.getAttribute('data-lid') || '';
        var im = card.querySelector('.ex-lec-cover img') || card.querySelector('img');
        if (!im) return;
        var nm = nameOf(im.src);
        var exp = SLX.LECTURE_COVERS ? SLX.LECTURE_COVERS[lid] : '';
        if (exp && (SLX.img ? im.src !== SLX.img(exp) : true))
          add('F', 'lecmap-' + lid, '讲座 ' + lid + ' 封面应为 ' + exp + '，实际「' + (nm || im.src.slice(-40)) + '」', im);
        var k = nm || im.src;
        if (lecSeen[k]) add('F', 'lecdup-' + k, '讲座封面重复：' + (nm || k.slice(-32)), im);
        lecSeen[k] = 1;
      });
      R.counts.lecCards = cards.length;
    }
    if (routeKey === 'teacher/home') {
      var tcSeen = {};
      document.querySelectorAll('.tc-feed .tc-card-img img').forEach(function (im) {
        var k = nameOf(im.src) || im.src;
        if (tcSeen[k]) add('F', 'tcdup-' + k, '老师端 feed 封面重复：' + (nameOf(im.src) || k.slice(-32)), im);
        tcSeen[k] = 1;
      });
      R.counts.tcCovers = Object.keys(tcSeen).length;
    }
    if (routeKey === 'student/community') {
      var soSeen = {};
      document.querySelectorAll('.so-card-img img').forEach(function (im) {
        var k = nameOf(im.src) || im.src;
        if (soSeen[k]) add('F', 'sodup-' + k, '圈子封面重复：' + (nameOf(im.src) || k.slice(-32)), im);
        soSeen[k] = 1;
      });
      R.counts.soCovers = Object.keys(soSeen).length;
    }

    R.counts.uni = document.querySelectorAll('[data-uni]').length;
    R.counts.teacher = document.querySelectorAll('[data-teacher]').length;
    R.counts.plates = document.querySelectorAll('.rk-plate').length;
    R.counts.imgs = document.querySelectorAll('img').length;
    R.counts.tabs = document.querySelectorAll('.tabbar .tab').length;
  } catch (e) {
    R.error = (e && e.message) || String(e);
  }
  delete R._codes;
  return R;
};
`;

(async () => {
  if (SHOTS) fs.mkdirSync(SHOTS, { recursive: true });
  const chrome = spawn(CHROME, ['--headless=new', '--disable-gpu', '--no-first-run', '--no-default-browser-check',
    '--remote-debugging-port=' + PORT, '--user-data-dir=/tmp/slx-audit-' + PORT + '-' + Date.now(), '--window-size=390,844', '--hide-scrollbars', 'about:blank'], { stdio: 'ignore' });
  let wsUrl;
  for (let i = 0; i < 50; i++) {
    try { const list = await getJSON('http://127.0.0.1:' + PORT + '/json/list'); const p = list.find((t) => t.type === 'page'); if (p) { wsUrl = p.webSocketDebuggerUrl; break; } } catch (e) {}
    await sleep(300);
  }
  if (!wsUrl) { console.error('NO_CHROME (port ' + PORT + ')'); process.exit(2); }
  const ws = new WebSocket(wsUrl);
  let id = 0; const pending = new Map(); let errors = [];
  ws.onmessage = (ev) => {
    const m = JSON.parse(ev.data);
    if (m.id && pending.has(m.id)) { pending.get(m.id)(m); pending.delete(m.id); }
    if (m.method === 'Runtime.exceptionThrown') errors.push('EXC: ' + (m.params.exceptionDetails.exception?.description || m.params.exceptionDetails.text).split('\n')[0]);
    if (m.method === 'Runtime.consoleAPICalled' && m.params.type === 'error') errors.push('CONSOLE: ' + m.params.args.map((a) => a.value || a.description).join(' ').split('\n')[0]);
  };
  await new Promise((r) => (ws.onopen = r));
  const send = (method, params = {}) => new Promise((r) => { const i = ++id; pending.set(i, r); ws.send(JSON.stringify({ id: i, method, params })); });
  const ev = async (expr) => { const r = await send('Runtime.evaluate', { expression: expr, awaitPromise: true, returnByValue: true }); return r.result?.result?.value; };
  const shot = async (file) => { const r = await send('Page.captureScreenshot', { format: 'png' }); fs.writeFileSync(file, Buffer.from(r.result.data, 'base64')); };
  await send('Page.enable'); await send('Runtime.enable');

  const PROBLEM = [];
  const IMG_STATS = {};
  ['A', 'B', 'C', 'D', 'E', 'F', 'W'].forEach((c) => { IMG_STATS[c] = { n: 0, routes: [] }; });
  let totalChecks = 0, first = true, routes = [];
  for (const vp of VIEWPORTS) {
    await send('Emulation.setDeviceMetricsOverride', { width: vp.w, height: vp.h, deviceScaleFactor: 2, mobile: true });
    await send('Page.navigate', { url: BASE + '#/login' });
    await sleep(800);
    for (let i = 0; i < 30; i++) { if (await ev(`!!(window.SLX && SLX.views && Object.keys(SLX.views).length)`)) break; await sleep(300); }
    await sleep(400);
    if (first) {
      await ev(`(() => { try { localStorage.removeItem('slx_h5_state_v1'); } catch(e){} SLX.state.loggedIn = true; SLX.state.agreed = true; SLX.state.role = 'student'; SLX.save(); return 1; })()`);
      routes = JSON.parse(await ev(`JSON.stringify(Object.keys(SLX.views))`));
      await ev(CHECKER);
      first = false;
    } else {
      await ev(`(() => { try { localStorage.removeItem('slx_h5_state_v1'); } catch(e){} SLX.state.loggedIn = true; SLX.state.agreed = true; SLX.state.role = 'student'; SLX.save(); return 1; })()`);
      await ev(CHECKER);
    }
    for (const key of routes) {
      if (ONLY && !key.includes(ONLY)) continue;
      let p = key;
      if (key.includes(':id')) p = SAMPLE[key] ? key.replace(':id', SAMPLE[key]) : key.replace(':id', '1');
      errors = [];
      await ev(`SLX.state.role = ${JSON.stringify(key.startsWith('teacher/') ? 'teacher' : 'student')}; SLX.state.teacherVerified = true; location.hash = '#/${p}'; 1`);
      await sleep(430);
      const res = JSON.parse(await ev(`(async () => {
        await new Promise(r => setTimeout(r, 420));
        await new Promise(r => { const t = Date.now(); (function q(){ const im = [...document.querySelectorAll('img')]; if (im.every(i => i.complete) || Date.now() - t > 8000) r(); else setTimeout(q, 100); })(); });
        const vw = window.innerWidth;
        const imgs = [...document.querySelectorAll('img')];
        // loading="lazy" 且仍在视口外（含 300px 预加载边距）的图片浏览器尚未发起请求，不算裂图
        const lazyPending = i => i.loading === 'lazy' && !i.complete && i.getBoundingClientRect().top > window.innerHeight + 300;
        const broken = imgs.filter(i => i.getAttribute('src') && (!i.complete || i.naturalWidth === 0) && !lazyPending(i)).map(i => (i.getAttribute('src') || '').slice(0, 80));
        const emptySrc = imgs.filter(i => !i.getAttribute('src')).length;
        const doc = document.documentElement;
        const frame = document.querySelector('.frame');
        const txt = (document.getElementById('app')?.innerText || '');
        const bad = [];
        document.querySelectorAll('.frame *').forEach(el => {
          const cs = getComputedStyle(el);
          if (cs.display === 'none' || cs.visibility === 'hidden' || +cs.opacity === 0) return;
          const r = el.getBoundingClientRect();
          if (r.width < 1 || r.height < 1) return;
          if (r.right > vw + 1.5 || r.left < -1.5) {
            let par = el.parentElement, scroll = false;
            while (par && par !== document.body) { const pcs = getComputedStyle(par); if (/(auto|scroll)/.test(pcs.overflowX + pcs.overflow)) { scroll = true; break; } par = par.parentElement; }
            if (scroll) return;
            if (el.closest('.tabbar')) return;
            bad.push((typeof el.className === 'string' && el.className.trim() ? '.' + el.className.trim().split(/\\s+/).join('.') : el.tagName) + '[' + Math.round(r.left) + '..' + Math.round(r.right) + ']');
          }
        });
        const demoBtns = [...document.querySelectorAll('[onclick*="演示"]')].map(e => (e.innerText || '').trim().slice(0, 18)).filter(Boolean);
        let img = null;
        try { img = window.__slxImgCheck ? window.__slxImgCheck(${JSON.stringify(key)}) : null; } catch (e) { img = { error: String(e) }; }
        return JSON.stringify({
          len: txt.trim().length,
          undef: /undefined|NaN/.test(txt),
          broken, emptySrc,
          docOverflow: doc.scrollWidth - vw,
          frameOverflow: frame ? frame.scrollWidth - frame.clientWidth : 0,
          bad: bad.slice(0, 6),
          demoBtns: demoBtns.slice(0, 6),
          hasTab: !!document.querySelector('.tabbar'),
          errPage: /页面渲染出错|页面不存在/.test(txt),
          img
        });
      })()`));
      totalChecks++;
      const issues = [];
      const warns = [];
      if (res.errPage) issues.push('渲染出错页');
      if (res.len < 20) issues.push('内容为空 len=' + res.len);
      if (res.undef) issues.push('含 undefined/NaN 文案');
      if (res.broken.length) issues.push('裂图 ' + res.broken.length + ' 张');
      if (res.emptySrc) issues.push('空 src 图片 ' + res.emptySrc + ' 张');
      if (res.docOverflow > 1) issues.push('页面横向溢出 ' + res.docOverflow + 'px');
      if (res.frameOverflow > 1) issues.push('frame 横向溢出 ' + res.frameOverflow + 'px');
      if (res.bad.length) issues.push('元素越界 ' + res.bad.join(', '));
      if (errors.length) issues.push('JS 错误 ' + errors.slice(0, 2).join(' | '));

      // 图片/图标专项
      const imgDetail = res.img || null;
      if (imgDetail && imgDetail.error) issues.push('图片检查器异常: ' + imgDetail.error);
      if (imgDetail) {
        for (const c of ['A', 'B', 'C', 'D', 'E', 'F']) {
          const arr = imgDetail[c] || [];
          if (arr.length) {
            IMG_STATS[c].n += arr.length;
            if (IMG_STATS[c].routes.length < 10) IMG_STATS[c].routes.push(p);
            const sample = arr.slice(0, 3).map((x) => (x.length > 150 ? x.slice(0, 150) + '…' : x)).join(' | ');
            issues.push('IMGFAIL[' + c + ']×' + arr.length + ': ' + sample + (arr.length > 3 ? ' …' : ''));
          }
        }
        const w = imgDetail.W || [];
        if (w.length) {
          IMG_STATS.W.n += w.length;
          if (IMG_STATS.W.routes.length < 10) IMG_STATS.W.routes.push(p);
          warns.push('IMGWARN×' + w.length + ': ' + w.slice(0, 2).join(' | '));
        }
      }
      if (issues.length) PROBLEM.push({ route: p, vp: vp.name, issues, img: imgDetail });
      if (res.demoBtns.length) warns.push('残留演示占位入口: ' + res.demoBtns.join(' / '));
      if (warns.length) PROBLEM.push({ route: p, vp: vp.name, warn: true, issues: warns });
      if (SHOTS && vp.name === VIEWPORTS[0].name) await shot(path.join(SHOTS, p.replace(/\//g, '_') + '.png'));
    }
  }
  ws.close(); chrome.kill();
  const hard = PROBLEM.filter((x) => !x.warn);
  const soft = PROBLEM.filter((x) => x.warn);
  console.log('AUDIT routes=' + routes.length + ' viewports=' + VIEWPORTS.length + ' checks=' + totalChecks);
  console.log('IMG stats: ' + ['A', 'B', 'C', 'D', 'E', 'F'].map((c) => c + '=' + IMG_STATS[c].n).join(' ') + ' (W=' + IMG_STATS.W.n + ')');
  for (const p of hard) console.log('FAIL [' + p.vp + '] ' + p.route + ' :: ' + p.issues.join(' ; '));
  for (const p of soft) console.log('WARN [' + p.vp + '] ' + p.route + ' :: ' + p.issues.join(' ; '));
  if (JSONOUT) {
    fs.writeFileSync(JSONOUT, JSON.stringify({
      routes: routes.length, checks: totalChecks,
      imgStats: IMG_STATS,
      fail: hard, warn: soft
    }, null, 1));
  }
  console.log(hard.length ? 'AUDIT FAIL (' + hard.length + ')' : 'AUDIT PASS' + (soft.length ? '（仍有 ' + soft.length + ' 条 WARN）' : ''));
  process.exit(hard.length ? 1 : 0);
})();
