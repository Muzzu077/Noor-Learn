import { serve } from "https://deno.land/std@0.168.0/http/server.ts";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, DELETE, OPTIONS",
};

function jsonResponse(body: Record<string, unknown>, status = 200): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: { ...corsHeaders, "Content-Type": "application/json" },
  });
}

serve(async (req: Request) => {
  if (req.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }

  if (req.method !== "POST" && req.method !== "DELETE") {
    return jsonResponse({ error: "Method not allowed" }, 405);
  }

  const supabaseUrl = Deno.env.get("SUPABASE_URL")?.replace(/\/+$/, "");
  const supabaseAnonKey = Deno.env.get("SUPABASE_ANON_KEY");
  const serviceRoleKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY");

  if (!supabaseUrl || !supabaseAnonKey || !serviceRoleKey) {
    return jsonResponse({ error: "Server configuration missing" }, 500);
  }

  const authHeader = req.headers.get("Authorization");
  if (!authHeader || !authHeader.startsWith("Bearer ")) {
    return jsonResponse({ error: "Authentication required" }, 401);
  }

  try {
    // 1. Validate caller session JWT via Supabase Auth
    const userRes = await fetch(`${supabaseUrl}/auth/v1/user`, {
      method: "GET",
      headers: {
        apikey: supabaseAnonKey,
        Authorization: authHeader,
      },
    });
    if (!userRes.ok) {
      return jsonResponse({ error: "Invalid or expired user session" }, 401);
    }

    const userJson = await userRes.json() as { id?: string };
    const userId = userJson?.id;
    if (!userId) {
      return jsonResponse({ error: "User identifier missing" }, 401);
    }

    // 2. Delete user-owned rows defensively (in case any table lacks ON DELETE CASCADE)
    const adminHeaders = {
      apikey: serviceRoleKey,
      Authorization: `Bearer ${serviceRoleKey}`,
      "Content-Type": "application/json",
    };

    const userScopedTables = [
      { table: "reflections", column: "user_id" },
      { table: "recitation_logs", column: "user_id" },
      { table: "bookmarks", column: "user_id" },
      { table: "user_profiles", column: "id" },
    ];

    for (const entry of userScopedTables) {
      await fetch(
        `${supabaseUrl}/rest/v1/${entry.table}?${entry.column}=eq.${encodeURIComponent(userId)}`,
        { method: "DELETE", headers: adminHeaders },
      );
    }

    // 3. Delete the Supabase Auth account using the Admin API
    const deleteRes = await fetch(
      `${supabaseUrl}/auth/v1/admin/users/${encodeURIComponent(userId)}`,
      { method: "DELETE", headers: adminHeaders },
    );

    if (!deleteRes.ok) {
      const detail = await deleteRes.text();
      return jsonResponse(
        { error: `Failed to delete auth account (${deleteRes.status}): ${detail}` },
        502,
      );
    }

    return jsonResponse({ deleted: true, userId });
  } catch (error) {
    const message = error instanceof Error ? error.message : String(error);
    return jsonResponse({ error: message }, 500);
  }
});
