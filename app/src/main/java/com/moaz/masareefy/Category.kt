package com.moaz.masareefy

/** بنود الصرف. اللون هنا بصيغة ARGB رقم عشان الموديل يفضل بعيد عن واجهة أندرويد. */
enum class Category(val id: String, val label: String, val color: Long) {
    FOOD("food", "أكل", 0xFFE8B65A),
    TRANSPORT("transport", "مواصلات", 0xFF6FA8DC),
    TOPUP("topup", "شحن", 0xFF7FBF9A),
    OUTINGS("outings", "خروجات", 0xFFE08A8A),
    CLOTHES("clothes", "كسوة", 0xFFB79CE0),
    OTHER("other", "تاني", 0xFF8E8E9C);

    companion object {
        fun fromId(id: String?): Category = entries.firstOrNull { it.id == id } ?: OTHER
    }
}
