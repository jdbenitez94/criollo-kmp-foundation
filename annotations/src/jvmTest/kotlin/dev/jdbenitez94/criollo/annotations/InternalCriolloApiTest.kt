package dev.jdbenitez94.criollo.annotations

import org.junit.jupiter.api.Test
import strikt.api.expectThat
import strikt.assertions.isEqualTo
import strikt.assertions.isNotNull
import java.lang.annotation.RetentionPolicy

class InternalCriolloApiTest {

    @Test
    fun annotationRetentionIsBinary() {
        val retention =
            InternalCriolloApi::class.java.getAnnotation(java.lang.annotation.Retention::class.java)
        expectThat(retention).isNotNull()
        expectThat(retention!!.value).isEqualTo(RetentionPolicy.CLASS)
    }
}
