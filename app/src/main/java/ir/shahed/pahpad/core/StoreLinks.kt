package ir.shahed.pahpad.core

/**
 * لینک‌های صفحهٔ هدا در فروشگاه — بدون اندروید تا تست‌پذیر باشد.
 *
 * قاعدهٔ فروشگاه‌ها: هر بیلد فقط به فروشگاه خودش اشاره می‌کند (بیلد کافه‌بازار
 * هرگز لینک مایکت ندارد و برعکس) تا قوانین تبلیغات و لینک‌دهی رعایت شود.
 */
object StoreLinks {

    const val BAZAAR = "bazaar"
    const val MYKET = "myket"

    /** دیپ‌لینک خود برنامهٔ فروشگاه (اگر نصب باشد) */
    fun deep(store: String, pkg: String): String =
        if (store == BAZAAR) "bazaar://details?id=$pkg" else "myket://details?id=$pkg"

    /** نسخهٔ وب — وقتی فروشگاه نصب نیست، در مرورگر یا خود فروشگاه باز می‌شود */
    fun web(store: String, pkg: String): String =
        if (store == BAZAAR) "https://cafebazaar.ir/app/$pkg" else "https://myket.ir/app/$pkg"
}
