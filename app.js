/* GroupText UI prototype — local-only demonstration. No SMS is sent. */
const $ = (selector, root = document) => root.querySelector(selector);
const $$ = (selector, root = document) => [...root.querySelectorAll(selector)];
const esc = (value = '') => String(value).replace(/[&<>"']/g, ch => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[ch]));
const icon = (name, cls = '') => `<svg class="icon ${cls}" aria-hidden="true"><use href="#i-${name}"></use></svg>`;
const phone = n => `+1 ${['416','647','905','289'][n % 4]}-555-${String(1001 + n).padStart(4,'0')}`;

const names = [
  'Alice Johnson','Bob Smith','Charlie Lee','David Brown','Emma White','Frank Wilson','Grace Chen','Henry Patel',
  'Isabella Martin','Jack Thompson','Kate Robinson','Liam Walker','Mia Young','Noah Allen','Olivia King','Peter Wright',
  'Quinn Scott','Ryan Green','Sophia Baker','Thomas Adams','Uma Clark','Victor Lewis','Wendy Hall','Xavier Turner',
  'Yara Hill','Zoe Nelson','Aaron Perez','Bella Roberts','Caleb Murphy','Diana Cook','Evan Rogers','Fiona Reed',
  'George Bell','Holly Cox','Ian Ward','Julia Brooks','Kevin Price','Laura Bennett','Marcus Wood','Nina Gray'
];
const contacts = names.map((name, i) => ({
  id: `c${i+1}`, name, phone: phone(i), groups: [], source: 'directory'
}));
const byIds = (from, to) => contacts.filter((_, i) => i + 1 >= from && i + 1 <= to).map(c => c.id);
const groupData = [
  {id:'family', name:'Family', memberIds:byIds(1,8)},
  {id:'friends', name:'Friends', memberIds:byIds(1,15)},
  {id:'volunteers', name:'Volunteers', memberIds:byIds(10,33)},
  {id:'work', name:'Work', memberIds:byIds(20,31)}
];
contacts.forEach(contact => {
  contact.groups = groupData.filter(g => g.memberIds.includes(contact.id)).map(g => g.id);
});
const templates = [
  {id:'t1', name:'Event reminder', body:"Don't forget our event this weekend! Looking forward to seeing everyone.", favorite:true, updated:1},
  {id:'t2', name:'Family update', body:'Just a quick update for everyone. Hope you are all doing well!', favorite:false, updated:2},
  {id:'t3', name:'Meeting reminder', body:'Our meeting is tomorrow. Please let me know if you cannot attend.', favorite:false, updated:3},
  {id:'t4', name:'Birthday message', body:'Happy Birthday! Hope you have a wonderful day.', favorite:false, updated:4},
  {id:'t5', name:'General announcement', body:"Here's an important update for everyone. More details to follow.", favorite:false, updated:5},
  {id:'t6', name:'Holiday greeting', body:'Wishing you a happy holiday and a wonderful time with family.', favorite:true, updated:6}
];
const history = [
  {id:'h1', message:'Hello everyone! A quick reminder about our family dinner this Sunday at 6 PM. Hope to see you there!', preview:'Hello everyone! A quick reminder…', recipients:8, sent:8, failed:0, failedIds:[], status:'Completed', when:'Today · 10:42 AM'},
  {id:'h2', message:"Don't forget our event this weekend! Please arrive by 9:30 AM so we can get started on time.", preview:"Don't forget our event this weekend…", recipients:12, sent:11, failed:1, failedIds:['c3'], status:'1 failed', when:'Yesterday · 4:18 PM'}
];
const phoneContacts = [
  {id:'p1', name:'Alice Johnson', phone:'+1 (416) 555-1001'},
  {id:'p2', name:'Morgan Davis', phone:'+1 416-555-1041'},
  {id:'p3', name:'Riley Morgan', phone:'+1 647-555-1042'},
  {id:'p4', name:'Sam Taylor', phone:'+1 905-555-1043'},
  {id:'p5', name:'Taylor Kim', phone:'+1 289-555-1044'}
];

const countryOptions = [
  {code:'CA', name:'Canada', dial:'+1'},
  {code:'US', name:'United States', dial:'+1'},
  {code:'GB', name:'United Kingdom', dial:'+44'},
  {code:'AU', name:'Australia', dial:'+61'},
  {code:'NZ', name:'New Zealand', dial:'+64'},
  {code:'IN', name:'India', dial:'+91'},
  {code:'PK', name:'Pakistan', dial:'+92'},
  {code:'BD', name:'Bangladesh', dial:'+880'},
  {code:'CN', name:'China', dial:'+86'},
  {code:'HK', name:'Hong Kong', dial:'+852'},
  {code:'JP', name:'Japan', dial:'+81'},
  {code:'KR', name:'South Korea', dial:'+82'},
  {code:'PH', name:'Philippines', dial:'+63'},
  {code:'SG', name:'Singapore', dial:'+65'},
  {code:'MY', name:'Malaysia', dial:'+60'},
  {code:'ID', name:'Indonesia', dial:'+62'},
  {code:'TH', name:'Thailand', dial:'+66'},
  {code:'FR', name:'France', dial:'+33'},
  {code:'DE', name:'Germany', dial:'+49'},
  {code:'IE', name:'Ireland', dial:'+353'},
  {code:'IT', name:'Italy', dial:'+39'},
  {code:'NL', name:'Netherlands', dial:'+31'},
  {code:'ES', name:'Spain', dial:'+34'},
  {code:'AE', name:'United Arab Emirates', dial:'+971'},
  {code:'MX', name:'Mexico', dial:'+52'},
  {code:'BR', name:'Brazil', dial:'+55'},
  {code:'ZA', name:'South Africa', dial:'+27'}
];
const simOptions = [
  {value:'device-default', label:'Device default SIM'},
  {value:'sim-1', label:'SIM 1'},
  {value:'sim-2', label:'SIM 2'}
];
let activeHeaderBack = false;

const state = {
  screen: 'home', navigationStack: [], draft: '', selectedTemplateId: null,
  selectedGroups: [], match: 'OR',
  manualAdds: [], exclusions: [], audienceFilter: 'all',
  audienceSort: 'az', audienceSearch: '', contactSearch: '', groupSearch: '', templateSearch: '',
  selectedContactId: null, selectedGroupId: null, selectedTemplateIdForEdit: null, contactGroupSelection: [],
  addRecipientSearch: '', addContactGroups: [], selectedPhoneIds: [], audienceOnlyContacts: [],
  saveManualRecipientToContacts: false, sendMessage: '', sendOriginScreen: 'review',
  csvRows: [
    {id:'csv1', name:'Alice Johnson', phone:'+1 416-555-1001', selected:true, removed:false, assignedGroups:['volunteers']},
    {id:'csv2', name:'Bob Smith', phone:'+1 647-555-1002', selected:true, removed:false, assignedGroups:['work']},
    {id:'csv3', name:'New Contact', phone:'+1 905-555-1088', selected:true, removed:false, assignedGroups:[]},
    {id:'csv4', name:'Invalid Example', phone:'123', selected:true, removed:false, assignedGroups:[]}
  ],
  csvGroups: ['friends'], csvSearch: '', csvFileName: '', csvMessage: '',
  groupDraftName: '', templateDraftName: '', templateDraftBody: '', templateDraftFavorite: false,
  simPreference: 'device-default', defaultCountry: 'CA',
  toast: '', toastTimer: null, sendingTimer: null,
  sendBatch: [], sendIndex: 0, sendTotal: 0, sendSent: 0, sendFailed: [], sendCancelled: false,
  sendIsRetry: false, sendStatuses: [], lastResult: null
};

function normalizePhone(value) { return String(value || '').replace(/\D/g, '').replace(/^1(?=\d{10}$)/, ''); }
function getDefaultCountry() { return countryOptions.find(country => country.code === state.defaultCountry) || countryOptions[0]; }
function formatPhoneForDefaultCountry(value) {
  const raw = String(value || '').trim();
  if (!raw || raw.startsWith('+')) return raw;
  let digits = raw.replace(/\D/g, '');
  if (!digits) return raw;
  if (digits.startsWith('00')) return `+${digits.slice(2)}`;
  const dial = getDefaultCountry().dial.replace(/\D/g, '');
  const alreadyInternational = digits.startsWith(dial) && digits.length > dial.length + 7;
  if (alreadyInternational) return `+${digits}`;
  if (digits.startsWith('0')) digits = digits.slice(1);
  return `+${dial} ${digits}`;
}
function selectedSimLabel() {
  return simOptions.find(option => option.value === state.simPreference)?.label || simOptions[0].label;
}
function saveUiPreferences() {
  try {
    const current = JSON.parse(localStorage.getItem('grouptext-prototype-ui') || '{}');
    localStorage.setItem('grouptext-prototype-ui', JSON.stringify({
      ...current,
      draft: state.draft,
      simPreference: state.simPreference,
      defaultCountry: state.defaultCountry
    }));
  } catch (_) {}
}
function defaultCountryHint() {
  const country = getDefaultCountry();
  return `Local numbers use ${country.name} ${country.dial}.`;
}
function getContact(id) { return contacts.find(c => c.id === id) || state.audienceOnlyContacts.find(c => c.id === id); }
function getGroup(id) { return groupData.find(g => g.id === id); }
function getTemplate(id) { return templates.find(t => t.id === id); }
function contactLabel(id) { const c = getContact(id); return c ? c.name : 'Unknown contact'; }
function toast(message) {
  state.toast = message;
  clearTimeout(state.toastTimer);
  renderToast();
  state.toastTimer = setTimeout(() => { state.toast = ''; renderToast(); }, 2600);
}
function renderToast() {
  const old = $('.toast');
  if (old) old.remove();
  if (!state.toast) return;
  const node = document.createElement('div'); node.className = 'toast'; node.textContent = state.toast;
  $('#app').appendChild(node);
}
function uniqueByPhone(ids) {
  const seen = new Set();
  return ids.filter(id => {
    const c = getContact(id); if (!c) return false;
    const key = normalizePhone(c.phone) || `id:${id}`;
    if (seen.has(key)) return false; seen.add(key); return true;
  });
}
function groupMatches() {
  if (!state.selectedGroups.length) return [];
  const selected = state.selectedGroups.map(id => getGroup(id)).filter(Boolean);
  if (!selected.length) return [];
  if (state.match === 'AND') return uniqueByPhone(selected[0].memberIds.filter(id => selected.every(g => g.memberIds.includes(id))));
  return uniqueByPhone(selected.flatMap(g => g.memberIds));
}
function audienceCandidates() { return uniqueByPhone([...groupMatches(), ...state.manualAdds]); }
function audienceFinalIds() { return audienceCandidates().filter(id => !state.exclusions.includes(id)); }
function audienceCount() { return audienceFinalIds().length; }
function recipientSource(id) {
  if (state.manualAdds.includes(id) && !groupMatches().includes(id)) return 'manual';
  return 'group';
}
function candidateGroupNames(id) {
  const selected = state.selectedGroups.map(gid => getGroup(gid)).filter(g => g && g.memberIds.includes(id)).map(g => g.name);
  return selected;
}
function deltaCounts() {
  const groupIds = groupMatches();
  const candidates = audienceCandidates();
  const excludedIds = candidates.filter(id => state.exclusions.includes(id));
  const addedIds = candidates.filter(id => state.manualAdds.includes(id) && !groupIds.includes(id) && !state.exclusions.includes(id));
  return {added:addedIds.length, excluded:excludedIds.length};
}
function deltaMarkup() {
  const {added, excluded} = deltaCounts();
  return `<div class="delta-line"><span class="added">+${added} Added</span><span class="dot">•</span><span class="excluded">-${excluded} Excluded</span></div>`;
}
function previewMessage(message, limit=6) {
  const words = String(message || '').trim().split(/\s+/).filter(Boolean);
  return words.length > limit ? `${words.slice(0,limit).join(' ')}…` : words.join(' ');
}
function selectedGroupLabel() {
  if (!state.selectedGroups.length) return 'No groups selected';
  return state.selectedGroups.map(id => getGroup(id)?.name).filter(Boolean).join(state.match === 'OR' ? ' OR ' : ' AND ');
}
function charInfo(text) {
  const unicode = /[^\u0000-\u00FF]/.test(text);
  const single = unicode ? 70 : 160;
  const multi = unicode ? 67 : 153;
  const count = text.length;
  const segments = count === 0 ? 0 : count <= single ? 1 : Math.ceil(count / multi);
  return {count, segments, max: count <= single ? single : multi, unicode};
}
function groupPicker({name='groups', selectedIds=[], excludeIds=[], legend='Group assignment (optional)', hint='Choose one or more groups.'}={}) {
  const available = groupData.filter(g => !excludeIds.includes(g.id));
  return `<fieldset class="group-picker"><legend>${esc(legend)}</legend>
    ${hint?`<p class="group-picker-hint">${esc(hint)}</p>`:''}
    <div class="group-picker-options">${available.length ? available.map(g=>`<label class="group-picker-option"><input class="checkbox" type="checkbox" name="${esc(name)}" value="${esc(g.id)}" ${selectedIds.includes(g.id)?'checked':''}><span><strong>${esc(g.name)}</strong><small>${g.memberIds.length} members</small></span></label>`).join('') : '<p class="helper">No other groups are available.</p>'}</div>
  </fieldset>`;
}
function statusBar() {
  return `<div class="statusbar"><span>9:41</span><span class="status-icons"><svg viewBox="0 0 16 16"><path d="M1 12.5h2V8H1zm4 0h2V5H5zm4 0h2V2H9z"/></svg><svg viewBox="0 0 16 16"><path d="M1 5.5C5 2 11 2 15 5.5L8 13z"/></svg><svg viewBox="0 0 18 16"><rect x="1" y="3" width="14" height="10" rx="2" fill="none" stroke="currentColor"/><path d="M16 6v4"/></svg></span></div>`;
}
function bottomNav(active) {
  const items = [
    ['home','home','New Message'], ['contacts','user','Contacts'], ['groups','users','Groups'], ['templates','bookmark','Templates']
  ];
  return `<nav class="bottom-nav" aria-label="Main navigation">${items.map(([screen, ico, label]) => `<button class="nav-item ${active===screen?'active':''}" data-screen="${screen}" aria-label="${label}">${icon(ico)}<span>${label}</span></button>`).join('')}</nav>`;
}
function shell(content, {nav=null, secondary=false, dock=''}={}) {
  const settingsButton = `<button class="global-settings-button" data-screen="settings" aria-label="Settings" ${state.screen==='settings'?'disabled aria-current="page"':''}>${icon('settings','lg')}</button>`;
  const backButton = activeHeaderBack ? `<button class="global-back-button" data-action="back" aria-label="Back">${icon('chevron-left','lg')}</button>` : '';
  return `<div class="wave-header"><img src="assets/top-wave.svg" alt=""></div>${statusBar()}<div class="top-control-layer">${backButton}${settingsButton}</div><div class="app-viewport ${nav?'has-bottom-nav':''} ${dock?'has-bottom-dock':''}"><div class="screen-content ${secondary?'secondary':''}">${content}</div></div>${dock?`<div class="app-bottom-dock">${dock}</div>`:''}${nav?bottomNav(nav):''}`;
}
function heading(title, {back=true, action='', compact=true}={}) {
  activeHeaderBack = back;
  return `<div class="page-heading ${compact?'compact':''} ${back?'has-top-back':''}"><h1>${esc(title)}</h1><div class="heading-actions">${action}</div></div>`;
}
function pageHeadingHome() {
  activeHeaderBack = false;
  return `<div class="page-heading home-page-heading"><h1>New Message</h1></div>`;
}
function shelfTemplateCard(t) {
  const active = state.selectedTemplateId === t.id;
  return `<button class="template-mini ${active?'selected':''}" data-template="${t.id}" title="Insert ${esc(t.name)}"><strong>${esc(t.name)}</strong><span>${esc(t.body)}</span></button>`;
}
function homeTemplateShelf() {
  const ordered = [...templates].sort((a,b) => a.updated-b.updated);
  return `<section class="template-shelf">
    <button class="template-shelf-head" data-screen="saved-templates" aria-label="Open all saved templates">
      <span class="shelf-title">${icon('bookmark','fill')}<span>Saved Templates</span></span>
      ${icon('chevron-right','shelf-chevron')}
    </button>
    <div class="template-carousel">${ordered.slice(0,5).map(shelfTemplateCard).join('')}</div>
    <div class="carousel-dots"><span class="carousel-dot active"></span><span class="carousel-dot"></span><span class="carousel-dot"></span></div>
  </section>`;
}
function savedTemplateRow(t) {
  return `<div class="saved-template-row">
    <button class="saved-template-pick" data-template="${t.id}" title="Use ${esc(t.name)}">
      <span class="saved-template-preview">${esc(t.body)}</span>
      <strong>${esc(t.name)}</strong>
    </button>
    <button class="small-icon-action ${t.favorite?'active':''}" data-favorite="${t.id}" aria-label="${t.favorite?'Remove from favourites':'Add to favourites'}">${icon('star',t.favorite?'fill':'')}</button>
  </div>`;
}
function renderSavedTemplates() {
  const q = state.templateSearch.toLowerCase().trim();
  const visible = templates.filter(t => !q || `${t.name} ${t.body}`.toLowerCase().includes(q));
  const favourites = visible.filter(t => t.favorite).sort((a,b)=>a.updated-b.updated);
  const others = visible.filter(t => !t.favorite).sort((a,b)=>a.updated-b.updated);
  const section = (label, list) => list.length ? `<section class="section"><div class="section-heading"><h2>${label}</h2></div><div class="list-card">${list.map(savedTemplateRow).join('')}</div></section>` : '';
  return shell(`${heading('Saved Templates',{action:`<button class="icon-button" data-action="back" aria-label="Close saved templates">${icon('x','lg')}</button>`})}
    <div class="search-wrap" style="margin-bottom:17px">${icon('search')}<input class="search-input" id="savedTemplateSearch" placeholder="Search templates..." value="${esc(state.templateSearch)}" aria-label="Search saved templates"></div>
    ${section('Favourites',favourites)}
    ${section('All Templates',others)}
    ${!visible.length?'<div class="empty-state"><strong>No templates found</strong>Try another search.</div>':''}`, {secondary:true});
}

function renderHome() {
  const info = charInfo(state.draft);
  const canReview = state.draft.trim().length > 0 && audienceCount() > 0;
  const recent = history.slice(0,2);
  return shell(`${pageHeadingHome()}
    <section class="section">
      <div class="composer-card"><textarea id="messageDraft" maxlength="5000" placeholder="Write your message here..." aria-label="Message">${esc(state.draft)}</textarea><div class="composer-meta"><span>${info.count} / ${info.max}</span><span class="segment-label">${info.segments} SMS ${info.segments===1?'segment':'segments'}</span></div></div>
      ${homeTemplateShelf()}
      <div class="recipient-summary ${audienceCount()===0?'recipient-summary-empty':''}">
        <button class="recipient-summary-trigger" data-screen="audience"><span>${icon('users')}</span><span class="summary-label">Recipients</span>${icon('chevron-right')}</button>
        ${audienceCount()>0?`<div class="recipient-count">${audienceCount()} unique recipients</div>${deltaMarkup()}`:`<div class="recipient-empty-state"><div class="recipient-empty-copy"><strong>No recipients selected yet</strong><span>Choose groups or add people to build your audience.</span></div><button class="primary-button full choose-recipients-button" data-screen="audience">Select Recipients</button></div>`}
      </div>
      <button class="primary-button full home-primary" data-screen="review" ${canReview?'':'disabled'}>${icon('send')}<span>Review and Send</span></button>
    </section>
    <section class="section recent-sends">
      <div class="section-heading"><h2>Recent Sends</h2><button class="text-link" data-screen="history">View all</button></div>
      ${recent.map(h => `<button class="recent-send-row" data-history="${h.id}"><span class="status-mark">${icon('check')}</span><span class="row-copy"><strong>${esc(h.preview || previewMessage(h.message) || 'Message')}</strong><small>${h.recipients} recipients · ${esc(h.status)}</small></span>${icon('chevron-right')}</button>`).join('')}
    </section>`, {nav:'home'});
}
function renderGroupOptions() {
  return groupData.map(g => `<button class="group-option" data-toggle-group="${g.id}" aria-pressed="${state.selectedGroups.includes(g.id)}"><input class="checkbox" type="checkbox" tabindex="-1" ${state.selectedGroups.includes(g.id)?'checked':''} aria-label="Select ${esc(g.name)}"><span class="group-copy"><strong>${esc(g.name)}</strong><small>${g.memberIds.length} members</small></span></button>`).join('');
}
function recipientRows() {
  const candidates = audienceCandidates();
  let ids = candidates.filter(id => {
    const c = getContact(id); if (!c) return false;
    const excluded = state.exclusions.includes(id);
    const manual = state.manualAdds.includes(id) && !groupMatches().includes(id);
    if (state.audienceFilter === 'group' && (excluded || manual)) return false;
    if (state.audienceFilter === 'manual' && !manual) return false;
    if (state.audienceFilter === 'excluded' && !excluded) return false;
    if (state.audienceFilter.startsWith('group:') && !candidateGroupNames(id).includes(getGroup(state.audienceFilter.slice(6))?.name)) return false;
    const q = state.audienceSearch.toLowerCase().trim();
    if (q && !`${c.name} ${c.phone}`.toLowerCase().includes(q)) return false;
    return true;
  });
  ids.sort((a,b) => {
    const ca = getContact(a), cb = getContact(b);
    if (state.audienceSort === 'za') return cb.name.localeCompare(ca.name);
    if (state.audienceSort === 'group') return candidateGroupNames(a).join().localeCompare(candidateGroupNames(b).join()) || ca.name.localeCompare(cb.name);
    if (state.audienceSort === 'type') return recipientSource(a).localeCompare(recipientSource(b)) || ca.name.localeCompare(cb.name);
    return ca.name.localeCompare(cb.name);
  });
  if (!ids.length) return `<div class="empty-state"><strong>No recipients found</strong>Try another filter or search term.</div>`;
  return ids.map(id => {
    const c = getContact(id), excluded = state.exclusions.includes(id), manual = recipientSource(id)==='manual';
    const groups = candidateGroupNames(id);
    const tags = manual ? '<span class="source-tag manual">Manually added</span>' : groups.map(g => `<span class="source-tag">${esc(g)}</span>`).join('');
    return `<div class="recipient-row ${excluded?'excluded':''}"><input class="checkbox" type="checkbox" data-recipient-toggle="${id}" ${excluded?'':'checked'} aria-label="${excluded?'Include':'Exclude'} ${esc(c.name)}"><span class="recipient-copy"><strong>${esc(c.name)}</strong><small>${esc(c.phone)}</small><span class="recipient-source">${tags}${excluded?'<span class="source-tag excluded-tag">Excluded</span>':''}</span></span></div>`;
  }).join('');
}
function audienceFilterMarkup() {
  const filterButtons = [
    ['all','All'],['group','From groups'],['manual','Manually added'],['excluded','Excluded'],
    ...state.selectedGroups.map(gid => [`group:${gid}`,getGroup(gid)?.name || 'Group'])
  ];
  return filterButtons.map(([id,label])=>`<button class="filter-chip ${state.audienceFilter===id?'active':''}" data-filter="${id}">${esc(label)}</button>`).join('');
}
function renderAudience() {
  return shell(`${heading('Select Audience')}
    <section class="section">
      <div class="section-heading"><h2>Groups</h2><span class="count-badge" id="selectedGroupCount">${state.selectedGroups.length} selected</span></div>
      <div class="list-card group-list-card" id="audienceGroupList">${renderGroupOptions()}</div>
    </section>
    <section class="section">
      <div class="section-heading"><h2>Match with</h2><button class="small-icon-action" data-action="match-info" aria-label="About matching">${icon('info')}</button></div>
      <div class="match-options">
        <label class="radio-option"><input type="radio" name="match" value="OR" ${state.match==='OR'?'checked':''}>Any selected group (OR)</label>
        <label class="radio-option"><input type="radio" name="match" value="AND" ${state.match==='AND'?'checked':''}>All selected groups (AND)</label>
      </div>
    </section>
    <section class="section">
      <div class="audience-total"><span>${icon('users')}</span><span class="total-copy"><strong id="audienceTotalCount">${audienceCount()} unique recipients</strong><span id="audienceDelta">${deltaMarkup()}</span></span></div>
    </section>
    <section class="section">
      <div class="section-heading"><h2>Recipients</h2><button class="secondary-button add-recipient-button" data-screen="add-recipient">${icon('plus')}<span>Add Recipient</span></button></div>
      <div class="search-wrap" style="margin-bottom:9px">${icon('search')}<input class="search-input" id="audienceSearch" placeholder="Search name or number..." value="${esc(state.audienceSearch)}"></div>
      <div class="filter-chips" id="audienceFilterChips">${audienceFilterMarkup()}</div>
      <div class="field" style="margin-bottom:8px"><select class="select" id="audienceSort" aria-label="Sort recipients"><option value="az" ${state.audienceSort==='az'?'selected':''}>Sort: Name A–Z</option><option value="za" ${state.audienceSort==='za'?'selected':''}>Sort: Name Z–A</option><option value="group" ${state.audienceSort==='group'?'selected':''}>Sort: Group</option><option value="type" ${state.audienceSort==='type'?'selected':''}>Sort: Recipient type</option></select></div>
      <div id="recipientList">${recipientRows()}</div>
    </section>
    <div class="form-actions"><button class="secondary-button" data-action="back">Back</button><button class="primary-button" data-action="audience-done">Done</button></div>`, {secondary:true});
}
function refreshAudienceUI({groups=false, rows=true}={}) {
  const viewport = $('.app-viewport'); const scrollTop = viewport?.scrollTop || 0;
  if (groups) { const host=$('#audienceGroupList'); if(host)host.innerHTML=renderGroupOptions(); }
  const selected=$('#selectedGroupCount'); if(selected)selected.textContent=`${state.selectedGroups.length} selected`;
  const total=$('#audienceTotalCount'); if(total)total.textContent=`${audienceCount()} unique recipients`;
  const delta=$('#audienceDelta'); if(delta)delta.innerHTML=deltaMarkup();
  const chips=$('#audienceFilterChips'); if(chips)chips.innerHTML=audienceFilterMarkup();
  if (rows) { const list=$('#recipientList'); if(list)list.innerHTML=recipientRows(); }
  if (viewport) viewport.scrollTop=scrollTop;
}
function renderAddRecipient() {
  const q = state.addRecipientSearch.toLowerCase().trim();
  const filtered = contacts.filter(c => !audienceCandidates().includes(c.id) && (!q || `${c.name} ${c.phone}`.toLowerCase().includes(q))).slice(0,8);
  return shell(`${heading('Add Recipient')}
    <section class="section">
      <div class="section-heading"><h2>Add Manually</h2></div>
      <form data-form="manual-audience">
        <div class="field"><label for="manualName">Name</label><input class="input" id="manualName" name="name" required placeholder="Contact name"></div>
        <div class="field"><label for="manualPhone">Phone number</label><input class="input" id="manualPhone" name="phone" type="tel" required placeholder="Phone number"></div><p class="helper country-input-hint">${defaultCountryHint()} The country code is added when you save.</p>
        <label class="save-contact-choice"><input type="checkbox" id="saveManualContact" name="saveContact" ${state.saveManualRecipientToContacts?'checked':''}><span><strong>Also save to Contacts</strong><small>Keep this person in your shared contact directory.</small></span></label>
        <div class="manual-contact-options" id="manualContactOptions" ${state.saveManualRecipientToContacts?'':'hidden'}>
          ${groupPicker({name:'groups', legend:'Group assignment (optional)', hint:'Select any groups this contact should belong to.'})}
        </div>
        <button class="primary-button full" type="submit">Add to Audience</button>
      </form>
    </section>
    <hr class="subtle-divider">
    <section class="section">
      <div class="section-heading"><h2>From Contacts</h2></div>
      <div class="search-wrap">${icon('search')}<input class="search-input" id="addRecipientSearch" placeholder="Search name or number..." value="${esc(state.addRecipientSearch)}"></div>
      <div class="list-card" id="addRecipientResults" style="margin-top:12px">${filtered.length?filtered.map(c=>`<button class="data-row" data-add-audience="${c.id}"><span class="row-leading">${icon('user')}</span><span class="row-copy"><strong>${esc(c.name)}</strong><small>${esc(c.phone)}</small></span><span class="row-trailing">Add ${icon('plus')}</span></button>`).join(''):'<div class="empty-state">All matching contacts are already in this audience.</div>'}</div>
    </section>`, {secondary:true});
}
function contactListRows(list) {
  if (!list.length) return `<div class="empty-state"><strong>No contacts found</strong>Try another search or add a contact.</div>`;
  return list.map(c => `<button class="data-row" data-contact="${c.id}"><span class="row-leading">${icon('user')}</span><span class="row-copy"><strong>${esc(c.name)}</strong><small>${esc(c.phone)}${c.groups.length?' · '+c.groups.map(id=>getGroup(id)?.name).filter(Boolean).join(' · '):' · No groups'}</small></span>${icon('chevron-right')}</button>`).join('');
}
function renderContacts() {
  const q = state.contactSearch.toLowerCase().trim();
  const list = contacts.filter(c => !q || `${c.name} ${c.phone}`.toLowerCase().includes(q)).sort((a,b)=>a.name.localeCompare(b.name));
  return shell(`<div class="page-heading"><h1>Contacts</h1></div>
    <div class="search-wrap" style="margin-bottom:12px">${icon('search')}<input class="search-input" id="contactSearch" placeholder="Search contacts..." value="${esc(state.contactSearch)}"></div>
    <div class="form-actions" style="margin:0 0 18px"><button class="secondary-button" data-screen="add-contact">Add Contact</button><button class="secondary-button" data-screen="import-options">Import</button></div>
    <section class="section"><div class="section-heading"><h2>All Contacts</h2><span class="count-badge">${contacts.length} contacts</span></div><div class="list-card" id="contactResults">${contactListRows(list)}</div></section>`, {nav:'contacts'});
}
function renderContactGroups() {
  const c = getContact(state.selectedContactId) || contacts[0];
  return shell(`${heading('Manage Groups')}<div class="detail-header"><h2 class="detail-name">${esc(c.name)}</h2><div class="detail-sub">Choose the groups this contact belongs to.</div></div><div class="list-card">${groupData.map(g=>`<label class="group-option"><input class="checkbox" type="checkbox" data-contact-group="${g.id}" ${state.contactGroupSelection.includes(g.id)?'checked':''}><span class="group-copy"><strong>${esc(g.name)}</strong><small>${g.memberIds.length} members</small></span></label>`).join('')}</div><button class="primary-button full" style="margin-top:18px" data-action="save-contact-groups">Save Memberships</button>`, {secondary:true});
}
function renderContactDetail() {
  const c = getContact(state.selectedContactId) || contacts[0];
  const groups = groupData.filter(g => g.memberIds.includes(c.id));
  return shell(`${heading('Contact Details',{action:`<button class="text-link" data-action="edit-contact">Edit</button>`})}
    <div class="detail-header"><h2 class="detail-name">${esc(c.name)}</h2><div class="detail-sub">${esc(c.phone)}</div></div>
    <section class="section"><div class="section-heading"><h2>Group Memberships</h2><button class="text-link" data-action="manage-contact-groups">Manage</button></div>${groups.length?`<div class="pill-row">${groups.map(g=>`<span class="pill teal">${esc(g.name)}</span>`).join('')}</div>`:'<div class="section-caption">This contact is not assigned to a group.</div>'}</section>
    <div class="info-pair"><span>Directory status</span><strong>Saved locally</strong></div>
    <button class="danger-button full" style="margin-top:24px" data-action="delete-contact">${icon('trash')}Delete Contact</button>`, {secondary:true});
}
function renderAddContact(edit=false) {
  const c = edit ? getContact(state.selectedContactId) : null;
  return shell(`${heading(edit?'Edit Contact':'Add Contact')}
    <form data-form="${edit?'edit-contact':'add-contact'}">
      <div class="field"><label for="contactName">Name</label><input class="input" id="contactName" name="name" required value="${esc(c?.name||'')}" placeholder="Full name"></div>
      <div class="field"><label for="contactPhone">Phone Number</label><input class="input" id="contactPhone" name="phone" required type="tel" value="${esc(c?.phone||'')}" placeholder="Phone number"></div><p class="helper country-input-hint">${defaultCountryHint()} The country code is added when you save.</p>
      ${edit?'':groupPicker({name:'groups', legend:'Group assignment (optional)', hint:'Select one or more groups, or leave them all unchecked.'})}
      <div class="form-actions"><button class="secondary-button" type="button" data-action="back">Cancel</button><button class="primary-button" type="submit">Save Contact</button></div>
    </form>`, {secondary:true});
}
function renderImportOptions() {
  return shell(`${heading('Import Contacts')}
    <section class="section"><button class="data-row" data-screen="phone-import"><span class="row-leading">${icon('phone')}</span><span class="row-copy"><strong>From Phone</strong><small>Choose contacts from your device address book</small></span>${icon('chevron-right')}</button><button class="data-row" data-screen="csv-select"><span class="row-leading">${icon('file')}</span><span class="row-copy"><strong>CSV File</strong><small>Review and assign groups before importing</small></span>${icon('chevron-right')}</button></section>
    <p class="helper">This browser prototype uses sample phone contacts. The native Android app will request contact permission only when you import from the address book.</p>`, {secondary:true});
}
function renderPhoneImport() {
  const rows = phoneContacts.map(p=>`<label class="group-option"><input class="checkbox phone-check" type="checkbox" data-phone-id="${p.id}" ${state.selectedPhoneIds.includes(p.id)?'checked':''}><span class="group-copy"><strong>${esc(p.name)}</strong><small>${esc(p.phone)}</small></span></label>`).join('');
  return shell(`${heading('Phone Contacts')}
    <div class="search-wrap" style="margin-bottom:12px">${icon('search')}<input class="search-input" id="phoneSearch" placeholder="Search phone contacts..."></div>
    <div class="section-heading"><h2>Select Contacts</h2><button class="text-link" data-action="phone-select-all">Select all</button></div>
    <div class="list-card" id="phoneContactList">${rows}</div>
    <div style="margin-top:18px"><div class="section-caption"><span id="phoneSelectedCount">${state.selectedPhoneIds.length}</span> selected</div><button class="primary-button full" data-action="import-phone">Import Selected</button></div>`, {secondary:true});
}
function renderCsvSelect() {
  return shell(`${heading('Import CSV')}
    <section class="section"><div class="surface-card" style="padding:18px;text-align:center"><div style="font-weight:650;margin-bottom:7px">Select a CSV file</div><p class="section-caption" style="margin:0 0 16px">Choose a file stored on this device.</p><label class="primary-button" for="csvFile" style="display:inline-flex;cursor:pointer">${icon('download')}Choose File</label><input id="csvFile" type="file" accept=".csv,text/csv" hidden><div id="csvFileName" class="helper" style="margin-top:10px">${esc(state.csvFileName||'No file selected')}</div></div></section>
    <section class="section"><div class="section-heading"><h2>Expected columns</h2></div><div class="summary-box"><strong style="font-size:13px">name, phone</strong><p class="section-caption" style="margin:6px 0 0">The first row should contain column names. Extra columns are ignored in this prototype.</p></div><button class="inline-action" data-action="csv-example">Use sample preview</button></section>
    <button class="primary-button full" data-action="csv-preview">Continue to Preview</button>`, {secondary:true});
}
function getCsvStatus(row, index) {
  const digits = normalizePhone(formatPhoneForDefaultCountry(row.phone));
  const seen = state.csvRows.slice(0,index).some(r=>!r.removed && normalizePhone(formatPhoneForDefaultCountry(r.phone))===digits && digits.length>=10);
  const existing = contacts.find(c=>normalizePhone(c.phone)===digits && digits.length>=10);
  const invalid = digits.length < 10;
  return {invalid, duplicate:seen, existing};
}
function renderCsvPreview() {
  const liveRows = state.csvRows.filter(r=>!r.removed);
  const invalidCount = liveRows.filter((r,i)=>getCsvStatus(r,state.csvRows.indexOf(r)).invalid).length;
  const duplicateCount = liveRows.filter(r=>getCsvStatus(r,state.csvRows.indexOf(r)).duplicate).length;
  const selectedCount = liveRows.filter(r=>r.selected).length;
  const listRows = liveRows.filter(r => !state.csvSearch || `${r.name} ${r.phone}`.toLowerCase().includes(state.csvSearch.toLowerCase())).map(r => {
    const index = state.csvRows.indexOf(r), status = getCsvStatus(r,index);
    const existingGroupLabels = status.existing ? status.existing.groups.map(id=>getGroup(id)?.name).filter(Boolean).map(n=>`<span class="pill">${esc(n)} · Already assigned</span>`).join('') : '';
    const pendingLabels = (r.assignedGroups||[]).filter(id=>!status.existing?.groups.includes(id)).map(id=>`<span class="pill teal">${esc(getGroup(id)?.name||'')} · To be added</span>`).join('');
    return `<div class="surface-card" style="padding:12px;margin-bottom:9px" data-csv-row="${r.id}">
      <div style="display:flex;align-items:center;gap:9px;margin-bottom:9px"><input type="checkbox" class="checkbox csv-row-check" data-csv-select="${r.id}" ${r.selected?'checked':''} aria-label="Select row"><strong style="font-size:13px;flex:1">${esc(r.name||'Unnamed contact')}</strong><button class="small-icon-action" data-csv-remove="${r.id}" aria-label="Remove row">${icon('x')}</button></div>
      <div class="field" style="margin-bottom:8px"><label class="helper" for="csv-name-${r.id}">Name</label><input class="input csv-edit" id="csv-name-${r.id}" data-csv-field="name" data-csv-id="${r.id}" value="${esc(r.name)}"></div>
      <div class="field" style="margin-bottom:8px"><label class="helper" for="csv-phone-${r.id}">Phone Number</label><input class="input csv-edit" id="csv-phone-${r.id}" data-csv-field="phone" data-csv-id="${r.id}" value="${esc(r.phone)}"></div>
      <div class="pill-row">${existingGroupLabels}${pendingLabels}${status.invalid?'<span class="pill red">Invalid number</span>':''}${status.duplicate?'<span class="pill amber">Duplicate row</span>':''}${!existingGroupLabels&&!pendingLabels&&!status.invalid&&!status.duplicate?'<span class="pill">No existing group labels</span>':''}</div>
    </div>`;
  }).join('');
  return shell(`${heading('Import Preview')}
    <div class="progress-stat-grid"><div class="progress-stat"><strong>${liveRows.length}</strong><span>Contacts to import</span></div><div class="progress-stat"><strong>${invalidCount}</strong><span>Invalid numbers</span></div><div class="progress-stat"><strong>${duplicateCount}</strong><span>Duplicate rows</span></div></div>
    <section class="section"><div class="section-heading"><h2>Contacts</h2><span class="count-badge">${selectedCount} selected</span></div><div class="search-wrap" style="margin-bottom:10px">${icon('search')}<input class="search-input" id="csvSearch" placeholder="Search contacts..." value="${esc(state.csvSearch)}"></div><label class="radio-option" style="margin:0 0 12px"><input type="checkbox" id="csvSelectAll" ${liveRows.length&&liveRows.every(r=>r.selected)?'checked':''}>Select all</label><div id="csvPreviewRows">${listRows||'<div class="empty-state">No rows to import. Select a CSV file or restore the sample preview.</div>'}</div></section>
    <section class="section"><div class="section-heading"><h2>Assign selected to groups</h2></div><div class="field"><label for="csvGroups">Groups</label><select class="select" id="csvGroups" multiple size="${Math.min(4,groupData.length)}">${groupData.map(g=>`<option value="${g.id}" ${state.csvGroups.includes(g.id)?'selected':''}>${esc(g.name)}</option>`).join('')}</select><span class="helper">Use Ctrl / Cmd to select more than one group.</span></div><button class="secondary-button full" data-action="csv-assign">Apply to Selected</button></section>
    <button class="primary-button full" data-action="csv-confirm" ${selectedCount?'':'disabled'}>Confirm Import (${selectedCount})</button>`, {secondary:true});
}
function renderGroups() {
  const q = state.groupSearch.toLowerCase().trim();
  const list = groupData.filter(g=>!q||g.name.toLowerCase().includes(q));
  return shell(`<div class="page-heading"><h1>Groups</h1></div>
    <div class="search-wrap" style="margin-bottom:14px">${icon('search')}<input class="search-input" id="groupSearch" placeholder="Search groups..." value="${esc(state.groupSearch)}"></div>
    <button class="primary-button full" style="margin-bottom:17px" data-action="create-group">${icon('plus')}Create Group</button>
    <div class="list-card" id="groupResults">${list.map(g=>`<button class="data-row" data-group-detail="${g.id}"><span class="row-leading">${icon('users')}</span><span class="row-copy"><strong>${esc(g.name)}</strong><small>${g.memberIds.length} members</small></span>${icon('chevron-right')}</button>`).join('')}</div>`, {nav:'groups'});
}
function groupMemberRow(c) {
  return `<div class="group-member-row"><button class="member-open-button" data-contact="${c.id}" aria-label="View ${esc(c.name)} contact details"><span class="row-leading">${icon('user')}</span><span class="row-copy"><strong>${esc(c.name)}</strong><small>${esc(c.phone)}</small></span>${icon('chevron-right')}</button><button class="small-icon-action member-remove-button" data-remove-group-member="${c.id}" aria-label="Remove ${esc(c.name)} from group">${icon('x')}</button></div>`;
}
function renderGroupDetail() {
  const g = getGroup(state.selectedGroupId) || groupData[0];
  const members = g.memberIds.map(getContact).filter(Boolean).sort((a,b)=>a.name.localeCompare(b.name));
  return shell(`${heading(g.name,{action:`<button class="text-link" data-action="edit-group">Edit</button>`})}
    <div class="detail-header group-detail-meta"><div class="detail-sub">${members.length} members</div></div>
    <button class="primary-button full" style="margin-bottom:14px" data-action="group-add-members">${icon('plus')}Add Members</button>
    <div class="search-wrap" style="margin-bottom:10px">${icon('search')}<input class="search-input" id="groupMemberSearch" placeholder="Search members..."></div>
    <div class="list-card" id="groupMemberList">${members.map(groupMemberRow).join('')}</div>
    <div class="form-actions"><button class="secondary-button" data-action="edit-group">Rename Group</button><button class="danger-button" data-action="delete-group">Delete</button></div>`, {secondary:true});
}
function renderGroupEditor() {
  const g = getGroup(state.selectedGroupId);
  return shell(`${heading(g?'Edit Group':'Create Group')}
    <form data-form="group-editor"><div class="field"><label for="groupName">Group Name</label><input class="input" id="groupName" name="name" required value="${esc(g?.name||state.groupDraftName)}" placeholder="e.g. Neighbours"></div>
    <div class="form-actions"><button class="secondary-button" type="button" data-action="back">Cancel</button><button class="primary-button" type="submit">Save Group</button></div></form>`, {secondary:true});
}
function renderGroupAddMembers() {
  const g = getGroup(state.selectedGroupId);
  return shell(`${heading('Add Group Members')}
    <p class="section-caption">Select contacts to add to ${esc(g?.name||'this group')}. Existing memberships are preserved.</p>
    <div class="section-heading"><h2>From Contacts</h2><button class="secondary-button compact-action" data-action="group-add-manual">Add Manually</button></div>
    <div class="search-wrap" style="margin-bottom:12px">${icon('search')}<input class="search-input" id="groupAddSearch" placeholder="Search contacts..."></div>
    <div class="list-card" id="groupAddList">${contacts.filter(c=>!g?.memberIds.includes(c.id)).slice(0,20).map(c=>`<label class="group-option"><input class="checkbox group-add-check" type="checkbox" value="${c.id}"><span class="group-copy"><strong>${esc(c.name)}</strong><small>${esc(c.phone)}</small></span></label>`).join('')}</div>
    <button class="primary-button full" style="margin-top:17px" data-action="group-add-confirm">Add Selected</button>`, {secondary:true});
}
function renderGroupAddManual() {
  const g = getGroup(state.selectedGroupId);
  return shell(`${heading('Add Manually')}
    <p class="section-caption">This person will be saved to Contacts and added to ${esc(g?.name||'this group')}.</p>
    <form data-form="group-add-manual">
      <div class="field"><label for="groupManualName">Name</label><input class="input" id="groupManualName" name="name" required placeholder="Full name"></div>
      <div class="field"><label for="groupManualPhone">Phone Number</label><input class="input" id="groupManualPhone" name="phone" type="tel" required placeholder="Phone number"></div><p class="helper country-input-hint">${defaultCountryHint()} The country code is added when you save.</p>
      ${groupPicker({name:'groups', selectedIds:[], excludeIds:[g?.id].filter(Boolean), legend:'Also add to other groups (optional)', hint:'The current group is already selected.'})}
      <div class="form-actions"><button class="secondary-button" type="button" data-action="back">Cancel</button><button class="primary-button" type="submit">Add to Group</button></div>
    </form>`, {secondary:true});
}
function renderTemplates() {
  const q = state.templateSearch.toLowerCase().trim();
  const visible = templates.filter(t=>!q||`${t.name} ${t.body}`.toLowerCase().includes(q));
  const fav = visible.filter(t=>t.favorite), other = visible.filter(t=>!t.favorite);
  const section = (label, list) => list.length ? `<section class="section"><div class="section-heading"><h2>${label}</h2></div><div class="list-card">${list.map(t=>`<div class="template-item"><div class="item-main" data-template-edit="${t.id}"><strong>${esc(t.name)}</strong><p>${esc(t.body)}</p></div><button class="small-icon-action ${t.favorite?'active':''}" data-favorite="${t.id}" aria-label="${t.favorite?'Remove favourite':'Add favourite'}">${icon('star',t.favorite?'fill':'')}</button><button class="small-icon-action" data-template-edit="${t.id}" aria-label="Edit template">${icon('edit')}</button></div>`).join('')}</div></section>` : '';
  return shell(`<div class="page-heading"><h1>Templates</h1></div>
    <button class="primary-button full page-create-button" data-action="create-template">${icon('plus')}Create Template</button>
    <div class="search-wrap" style="margin-bottom:16px">${icon('search')}<input class="search-input" id="templateSearch" placeholder="Search templates..." value="${esc(state.templateSearch)}"></div>
    ${section('Favourites',fav)}${section('All Templates',other)}${!visible.length?'<div class="empty-state"><strong>No templates found</strong>Create a template or change your search.</div>':''}`, {nav:'templates'});
}
function renderTemplateEditor() {
  const t = getTemplate(state.selectedTemplateIdForEdit);
  return shell(`${heading(t?'Edit Template':'Create Template')}
    <form data-form="template-editor">
      <div class="field"><label for="templateName">Template Name</label><input class="input" id="templateName" name="name" required value="${esc(t?.name||state.templateDraftName)}" placeholder="e.g. Weekend reminder"></div>
      <div class="field"><label for="templateBody">Message Content</label><textarea class="textarea" id="templateBody" name="body" required placeholder="Write your reusable message...">${esc(t?.body||state.templateDraftBody)}</textarea><span class="helper" id="templateBodyMeta">${(t?.body||state.templateDraftBody||'').length} characters</span></div>
      <label class="radio-option"><input type="checkbox" name="favorite" ${t?.favorite||state.templateDraftFavorite?'checked':''}>Save as a favourite</label>
      <div class="form-actions"><button class="secondary-button" type="button" data-action="back">Cancel</button><button class="primary-button" type="submit">Save Template</button></div>
      ${t?`<button class="danger-button full" type="button" style="margin-top:12px" data-action="delete-template">${icon('trash')}Delete Template</button>`:''}
    </form>`, {secondary:true});
}
function renderReview() {
  const info = charInfo(state.draft);
  const sendCount = audienceCount();
  const content = state.draft.trim() ? esc(state.draft) : 'Your message is empty.';
  return shell(`${heading('Review and Confirm')}
    <section class="section"><div class="section-heading"><h2>Message</h2><button class="text-link" data-action="edit-message">Edit</button></div><div class="surface-card review-message ${state.draft.trim()?'':'empty'}">${content}</div><div class="section-caption" style="margin-top:8px">${info.count} characters · ${info.segments} SMS ${info.segments===1?'segment':'segments'}</div></section>
    <section class="section"><div class="section-heading"><h2>Recipients</h2><button class="text-link" data-screen="audience">Edit</button></div><div class="audience-total"><span>${icon('users')}</span><span class="total-copy"><strong>${sendCount} unique recipients</strong><small style="display:block;color:var(--muted);font-size:11px;margin-top:4px">${esc(selectedGroupLabel())}</small></span></div></section>
    <section class="section"><div class="section-heading"><h2>Sending Information</h2></div><div class="info-pair"><span>Sending method</span><strong>Separate individual SMS</strong></div><div class="info-pair"><span>SIM</span><strong>${esc(selectedSimLabel())}</strong></div><div class="section-caption" style="margin-top:9px">SMS charges may apply. Each recipient receives a separate message.</div></section>
    <button class="primary-button full home-primary" data-action="send-now" ${state.draft.trim()&&sendCount>0?'':'disabled'}>${icon('send')}Send to ${sendCount} Recipients</button>
    <p class="helper" style="text-align:center;margin-top:9px">Prototype only. This action simulates progress and does not send SMS.</p>`, {secondary:true});
}
function initSending(retry=false) {
  clearInterval(state.sendingTimer);
  const ids = retry ? (state.sendFailed.length ? state.sendFailed : []) : audienceFinalIds();
  state.sendIsRetry = retry;
  if (!(retry && state.screen==='results')) state.sendOriginScreen = state.screen;
  const sourceBatch = retry ? history.find(h=>h.id===state.selectedHistoryId) : null;
  state.sendMessage = retry ? (sourceBatch?.message || state.sendMessage || state.draft) : state.draft;
  state.sendBatch = ids.map(id=>({id,status:'pending'}));
  state.sendStatuses = state.sendBatch; state.sendIndex = 0; state.sendTotal = ids.length; state.sendSent = 0; state.sendFailed = []; state.sendCancelled = false;
  if (!ids.length) { toast('There are no recipients to process.'); return; }
  navigate('sending');
  state.sendingTimer = setInterval(() => {
    if (state.sendIndex >= state.sendBatch.length) { finishSending(); return; }
    const item = state.sendBatch[state.sendIndex];
    if (state.sendCancelled) { item.status = 'cancelled'; }
    else {
      // Predictable demo failures. No device messaging API is called.
      const fail = !retry && (state.sendIndex === 7 || state.sendIndex === 21);
      item.status = fail ? 'failed' : 'sent';
      if (fail) state.sendFailed.push(item.id); else state.sendSent++;
    }
    state.sendIndex++;
    updateSendingUI();
    if (state.sendIndex >= state.sendBatch.length || state.sendCancelled) finishSending();
  }, 260);
}
function updateSendingUI() {
  const done = state.sendIndex, total = state.sendTotal;
  const count = $('#sendProgressCount'); if (count) count.textContent = `${done} / ${total}`;
  const bar = $('#sendProgressBar'); if (bar) bar.style.width = `${total?done/total*100:0}%`;
  const sent = $('#sendSentCount'); if (sent) sent.textContent = state.sendSent;
  const failed = $('#sendFailedCount'); if (failed) failed.textContent = state.sendFailed.length;
  const remaining = $('#sendRemainingCount'); if (remaining) remaining.textContent = Math.max(0,total-done);
  const rows = $('#sendStatusRows');
  if (rows) rows.innerHTML = state.sendBatch.slice(0,12).map(item=>{
    const c = getContact(item.id); return `<div class="data-row"><span class="row-copy"><strong>${esc(c?.name||'Recipient')}</strong><small>${esc(c?.phone||'')}</small></span><span class="progress-state ${item.status}">${item.status==='pending'?'Pending':item.status==='sent'?'Sent':item.status==='failed'?'Failed':'Cancelled'}</span></div>`;
  }).join('');
}
function finishSending() {
  clearInterval(state.sendingTimer); state.sendingTimer = null;
  const sent = state.sendBatch.filter(x=>x.status==='sent').length;
  const failed = state.sendBatch.filter(x=>x.status==='failed').map(x=>x.id);
  const cancelled = state.sendBatch.filter(x=>x.status==='cancelled').length;
  state.lastResult = {sent, failed, total:state.sendTotal, cancelled, retry:state.sendIsRetry, when:'Just now'};
  if (!state.sendIsRetry) {
    const batchId=`h${Date.now()}`;
    history.unshift({id:batchId,message:state.sendMessage,preview:previewMessage(state.sendMessage),recipients:state.sendTotal,sent,failed:failed.length,failedIds:failed,status:failed.length?`${failed.length} failed`:cancelled?'Cancelled':'Completed',when:'Just now'});
    state.selectedHistoryId=batchId;
  } else {
    const batch=history.find(h=>h.id===state.selectedHistoryId);
    if(batch){batch.sent=(batch.sent||0)+sent;batch.failed=failed.length;batch.failedIds=failed;batch.status=failed.length?`${failed.length} failed`:batch.cancelled?'Cancelled':'Completed';}
  }
  state.sendFailed = failed;
  navigate('results',{replace:true});
}
function renderSending() {
  const total = state.sendTotal || audienceCount();
  return shell(`${heading('Sending Messages',{back:false})}
    <section class="section" style="text-align:center;padding:12px 0 8px"><div id="sendProgressCount" style="font-size:34px;font-weight:750;letter-spacing:-.05em">0 / ${total}</div><div class="section-caption" style="margin:6px 0 18px">${state.sendIsRetry?'Retrying failed recipients':'Sending individual messages'}</div><div class="progress-track"><div class="progress-fill" id="sendProgressBar"></div></div></section>
    <div class="progress-stat-grid"><div class="progress-stat"><strong id="sendSentCount">0</strong><span>Sent</span></div><div class="progress-stat"><strong id="sendFailedCount">0</strong><span>Failed</span></div><div class="progress-stat"><strong id="sendRemainingCount">${total}</strong><span>Remaining</span></div></div>
    <section class="section"><div class="section-heading"><h2>Recipient Status</h2></div><div class="list-card" id="sendStatusRows">${state.sendBatch.slice(0,12).map(item=>`<div class="data-row"><span class="row-copy"><strong>${esc(getContact(item.id)?.name||'Recipient')}</strong><small>${esc(getContact(item.id)?.phone||'')}</small></span><span class="progress-state">Pending</span></div>`).join('')}</div></section>
    <p class="helper" style="text-align:center;margin-top:12px">Submitted messages cannot be recalled. This is a visual simulation only.</p>`, {secondary:true, dock:`<button class="secondary-button full" data-action="cancel-send">Cancel Remaining</button>`});
}
function renderResults() {
  const result = state.lastResult || {sent:0,failed:[],total:0,cancelled:0};
  const failCount = result.failed.length;
  return shell(`${heading(result.retry?'Retry Results':'Batch Results',{back:false})}
    <section class="section" style="text-align:center;padding:8px 0 12px"><div class="status-mark" style="width:54px;height:54px;margin:0 auto 12px">${icon('check','lg')}</div><h2 style="font-size:23px;letter-spacing:-.03em;margin:0 0 5px">${failCount?'Sending Completed':'All Done'}</h2><div style="color:var(--muted);font-size:12px">${result.sent} of ${result.total} processed successfully</div></section>
    <div class="progress-stat-grid"><div class="progress-stat"><strong style="color:var(--success)">${result.sent}</strong><span>Successful</span></div><div class="progress-stat"><strong style="color:var(--danger)">${failCount}</strong><span>Failed</span></div><div class="progress-stat"><strong>${result.cancelled||0}</strong><span>Cancelled</span></div></div>
    ${failCount?`<section class="section"><div class="section-heading"><h2>Failed Recipients</h2></div><div class="list-card">${result.failed.map(id=>`<div class="data-row"><span class="row-copy"><strong>${esc(contactLabel(id))}</strong><small>${esc(getContact(id)?.phone||'')} · Could not submit message</small></span><span class="pill red">Failed</span></div>`).join('')}</div></section><button class="primary-button full" data-action="retry-failed">Retry Failed (${failCount})</button>`:`<div class="summary-box" style="text-align:center"><strong>Nothing else needs attention.</strong><p class="section-caption" style="margin:5px 0 0">Your batch summary is saved locally in this prototype.</p></div>`}
    <button class="secondary-button full" style="margin-top:10px" data-action="done-results">Done</button>`, {secondary:true});
}
function renderHistory() {
  return shell(`${heading('Recent Sends')}
    <div class="list-card">${history.map(h=>`<button class="data-row" data-history="${h.id}"><span class="status-mark">${icon(h.failed?'info':'check')}</span><span class="row-copy"><strong>${esc(h.preview || previewMessage(h.message) || 'Message')}</strong><small>${h.recipients} recipients · ${esc(h.when)}</small></span><span class="row-trailing">${esc(h.status)} ${icon('chevron-right')}</span></button>`).join('')}</div>`, {secondary:true});
}
function renderHistoryDetail() {
  const h = history.find(x=>x.id===state.selectedHistoryId) || history[0];
  return shell(`${heading('Batch Details')}
    <div class="detail-header"><h2 class="detail-name">${esc(h.preview || previewMessage(h.message) || 'Message')}</h2><div class="detail-sub">${esc(h.when)}</div></div>
    <section class="section"><div class="section-heading"><h2>Message</h2></div><div class="surface-card review-message">${esc(h.message || 'Message content was not retained for this older sample batch.')}</div></section>
    <div class="progress-stat-grid"><div class="progress-stat"><strong>${h.sent}</strong><span>Sent</span></div><div class="progress-stat"><strong>${h.failed}</strong><span>Failed</span></div><div class="progress-stat"><strong>${h.recipients}</strong><span>Total</span></div></div>
    <div class="info-pair"><span>Status</span><strong>${esc(h.status)}</strong></div><div class="info-pair"><span>Sending type</span><strong>Separate SMS</strong></div>
    ${h.failed?'<p class="section-caption" style="margin-top:15px">Failed recipient detail is retained in this batch summary only.</p><button class="primary-button full" data-action="history-retry">Retry Failed</button>':''}`, {secondary:true});
}
function renderSettings() {
  return shell(`${heading('Settings')}
    <section class="section">
      <div class="section-heading"><h2>SMS Settings</h2></div>
      <div class="field settings-control">
        <label for="simPreference">Default SMS SIM</label>
        <select class="select" id="simPreference" aria-label="Default SMS SIM">
          ${simOptions.map(option => `<option value="${option.value}" ${state.simPreference===option.value?'selected':''}>${option.label}</option>`).join('')}
        </select>
        <span class="helper">Choose which SIM to use for outgoing messages. The native app will show the SIMs available on this device.</span>
      </div>
      <div class="info-pair"><span>SMS permission</span><strong>Managed by Android</strong></div>
    </section>
    <section class="section">
      <div class="section-heading"><h2>Contact Settings</h2></div>
      <div class="field settings-control">
        <label for="defaultCountry">Default country</label>
        <select class="select" id="defaultCountry" aria-label="Default country">
          ${countryOptions.map(option => `<option value="${option.code}" ${state.defaultCountry===option.code?'selected':''}>${option.name} (${option.dial})</option>`).join('')}
        </select>
        <span class="helper" id="defaultCountryHint">${defaultCountryHint()} Numbers entered without an international code use this setting.</span>
      </div>
      <div class="info-pair"><span>Phone matching</span><strong>Normalized digits</strong></div>
    </section>
    <section class="section"><div class="section-heading"><h2>Application</h2></div><div class="info-pair"><span>Storage</span><strong>Local demo state</strong></div><div class="info-pair"><span>Version</span><strong>Concept prototype 0.1</strong></div></section>
    <div class="summary-box"><strong style="font-size:13px">Prototype notice</strong><p class="section-caption" style="margin:5px 0 0">SIM selection is demonstrated with sample options. The native Android app must read available SIM subscriptions from the device. No SMS is sent by this prototype.</p></div>`, {secondary:true});
}

function render() {
  activeHeaderBack = false;
  const app = $('#app');
  const views = {
    home: renderHome, audience: renderAudience, 'add-recipient': renderAddRecipient,
    contacts: renderContacts, 'contact-detail': renderContactDetail, 'contact-groups': renderContactGroups, 'add-contact': ()=>renderAddContact(false), 'edit-contact-screen': ()=>renderAddContact(true),
    'import-options': renderImportOptions, 'phone-import': renderPhoneImport, 'csv-select': renderCsvSelect, 'csv-preview': renderCsvPreview,
    groups: renderGroups, 'group-detail': renderGroupDetail, 'group-editor': renderGroupEditor, 'group-add-members': renderGroupAddMembers, 'group-add-manual': renderGroupAddManual,
    'saved-templates': renderSavedTemplates, templates: renderTemplates, 'template-editor': renderTemplateEditor, review: renderReview, sending: renderSending,
    results: renderResults, history: renderHistory, 'history-detail': renderHistoryDetail, settings: renderSettings
  };
  app.innerHTML = (views[state.screen] || renderHome)();
  renderToast();
}

function navigate(screen, {replace=false, root=false}={}) {
  if (!screen) return;
  if (root) state.navigationStack = [];
  else if (replace) {
    if (state.navigationStack[state.navigationStack.length-1] === screen) state.navigationStack.pop();
  } else if (state.screen !== screen) {
    state.navigationStack.push(state.screen);
  }
  state.screen = screen;
  render();
}
function goBack() {
  const previous = state.navigationStack.pop();
  state.screen = previous || 'home';
  render();
}
function clearComposition() {
  state.draft = ''; state.selectedTemplateId = null;
  state.selectedGroups = []; state.manualAdds = []; state.exclusions = [];
  state.match = 'OR'; state.audienceFilter = 'all'; state.audienceSearch = '';
  state.audienceSort = 'az'; state.addRecipientSearch = '';
  state.saveManualRecipientToContacts = false;
  try { localStorage.setItem('grouptext-prototype-ui', JSON.stringify({draft:''})); } catch (_) {}
}
function findFilterValue(id) { return $(id)?.value || ''; }

$('#app').addEventListener('click', event => {
  const button = event.target.closest('button,[data-screen],[data-template],[data-contact],[data-group-detail],[data-favorite],[data-template-edit],[data-history],[data-add-audience],[data-toggle-group],[data-filter],[data-recipient-toggle],[data-phone-id],[data-csv-remove],[data-csv-select],[data-contact-group],[data-remove-group-member]');
  if (!button) return;
  if (button.dataset.screen) {
    if (button.dataset.screen === 'saved-templates') state.templateSearch='';
    const isMainTab = button.classList.contains('nav-item');
    navigate(button.dataset.screen, {root:isMainTab});
    return;
  }
  if (button.dataset.action) {
    const action = button.dataset.action;
    switch (action) {
      case 'back': goBack(); break;
      case 'toggle-templates': state.templateSearch=''; navigate('saved-templates'); break;
      case 'audience-done': goBack(); break;
      case 'match-info': toast('OR includes a contact in any selected group. AND includes contacts who belong to every selected group.'); break;
      case 'edit-message': navigate('home'); break;
      case 'edit-contact': navigate('edit-contact-screen'); break;
      case 'manage-contact-groups': { const c=getContact(state.selectedContactId); state.contactGroupSelection=[...(c?.groups||[])]; navigate('contact-groups'); break; }
      case 'save-contact-groups': { const c=getContact(state.selectedContactId); if(c){c.groups=[...state.contactGroupSelection];groupData.forEach(g=>{g.memberIds=g.memberIds.filter(id=>id!==c.id);if(c.groups.includes(g.id)&&!g.memberIds.includes(c.id))g.memberIds.push(c.id);});}navigate('contact-detail',{replace:true});toast('Group memberships updated.');break; }
      case 'delete-contact': if (confirm('Delete this contact from the shared directory?')) { const idx=contacts.findIndex(c=>c.id===state.selectedContactId); if(idx>=0) contacts.splice(idx,1); groupData.forEach(g=>g.memberIds=g.memberIds.filter(id=>id!==state.selectedContactId)); state.manualAdds=state.manualAdds.filter(id=>id!==state.selectedContactId); state.exclusions=state.exclusions.filter(id=>id!==state.selectedContactId); navigate('contacts',{root:true}); toast('Contact deleted.'); } break;
      case 'create-group': state.selectedGroupId=null; navigate('group-editor'); break;
      case 'edit-group': navigate('group-editor'); break;
      case 'delete-group': { const g=getGroup(state.selectedGroupId); if(g && confirm(`Delete the ${g.name} group? Contacts will remain in your directory.`)){ groupData.splice(groupData.indexOf(g),1); state.selectedGroups=state.selectedGroups.filter(id=>id!==g.id); contacts.forEach(c=>c.groups=c.groups.filter(id=>id!==g.id)); navigate('groups',{replace:true}); toast('Group deleted. Contacts were kept.'); } break; }
      case 'group-add-members': navigate('group-add-members'); break;
      case 'group-add-manual': navigate('group-add-manual'); break;
      case 'group-add-confirm': { const g=getGroup(state.selectedGroupId); const ids=$$('.group-add-check:checked').map(x=>x.value); if(g){g.memberIds=[...new Set([...g.memberIds,...ids])]; ids.forEach(id=>{const c=getContact(id);if(c&&!c.groups.includes(g.id))c.groups.push(g.id);});} navigate('group-detail',{replace:true}); toast(`${ids.length} contact(s) added to group.`); break; }
      case 'create-template': state.selectedTemplateIdForEdit=null; state.templateDraftName=''; state.templateDraftBody=''; state.templateDraftFavorite=false; navigate('template-editor'); break;
      case 'delete-template': { const t=getTemplate(state.selectedTemplateIdForEdit); if(t&&confirm(`Delete “${t.name}”?`)){templates.splice(templates.indexOf(t),1);state.selectedTemplateId=null; navigate('templates',{replace:true});toast('Template deleted.');} break; }
      case 'send-now': initSending(false); break;
      case 'cancel-send': { state.sendCancelled=true; clearInterval(state.sendingTimer); state.sendBatch.slice(state.sendIndex).forEach(item=>{item.status='cancelled';}); state.sendIndex=state.sendBatch.length; finishSending(); break; }
      case 'retry-failed': initSending(true); break;
      case 'done-results': {
        if (state.sendOriginScreen === 'history-detail') { goBack(); }
        else { clearComposition(); navigate('home',{root:true}); }
        break;
      }
      case 'history-retry': { const h=history.find(x=>x.id===state.selectedHistoryId); if(h&&h.failedIds?.length){state.sendFailed=[...h.failedIds];initSending(true);} else toast('No retryable failed recipients in this batch.'); break; }
      case 'phone-select-all': state.selectedPhoneIds=phoneContacts.map(p=>p.id); render(); break;
      case 'import-phone': { const selected=phoneContacts.filter(p=>state.selectedPhoneIds.includes(p.id)); let added=0; selected.forEach(p=>{const norm=normalizePhone(p.phone);let found=contacts.find(c=>normalizePhone(c.phone)===norm);if(!found){const id=`c${Date.now()}${added}`;found={id,name:p.name,phone:p.phone,groups:[],source:'phone'};contacts.push(found);added++;}}); state.selectedPhoneIds=[]; navigate('contacts',{root:true});toast(`${selected.length} phone contact(s) checked. ${added} new contact(s) added.`); break; }
      case 'csv-example': state.csvRows=[{id:'csv1',name:'Alice Johnson',phone:'+1 416-555-1001',selected:true,removed:false,assignedGroups:['volunteers']},{id:'csv2',name:'Bob Smith',phone:'+1 647-555-1002',selected:true,removed:false,assignedGroups:['work']},{id:'csv3',name:'New Contact',phone:'+1 905-555-1088',selected:true,removed:false,assignedGroups:[]},{id:'csv4',name:'Invalid Example',phone:'123',selected:true,removed:false,assignedGroups:[]}];state.csvFileName='Sample contacts.csv';navigate('csv-preview');break;
      case 'csv-preview': navigate('csv-preview'); break;
      case 'csv-assign': { const ids=$$('.csv-row-check:checked').map(x=>x.dataset.csvSelect); const selected=[...$('#csvGroups').selectedOptions].map(o=>o.value); state.csvGroups=selected; if(!ids.length)toast('Select at least one row first.');else {ids.forEach(id=>{const row=state.csvRows.find(r=>r.id===id);if(row)row.assignedGroups=[...new Set([...(row.assignedGroups||[]),...selected])];});toast(`Group assignment applied to ${ids.length} selected row(s).`);} render(); break; }
      case 'csv-confirm': confirmCsvImport(); break;
      default: break;
    }
    return;
  }
  if (button.dataset.template) {
    const t=getTemplate(button.dataset.template);
    if(t){state.draft=t.body;state.selectedTemplateId=t.id;state.templatesLastUsed=t.id;if(state.screen==='saved-templates')goBack();else render();toast(`“${t.name}” added to your message.`);}
    return;
  }
  if (button.dataset.contact) { state.selectedContactId=button.dataset.contact; navigate('contact-detail'); return; }
  if (button.dataset.groupDetail) { state.selectedGroupId=button.dataset.groupDetail; navigate('group-detail'); return; }
  if (button.dataset.templateEdit) { state.selectedTemplateIdForEdit=button.dataset.templateEdit; navigate('template-editor'); return; }
  if (button.dataset.favorite) { const t=getTemplate(button.dataset.favorite); if(t){t.favorite=!t.favorite;render();toast(t.favorite?'Added to favourites.':'Removed from favourites.');} return; }
  if (button.dataset.history) { state.selectedHistoryId=button.dataset.history; navigate('history-detail'); return; }
  if (button.dataset.addAudience) { const id=button.dataset.addAudience; if(!state.manualAdds.includes(id))state.manualAdds.push(id); state.exclusions=state.exclusions.filter(x=>x!==id); state.addRecipientSearch=''; navigate('audience',{replace:true});toast(`${contactLabel(id)} added to this audience.`); return; }
  if (button.dataset.toggleGroup) {
    const id=button.dataset.toggleGroup;
    state.selectedGroups=state.selectedGroups.includes(id)?state.selectedGroups.filter(x=>x!==id):[...state.selectedGroups,id];
    if (state.audienceFilter.startsWith('group:') && !state.selectedGroups.includes(state.audienceFilter.slice(6))) state.audienceFilter='all';
    refreshAudienceUI({groups:true}); return;
  }
  if (button.dataset.filter) { state.audienceFilter=button.dataset.filter; refreshAudienceUI({rows:true}); return; }
  if (button.dataset.recipientToggle) {
    const id=button.dataset.recipientToggle;
    if (button.checked) state.exclusions=state.exclusions.filter(x=>x!==id);
    else if (!state.exclusions.includes(id)) state.exclusions.push(id);
    refreshAudienceUI({rows:true}); return;
  }
  if (button.dataset.csvRemove) { const row=state.csvRows.find(r=>r.id===button.dataset.csvRemove);if(row)row.removed=true;render();return; }
  if (button.dataset.contactGroup) { const id=button.dataset.contactGroup; state.contactGroupSelection=state.contactGroupSelection.includes(id)?state.contactGroupSelection.filter(x=>x!==id):[...state.contactGroupSelection,id]; render(); return; }
  if (button.dataset.removeGroupMember) { const g=getGroup(state.selectedGroupId), id=button.dataset.removeGroupMember;if(g){g.memberIds=g.memberIds.filter(x=>x!==id);const c=getContact(id);if(c)c.groups=c.groups.filter(x=>x!==g.id);}render();toast('Contact removed from this group.');return; }
});

$('#app').addEventListener('input', event => {
  const el=event.target;
  if (el.id==='messageDraft') {
    state.draft=el.value;try{localStorage.setItem('grouptext-prototype-ui',JSON.stringify({draft:state.draft}));}catch(_){}const info=charInfo(state.draft);const meta=$('.composer-meta');if(meta)meta.innerHTML=`<span>${info.count} / ${info.max}</span><span class="segment-label">${info.segments} SMS ${info.segments===1?'segment':'segments'}</span>`;
    const send=$('.home-primary');if(send)send.disabled=!(state.draft.trim()&&audienceCount()>0);return;
  }
  if (el.id==='audienceSearch') {state.audienceSearch=el.value;const list=$('#recipientList');if(list)list.innerHTML=recipientRows();return;}
  if (el.id==='addRecipientSearch') {state.addRecipientSearch=el.value;const q=el.value.toLowerCase();const list=$('#addRecipientResults');if(list){const matches=contacts.filter(c=>!audienceCandidates().includes(c.id)&&(!q||`${c.name} ${c.phone}`.toLowerCase().includes(q))).slice(0,8);list.innerHTML=matches.map(c=>`<button class="data-row" data-add-audience="${c.id}"><span class="row-leading">${icon('user')}</span><span class="row-copy"><strong>${esc(c.name)}</strong><small>${esc(c.phone)}</small></span><span class="row-trailing">Add ${icon('plus')}</span></button>`).join('')||'<div class="empty-state">No matching contacts.</div>';}return; }
  if (el.id==='contactSearch') {state.contactSearch=el.value;const list=$('#contactResults');if(list){const q=el.value.toLowerCase();list.innerHTML=contactListRows(contacts.filter(c=>`${c.name} ${c.phone}`.toLowerCase().includes(q)).sort((a,b)=>a.name.localeCompare(b.name)));}return;}
  if (el.id==='groupSearch') {state.groupSearch=el.value;const list=$('#groupResults');if(list){const q=el.value.toLowerCase();list.innerHTML=groupData.filter(g=>g.name.toLowerCase().includes(q)).map(g=>`<button class="data-row" data-group-detail="${g.id}"><span class="row-leading">${icon('users')}</span><span class="row-copy"><strong>${esc(g.name)}</strong><small>${g.memberIds.length} members</small></span>${icon('chevron-right')}</button>`).join('');}return;}
  if (el.id==='savedTemplateSearch') {const value=el.value;state.templateSearch=value;render();const input=$('#savedTemplateSearch');if(input){input.focus();input.setSelectionRange(value.length,value.length);}return;}
  if (el.id==='templateSearch') {state.templateSearch=el.value;const screen=$('.app-viewport');if(screen){render();const input=$('#templateSearch');if(input){input.focus();input.setSelectionRange(input.value.length,input.value.length);}}return;}
  if (el.id==='csvSearch') {state.csvSearch=el.value;const scroll=$('.app-viewport')?.scrollTop||0;render();const input=$('#csvSearch');if(input){input.focus();input.setSelectionRange(input.value.length,input.value.length);}$('.app-viewport').scrollTop=scroll;return;}
  if (el.id==='groupMemberSearch') {const q=el.value.toLowerCase();const list=$('#groupMemberList');if(list){const g=getGroup(state.selectedGroupId);list.innerHTML=(g?.memberIds||[]).map(getContact).filter(c=>c&&`${c.name} ${c.phone}`.toLowerCase().includes(q)).sort((a,b)=>a.name.localeCompare(b.name)).map(groupMemberRow).join('');}return;}
  if (el.id==='groupAddSearch') {const q=el.value.toLowerCase();const g=getGroup(state.selectedGroupId);const list=$('#groupAddList');if(list)list.innerHTML=contacts.filter(c=>!g?.memberIds.includes(c.id)&&`${c.name} ${c.phone}`.toLowerCase().includes(q)).slice(0,20).map(c=>`<label class="group-option"><input class="checkbox group-add-check" type="checkbox" value="${c.id}"><span class="group-copy"><strong>${esc(c.name)}</strong><small>${esc(c.phone)}</small></span></label>`).join('');return;}
  if (el.id==='phoneSearch') {const q=el.value.toLowerCase();const list=$('#phoneContactList');if(list)list.innerHTML=phoneContacts.filter(c=>`${c.name} ${c.phone}`.toLowerCase().includes(q)).map(c=>`<label class="group-option"><input class="checkbox phone-check" type="checkbox" data-phone-id="${c.id}" ${state.selectedPhoneIds.includes(c.id)?'checked':''}><span class="group-copy"><strong>${esc(c.name)}</strong><small>${esc(c.phone)}</small></span></label>`).join('');return;}
  if (el.id==='templateBody') {const meta=$('#templateBodyMeta');if(meta)meta.textContent=`${el.value.length} characters`;return;}
  if (el.dataset.csvId && el.dataset.csvField) {const row=state.csvRows.find(r=>r.id===el.dataset.csvId);if(row)row[el.dataset.csvField]=el.value;return;}
});

$('#app').addEventListener('change', event => {
  const el=event.target;
  if (el.id==='simPreference') {
    state.simPreference = simOptions.some(option => option.value===el.value) ? el.value : 'device-default';
    saveUiPreferences();
    toast(`Outgoing SMS SIM set to ${selectedSimLabel()}.`);
    return;
  }
  if (el.id==='defaultCountry') {
    state.defaultCountry = countryOptions.some(option => option.code===el.value) ? el.value : 'CA';
    saveUiPreferences();
    const hint=$('#defaultCountryHint');
    if(hint) hint.textContent = `${defaultCountryHint()} Numbers entered without an international code use this setting.`;
    toast(`Default country set to ${getDefaultCountry().name}.`);
    return;
  }
  if (el.name==='match') {state.match=el.value;refreshAudienceUI({rows:true});return;}
  if (el.id==='audienceSort') {state.audienceSort=el.value;const list=$('#recipientList');if(list)list.innerHTML=recipientRows();return;}
  if (el.id==='saveManualContact') {state.saveManualRecipientToContacts=el.checked;const options=$('#manualContactOptions');if(options)options.hidden=!el.checked;return;}
  if (el.dataset.phoneId) {const id=el.dataset.phoneId;state.selectedPhoneIds=el.checked?[...new Set([...state.selectedPhoneIds,id])]:state.selectedPhoneIds.filter(x=>x!==id);const count=$('#phoneSelectedCount');if(count)count.textContent=state.selectedPhoneIds.length;return;}
  if (el.dataset.csvSelect) {const row=state.csvRows.find(r=>r.id===el.dataset.csvSelect);if(row)row.selected=el.checked;const button=$('[data-action="csv-confirm"]');if(button){const n=state.csvRows.filter(r=>!r.removed&&r.selected).length;button.textContent=`Confirm Import (${n})`;button.disabled=!n;}return;}
  if (el.id==='csvSelectAll') {state.csvRows.forEach(r=>{if(!r.removed)r.selected=el.checked;});render();return;}
  if (el.id==='csvGroups') {state.csvGroups=[...el.selectedOptions].map(o=>o.value);return;}
  if (el.id==='csvFile' && el.files?.[0]) {loadCsv(el.files[0]);return;}
});

$('#app').addEventListener('submit', event => {
  const form=event.target.closest('form[data-form]');if(!form)return;event.preventDefault();const type=form.dataset.form;const fd=new FormData(form);
  if(type==='manual-audience') {
    const name=String(fd.get('name')||'').trim(), rawNumber=String(fd.get('phone')||'').trim();
    if(normalizePhone(rawNumber).length<10){toast('Enter a valid phone number with at least 10 digits.');return;}
    const number=formatPhoneForDefaultCountry(rawNumber);
    const normalized=normalizePhone(number);
    let c=contacts.find(x=>normalizePhone(x.phone)===normalized) || state.audienceOnlyContacts.find(x=>normalizePhone(x.phone)===normalized);
    const saveToContacts=fd.get('saveContact')==='on';
    if(!c){
      c={id:`${saveToContacts?'c':'aud'}${Date.now()}`,name,phone:number,groups:[],source:saveToContacts?'manual':'audience-only'};
      if(saveToContacts)contacts.push(c);else state.audienceOnlyContacts.push(c);
    } else if(!c.name&&name)c.name=name;
    if(saveToContacts && !contacts.some(x=>x.id===c.id)) {
      state.audienceOnlyContacts=state.audienceOnlyContacts.filter(x=>x.id!==c.id); c.source='manual'; contacts.push(c);
    }
    if(saveToContacts) {
      const groupIds=[...new Set(fd.getAll('groups').map(String).filter(Boolean))];
      groupIds.forEach(gid=>{const g=getGroup(gid);if(g&&!g.memberIds.includes(c.id))g.memberIds.push(c.id);if(g&&!c.groups.includes(gid))c.groups.push(gid);});
    }
    state.manualAdds=[...new Set([...state.manualAdds,c.id])];state.exclusions=state.exclusions.filter(x=>x!==c.id);
    state.addRecipientSearch='';state.saveManualRecipientToContacts=false;
    navigate('audience',{replace:true});toast(saveToContacts?'Recipient added to audience and saved to Contacts.':'Recipient added to this audience only.');return;
  }
  if(type==='add-contact'||type==='edit-contact') {
    const name=String(fd.get('name')||'').trim(), rawNumber=String(fd.get('phone')||'').trim();
    if(normalizePhone(rawNumber).length<10){toast('Enter a valid phone number with at least 10 digits.');return;}
    const number=formatPhoneForDefaultCountry(rawNumber);
    const duplicate=contacts.find(c=>normalizePhone(c.phone)===normalizePhone(number)&&c.id!==state.selectedContactId);
    if(duplicate){toast(`That number already belongs to ${duplicate.name}.`);return;}
    if(type==='edit-contact'){const c=getContact(state.selectedContactId);if(c){c.name=name;c.phone=number;}navigate('contact-detail',{replace:true});toast('Contact updated.');}
    else {const c={id:`c${Date.now()}`,name,phone:number,groups:[],source:'manual'};contacts.push(c);const groupIds=[...new Set(fd.getAll('groups').map(String).filter(Boolean))];groupIds.forEach(gid=>{const g=getGroup(gid);if(g){c.groups.push(gid);g.memberIds.push(c.id);}});navigate('contacts',{replace:true});toast('Contact saved.');}return;
  }
  if(type==='group-add-manual') {
    const name=String(fd.get('name')||'').trim(), rawNumber=String(fd.get('phone')||'').trim();
    if(normalizePhone(rawNumber).length<10){toast('Enter a valid phone number with at least 10 digits.');return;}
    const number=formatPhoneForDefaultCountry(rawNumber);
    const g=getGroup(state.selectedGroupId);if(!g){toast('The selected group could not be found.');return;}
    const normalized=normalizePhone(number);
    let c=contacts.find(item=>normalizePhone(item.phone)===normalized) || state.audienceOnlyContacts.find(item=>normalizePhone(item.phone)===normalized);
    if(!c){c={id:`c${Date.now()}`,name,phone:number,groups:[],source:'manual'};contacts.push(c);}
    else if(!contacts.some(item=>item.id===c.id)){state.audienceOnlyContacts=state.audienceOnlyContacts.filter(item=>item.id!==c.id);c.source='manual';contacts.push(c);}
    if(!c.name&&name)c.name=name;
    if(!g.memberIds.includes(c.id))g.memberIds.push(c.id);
    if(!c.groups.includes(g.id))c.groups.push(g.id);
    const otherGroups=[...new Set(fd.getAll('groups').map(String).filter(Boolean))];
    otherGroups.forEach(gid=>{const other=getGroup(gid);if(other&&!other.memberIds.includes(c.id))other.memberIds.push(c.id);if(other&&!c.groups.includes(gid))c.groups.push(gid);});
    // Return directly to Group Details, removing both intermediate add screens from the back stack.
    if(state.navigationStack.length)state.navigationStack.pop();
    if(state.navigationStack[state.navigationStack.length-1]==='group-detail')state.navigationStack.pop();
    state.screen='group-detail';render();toast(`${c.name} added to ${g.name} and saved to Contacts.`);return;
  }
  if(type==='group-editor') {
    const name=String(fd.get('name')||'').trim();if(!name)return;
    const current=getGroup(state.selectedGroupId);if(current){current.name=name;navigate('group-detail',{replace:true});toast('Group renamed.');}
    else {const g={id:`g${Date.now()}`,name,memberIds:[]};groupData.push(g);state.selectedGroupId=g.id;navigate('group-detail',{replace:true});toast('Group created.');}return;
  }
  if(type==='template-editor') {
    const name=String(fd.get('name')||'').trim(), body=String(fd.get('body')||'').trim(), favorite=fd.get('favorite')==='on';if(!name||!body)return;
    const t=getTemplate(state.selectedTemplateIdForEdit);if(t){t.name=name;t.body=body;t.favorite=favorite;}else templates.unshift({id:`t${Date.now()}`,name,body,favorite,updated:0});
    state.templateSearch='';navigate('templates',{replace:true});toast('Template saved.');return;
  }
});

function loadCsv(file) {
  state.csvFileName=file.name;
  const reader=new FileReader();
  reader.onload=()=>{
    const lines=String(reader.result||'').split(/\r?\n/).filter(line=>line.trim());
    if(lines.length<2){toast('The CSV file has no contact rows.');return;}
    const parseLine=line=>{const out=[];let cell='',quoted=false;for(let i=0;i<line.length;i++){const ch=line[i];if(ch==='"'&&line[i+1]==='"'&&quoted){cell+='"';i++;}else if(ch==='"'){quoted=!quoted;}else if(ch===','&&!quoted){out.push(cell);cell='';}else cell+=ch;}out.push(cell);return out;};
    const headers=parseLine(lines[0]).map(x=>x.trim().toLowerCase());
    const nameIndex=headers.indexOf('name'), phoneIndex=headers.indexOf('phone');
    if(nameIndex<0||phoneIndex<0){toast('CSV needs name and phone columns.');return;}
    state.csvRows=lines.slice(1).map((line,i)=>{const cells=parseLine(line);return{id:`csv${Date.now()}${i}`,name:(cells[nameIndex]||'').trim(),phone:(cells[phoneIndex]||'').trim(),selected:true,removed:false,assignedGroups:[]};});
    navigate('csv-preview');
  };
  reader.onerror=()=>toast('Could not read this file.');reader.readAsText(file);
}
function confirmCsvImport() {
  const rows=state.csvRows.filter((r,i)=>!r.removed&&r.selected&&!getCsvStatus(r,state.csvRows.indexOf(r)).invalid&&!getCsvStatus(r,state.csvRows.indexOf(r)).duplicate);
  let created=0, assigned=0;
  rows.forEach(row=>{
    const importedPhone=formatPhoneForDefaultCountry(row.phone);
    let c=contacts.find(x=>normalizePhone(x.phone)===normalizePhone(importedPhone));
    if(!c){c={id:`c${Date.now()}${created}`,name:row.name,phone:importedPhone,groups:[],source:'csv'};contacts.push(c);created++;}
    else if(!c.name&&row.name)c.name=row.name;
    (row.assignedGroups||[]).forEach(gid=>{const g=getGroup(gid);if(g&&!g.memberIds.includes(c.id)){g.memberIds.push(c.id);assigned++;}if(g&&!c.groups.includes(gid))c.groups.push(gid);});
  });
  navigate('contacts',{root:true});toast(`Imported ${rows.length} row(s). ${created} contact(s) created; ${assigned} group assignment(s) added.`);
}

// Preserve the unfinished draft and user preferences locally for this prototype.
// Contacts, recipient lists, and message history are not written to localStorage.
try {
  const saved = JSON.parse(localStorage.getItem('grouptext-prototype-ui') || 'null');
  if (saved && typeof saved.draft==='string') state.draft=saved.draft;
  if (saved && simOptions.some(option => option.value===saved.simPreference)) state.simPreference=saved.simPreference;
  if (saved && countryOptions.some(option => option.code===saved.defaultCountry)) state.defaultCountry=saved.defaultCountry;
} catch (_) {}
window.addEventListener('beforeunload', saveUiPreferences);

render();
