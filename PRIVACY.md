# Privacy Policy — Maxik

_Last updated: 25 December 2026_

Maxik ("the app") is an unofficial, open‑source third‑party client for the
**MAX** messaging service (operated at `max.ru` / `oneme.ru`). Maxik is a fork of
the Avenarius project (<https://github.com/eizemazal/avenarius>, GNU GPL v3.0).
This policy explains what data the app handles and how. It is **not affiliated
with, endorsed by, or operated by the MAX service or its owners**.

**Maxik has no servers of its own.** The app runs entirely on your device and
communicates directly with the MAX service's servers. The Maxik developer does
**not** receive, collect, store, or have any access to your messages, contacts,
phone number, or any other personal data.

## What data the app processes

To function as a messaging client, the app processes the following **on your device**
and/or sends it **directly to the MAX servers** (never to the Maxik developer):

- **Phone number** — entered by you to sign in; sent to the MAX servers to
  authenticate. The app stores only the resulting login token locally (see below).
- **Messages, photos, videos, files, and reactions** — exchanged with the MAX
  servers and shown on your device. Media you send is uploaded to the MAX servers;
  media you download is saved to your device's Downloads folder at your request.
- **Contacts and chats** — retrieved from the MAX servers to display your chat list
  and conversations.

All of the above is handled by, and stored on, the **MAX service** under
**MAX's own privacy policy**. Please review the MAX service's privacy terms for how
that data is stored and used on their side.

## Optional built-in AI assistant

Maxik includes an optional AI assistant (unread-message summary and reply
suggestions). It is **off until you configure an endpoint** in Settings → AI.

- By default it is configured for a **local** OpenAI-compatible server on
  `127.0.0.1:11434` (for example Ollama). If you run the model on the same device,
  chat excerpts do not leave the device.
- You may configure a different endpoint. **Remote endpoints must use HTTPS.**
  Before the first request to a remote endpoint (Anthropic, or a non-local
  OpenAI-compatible URL), the app asks for your explicit confirmation that a chat
  excerpt may be sent there. That excerpt is then handled by that third-party
  provider under its own terms.
- When enabled in settings (on by default), phone numbers, bank-card numbers and
  e-mail addresses are replaced with `[телефон]`, `[номер]`, `[email]` before
  text is sent to an AI endpoint. Other message text is not redacted.
- AI output is only shown as suggestions in the app. The assistant never sends
  messages automatically; you decide whether to insert and send anything.
- **API keys** you enter are stored only on this device: encrypted with
  AES-256-GCM using a non-exportable Android Keystore key, in a separate
  app-private preferences file (`maxik_secrets`). They are never sent to MAX
  servers or to the Maxik developer, never logged, and are excluded from backups.

You can clear the stored API keys at any time in Settings → AI, and disable the
assistant by not configuring it.

## Data stored locally on your device

The app keeps the following in its private, app‑only storage:

- a **login token** and a randomly generated **device identifier** (needed to keep
  you signed in and to talk to the MAX servers);
- your **theme and app preferences**, chat cache, drafts, and AI settings;
- encrypted **AI API keys** (if you entered any), as described above.

Android backup and device-to-device transfer are disabled for the app
(`allowBackup=false` and exclusion rules), so this data stays on this device.
Logging out removes the login token; uninstalling the app removes all locally
stored data.

## Permissions the app requests

- **Internet** — to communicate with the MAX servers and, when configured, your
  chosen AI endpoint. Cleartext HTTP is permitted only to loopback hosts
  (`127.0.0.1`, `localhost`, `10.0.2.2`) for a local AI server.
- **Notifications** — to show new‑message notifications.
- **Foreground service** — to keep the connection alive for message delivery while
  the app is in the background.
- **Camera / microphone** — only when you start a call or record a voice/video
  message.
- **Photos / media / files access** — only the specific items you pick to send; the
  app does not scan or upload your gallery.
- **Contacts** — only when you choose to suggest address-book contacts.
- **Storage (Android 9 and below only)** — to save files you download to the
  Downloads folder.

## What the app does NOT do

- No analytics, tracking, advertising, or profiling SDKs.
- No data is sent to the Maxik developer or to any third party other than the MAX
  service you are connecting to and, only when you configure/confirm it, your
  chosen AI endpoint.
- No data is sold.

## Children

The app is not directed to children and does not knowingly process data from
children.

## Data deletion

- **Log out** in the app to remove the locally stored login token.
- **Clear AI keys** in Settings → AI, or uninstall the app to remove all locally
  stored data from your device.
- Data held by the MAX service is controlled by that service; use its tools to
  manage or delete your account and data there.

## Changes to this policy

This policy may be updated; changes will be published in the project repository with
an updated date above.

## Contact

For issues with this modified version (Maxik), use the repository where Maxik
source is published. Upstream project: <https://github.com/eizemazal/avenarius>.
