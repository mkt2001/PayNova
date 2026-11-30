/**
 * Real, bank-registered name for a UPI ID (VPA) from a PSP "validate VPA" API.
 * Default shape = Razorpay: POST {vpa} with Basic auth -> { success, customer_name }.
 * For another PSP, change NAME_LOOKUP_* in .env (URL, body key, response field).
 * Returns undefined when not configured / not found, so callers fall back to the QR name.
 */
export async function lookupVpaName(vpa: string): Promise<string | undefined> {
  const { NAME_LOOKUP_URL: url, NAME_LOOKUP_KEY: key, NAME_LOOKUP_SECRET: secret } = process.env;
  if (!url || !key || !secret) return undefined;
  const field = process.env.NAME_LOOKUP_NAME_FIELD || 'customer_name';
  try {
    const res = await fetch(url, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        // NAME_LOOKUP_AUTH=cashfree -> x-client-id / x-client-secret headers; default = Basic auth (Razorpay style)
        ...(process.env.NAME_LOOKUP_AUTH === 'cashfree'
          ? { 'x-client-id': key, 'x-client-secret': secret, 'x-api-version': process.env.NAME_LOOKUP_API_VERSION || '2023-12-18' }
          : { Authorization: 'Basic ' + Buffer.from(`${key}:${secret}`).toString('base64') }),
      },
      body: JSON.stringify({ [process.env.NAME_LOOKUP_BODY_KEY || 'vpa']: vpa }),
      signal: AbortSignal.timeout(8000),
    });
    if (!res.ok) return undefined;
    const j: any = await res.json();
    if (j?.success === false) return undefined;
    if (typeof j?.status === 'string' && j.status !== 'VALID' && j.status !== 'SUCCESS') return undefined;
    const n = j?.[field];
    return typeof n === 'string' && n.trim() ? n.trim() : undefined;
  } catch {
    return undefined;
  }
}
