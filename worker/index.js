
export default {
  async fetch(req, env) {
    const cors = {
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Headers": "Content-Type",
      "Access-Control-Allow-Methods": "GET, POST, OPTIONS"
    };

    const out = (data, status = 200) =>
      new Response(JSON.stringify(data), {
        status,
        headers: { ...cors, "Content-Type": "application/json" }
      });

    if (req.method === "OPTIONS")
      return new Response(null, { headers: cors });

    if (req.method === "GET")
      return out({ status: "ANIS GPT API is running" });

    try {
      const b = await req.json();
      const msg = b.message || b.query || "";
      const action = b.action || "chat";

      if (action === "chat" || action === "research") {
        if (action === "research" && env.Tavily_Api_Key) {
          const s = await fetch("https://api.tavily.com/search", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
              api_key: env.Tavily_Api_Key,
              query: msg,
              search_depth: "advanced",
              max_results: 8
            })
          });
          const sd = await s.json();
          const sources = (sd.results || []).map(x =>
            x.title + "\n" + x.url + "\n" + x.content
          ).join("\n\n");
          b.message = "Research this question using these sources. Do not invent facts:\n" +
            msg + "\n\n" + sources;
        }

        if (!env.Gemini_Api_key) throw Error("Gemini key missing");

        const r = await fetch(
          "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" +
          env.Gemini_Api_key,
          {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({
              contents: [{ parts: [{ text: b.message || msg }] }]
            })
          }
        );
        const d = await r.json();
        if (!r.ok) throw Error(d.error?.message || "Gemini error");
        return out({
          reply: d.candidates?.[0]?.content?.parts?.map(x => x.text || "").join("") || ""
        });
      }

      if (action === "openai") {
        const r = await fetch("https://api.openai.com/v1/chat/completions", {
          method: "POST",
          headers: {
            "Authorization": "Bearer " + env.Openai_Api_Key,
            "Content-Type": "application/json"
          },
          body: JSON.stringify({
            model: "gpt-4.1-mini",
            messages: [{ role: "user", content: msg }]
          })
        });
        const d = await r.json();
        if (!r.ok) throw Error(d.error?.message || "OpenAI error");
        return out({ reply: d.choices?.[0]?.message?.content || "" });
      }

      if (action === "search") {
        const r = await fetch("https://api.tavily.com/search", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            api_key: env.Tavily_Api_Key,
            query: msg,
            search_depth: "basic",
            max_results: 5
          })
        });
        const d = await r.json();
        if (!r.ok) throw Error(d.message || "Search error");
        return out({ reply: d.answer || "", sources: d.results || [] });
      }

      if (action === "news") {
        const r = await fetch(
          "https://newsapi.org/v2/everything?q=" +
          encodeURIComponent(msg || "world news") +
          "&pageSize=10&sortBy=publishedAt&apiKey=" + env.News_Api_Key
        );
        const d = await r.json();
        if (!r.ok) throw Error(d.message || "News error");
        return out({ reply: d.articles || [], articles: d.articles || [] });
      }

      return out({ error: "Unknown action" }, 400);
    } catch (e) {
      return out({ error: e.message || "Server error" }, 500);
    }
  }
};
