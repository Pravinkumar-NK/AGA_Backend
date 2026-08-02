package com.aquagreen.util;

/**
 * Single source of truth for normalizing Indian phone numbers before they're
 * stored or compared. Without this, the same customer can end up matched
 * inconsistently across Leads, Enquiries, Sales, Service Requests and
 * Quotations just because one form stored "+91 95244 56346" and another
 * stored "9524456346" — they're the same number but wouldn't match on a
 * naive string comparison.
 *
 * Rule:
 *  - Strip everything but digits.
 *  - If what's left is (or ends in) a 10-digit mobile number starting with
 *    6-9, keep just those 10 digits — this drops a leading 0 or a 91/+91
 *    country code, however it was typed.
 *  - Otherwise treat it as a landline (STD code + local number, which can
 *    legitimately be shorter or longer than 10 digits) and keep it as-is,
 *    only stripping a single leading trunk "0" if present — landline
 *    numbers are NOT truncated to 10 digits, since that would corrupt them.
 */
public final class MobileUtil {
    private MobileUtil() {}

    private static final java.util.regex.Pattern MOBILE = java.util.regex.Pattern.compile("[6-9]\\d{9}");

    public static String normalize(String raw) {
        if (raw == null) return null;
        String digits = raw.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) return "";

        String last10 = digits.length() >= 10 ? digits.substring(digits.length() - 10) : digits;
        if (last10.length() == 10 && MOBILE.matcher(last10).matches()) {
            return last10; // mobile number, with any country/trunk prefix stripped
        }

        // Landline: keep the STD code + local number intact, just drop a
        // single leading trunk "0" (e.g. "0422-2345678" -> "4222345678").
        if (digits.length() > 10 && digits.startsWith("0")) {
            return digits.substring(1);
        }
        return digits;
    }

    /** True if the normalized number looks like a 10-digit Indian mobile number. */
    public static boolean isMobile(String normalized) {
        return normalized != null && MOBILE.matcher(normalized).matches();
    }
}
