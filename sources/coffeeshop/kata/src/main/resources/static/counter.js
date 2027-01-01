const el = id => document.getElementById(id);
const money = amount => new Intl.NumberFormat('en-IE', {style:'currency',currency:'EUR'}).format(amount);
let current = sessionStorage.getItem('ticket');
let menu = [];
let busy = false;

async function request(path, method = 'GET', body) {
  const response = await fetch(path, {method, headers:{'Content-Type':'application/json'}, body:JSON.stringify(body)});
  const data = await response.json();
  if (!response.ok) {
    if (response.status === 404) {
      current = null;
      sessionStorage.removeItem('ticket');
      showTicket(null);
    }
    throw new Error(data);
  }
  return data;
}

async function run(action) {
  if (busy) return;
  busy = true;
  el('notice').textContent = '';
  try { await action(); }
  catch (error) { el('notice').textContent = error.message + '. Refresh to check the latest state.'; }
  finally { busy = false; }
}

function button(label, action, disabled = false) {
  const node = document.createElement('button');
  node.textContent = label;
  node.disabled = disabled;
  node.onclick = () => run(action);
  return node;
}

function showTicket(ticket) {
  el('actions').replaceChildren();
  const open = ticket && ticket.stage !== 'DELIVERED';
  el('submit').disabled = !!open || !menu.length;
  if (!ticket) {
    el('details').textContent = 'No active ticket.';
    return;
  }
  el('details').textContent = [ticket.table ? 'Table ' + ticket.table : 'Takeaway',
    ticket.quantity + ' × ' + ticket.drink.product, ticket.drink.size,
    ticket.drink.milk, money(ticket.total), ticket.stage,
    ticket.readyCount + ' of ' + ticket.quantity + ' ready'].join(' · ');
  if (ticket.stage === 'PREPARING') {
    for (let i = 1; i <= ticket.quantity; i++) {
      el('actions').append(button('Cup ' + i + ' ready', async () =>
        showTicket(await request('/coffee/' + ticket.id + '/' + i, 'PUT'))));
    }
  }
  if (open) el('actions').append(button('Deliver', async () =>
    showTicket(await request('/order/' + ticket.id + '/deliver', 'PUT')), ticket.stage !== 'READY'));
}

async function refresh() {
  for (const key of ['beans', 'DAIRY', 'OAT']) {
    const path = '/inventory/' + key;
    const item = await request(path);
    const row = document.createElement('article');
    row.id = 'stock-' + key;
    row.className = item.low ? 'low' : '';
    row.append(key.toUpperCase() + ' · ' + item.quantity + '/' + item.capacity + (item.low ? ' · Low' : ''),
      button('Refill', async () => {
        await request(path, 'PUT', {expected:item.quantity, quantity:item.capacity});
        await refresh();
      }, item.quantity === item.capacity));
    const old = el(row.id);
    if (old) old.replaceWith(row);
    else el('stock').append(row);
  }
  showTicket(current ? await request('/order/' + current) : null);
}

function milkOptions() {
  const required = ['LATTE','CAPPUCCINO'].includes(el('product').value);
  el('milk').disabled = !required;
  el('milk').options[0].disabled = required;
  el('milk').value = required ? 'DAIRY' : 'NONE';
}

el('product').onchange = milkOptions;
el('refresh').onclick = () => run(refresh);
el('buy').onsubmit = event => {
  event.preventDefault();
  run(async () => {
    const table = Number(el('seat').value);
    const drink = {product:el('product').value, size:el('size').value, milk:el('milk').value, takeaway:table === 0};
    const payload = JSON.stringify({table, quantity:Number(el('qty').value), drink});
    const pending = JSON.parse(sessionStorage.getItem('pending') || 'null');
    const id = pending?.payload === payload ? pending.id : crypto.randomUUID();
    sessionStorage.setItem('pending', JSON.stringify({payload, id}));
    const ticket = await request('/order', 'POST', {id, ...JSON.parse(payload)});
    current = ticket.id;
    sessionStorage.setItem('ticket', current);
    sessionStorage.removeItem('pending');
    showTicket(ticket);
    await refresh();
  });
};
run(async () => {
  menu = await request('/menu');
  for (const item of menu) el('product').add(new Option(item.product + ' · ' + money(item.cents / 100), item.product));
  el('product').value = 'AMERICANO';
  milkOptions();
  await refresh();
});
