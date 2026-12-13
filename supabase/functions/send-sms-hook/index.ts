// Supabase Send SMS Hook -> TextBee gateway
// النشر:
//   supabase functions deploy send-sms-hook --project-ref fndyygmbwutomxxnbjly
//   supabase secrets set TEXTBEE_API_KEY=... SEND_SMS_HOOK_SECRET=...
// في لوحة Supabase: Authentication > Hooks > Send SMS Hook
//   HTTPS endpoint: https://fndyygmbwutomxxnbjly.supabase.co/functions/v1/send-sms-hook
//   Secret: القيمة التي تبدأ بـ whsec_
// ثم Authentication > Providers > Phone: تفعيل المزود.
//
// ملاحظة: لا تُخزَّن أي مفاتيح داخل هذا الملف؛ تُقرأ من أسرار الدوال.

const TEXTBEE_URL = "https://api.textbee.dev/api/v1/gateway/send-sms";

function base64ToBytes(value: string): Uint8Array {
  const binary = atob(value);
  const bytes = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i++) bytes[i] = binary.charCodeAt(i);
  return bytes;
}

async function verifySignature(req: Request, body: string, secret: string): Promise<boolean> {
  const id = req.headers.get("webhook-id");
  const timestamp = req.headers.get("webhook-timestamp");
  const signatureHeader = req.headers.get("webhook-signature");
  if (!id || !timestamp || !signatureHeader) return false;

  const rawSecret = (secret.startsWith("v1,") ? secret.slice(3) : secret).replace(/^whsec_/, "");
  const keyBytes = base64ToBytes(rawSecret);
  const key = await crypto.subtle.importKey(
    "raw",
    keyBytes,
    { name: "HMAC", hash: "SHA-256" },
    false,
    ["verify"],
  );
  const signed = new TextEncoder().encode(`${id}.${timestamp}.${body}`);
  const signatures = signatureHeader
    .split(" ")
    .map((part) => part.split(",")[1])
    .filter(Boolean);

  for (const signature of signatures) {
    const valid = await crypto.subtle.verify("HMAC", key, base64ToBytes(signature), signed);
    if (valid) return true;
  }
  return false;
}

Deno.serve(async (req: Request) => {
  if (req.method !== "POST") {
    return new Response("Method not allowed", { status: 405 });
  }

  const body = await req.text();
  const secret = Deno.env.get("SEND_SMS_HOOK_SECRET") ?? "";
  if (!(await verifySignature(req, body, secret))) {
    return new Response(JSON.stringify({ error: "invalid signature" }), {
      status: 401,
      headers: { "Content-Type": "application/json" },
    });
  }

  const payload = JSON.parse(body) as { user?: { phone?: string }; sms?: { otp?: string } };
  const phone = payload.user?.phone;
  const otp = payload.sms?.otp;
  if (!phone || !otp) {
    return new Response(JSON.stringify({ error: "missing phone or otp" }), {
      status: 400,
      headers: { "Content-Type": "application/json" },
    });
  }

  const apiKey = Deno.env.get("TEXTBEE_API_KEY");
  if (!apiKey) {
    return new Response(JSON.stringify({ error: "TEXTBEE_API_KEY is not set" }), {
      status: 500,
      headers: { "Content-Type": "application/json" },
    });
  }

  const response = await fetch(TEXTBEE_URL, {
    method: "POST",
    headers: {
      "x-api-key": apiKey,
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      recipients: [phone.startsWith("+") ? phone : `+${phone}`],
      message: `رمز التحقق في واصل الآن: ${otp}`,
    }),
  });

  const text = await response.text();
  return new Response(JSON.stringify({ ok: response.ok, textbee: text }), {
    status: response.ok ? 200 : 502,
    headers: { "Content-Type": "application/json" },
  });
});
