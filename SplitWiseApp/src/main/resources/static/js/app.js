/* SplitWise UI – plain JavaScript single page app (hash routing). */

const view = document.getElementById('view');
const state = { users: [], group: null };
let G = null; // data of the group currently shown

// ---------- helpers ----------
const $ = (sel, root = document) => root.querySelector(sel);
const esc = (s) => String(s ?? '').replace(/[&<>"']/g,
  (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const money = (n) => '₹' + Number(n || 0).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
const round2 = (n) => Math.round((Number(n) + Number.EPSILON) * 100) / 100;
const fmtDate = (d) => (d ? new Date(d).toLocaleString([], { dateStyle: 'medium', timeStyle: 'short' }) : '');
const initial = (name) => esc((name || '?').trim().charAt(0).toUpperCase());

function toast(message, type = '') {
  const el = document.createElement('div');
  el.className = `toast ${type}`;
  el.textContent = message;
  $('#toasts').appendChild(el);
  setTimeout(() => el.remove(), 3500);
}

function showError(err) {
  view.innerHTML = `<div class="error-box"><strong>Something went wrong.</strong><br>${esc(err.message)}
    <p><button class="btn btn-ghost" data-action="reload">Retry</button></p></div>`;
}

const loading = () => { view.innerHTML = '<div class="loading">Loading…</div>'; };

function emptyState(icon, text) {
  return `<div class="empty"><div class="big">${icon}</div><p>${text}</p></div>`;
}

function amountClass(n) {
  if (n > 0.005) return 'pos';
  if (n < -0.005) return 'neg';
  return 'zero';
}

// ---------- modal ----------
let modalHandler = null;

function openModal({ title, body, submitLabel = 'Save', onSubmit = null, onOpen = null }) {
  $('#modal-title').textContent = title;
  $('#modal-body').innerHTML = body;
  $('#modal-error').textContent = '';
  const submit = $('#modal-submit');
  submit.textContent = submitLabel;
  submit.hidden = !onSubmit;
  $('#modal-cancel').textContent = onSubmit ? 'Cancel' : 'Close';
  modalHandler = onSubmit;
  $('#modal').showModal();
  if (onOpen) onOpen($('#modal-form'));
}

$('#modal-cancel').addEventListener('click', () => $('#modal').close());
$('#modal-form').addEventListener('submit', async (e) => {
  e.preventDefault();
  if (!modalHandler) return;
  const btn = $('#modal-submit');
  btn.disabled = true;
  $('#modal-error').textContent = '';
  try {
    await modalHandler(e.target);
    $('#modal').close();
  } catch (err) {
    $('#modal-error').textContent = err.message;
  } finally {
    btn.disabled = false;
  }
});

// ---------- routing ----------
function setActiveNav(name) {
  document.querySelectorAll('[data-nav]').forEach((a) => a.classList.toggle('active', a.dataset.nav === name));
}

async function route() {
  const parts = (location.hash || '#/groups').slice(2).split('/');
  setActiveNav(parts[0]);
  loading();
  try {
    if (parts[0] === 'users') await renderUsers();
    else if (parts[0] === 'groups' && parts[1]) await renderGroup(parts[1]);
    else await renderGroups();
  } catch (err) {
    showError(err);
  }
}

window.addEventListener('hashchange', route);

// =====================================================================
// Users
// =====================================================================
async function renderUsers() {
  state.users = await api.listUsers();
  const rows = state.users.map((u) => `
    <tr>
      <td>${u.id}</td>
      <td><span class="avatar">${initial(u.name)}</span>${esc(u.name)}</td>
      <td>${esc(u.email)}</td>
      <td>${esc(u.mobile)}</td>
      <td>${fmtDate(u.createdAt)}</td>
      <td class="actions">
        <button class="btn btn-ghost btn-sm" data-action="userActivity" data-id="${u.id}">Activity</button>
        <button class="btn btn-ghost btn-sm" data-action="editUser" data-id="${u.id}">Edit</button>
      </td>
    </tr>`).join('');

  view.innerHTML = `
    <div class="page-head">
      <div><h1>Users</h1><p class="subtitle">People who can join groups and share expenses.</p></div>
      <button class="btn btn-primary" data-action="newUser">+ New user</button>
    </div>
    <div class="card table-wrap">
      ${state.users.length ? `<table>
        <thead><tr><th>ID</th><th>Name</th><th>Email</th><th>Mobile</th><th>Joined</th><th></th></tr></thead>
        <tbody>${rows}</tbody></table>` : emptyState('👤', 'No users yet. Create the first one.')}
    </div>`;
}

function userForm(u = {}) {
  return `
    <label>Name<input name="name" required maxlength="80" value="${esc(u.name)}"></label>
    <label>Email<input name="email" type="email" required maxlength="120" value="${esc(u.email)}"></label>
    <label>Mobile<input name="mobile" required pattern="[0-9+\\- ]{7,15}" title="7-15 digits" value="${esc(u.mobile)}"></label>`;
}

function readUser(form) {
  const f = new FormData(form);
  return { name: f.get('name').trim(), email: f.get('email').trim(), mobile: f.get('mobile').trim() };
}

function newUser() {
  openModal({
    title: 'New user',
    body: userForm(),
    submitLabel: 'Create',
    onSubmit: async (form) => {
      await api.createUser(readUser(form));
      toast('User created', 'success');
      renderUsers().catch(showError);
    },
  });
}

function editUser(id) {
  const u = state.users.find((x) => x.id === Number(id));
  if (!u) return;
  openModal({
    title: `Edit ${u.name}`,
    body: userForm(u),
    onSubmit: async (form) => {
      await api.updateUser(u.id, readUser(form));
      toast('User updated', 'success');
      renderUsers().catch(showError);
    },
  });
}

async function userActivity(id) {
  const u = state.users.find((x) => x.id === Number(id));
  if (!u) return;
  openModal({ title: u.name, body: '<p class="meta">Loading…</p>' });
  try {
    const [groups, settlements] = await Promise.all([api.userGroups(u.email), api.userSettlements(u.id)]);
    $('#modal-body').innerHTML = `
      <h4>Groups</h4>
      ${groups.length ? `<ul class="plain-list">${groups.map((g) =>
        `<li><a href="#/groups/${g.id}" data-close-modal>${esc(g.name)}</a><span class="meta">${esc(g.description)}</span></li>`).join('')}</ul>`
        : '<p class="meta">Not a member of any group.</p>'}
      <h4>Settlements made</h4>
      ${settlements.length ? `<ul class="plain-list">${settlements.map((s) => `<li>${esc(s)}</li>`).join('')}</ul>`
        : '<p class="meta">No settlements yet.</p>'}`;
  } catch (err) {
    $('#modal-error').textContent = err.message;
  }
}

// =====================================================================
// Groups list
// =====================================================================
async function renderGroups() {
  const [groups, users] = await Promise.all([api.listGroups(), api.listUsers()]);
  state.users = users;
  const cards = groups.map((g) => `
    <a class="card group-card" href="#/groups/${g.id}">
      <h3>${esc(g.name)}</h3>
      <p>${esc(g.description)}</p>
      <div class="meta">Created by ${esc(g.createdBy?.name || 'unknown')} · ${fmtDate(g.createdAt)}</div>
    </a>`).join('');

  view.innerHTML = `
    <div class="page-head">
      <div><h1>Groups</h1><p class="subtitle">Pick a group to manage its expenses, or start a new one.</p></div>
      <button class="btn btn-primary" data-action="newGroup">+ New group</button>
    </div>
    ${groups.length ? `<div class="grid">${cards}</div>` : `<div class="card">${emptyState('👥', 'No groups yet. Create your first group.')}</div>`}`;
}

function newGroup() {
  if (!state.users.length) {
    toast('Create a user first – a group needs a creator', 'error');
    location.hash = '#/users';
    return;
  }
  openModal({
    title: 'New group',
    submitLabel: 'Create group',
    body: `
      <label>Name<input name="name" required maxlength="80"></label>
      <label>Description<input name="description" maxlength="200"></label>
      <label>Created by
        <select name="createdBy" required>
          ${state.users.map((u) => `<option value="${esc(u.email)}">${esc(u.name)} (${esc(u.email)})</option>`).join('')}
        </select>
      </label>
      <label class="checkbox"><input type="checkbox" name="addCreator" checked> Add the creator as a member</label>`,
    onSubmit: async (form) => {
      const f = new FormData(form);
      const created = await api.createGroup({
        name: f.get('name').trim(),
        description: f.get('description').trim(),
        createdBy: f.get('createdBy'),
      });
      if (f.get('addCreator') && created && created.id) {
        await api.addMember(created.id, f.get('createdBy'));
      }
      toast('Group created', 'success');
      location.hash = created && created.id ? `#/groups/${created.id}` : '#/groups';
    },
  });
}

// =====================================================================
// Group detail
// =====================================================================
async function renderGroup(id) {
  await loadGroup(id);
  renderGroupView();
}

async function loadGroup(id) {
  const keepTab = G && String(G.id) === String(id) ? G.tab : 'expenses';
  const [group, members, expenses, balances, settlements, users] = await Promise.all([
    api.getGroup(id), api.listMembers(id), api.listExpenses(id),
    api.listBalances(id), api.groupSettlements(id), api.listUsers(),
  ]);
  state.users = users;
  G = { id: group.id, group, members, expenses, balances, settlements, tab: keepTab, balanceResult: '' };
}

const refreshGroup = () => loadGroup(G.id).then(renderGroupView).catch(showError);

// Members are returned as names only, so they are matched to users by name.
const memberUsers = () => G.members.map((n) => state.users.find((u) => u.name === n)).filter(Boolean);

function renderGroupView() {
  const g = G.group;
  const total = G.expenses.reduce((s, e) => s + Number(e.amount || 0), 0);
  const tabs = [
    ['expenses', 'Expenses', G.expenses.length],
    ['balances', 'Balances', G.balances.length],
    ['settlements', 'Settlements', G.settlements.length],
    ['members', 'Members', G.members.length],
  ];

  view.innerHTML = `
    <a class="back" href="#/groups">← All groups</a>
    <div class="page-head">
      <div>
        <h1>${esc(g.name)}</h1>
        <p class="subtitle">${esc(g.description || 'No description')} · created by ${esc(g.createdBy?.name || 'unknown')}</p>
      </div>
      <button class="btn btn-ghost" data-action="editGroup">Edit group</button>
    </div>
    <div class="stats">
      <div class="card stat"><div class="label">Total spent</div><div class="value">${money(total)}</div></div>
      <div class="card stat"><div class="label">Expenses</div><div class="value">${G.expenses.length}</div></div>
      <div class="card stat"><div class="label">Members</div><div class="value">${G.members.length}</div></div>
    </div>
    <div class="tabs">
      ${tabs.map(([key, label, n]) => `<button class="tab ${G.tab === key ? 'active' : ''}" data-action="tab" data-tab="${key}">${label}<span class="count">${n}</span></button>`).join('')}
    </div>
    <div id="tab-content" class="card">${renderTab()}</div>`;
}

function renderTab() {
  switch (G.tab) {
    case 'balances': return balancesTab();
    case 'settlements': return settlementsTab();
    case 'members': return membersTab();
    default: return expensesTab();
  }
}

function setTab(tab) {
  G.tab = tab;
  renderGroupView();
}

// ---- Expenses tab ----
function expensesTab() {
  const sorted = [...G.expenses].sort((a, b) => b.id - a.id);
  const rows = sorted.map((e) => `
    <tr>
      <td><strong>${esc(e.description)}</strong><div class="meta">${fmtDate(e.createdAt)}</div></td>
      <td>${esc(e.paidBy?.name)}</td>
      <td><span class="badge ${String(e.splitType).toLowerCase()}">${esc(e.splitType)}</span></td>
      <td>${(e.expenseSplits || []).map((s) => `<span class="chip">${esc(s.user?.name)}: ${money(s.shareAmount)}</span>`).join('')}</td>
      <td class="num"><strong>${money(e.amount)}</strong></td>
    </tr>`).join('');
  return `
    <div class="toolbar"><h3>Expenses</h3><button class="btn btn-primary" data-action="addExpense">+ Add expense</button></div>
    ${sorted.length ? `<div class="table-wrap"><table>
      <thead><tr><th>Description</th><th>Paid by</th><th>Split</th><th>Shares</th><th class="num">Amount</th></tr></thead>
      <tbody>${rows}</tbody></table></div>` : emptyState('🧾', 'No expenses yet.')}`;
}

function addExpense() {
  const mu = memberUsers();
  if (!mu.length) {
    toast('Add at least one member to the group first', 'error');
    setTab('members');
    return;
  }
  openModal({
    title: 'Add expense',
    submitLabel: 'Add expense',
    body: `
      <label>Description<input name="description" required maxlength="100" placeholder="e.g. Dinner"></label>
      <label>Amount (₹)<input name="amount" type="number" min="0.01" step="0.01" required></label>
      <label>Paid by
        <select name="paidBy">${mu.map((u) => `<option value="${esc(u.email)}">${esc(u.name)}</option>`).join('')}</select>
      </label>
      <label>Split
        <select name="splitType">
          <option value="EQUAL">Equally among all ${mu.length} member(s)</option>
          <option value="EXACT">Exact amounts</option>
        </select>
      </label>
      <p class="hint" id="equal-hint"></p>
      <div class="exact-box" id="exact-box" hidden>
        ${mu.map((u) => `<div class="exact-row"><span>${esc(u.name)}</span>
          <input class="exact-input" type="number" min="0" step="0.01" placeholder="0.00" data-email="${esc(u.email)}"></div>`).join('')}
        <div class="exact-summary" id="exact-summary"></div>
      </div>`,
    onOpen: (form) => {
      const amountEl = form.elements.amount;
      const typeEl = form.elements.splitType;
      const update = () => {
        const exact = typeEl.value === 'EXACT';
        $('#exact-box').hidden = !exact;
        const amount = Number(amountEl.value) || 0;
        $('#equal-hint').hidden = exact;
        $('#equal-hint').textContent = amount > 0 ? `Each member pays about ${money(round2(amount / mu.length))}.` : '';
        if (exact) {
          const sum = [...form.querySelectorAll('.exact-input')].reduce((s, i) => s + (Number(i.value) || 0), 0);
          const diff = round2(amount - sum);
          const el = $('#exact-summary');
          el.textContent = `Allocated ${money(sum)} of ${money(amount)} · ` +
            (Math.abs(diff) < 0.005 ? 'fully allocated ✓' : diff > 0 ? `${money(diff)} left` : `${money(-diff)} over`);
          el.className = 'exact-summary ' + (Math.abs(diff) < 0.005 ? 'pos' : 'neg');
        }
      };
      form.addEventListener('input', update);
      update();
    },
    onSubmit: async (form) => {
      const f = new FormData(form);
      const amount = round2(f.get('amount'));
      const splitType = f.get('splitType');
      const payload = {
        groupId: G.id,
        paidBy: f.get('paidBy'),
        description: f.get('description').trim(),
        amount,
        splitType,
      };
      if (!payload.description) throw new Error('Description is required');
      if (!(amount > 0)) throw new Error('Amount must be greater than zero');
      if (splitType === 'EXACT') {
        const shares = [...form.querySelectorAll('.exact-input')]
          .map((i) => ({ userId: i.dataset.email, amount: round2(i.value || 0) }))
          .filter((s) => s.amount > 0);
        if (!shares.length) throw new Error('Enter at least one share');
        const sum = shares.reduce((s, x) => s + x.amount, 0);
        if (Math.abs(sum - amount) >= 0.005) throw new Error(`Shares add up to ${money(sum)} but the amount is ${money(amount)}`);
        payload.exactShares = shares;
      }
      await api.addExpense(payload);
      toast('Expense added', 'success');
      refreshGroup();
    },
  });
}

// ---- Balances tab ----
function balancesTab() {
  const rows = G.balances.map((b) => {
    const label = b.amount > 0.005 ? 'is owed' : b.amount < -0.005 ? 'owes' : 'settled up';
    return `<tr>
      <td><span class="avatar">${initial(b.name)}</span>${esc(b.name)}</td>
      <td><span class="${amountClass(b.amount)}">${label}</span></td>
      <td class="num"><span class="${amountClass(b.amount)}">${money(Math.abs(b.amount))}</span></td>
      <td class="actions">${b.amount < -0.005
        ? `<button class="btn btn-ghost btn-sm" data-action="settle" data-name="${esc(b.name)}" data-amount="${round2(-b.amount)}">Settle up</button>` : ''}</td>
    </tr>`;
  }).join('');

  const mu = memberUsers();
  return `
    <div class="toolbar"><h3>Balances</h3><button class="btn btn-primary" data-action="settle">Record settlement</button></div>
    <p class="hint">Positive means the member is owed money; negative means the member owes money.</p>
    ${G.balances.length ? `<div class="table-wrap"><table>
      <thead><tr><th>Member</th><th>Status</th><th class="num">Amount</th><th></th></tr></thead>
      <tbody>${rows}</tbody></table></div>` : emptyState('⚖️', 'No balances yet. Add an expense first.')}
    ${mu.length ? `<hr style="border:none;border-top:1px solid var(--border);margin:18px 0">
      <div class="inline-check">
        <strong>Check a member:</strong>
        <select id="balance-user">${mu.map((u) => `<option value="${u.id}">${esc(u.name)}</option>`).join('')}</select>
        <button class="btn btn-ghost" data-action="checkBalance">Check</button>
        <span class="balance-result" id="balance-result">${G.balanceResult}</span>
      </div>` : ''}`;
}

async function checkBalance() {
  const sel = $('#balance-user');
  const out = $('#balance-result');
  out.textContent = 'Loading…';
  try {
    const b = await api.userBalance(G.id, sel.value);
    const amt = b ? b.amount : 0;
    const text = amt > 0.005 ? `is owed ${money(amt)}` : amt < -0.005 ? `owes ${money(-amt)}` : 'is settled up';
    const name = sel.options[sel.selectedIndex].text;
    out.innerHTML = `${esc(name)} <span class="${amountClass(amt)}">${text}</span>`;
    G.balanceResult = out.innerHTML;
  } catch (err) {
    out.textContent = '';
    toast(err.message, 'error');
  }
}

function settle(name, amount) {
  const mu = memberUsers();
  if (!mu.length) {
    toast('This group has no members', 'error');
    return;
  }
  openModal({
    title: 'Record settlement',
    submitLabel: 'Record',
    body: `
      <label>Who is paying?
        <select name="paidBy">${mu.map((u) => `<option value="${u.id}" ${u.name === name ? 'selected' : ''}>${esc(u.name)}</option>`).join('')}</select>
      </label>
      <label>Amount (₹)<input name="amount" type="number" min="0.01" step="0.01" required value="${amount || ''}"></label>
      <p class="hint">The amount is added to the paying member's balance, reducing what they owe.</p>`,
    onSubmit: async (form) => {
      const f = new FormData(form);
      const amt = round2(f.get('amount'));
      if (!(amt > 0)) throw new Error('Amount must be greater than zero');
      await api.createSettlement({ groupId: G.id, paidBy: Number(f.get('paidBy')), amount: amt });
      toast('Settlement recorded', 'success');
      G.tab = 'balances';
      refreshGroup();
    },
  });
}

// ---- Settlements tab ----
function settlementsTab() {
  return `
    <div class="toolbar"><h3>Settlements</h3><button class="btn btn-primary" data-action="settle">Record settlement</button></div>
    ${G.settlements.length ? `<ul class="plain-list">${G.settlements.map((s) => `<li>💵 ${esc(s)}</li>`).join('')}</ul>`
      : emptyState('🤝', 'No settlements recorded yet.')}`;
}

// ---- Members tab ----
function membersTab() {
  const mu = memberUsers();
  return `
    <div class="toolbar"><h3>Members</h3><button class="btn btn-primary" data-action="addMember">+ Add member</button></div>
    ${G.members.length ? `<ul class="plain-list">${G.members.map((n) => {
      const u = state.users.find((x) => x.name === n);
      return `<li>
        <span><span class="avatar">${initial(n)}</span>${esc(n)} ${u ? `<span class="meta">${esc(u.email)}</span>` : ''}</span>
        ${u ? `<button class="btn btn-danger btn-sm" data-action="removeMember" data-email="${esc(u.email)}" data-name="${esc(n)}">Remove</button>` : ''}
      </li>`;
    }).join('')}</ul>` : emptyState('👥', 'No members yet. Add someone to start splitting expenses.')}
    ${mu.length !== G.members.length ? '<p class="hint">Some members could not be matched to a user and cannot be removed from here.</p>' : ''}`;
}

function addMember() {
  const candidates = state.users.filter((u) => !G.members.includes(u.name));
  if (!candidates.length) {
    toast('All users are already members. Create more users first.', 'error');
    return;
  }
  openModal({
    title: 'Add member',
    submitLabel: 'Add',
    body: `<label>User
      <select name="email">${candidates.map((u) => `<option value="${esc(u.email)}">${esc(u.name)} (${esc(u.email)})</option>`).join('')}</select>
    </label>`,
    onSubmit: async (form) => {
      await api.addMember(G.id, new FormData(form).get('email'));
      toast('Member added', 'success');
      G.tab = 'members';
      refreshGroup();
    },
  });
}

async function removeMember(email, name) {
  if (!confirm(`Remove ${name} from this group?`)) return;
  try {
    await api.removeMember(G.id, email);
    toast('Member removed', 'success');
    refreshGroup();
  } catch (err) {
    toast(err.message, 'error');
  }
}

function editGroup() {
  const g = G.group;
  openModal({
    title: 'Edit group',
    body: `
      <label>Name<input name="name" required maxlength="80" value="${esc(g.name)}"></label>
      <label>Description<input name="description" maxlength="200" value="${esc(g.description)}"></label>`,
    onSubmit: async (form) => {
      const f = new FormData(form);
      await api.updateGroup(g.id, { name: f.get('name').trim(), description: f.get('description').trim() });
      toast('Group updated', 'success');
      refreshGroup();
    },
  });
}

// ---------- event delegation ----------
document.addEventListener('click', (e) => {
  if (e.target.closest('[data-close-modal]')) $('#modal').close();
  const el = e.target.closest('[data-action]');
  if (!el) return;
  const d = el.dataset;
  switch (d.action) {
    case 'reload': route(); break;
    case 'newUser': newUser(); break;
    case 'editUser': editUser(d.id); break;
    case 'userActivity': userActivity(d.id); break;
    case 'newGroup': newGroup(); break;
    case 'editGroup': editGroup(); break;
    case 'tab': setTab(d.tab); break;
    case 'addExpense': addExpense(); break;
    case 'settle': settle(d.name, d.amount); break;
    case 'checkBalance': checkBalance(); break;
    case 'addMember': addMember(); break;
    case 'removeMember': removeMember(d.email, d.name); break;
  }
});

route();
