package dev.jdbenitez94.criollo.testing

import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test
import strikt.api.expectThat
import strikt.assertions.containsExactly
import strikt.assertions.isEqualTo
import strikt.assertions.isNotNull
import kotlin.reflect.KClass

class TestTagsTest {
    @Test
    fun `when constants have expected canonical values then passes`() {
        expectThat(TestTags.ROBOLECTRIC).isEqualTo("robolectric")
        expectThat(TestTags.INTEGRATION).isEqualTo("integration")
        expectThat(TestTags.SLOW).isEqualTo("slow")
        expectThat(TestTags.DOCKER).isEqualTo("docker")
    }

    @Test
    fun `when meta annotations carry expected j unit tags and runtime retention then passes`() {
        assertMetaAnnotation(RobolectricTest::class, TestTags.ROBOLECTRIC)
        assertMetaAnnotation(IntegrationTest::class, TestTags.INTEGRATION)
        assertMetaAnnotation(SlowTest::class, TestTags.SLOW)
        assertMetaAnnotation(DockerTest::class, TestTags.DOCKER)
    }

    private fun assertMetaAnnotation(annotationClass: KClass<out Annotation>, expectedTag: String) {
        val tagAnnotation = annotationClass.java.getAnnotation(Tag::class.java)
        expectThat(tagAnnotation).isNotNull()
        expectThat(tagAnnotation!!.value).isEqualTo(expectedTag)

        val retention = annotationClass.java.getAnnotation(Retention::class.java)
        expectThat(retention).isNotNull()
        expectThat(retention!!.value).isEqualTo(AnnotationRetention.RUNTIME)

        val target = annotationClass.java.getAnnotation(Target::class.java)
        expectThat(target).isNotNull()
        expectThat(target!!.allowedTargets.toList())
            .containsExactly(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
    }
}
