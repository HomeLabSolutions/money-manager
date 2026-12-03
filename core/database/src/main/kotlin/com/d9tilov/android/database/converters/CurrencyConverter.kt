package com.d9tilov.android.database.converters

import androidx.room.TypeConverter
import com.d9tilov.android.core.model.Decimal

object CurrencyConverter {
    @TypeConverter
    @JvmStatic
    fun fromDecimalToString(value: Decimal): String = value.toPlainString()

    @TypeConverter
    @JvmStatic
    fun fromStringToDecimal(value: String): Decimal = Decimal(value)
}
