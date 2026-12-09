/* Shared demo data for invite.html and scan.html.
   In the real app this comes from the Spring Boot API; here it is a fixed guest list
   so the guest's phone and the gate scanner agree on every code without a server. */
(function () {
  const EV = {
    name: 'Topaz COE Year-End Celebration', host: 'Sivamani', when: 'Fri 18 Dec · 6:30 PM',
    venue: 'The Park, Beach Road, Visakhapatnam', dress: 'Smart casual',
    parking: 'Free parking at the venue, entry from Beach Road.'
  };
  const CATS = {
    VVIP: {label: 'VVIP', zone: 'Private lounge · Table 1', lane: 'VVIP lane, Gate 1', color: '#b8902c', lead: 'requests the honour of your presence at the', perk: 'Valet parking and a personal host on arrival'},
    VIP: {label: 'VIP', zone: 'Front rows · Zone A', lane: 'Priority lane', color: '#8e2a9a', lead: 'requests the pleasure of your company at the', perk: 'Reserved front-row seating'},
    FAMILY: {label: 'Family', zone: 'Family tables · Zone B', lane: 'Main entrance', color: '#ea6a12', lead: "can't celebrate without you. Join us for the", perk: 'Seated together with family'},
    GUEST: {label: 'Guest', zone: 'General seating', lane: 'Main entrance', color: '#2b44e0', lead: 'would love to see you at the', perk: 'Dinner, music and awards'}
  };
  /* Stable per-guest token: the same on every device. The real app uses 128-bit random tokens from the database. */
  const tokFor = n => { let a = 2166136261, b = 5381; for (const ch of n) { const c = ch.charCodeAt(0); a = Math.imul(a ^ c, 16777619); b = Math.imul(b, 33) ^ c; } return (a >>> 0).toString(36) + (b >>> 0).toString(36); };
  const GUESTS = [
    ['Dr. Anil Reddy', 'VVIP', 2], ['Sneha Kapoor', 'VVIP', 2],
    ['Lakshmi Devi', 'VIP', 1], ['Divya Menon', 'VIP', 1],
    ['Meena Iyer', 'FAMILY', 2], ['Kiran Rao', 'FAMILY', 2], ['Arjun Iyer', 'FAMILY', 2],
    ['Ravi Kumar', 'GUEST', 1], ['Priya Sharma', 'GUEST', 1], ['Farhan Ali', 'GUEST', 1], ['Rahul Verma', 'GUEST', 1]
  ].map(([name, cat, allow]) => ({name, cat, allow, tok: tokFor(name)}));
  const base = /^https?:$/.test(location.protocol) && location.hostname.endsWith('github.io')
    ? location.origin + location.pathname.replace(/[^/]*$/, '')
    : 'https://unnamedstreakbreaker.github.io/qr-invite-agents/';
  const inviteUrl = g => base + 'invite.html?i=' + g.tok;
  const extractToken = text => { try { const u = new URL(text); return u.searchParams.get('i') || u.pathname.split('/i/')[1] || ''; } catch { return String(text).trim(); } };
  const first = n => n.replace(/^(Dr|Mr|Mrs|Ms)\.?\s+/, '').split(' ')[0];
  const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({'&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'}[c]));
  const store = {
    get(k, d) { try { return JSON.parse(localStorage.getItem(k)) ?? d; } catch { return d; } },
    set(k, v) { try { localStorage.setItem(k, JSON.stringify(v)); } catch {} }
  };
  window.QR = {EV, CATS, GUESTS, tokFor, inviteUrl, extractToken, first, esc, store, base};
})();
