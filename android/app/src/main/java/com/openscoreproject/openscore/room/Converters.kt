package com.openscoreproject.openscore.room

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromByteList(bytes: List<Byte>): ByteArray = bytes.toByteArray()

    @TypeConverter
    fun toByteList(bytes: ByteArray): List<Byte> = bytes.asList()
}
