/**
 * M3 Bitwarden builds: the extension's own device key for the self-hosted server.
 *
 * The server sits behind Cloudflare, which normally only lets devices with a client certificate
 * through. Chrome extensions cannot present a certificate of their own, so this build carries a
 * device key instead: a session rule adds it as a header to the extension's own requests (API,
 * icons and the notifications WebSocket) to the server's host, and Cloudflare accepts the
 * certificate or this key. Requests from web pages never get the header.
 */
const RULE_ID = 9001;

export async function installM3bDeviceKey(): Promise<void> {
  const key = process.env.M3B_DEVICE_KEY;
  const server = process.env.M3B_SERVER_URL;
  const dnr = (globalThis as any).chrome?.declarativeNetRequest;
  if (!key || !server || !dnr?.updateSessionRules) {
    return;
  }
  const host = new URL(server).hostname;
  await dnr.updateSessionRules({
    removeRuleIds: [RULE_ID],
    addRules: [
      {
        id: RULE_ID,
        priority: 1,
        action: {
          type: "modifyHeaders",
          requestHeaders: [{ header: "X-M3B-Device", operation: "set", value: key }],
        },
        condition: {
          requestDomains: [host],
          initiatorDomains: [chrome.runtime.id],
          resourceTypes: ["xmlhttprequest", "websocket", "image", "other"],
        },
      },
    ],
  });
}
