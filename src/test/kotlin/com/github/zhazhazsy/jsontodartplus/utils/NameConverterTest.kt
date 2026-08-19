package com.github.zhazhazsy.jsontodartplus.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class NameConverterTest {

    @Test
    fun testToPascalCase() {
        assertEquals("UserInfo", NameConverter.toPascalCase("user_info"))
        assertEquals("UserInfo", NameConverter.toPascalCase("user_info.dart"))
        assertEquals("UserInfo", NameConverter.toPascalCase("UserInfo"))
        assertEquals("UserProfile", NameConverter.toPascalCase("userProfile"))
        assertEquals("UserProfileDto", NameConverter.toPascalCase("user-profile-dto"))
        assertEquals("UserProfileDto", NameConverter.toPascalCase("user_profile_dto.dart"))
        assertEquals("UserInfo", NameConverter.toPascalCase("USER_INFO"))
        assertEquals("UserOrderDetail", NameConverter.toPascalCase("user_order_detail"))
        assertEquals("MyData", NameConverter.toPascalCase("my.data"))
        assertEquals("User", NameConverter.toPascalCase("user"))
        assertEquals("", NameConverter.toPascalCase(""))
    }

    @Test
    fun testToDartFileName() {
        assertEquals("user_info.dart", NameConverter.toDartFileName("user_info"))
        assertEquals("user_info.dart", NameConverter.toDartFileName("user_info.dart"))
        assertEquals("user_info.dart", NameConverter.toDartFileName("UserInfo"))
        assertEquals("user_profile_dto.dart", NameConverter.toDartFileName("UserProfileDto"))
        assertEquals("user_profile.dart", NameConverter.toDartFileName("user-profile"))
        assertEquals("user_order_detail.dart", NameConverter.toDartFileName("user_order_detail"))
        assertEquals("entity.dart", NameConverter.toDartFileName(""))
    }
}
