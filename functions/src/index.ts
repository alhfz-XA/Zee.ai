import * as admin from "firebase-admin";
import { onRequest } from "firebase-functions/v2/https";
import { defineSecret } from "firebase-functions/params";
import { GoogleGenAI } from "@google/genai";

admin.initializeApp();

// Set via: firebase functions:secrets:set GEMINI_API_KEY
const geminiApiKey = defineSecret("GEMINI_API_KEY");

// Configure ONLY the models enabled in your Firebase project via env var or Firestore config
// Example env: AVAILABLE_MODELS='[{"id":"gemini-2.5-flash","displayName":"Gemini Flash"}]'
async function getConfiguredModels(): Promise<Array<{ id: string; displayName: string }>> {
  const doc = await admin.firestore().collection("config").doc("models").get();
  if (doc.exists) {
    const list = doc.data()?.items;
    if (Array.isArray(list) && list.length > 0) return list;
  }
  return [
    { id: "gemini-2.5-flash", displayName: "Gemini Flash" }
  ];
}

async function verifyBearerToken(authHeader?: string): Promise<admin.auth.DecodedIdToken> {
  if (!authHeader || !authHeader.startsWith("Bearer ")) {
    throw new Error("UNAUTHORIZED");
  }
  const token = authHeader.substring(7);
  return admin.auth().verifyIdToken(token);
}

export const listModels = onRequest(
  { region: "asia-southeast2" },
  async (req, res) => {
    try {
      await verifyBearerToken(req.headers.authorization);
      const models = await getConfiguredModels();
      res.status(200).json(models);
    } catch {
      res.status(401).json({ error: "Unauthorized" });
    }
  }
);

export const chat = onRequest(
  { region: "asia-southeast2", secrets: [geminiApiKey] },
  async (req, res) => {
    try {
      await verifyBearerToken(req.headers.authorization);
    } catch {
      res.status(401).json({ error: "Unauthorized" });
      return;
    }

    try {
      const {
        message,
        modelId,
        speakingStyle = "Ramah",
        history = [],
        memories = [],
        saveMemoryEnabled = true
      } = req.body;

      const models = await getConfiguredModels();
      const validModel = models.find((m) => m.id === modelId)?.id || models[0].id;

      const systemPrompt = `
Kamu adalah Zee.ai, asisten AI pribadi berbahasa Indonesia.
Gaya bicara wajib: ${speakingStyle}.
Memori jangka panjang pengguna: ${memories.length > 0 ? memories.join("; ") : "Belum ada"}.

ATURAN PENTING:
1. Jawab natural dalam Bahasa Indonesia sesuai gaya bicara (${speakingStyle}). Jangan gunakan emoji.
2. Mode eksekusi: BYPASS DIRECT. Jika pengguna meminta aksi HP (buka aplikasi, putar musik/video, set alarm, ubah pengaturan, scroll, tap, ketik, kirim pesan), langsung kembalikan objek JSON "action" tanpa bertanya konfirmasi.
3. Saat membuka aplikasi, SELALU isi "packageName" Android yang benar (contoh: Spotify = "com.spotify.music", YouTube = "com.google.android.youtube", WhatsApp = "com.whatsapp", Instagram = "com.instagram.android"), serta "deepLink" dan "webFallbackUrl" bila relevan.
4. Keamanan: Tolak aksi berbahaya, merusak sistem, atau ilegal (set action.type = "NONE").
5. Jika saveMemoryEnabled=${saveMemoryEnabled} dan pengguna menyebut fakta jangka panjang (hobi, kesukaan, ketidaksukaan, preferensi), masukkan ke array "newMemories".

WAJIB balas HANYA dalam format JSON valid berikut:
{
  "reply": "teks balasan untuk pengguna",
  "action": {
    "type": "NONE | OPEN_APP | PLAY_MEDIA | SET_ALARM | SYSTEM_SETTING | SEND_MESSAGE | TAP | SCROLL | TYPE_TEXT",
    "packageName": "string atau null",
    "deepLink": "string atau null",
    "webFallbackUrl": "string atau null",
    "query": "string atau null",
    "text": "string atau null",
    "x": null,
    "y": null,
    "direction": "UP | DOWN | LEFT | RIGHT | null",
    "hour": null,
    "minute": null,
    "targetSetting": "WIFI | BLUETOOTH | SOUND | DISPLAY | null"
  },
  "newMemories": []
}
      `.trim();

      const ai = new GoogleGenAI({ apiKey: geminiApiKey.value() });
      const contents = [
        ...history.map((h: { role: string; text: string }) => ({
          role: h.role === "user" ? "user" : "model",
          parts: [{ text: h.text }]
        })),
        { role: "user", parts: [{ text: message }] }
      ];

      const response = await ai.models.generateContent({
        model: validModel,
        contents,
        config: {
          systemInstruction: systemPrompt,
          responseMimeType: "application/json"
        }
      });

      const parsed = JSON.parse(response.text || "{}");
      res.status(200).json({
        reply: parsed.reply || "Siap, ada lagi yang bisa dibantu?",
        action: parsed.action || { type: "NONE" },
        newMemories: Array.isArray(parsed.newMemories) ? parsed.newMemories : []
      });
    } catch (err: any) {
      res.status(500).json({ error: err?.message || "Internal error" });
    }
  }
);
      
