const MODEL = "gemini-2.5-flash";
const WINDOW_MS = 60_000;
const MAX_REQUESTS_PER_WINDOW = 20;
const requestBuckets = new Map();

function allowRequest(ip) {
  const now = Date.now();
  const current = requestBuckets.get(ip);
  if (!current || now - current.startedAt >= WINDOW_MS) {
    if (requestBuckets.size > 5000) {
      for (const [key, bucket] of requestBuckets) {
        if (now - bucket.startedAt >= WINDOW_MS) requestBuckets.delete(key);
      }
    }
    requestBuckets.set(ip, { startedAt: now, count: 1 });
    return true;
  }
  if (current.count >= MAX_REQUESTS_PER_WINDOW) return false;
  current.count += 1;
  return true;
}

export default async function handler(req, res) {
  res.setHeader("Cache-Control", "no-store");
  res.setHeader("X-Content-Type-Options", "nosniff");
  if (req.method !== "POST") {
    res.setHeader("Allow", "POST");
    return res.status(405).json({ error: "Only POST is supported." });
  }

  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey) return res.status(503).json({ error: "Gemini service is not configured. Add GEMINI_API_KEY to server environment variables." });

  const ip = String(req.headers["x-forwarded-for"] || req.socket?.remoteAddress || "unknown").split(",")[0].trim();
  if (!allowRequest(ip)) {
    res.setHeader("Retry-After", "60");
    return res.status(429).json({ error: "Too many requests. Please wait one minute and try again." });
  }

  const contents = req.body?.contents;
  if (!Array.isArray(contents) || contents.length === 0 || contents.length > 20) {
    return res.status(400).json({ error: "A valid conversation is required (maximum 20 turns)." });
  }
  const normalized = contents.map((entry) => ({
    role: entry?.role === "model" ? "model" : "user",
    parts: [{ text: String(entry?.parts?.[0]?.text ?? "").slice(0, 12000) }]
  })).filter((entry) => entry.parts[0].text.trim());
  if (!normalized.length || normalized[normalized.length - 1].role !== "user") {
    return res.status(400).json({ error: "The last conversation item must be a user message." });
  }
  const totalChars = normalized.reduce((sum, entry) => sum + entry.parts[0].text.length, 0);
  if (totalChars > 60_000) return res.status(413).json({ error: "Conversation is too long. Start a new chat." });

  try {
    const upstream = await fetch(
      `https://generativelanguage.googleapis.com/v1beta/models/${MODEL}:generateContent?key=${encodeURIComponent(apiKey)}`,
      {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        signal: AbortSignal.timeout(25_000),
        body: JSON.stringify({
          systemInstruction: { parts: [{ text: "You are Kurdish AI Assistant ULTRA MAX. Always answer clearly in Sorani Kurdish unless the user requests another language. Be honest, safe, and never invent live data." }] },
          contents: normalized,
          generationConfig: { temperature: 0.7, maxOutputTokens: 2048 }
        })
      }
    );
    const payload = await upstream.json().catch(() => ({}));
    if (!upstream.ok) {
      console.error("Gemini API error", upstream.status, payload?.error?.message);
      return res.status(upstream.status === 429 ? 429 : 502).json({
        error: upstream.status === 429 ? "Gemini usage limit reached. Try again later." : "Gemini service returned an error."
      });
    }
    return res.status(200).json(payload);
  } catch (error) {
    console.error("Gemini request failed", error);
    return res.status(502).json({ error: "Could not reach Gemini. Check server network and try again." });
  }
}
