import datetime
import json
import os
import time
import urllib.error
import urllib.request
from zoneinfo import ZoneInfo

API_KEY = os.environ.get("GEMINI_API_KEY", "").strip()
TZ_NAME = os.environ.get("TARGET_TZ", "America/Sao_Paulo")

MODELS_TO_TRY = [
    os.environ.get("GEMINI_MODEL", "").strip(),
    "gemini-3.8-flash",
]

now = datetime.datetime.now(ZoneInfo(TZ_NAME))
target_date = (now + datetime.timedelta(hours=2)).date().isoformat()
output_path = os.path.join("devotionals", "pt-br", f"{target_date}.json")

os.makedirs(os.path.dirname(output_path), exist_ok=True)


def call_gemini(prompt: str, timeout: int = 120, retries: int = 4) -> str:
    payload = {
        "contents": [{"parts": [{"text": prompt}]}],
        "generationConfig": {"responseMimeType": "application/json"},
    }
    models = [m for m in MODELS_TO_TRY if m]
    last_err = None

    for model in models:
        url = (
            f"https://generativelanguage.googleapis.com/v1beta/models/"
            f"{model}:generateContent?key={API_KEY}"
        )
        for attempt in range(retries + 1):
            req = urllib.request.Request(
                url,
                data=json.dumps(payload).encode("utf-8"),
                headers={"Content-Type": "application/json"},
                method="POST",
            )
            try:
                with urllib.request.urlopen(req, timeout=timeout) as resp:
                    data = json.loads(resp.read().decode("utf-8"))
                    return data["candidates"][0]["content"]["parts"][0]["text"]
            except urllib.error.HTTPError as e:
                body = e.read().decode("utf-8", errors="replace")
                print(f"Modelo {model} falhou ({e.code}): {body}")
                last_err = e
                if e.code == 404:
                    break
                if e.code in (429, 500, 502, 503, 504) and attempt < retries:
                    time.sleep(5 * (attempt + 1))
                    continue
                raise
            except (TimeoutError, urllib.error.URLError) as e:
                print(f"Modelo {model} timeout/rede (tentativa {attempt + 1}): {e}")
                last_err = e
                if attempt < retries:
                    time.sleep(5 * (attempt + 1))
                    continue
                raise
    raise last_err


def main():
    if os.path.exists(output_path):
        print(f"Arquivo já existe: {output_path}")
        return
    if not API_KEY:
        raise RuntimeError("GEMINI_API_KEY não configurada nos Secrets.")

    sample_en = (
        f"Placeholder devotional source for {target_date}. "
        "Replace with public domain Spurgeon (1865-1868) or Cowman (1925) fetcher."
    )

    prompt = f"""
Traduza e estruture o devocional cristão abaixo para português do Brasil (pt-BR),
com tom pastoral, fluido e fiel, sem arcaísmos excessivos. Seja conciso.
Responda APENAS um JSON válido com as chaves:
- "data_iso": "{target_date}"
- "fonte": "public_domain"
- "texto_biblico": string
- "devocional": string
- "oracao": string
- "credito_total_min": inteiro (estimativa de minutos de leitura das 3 partes somadas, mínimo 1)

Texto-base:
{sample_en}
""".strip()

    raw_json = call_gemini(prompt, timeout=120, retries=4)
    parsed = json.loads(raw_json)
    with open(output_path, "w", encoding="utf-8") as f:
        json.dump(parsed, f, ensure_ascii=False, indent=2)
    print(f"Gerado com sucesso: {output_path}")


if __name__ == "__main__":
    main()
