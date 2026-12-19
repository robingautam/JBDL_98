// Thin wrapper over the SplitWise REST API (same origin, served by Spring Boot).
const enc = encodeURIComponent;

// The backend always runs on port 8080. When the UI is opened from elsewhere
// (e.g. the IDE preview server on 63342) calls are sent to the backend explicitly.
const API_BASE = location.port === '8080' ? '' : 'http://localhost:8080';

async function request(method, path, body, contentType = 'application/json') {
  const opts = { method, headers: {} };
  if (body !== undefined) {
    opts.headers['Content-Type'] = contentType;
    opts.body = contentType === 'application/json' ? JSON.stringify(body) : body;
  }
  let res;
  try {
    res = await fetch(API_BASE + path, opts);
  } catch (e) {
    throw new Error('Cannot reach the server. Is the backend running?');
  }
  const text = await res.text();
  let data = text;
  if ((res.headers.get('content-type') || '').includes('json') && text) {
    try { data = JSON.parse(text); } catch (e) { /* keep raw text */ }
  }
  return { status: res.status, ok: res.ok, data };
}

// Prefer a human readable server message; otherwise use the supplied fallback.
function failure(res, fallback) {
  const d = res.data;
  if (typeof d === 'string' && d && d !== 'INTERNAL_SERVER_ERROR' && !d.startsWith('<')) {
    return new Error(d);
  }
  return new Error(`${fallback} (HTTP ${res.status})`);
}

// The API answers 404 for empty collections, so map that to [].
async function list(path, what) {
  const res = await request('GET', path);
  if (res.status === 404) return [];
  if (!res.ok || !Array.isArray(res.data)) throw failure(res, `Could not load ${what}`);
  return res.data;
}

async function mutate(method, path, body, fallback, contentType) {
  const res = await request(method, path, body, contentType);
  if (!res.ok) throw failure(res, fallback);
  return res;
}

const api = {
  // Users
  listUsers: () => list('/user/get', 'users'),
  createUser: (u) => mutate('POST', '/user/create', u,
    'Could not create user. The email or mobile may already be registered'),
  updateUser: (id, u) => mutate('PUT', `/user/update/${id}`, u,
    'Could not update user. The email or mobile may already be in use'),
  userGroups: (email) => list(`/user/${enc(email)}/groups`, 'groups'),

  // Groups
  listGroups: () => list('/groups/get', 'groups'),
  async getGroup(id) {
    const res = await request('GET', `/groups/get/${enc(id)}`);
    if (res.status === 404) throw new Error('Group not found');
    if (!res.ok) throw failure(res, 'Could not load group');
    return res.data;
  },
  async createGroup(g) {
    const res = await mutate('POST', '/groups/create', g,
      'Could not create group');
    return res.data;
  },
  async updateGroup(id, g) {
    const res = await mutate('PUT', `/groups/update/${id}`, g, 'Could not update group');
    return res.data;
  },
  listMembers: (id) => list(`/groups/${id}/members`, 'members'),
  addMember: (id, email) => mutate('POST', `/groups/${id}/members`, email,
    'Could not add member', 'text/plain'),
  removeMember: (id, email) => mutate('DELETE', `/groups/${id}/members/${enc(email)}`,
    undefined, 'Could not remove member'),

  // Expenses
  addExpense: (e) => mutate('POST', '/expenses/add', e,
    'Could not add expense. Check the group, payer and split'),
  listExpenses: (id) => list(`/expenses/get/${id}`, 'expenses'),

  // Balances
  listBalances: (id) => list(`/balances/groups/${id}/balances`, 'balances'),
  async userBalance(groupId, userId) {
    const res = await request('GET', `/balances/groups/${groupId}/users/${userId}/balance`);
    if (res.status === 404) return null;
    if (!res.ok) throw failure(res, 'Could not load balance');
    return res.data;
  },

  // Settlements
  async createSettlement(s) {
    const res = await mutate('POST', '/settlements/create', s, 'Could not record settlement');
    // The API answers 200 with an empty body when the group or user is unknown.
    if (!res.data || typeof res.data !== 'object') {
      throw new Error('Could not record settlement. Group or user not found');
    }
    return res.data;
  },
  groupSettlements: (id) => list(`/settlements/groups/${id}/settlements`, 'settlements'),
  userSettlements: (id) => list(`/settlements/users/${id}/settlements`, 'settlements'),
};
