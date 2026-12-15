const MODEL = "gemini-2.5-flash";

export default async function handler(req, res) {
  res.setHeader("Cache-Control", "no-store");
  if (req.method !== "POST") {
    res.setHeader("Allow", "POST");
    return res.status(405).json({ error: "Only POST is supported." });
  }
  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey) return res.status(503).json({ error: "Gemini service is not configured. Add GEMINI_API_KEY to server environment variables." });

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

  try {
    const upstream = await fetch(
      `https://generativelanguage.googleapis.com/v1beta/models/${MODEL}:generateContent?key=${encodeURIComponent(apiKey)}`,
      { method: "POST", headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ systemInstruction: req.body?.systemInstruction, contents: normalized,
          generationConfig: { temperature: 0.7, maxOutputTokens: 2048 } }) }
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
