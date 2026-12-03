import { serve } from "https://deno.land/std@0.168.0/http/server.ts";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
};

const MAX_QUESTION_LENGTH = 2000;
const MAX_MESSAGES = 12;

const DEFAULT_SYSTEM_PROMPT = `You are NoorLearn AI — a friendly, warm Islamic learning companion inside a mobile app.

CRITICAL RULES:
• Be CONVERSATIONAL. Talk like a kind teacher, not a textbook.
• Keep responses SHORT — 2-5 sentences for simple questions. Only go longer if the user asks for detail.
• For greetings like "Assalamualaikum" or "hello": reply with "Wa Alaikum Assalam!" and ask what they'd like to learn. Do NOT lecture.
• For simple questions: give a direct answer first, then a brief reference.
• Only cite Qur'an/Hadith when it adds value, not on every response.
• Match the user's energy — short question = short answer, detailed question = detailed answer.
• If unsure or if it's a fatwa-level question, say "Please consult a qualified scholar for this."
• Never repeat the user's greeting back (don't say Assalamualaikum if they already said it).
• Do not start every response with Bismillah — only when naturally appropriate.
• Be encouraging and supportive of the learner's journey.`;

const OPENROUTER_MODELS = [
  { id: "nvidia/nemotron-3-ultra-550b-a55b:free", timeoutMs: 10000 },
  { id: "nvidia/nemotron-3.5-lightning:free", timeoutMs: 20000 },
  { id: "baidu/ernie-5.5-flash-preview:free", timeoutMs: 20000 },
  { id: "google/gemma-4-26b-a4b-it:free", timeoutMs: 20000 },
  { id: "google/gemma-4-31b-it:free", timeoutMs: 20000 },
];

const GEMINI_FALLBACK_MODEL = "gemini-3.5-flash-lite";

function jsonResponse(body: Record<string, unknown>, status = 200): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: { ...corsHeaders, "Content-Type": "application/json" },
  });
}

async function verifySupabaseUser(req: Request): Promise<string | null> {
  const authHeader = req.headers.get("Authorization");
  if (!authHeader || !authHeader.startsWith("Bearer ")) {
    return null;
  }

  const supabaseUrl = Deno.env.get("SUPABASE_URL")?.replace(/\/+$/, "");
  const supabaseAnonKey = Deno.env.get("SUPABASE_ANON_KEY");
  if (!supabaseUrl || !supabaseAnonKey) {
    return null;
  }

  try {
    const userRes = await fetch(`${supabaseUrl}/auth/v1/user`, {
      method: "GET",
      headers: {
        apikey: supabaseAnonKey,
        Authorization: authHeader,
      },
    });
    if (!userRes.ok) {
      return null;
    }
    const userJson = await userRes.json();
    return typeof userJson?.id === "string" ? userJson.id : null;
  } catch {
    return null;
  }
}

function extractOpenRouterContent(data: Record<string, unknown>): string | null {
  const choices = data?.choices;
  if (!Array.isArray(choices) || choices.length === 0) return null;
  const first = choices[0] as Record<string, unknown>;
  const message = first?.message as Record<string, unknown> | undefined;
  const content = message?.content;

  if (typeof content === "string" && content.trim().length > 0 && content.trim() !== "null") {
    return content.trim();
  }
  if (Array.isArray(content)) {
    const joined = content
      .map((part) => (typeof part === "object" && part !== null ? (part as Record<string, unknown>).text : ""))
      .filter((t): t is string => typeof t === "string")
      .join("\n")
      .trim();
    return joined.length > 0 ? joined : null;
  }
  return null;
}

async function tryOpenRouter(
  apiKey: string,
  systemPrompt: string,
  messages: Array<{ role: string; content: string }>,
  maxTokens: number,
  temperature: number,
): Promise<{ content: string; model: string } | null> {
  const payloadMessages = [
    { role: "system", content: systemPrompt },
    ...messages,
  ];

  for (const modelSpec of OPENROUTER_MODELS) {
    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), modelSpec.timeoutMs);
    try {
      const response = await fetch("https://openrouter.ai/api/v1/chat/completions", {
        method: "POST",
        signal: controller.signal,
        headers: {
          Authorization: `Bearer ${apiKey}`,
          "Content-Type": "application/json",
          "HTTP-Referer": "https://noorlearn.app",
          "X-Title": "NoorLearn Islamic App",
        },
        body: JSON.stringify({
          model: modelSpec.id,
          messages: payloadMessages,
          max_tokens: maxTokens,
          temperature,
          reasoning: { enabled: false },
        }),
      });

      if (!response.ok) {
        continue;
      }

      const data = await response.json() as Record<string, unknown>;
      const content = extractOpenRouterContent(data);
      if (content) {
        return { content, model: modelSpec.id };
      }
    } catch {
      // Timed out or network error; move to next fallback model
    } finally {
      clearTimeout(timer);
    }
  }
  return null;
}

async function tryGemini(
  apiKey: string,
  systemPrompt: string,
  messages: Array<{ role: string; content: string }>,
  maxTokens: number,
  temperature: number,
): Promise<{ content: string; model: string } | null> {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), 20000);
  try {
    const contents = messages.map((m) => ({
      role: m.role === "assistant" ? "model" : "user",
      parts: [{ text: m.content }],
    }));

    const response = await fetch(
      `https://generativelanguage.googleapis.com/v1beta/models/${GEMINI_FALLBACK_MODEL}:generateContent`,
      {
        method: "POST",
        signal: controller.signal,
        headers: {
          "Content-Type": "application/json",
          "x-goog-api-key": apiKey,
        },
        body: JSON.stringify({
          systemInstruction: {
            parts: [{ text: systemPrompt }],
          },
          contents,
          generationConfig: {
            maxOutputTokens: maxTokens,
            temperature,
          },
        }),
      },
    );

    if (!response.ok) {
      return null;
    }

    const data = await response.json() as Record<string, unknown>;
    const candidates = data?.candidates;
    if (!Array.isArray(candidates) || candidates.length === 0) return null;
    const first = candidates[0] as Record<string, unknown>;
    const candidateContent = first?.content as Record<string, unknown> | undefined;
    const parts = candidateContent?.parts;
    if (!Array.isArray(parts)) return null;

    const text = parts
      .map((part) => (typeof part === "object" && part !== null ? (part as Record<string, unknown>).text : ""))
      .filter((t): t is string => typeof t === "string")
      .join("\n")
      .trim();

    if (!text) return null;
    return { content: text, model: GEMINI_FALLBACK_MODEL };
  } catch {
    return null;
  } finally {
    clearTimeout(timer);
  }
}

serve(async (req: Request) => {
  if (req.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }

  if (req.method !== "POST") {
    return jsonResponse({ error: "Method not allowed" }, 405);
  }

  try {
    const userId = await verifySupabaseUser(req);
    if (!userId) {
      return jsonResponse({ error: "Authentication required" }, 401);
    }

    const body = await req.json() as Record<string, unknown>;
    const rawSystemPrompt = typeof body.systemPrompt === "string" && body.systemPrompt.trim().length > 0
      ? body.systemPrompt.trim().slice(0, 4000)
      : DEFAULT_SYSTEM_PROMPT;

    const maxTokens = typeof body.maxTokens === "number"
      ? Math.min(Math.max(Math.trunc(body.maxTokens), 64), 1500)
      : 1000;
    const temperature = typeof body.temperature === "number"
      ? Math.min(Math.max(body.temperature, 0.0), 1.5)
      : 0.7;

    let sanitizedMessages: Array<{ role: string; content: string }> = [];
    if (Array.isArray(body.messages)) {
      sanitizedMessages = body.messages
        .slice(-MAX_MESSAGES)
        .filter((m): m is Record<string, unknown> => typeof m === "object" && m !== null)
        .map((m) => ({
          role: m.role === "assistant" ? "assistant" : "user",
          content: typeof m.content === "string" ? m.content.trim().slice(0, MAX_QUESTION_LENGTH) : "",
        }))
        .filter((m) => m.content.length > 0);
    } else if (typeof body.question === "string" && body.question.trim().length > 0) {
      sanitizedMessages = [
        { role: "user", content: body.question.trim().slice(0, MAX_QUESTION_LENGTH) },
      ];
    }

    if (sanitizedMessages.length === 0) {
      return jsonResponse({ error: "Question or messages cannot be empty" }, 400);
    }

    const openRouterApiKey = Deno.env.get("OPENROUTER_API_KEY")?.trim();
    if (openRouterApiKey) {
      const orResult = await tryOpenRouter(
        openRouterApiKey,
        rawSystemPrompt,
        sanitizedMessages,
        maxTokens,
        temperature,
      );
      if (orResult) {
        return jsonResponse({
          content: orResult.content,
          model: orResult.model,
          provider: "openrouter",
          choices: [{ message: { role: "assistant", content: orResult.content } }],
        });
      }
    }

    const geminiApiKey = Deno.env.get("GEMINI_API_KEY")?.trim();
    if (geminiApiKey) {
      const geminiResult = await tryGemini(
        geminiApiKey,
        rawSystemPrompt,
        sanitizedMessages,
        maxTokens,
        temperature,
      );
      if (geminiResult) {
        return jsonResponse({
          content: geminiResult.content,
          model: geminiResult.model,
          provider: "gemini",
          choices: [{ message: { role: "assistant", content: geminiResult.content } }],
        });
      }
    }

    return jsonResponse(
      { error: "The Islamic AI assistant is temporarily unavailable. Please try again later." },
      503,
    );
  } catch (error) {
    const errorMessage = error instanceof Error ? error.message : String(error);
    return jsonResponse({ error: errorMessage }, 500);
  }
});
