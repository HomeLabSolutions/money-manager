package com.d9tilov.android.database.converters

import androidx.room.TypeConverter
import com.d9tilov.android.core.model.Decimal

object CurrencyConverter {
    @TypeConverter
    fun fromDecimalToString(value: Decimal): String = value.toPlainString()

    @TypeConverter
    fun fromStringToDecimal(value: String): Decimal = Decimal(value)
}
