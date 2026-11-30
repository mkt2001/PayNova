package com.paynova.upi.payment

/**
 * Decides which name to show for a scanned QR / UPI ID.
 * Order: real name in QR (pn) -> readable name guessed from the UPI ID -> nothing.
 * Guessed names are always labelled "not verified". Only a PSP lookup (backend) gives the bank-registered name.
 */
object NameResolver {
    data class Result(val name: String?, val note: String)

    private val GENERIC = setOf(
        "verified merchant", "merchant", "upi merchant", "upi", "user", "customer",
        "unknown", "na", "n/a", "null", "none", "payee", "receiver", "shop", "store"
    )
    private val BRANDS = mapOf(
        "bharatpe" to "BharatPe", "paytmqr" to "Paytm", "paytm" to "Paytm", "phonepe" to "PhonePe",
        "gpay" to "Google Pay", "googlepay" to "Google Pay", "razorpay" to "Razorpay", "rzp" to "Razorpay",
        "mswipe" to "Mswipe", "pinelabs" to "Pine Labs", "payu" to "PayU", "cashfree" to "Cashfree",
        "bajaj" to "Bajaj", "amazonpay" to "Amazon Pay", "airtel" to "Airtel", "freecharge" to "Freecharge"
    )

    fun isGeneric(pn: String?): Boolean {
        val n = pn?.trim()?.lowercase().orEmpty()
        return n.isEmpty() || n in GENERIC
    }

    fun resolve(qrName: String?, vpa: String): Result {
        if (!isGeneric(qrName)) return Result(qrName!!.trim(), "Name taken from the QR (not verified by a provider)")
        val guess = fromVpa(vpa)
        return if (guess != null) Result(guess, "Name guessed from the UPI ID - not verified")
        else Result(null, "Name is not present in this QR")
    }

    fun fromVpa(vpa: String): String? {
        val handle = vpa.substringBefore('@').trim().lowercase()
        if (handle.isEmpty() || handle.all { it.isDigit() }) return null      // phone-number style IDs
        BRANDS.entries.firstOrNull { handle.startsWith(it.key) }?.let { return "${it.value} Merchant" }
        val words = handle.split('.', '_', '-').map { it.trimEnd { c -> c.isDigit() } }
            .filter { it.length >= 2 && it.any { c -> c.isLetter() } }
        if (words.isEmpty()) return null
        return words.joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }
    }
}
