
export default {
  async fetch(request, env) {
    const headers = {
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type"
    };

    if (request.method === "OPTIONS") {
      return new Response(null, { headers });
    }

    if (request.method === "GET") {
      return Response.json(
        { status: "ANIS GPT API is running" },
        { headers }
      );
    }

    if (request.method !== "POST") {
      return Response.json(
        { error: "Method not allowed" },
        { status: 405, headers }
      );
    }

    try {
      const body = await request.json();
      const message = body.message;

      if (!message || typeof message !== "string") {
        return Response.json(
          { error: "Message is required" },
          { status: 400, headers }
        );
      }

      const apiKey = env.Gemini_Api_key;

      if (!apiKey) {
        throw new Error("Gemini API secret is missing");
      }

      const result = await fetch(
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent",
        {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            "x-goog-api-key": apiKey
          },
          body: JSON.stringify({
            contents: [{
              parts: [{ text: message }]
            }]
          })
        }
      );

      const data = await result.json();

      if (!result.ok) {
        return Response.json(
          { error: data.error?.message || "Gemini request failed" },
          { status: result.status, headers }
        );
      }

      const reply = data.candidates?.[0]?.content?.parts
        ?.map(part => part.text || "")
        .join("") || "No reply received.";

      return Response.json({ reply }, { headers });

    } catch (error) {
      return Response.json(
        { error: error.message || "Server error" },
        { status: 500, headers }
      );
    }
  }
};
