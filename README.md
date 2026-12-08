# QR Invite Agents

One QR code per guest. **A guest who scans it** sees their personal invitation. **Gate staff who scan it** get an instant ✅ VALID, ⚠️ ALREADY USED or ❌ INVALID. Around that core, a set of **Claude agents** (Spring AI) handle the messy human work: cleaning guest lists, writing invitations, answering guest questions, helping at the gate, watching arrivals and following up afterwards.

**Live demo:** https://unnamedstreakbreaker.github.io/qr-invite-agents/ (a clickable mock from `docs/`, published to the `gh-pages` branch on every push).

## Guest tiers

| Tier | Invitation design | Seating | Entry | Default +1s |
|---|---|---|---|---|
| **VVIP** | Black with gold foil, sunburst | Private lounge · Table 1 | VVIP lane, Gate 1 | 2 |
| **VIP** | Plum with gold mandala | Front rows · Zone A | Priority lane | 1 |
| **Family** | Marigold with a toran garland | Family tables · Zone B | Main entrance | 2 |
| **Guest** | Royal blue with confetti | General seating | Main entrance | 0 |

Tiers live in `GuestCategory.java`, so adding one (e.g. `SPEAKER`, `PRESS`) is a one-line change. The gate screen shows the tier and where to send the guest, VVIP arrivals alert the host, agents write in a tone matched to the tier, and Live Ops reports arrivals per tier.

## Architecture

```
            ┌──────────────────────────────────────────────┐
 Host  ───► │ host.html: Agents · Outbox approvals · Stats │
            └──────────────┬───────────────────────────────┘
 Guest ───► invite.html  (/i/{token}) ── RSVP Concierge (scoped to ONE guest)
 Staff ───► scan.html    ── POST /api/gate/checkin   (plain code, no LLM)
                           └ Gate Assist agent (advice only)
                           │
            ┌──────────────▼───────────────┐
            │ Spring Boot core              │  tokens · QR (ZXing) · atomic check-in
            │ Agents = Spring AI ChatClient │  + per-agent @Tool classes
            └──────────────┬───────────────┘
                     H2 / Postgres · MessageGateway (WhatsApp/email)
```

### The agents

| Agent | Who uses it | Tools it gets | Can it change data? |
|---|---|---|---|
| Guest List | Host | `addGuest`, `setCategory`, `listGuests`, `findPossibleDuplicates` | Adds guests, sets tiers |
| Invitation | Host | event info, `listUninvitedGuests`, `draftMessage` | **Drafts only**, which go to the Outbox |
| Reminder | Host | `listInvitedButNotOpened`, `listRsvpPending`, `draftMessage` | Drafts only |
| RSVP Concierge | Guest | `getMyInvitation`, `updateMyRsvp`, `addNoteForHost` | Only *that guest's* RSVP and notes |
| Gate Assist | Staff | `searchGuests`, `getGuestStatus` | **No**. Advice only; staff press check-in |
| Live Ops | Host | `getLiveStats`, `listPendingPriorityGuests`, `recentArrivals`, `recentActivity` | No |
| Wrap-up | Host | `listAttended`, `listNoShows`, `draftMessage` | Drafts only |

### Guardrails
- **The gate decision is not an LLM.** `CheckInService` runs one atomic SQL update (`... WHERE checked_in_at IS NULL`), so two gates can never both accept a code.
- **Human-in-the-loop sending.** Agents can only draft. Nothing reaches a guest until the host clicks *Approve*.
- **Least privilege by construction.** Tool objects are created per request with a fixed scope (event or guest). The concierge physically has no tool that touches other guests.
- **Audit log.** Every check-in, RSVP, draft, approval and agent run is recorded with its actor.
- **Tokens:** 128-bit random, URL-safe, no personal data in the QR. Lost or leaked codes can be re-issued, and the old code turns INVALID.

## Run locally

```bash
export ANTHROPIC_API_KEY=sk-ant-...      # agents only; everything else works without it
export STAFF_KEY=letmein
mvn spring-boot:run
```

- Host dashboard: http://localhost:8080/host.html (enter the staff key)
- Gate scanner: http://localhost:8080/scan.html (needs HTTPS or localhost for camera access)
- A demo event with 5 guests is seeded. Click *Invite ↗* next to a guest to open their invitation.

| Env var | Default | Purpose |
|---|---|---|
| `ANTHROPIC_API_KEY` | none | Claude API key for the agents |
| `ANTHROPIC_MODEL` | `claude-sonnet-4-5` | Model used by all agents |
| `STAFF_KEY` | `change-me` | Shared key for host and gate screens |
| `APP_BASE_URL` | `http://localhost:8080` | Public URL encoded in every QR |
| `DATABASE_URL` | H2 file | e.g. `jdbc:postgresql://host/db` |
| `SEED_DEMO` | `true` | Seed the demo event |

## Deploy (Render, free tier)

1. Render → **New → Blueprint** → select this repo (`render.yaml` is picked up).
2. Paste `ANTHROPIC_API_KEY`. Set `APP_BASE_URL` to the URL Render gives you, then redeploy.
3. Copy the generated `STAFF_KEY` from the dashboard.

Any Docker host works the same way (`Dockerfile` included). For real events, use Postgres (`DATABASE_URL`) instead of the H2 file.

## API

| Method | Path | Auth |
|---|---|---|
| GET | `/i/{token}` | public: invitation page |
| GET | `/api/invite/{token}` · `/qr.png` | public |
| POST | `/api/invite/{token}/rsvp` · `/chat` | public (token-scoped) |
| POST | `/api/gate/checkin` `{eventId, code, gate}` | staff |
| POST | `/api/agents/{agent}` `{eventId, message}` | staff |
| GET/POST | `/api/host/...` events, guests, CSV import (`name,phone,email,plusOnes,category`), tiers, stats, outbox, audit | staff |

## Next steps
- Real `MessageGateway` for the WhatsApp Business Cloud API and SMTP
- Spring Security with per-staff logins instead of a shared key
- Offline gate mode: HMAC-signed tokens, plus syncing check-ins when the connection returns
- Expose the tools as an MCP server so the same agents work from Claude directly
