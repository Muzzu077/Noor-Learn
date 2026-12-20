// Supabase Edge Function: send-announcement
// 1. Persists a broadcast announcement into public.cloud_announcements (reached by online GitHub APK users).
// 2. If FCM_SERVICE_ACCOUNT_JSON secret is configured, broadcasts via FCM HTTP v1 to /topics/noor_all
//    or /topics/noor_<lang> so closed apps receive the push immediately.
//
// Required secret: ADMIN_PUSH_SECRET (pass via x-admin-secret header)
// Optional secret: FCM_SERVICE_ACCOUNT_JSON (Firebase service account JSON string)

import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

function base64UrlEncode(input: Uint8Array | string): string {
  const bytes = typeof input === "string" ? new TextEncoder().encode(input) : input;
  let binary = "";
  for (let i = 0; i < bytes.length; i++) binary += String.fromCharCode(bytes[i]);
  return btoa(binary).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/, "");
}

async function importPrivateKey(pem: string): Promise<CryptoKey> {
  const cleaned = pem
    .replace("-----BEGIN PRIVATE KEY-----", "")
    .replace("-----END PRIVATE KEY-----", "")
    .replace(/\s+/g, "");
  const der = Uint8Array.from(atob(cleaned), (c) => c.charCodeAt(0));
  return crypto.subtle.importKey(
    "pkcs8",
    der.buffer,
    { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" },
    false,
    ["sign"]
  );
}

async function mintGoogleAccessToken(sa: { client_email: string; private_key: string }): Promise<string> {
  const now = Math.floor(Date.now() / 1000);
  const header = base64UrlEncode(JSON.stringify({ alg: "RS256", typ: "JWT" }));
  const claim = base64UrlEncode(
    JSON.stringify({
      iss: sa.client_email,
      scope: "https://www.googleapis.com/auth/firebase.messaging",
      aud: "https://oauth2.googleapis.com/token",
      exp: now + 3600,
      iat: now,
    })
  );
  const key = await importPrivateKey(sa.private_key);
  const signature = await crypto.subtle.sign(
    "RSASSA-PKCS1-v1_5",
    key,
    new TextEncoder().encode(`${header}.${claim}`)
  );
  const jwt = `${header}.${claim}.${base64UrlEncode(new Uint8Array(signature))}`;

  const tokenResp = await fetch("https://oauth2.googleapis.com/token", {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body: new URLSearchParams({
      grant_type: "urn:ietf:params:oauth:grant-type:jwt-bearer",
      assertion: jwt,
    }),
  });
  if (!tokenResp.ok) throw new Error(`OAuth token exchange failed: HTTP ${tokenResp.status}`);
  const data = await tokenResp.json();
  return data.access_token;
}

Deno.serve(async (req) => {
  if (req.method !== "POST") {
    return new Response(JSON.stringify({ error: "Method not allowed" }), { status: 405 });
  }

  const adminSecret = Deno.env.get("ADMIN_PUSH_SECRET") ?? "";
  const supplied = req.headers.get("x-admin-secret") ?? "";
  if (!adminSecret || supplied !== adminSecret) {
    return new Response(JSON.stringify({ error: "Unauthorized" }), { status: 401 });
  }

  try {
    const body = await req.json();
    const title = String(body.title ?? "").trim();
    const messageBody = String(body.body ?? "").trim();
    const targetRoute = String(body.target_route ?? "dashboard").trim() || "dashboard";
    const languageCode = String(body.language_code ?? "all").trim() || "all";
    const id = String(body.id ?? crypto.randomUUID());

    if (!title || !messageBody) {
      return new Response(JSON.stringify({ error: "title and body are required" }), { status: 400 });
    }

    const supabaseUrl = Deno.env.get("SUPABASE_URL")!;
    const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!;
    const supabase = createClient(supabaseUrl, serviceRoleKey);

    const { error: dbErr } = await supabase.from("cloud_announcements").upsert({
      id,
      title,
      body: messageBody,
      target_route: targetRoute,
      language_code: languageCode,
      published: true,
    });
    if (dbErr) throw dbErr;

    let fcmSent = false;
    const saRaw = Deno.env.get("FCM_SERVICE_ACCOUNT_JSON");
    if (saRaw) {
      const sa = JSON.parse(saRaw);
      const accessToken = await mintGoogleAccessToken(sa);
      const topic = languageCode === "all" ? "noor_all" : `noor_${languageCode}`;
      const fcmResp = await fetch(
        `https://fcm.googleapis.com/v1/projects/${sa.project_id}/messages:send`,
        {
          method: "POST",
          headers: {
            Authorization: `Bearer ${accessToken}`,
            "Content-Type": "application/json",
          },
          body: JSON.stringify({
            message: {
              topic,
              notification: { title, body: messageBody },
              data: { id, title, body: messageBody, target_route: targetRoute },
              android: {
                notification: {
                  channel_id: "noor_cloud_announcements",
                  color: "#0F6B5B",
                },
              },
            },
          }),
        }
      );
      if (!fcmResp.ok) {
        const errText = await fcmResp.text();
        return new Response(
          JSON.stringify({ ok: true, stored: true, fcmSent: false, fcmError: errText }),
          { status: 200, headers: { "Content-Type": "application/json" } }
        );
      }
      fcmSent = true;
    }

    return new Response(
      JSON.stringify({ ok: true, id, stored: true, fcmSent }),
      { status: 200, headers: { "Content-Type": "application/json" } }
    );
  } catch (err) {
    return new Response(
      JSON.stringify({ error: err instanceof Error ? err.message : String(err) }),
      { status: 500, headers: { "Content-Type": "application/json" } }
    );
  }
});
