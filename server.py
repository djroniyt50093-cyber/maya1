import os, urllib.parse
from flask import Flask, request, jsonify, send_from_directory
from flask_cors import CORS

app = Flask(__name__, static_folder="web", static_url_path="")
CORS(app)

def resp(text, action_type="reply", target="", query=""):
    return jsonify({
        "status": "ok",
        "reply": text,
        "action": {"type": action_type, "target": target, "query": query}
    })

@app.route("/")
def index():
    return send_from_directory("web", "index.html")

@app.route("/api/health")
def health():
    return jsonify({"status": "online", "version": "2.1.0", "assistant": "MAYA JARVIS"})

@app.route("/api/command", methods=["POST"])
def command():
    data = request.get_json(silent=True) or {}
    cmd = (data.get("command") or data.get("text") or "").strip()
    low = cmd.lower()
    if not cmd:
        return resp("কিছু একটা বলুন বা লিখুন, আমি ready আছি।", "none")
    if any(k in low for k in ["youtube", "ইউটিউব", "গান", "song", "play", "বাজাও"]):
        q = cmd
        for w in ["youtube", "ইউটিউবে", "ইউটিউব", "এ", "search", "সার্চ", "করো", "করে", "দাও", "গান", "play", "বাজাও", "খুঁজো"]:
            q = q.replace(w, "").strip()
        q = q or "Bangla trending song"
        return resp(f"ভাই, YouTube-এ '{q}' search করে দিচ্ছি।", "youtube_search", "com.google.android.youtube", urllib.parse.quote_plus(q))
    if any(k in low for k in ["whatsapp", "হোয়াটসঅ্যাপ", "হোয়াটসঅ্যাপ", "মেসেজ"]):
        return resp("অবশ্যই, WhatsApp open করছি।", "open_app", "com.whatsapp", "")
    if any(k in low for k in ["scroll down", "নিচে নামো", "নিচে স্ক্রল", "স্ক্রল ডাউন"]):
        return resp("স্ক্রিন নিচে scroll করছি।", "scroll", "down", "")
    if any(k in low for k in ["scroll up", "উপরে উঠো", "উপরে স্ক্রল", "স্ক্রল আপ"]):
        return resp("স্ক্রিন উপরে scroll করছি।", "scroll", "up", "")
    if any(k in low for k in ["search", "research", "রিসার্চ", "গুগল", "google", "সার্চ", "খুঁজো"]):
        q = cmd
        for w in ["google", "গুগলে", "গুগল", "search", "research", "রিসার্চ", "সার্চ", "করো", "করে", "দাও"]:
            q = q.replace(w, "").strip()
        q = q or cmd
        return resp(f"'{q}' নিয়ে research করছি।", "web_search", "browser", urllib.parse.quote_plus(q))
    return resp(f"আপনার কমান্ড '{cmd}' পেয়েছি। YouTube, WhatsApp, Scroll বা Research বলুন।", "reply", "", "")

if __name__ == "__main__":
    app.run(host="127.0.0.1", port=int(os.environ.get("PORT", 8765)), debug=False)
