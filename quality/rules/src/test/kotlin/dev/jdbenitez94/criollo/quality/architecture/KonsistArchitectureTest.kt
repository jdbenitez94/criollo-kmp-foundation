package dev.jdbenitez94.criollo.quality.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.declaration.KoBaseDeclaration
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import com.lemonappdev.konsist.api.declaration.KoFunctionDeclaration
import com.lemonappdev.konsist.api.declaration.KoPropertyDeclaration
import com.lemonappdev.konsist.api.ext.list.modifierprovider.withPublicModifier
import com.lemonappdev.konsist.api.ext.list.withoutAnnotationOf
import com.lemonappdev.konsist.api.provider.KoContainingDeclarationProvider
import com.lemonappdev.konsist.api.provider.KoIsTopLevelProvider
import com.lemonappdev.konsist.api.provider.modifier.KoVisibilityModifierProvider
import com.lemonappdev.konsist.api.verify.assertEmpty
import com.lemonappdev.konsist.api.verify.assertTrue
import dev.jdbenitez94.criollo.annotations.InternalCriolloApi
import org.junit.jupiter.api.Test

class KonsistArchitectureTest {

    @Test
    fun `when checking published library public declarations then all non-internal APIs have KDoc`() {
        val typeScope = publishedMainFiles()
        typeScope
            .flatMap { it.classesAndInterfacesAndObjects() }
            .withPublicModifier()
            .withoutAnnotationOf(InternalCriolloApi::class, Deprecated::class)
            .assertTrue { it.hasKDoc }

        val memberScope = publishedMemberFiles()
        publicApiFunctions(memberScope).assertTrue { it.hasKDoc }
        publicApiProperties(memberScope).assertTrue { it.hasKDoc }
    }

    @Test
    fun `when checking result and runtime modules then kryptostore packages are not imported`() {
        val foundationPathFragments = listOf("/result/", "/runtime/", "/coroutines/")
        val forbiddenImports = listOf("dev.jdbenitez94.criollo.kryptostore")

        val violatingImports = Konsist.scopeFromProject()
            .files
            .filter { file ->
                val normalizedPath = normalize(file.path)
                foundationPathFragments.any { normalizedPath.contains(it) } &&
                    !normalizedPath.contains("/coroutines/compose/") &&
                    !isTestSourcePath(normalizedPath)
            }
            .flatMap { it.imports }
            .filter { import ->
                forbiddenImports.any { forbidden -> import.name.startsWith(forbidden) }
            }

        violatingImports.assertEmpty()
    }

    @Test
    fun `when checking kryptostore core then android-only packages are not imported in commonMain`() {
        val violatingImports = Konsist.scopeFromProject()
            .files
            .filter { file ->
                val normalizedPath = normalize(file.path)
                normalizedPath.contains("/kryptostore/") &&
                    normalizedPath.contains("/src/commonMain/") &&
                    !normalizedPath.contains("/kryptostore/android/") &&
                    !normalizedPath.contains("/kryptostore/migrate-android/")
            }
            .flatMap { it.imports }
            .filter { import ->
                import.name.startsWith("android.") ||
                    import.name.startsWith("androidx.security.")
            }

        violatingImports.assertEmpty()
    }

    private companion object {
        val publishedModulePathFragments = listOf(
            "/annotations/",
            "/coroutines/",
            "/result/",
            "/runtime/",
            "/kryptostore/",
            "/ui/",
            "/testing/",
        )

        val standardOverrideNames = setOf("toString", "equals", "hashCode")

        val publishedMainSourceSetMarkers = listOf(
            "/src/commonMain/",
            "/src/main/",
            "/src/androidMain/",
            "/src/jvmMain/",
            "/src/appleMain/",
            "/src/iosMain/",
            "/src/jsMain/",
            "/src/wasmJsMain/",
            "/src/nativeMain/",
            "/src/nonJsMain/",
            "/src/webMain/",
            "/src/nonWebMain/",
        )

        fun normalize(path: String): String = path.replace('\\', '/')

        fun isTestSourcePath(normalizedPath: String): Boolean = normalizedPath.contains("/src/test/") ||
            normalizedPath.contains("/src/commonTest/") ||
            normalizedPath.contains("/src/jvmTest/") ||
            normalizedPath.contains("/src/androidHostTest/")

        fun isPublishedMainFile(normalizedPath: String): Boolean {
            val isPublishedModule = publishedModulePathFragments.any { normalizedPath.contains(it) }
            val isMainSourceSet = publishedMainSourceSetMarkers.any { normalizedPath.contains(it) }
            return isPublishedModule &&
                isMainSourceSet &&
                !isTestSourcePath(normalizedPath) &&
                !normalizedPath.contains("/quality/")
        }

        fun publishedMainFiles(): List<KoFileDeclaration> = Konsist.scopeFromProject()
            .files
            .filter { isPublishedMainFile(normalize(it.path)) }

        fun publishedMemberFiles(): List<KoFileDeclaration> = publishedMainFiles().filter { file ->
            val normalizedPath = normalize(file.path)
            normalizedPath.contains("/src/commonMain/") || normalizedPath.contains("/src/main/")
        }

        /**
         * True for top-level public API and for members whose enclosing types are all public.
         * Skips `public` members of `internal`/`private` containers (module SPI, not published API).
         */
        fun isPublishedPublicApiMember(declaration: KoContainingDeclarationProvider): Boolean {
            if (declaration is KoIsTopLevelProvider && declaration.isTopLevel) {
                return true
            }
            var current: KoBaseDeclaration = declaration.containingDeclaration
            var depth = 0
            while (depth < 16) {
                if (current is KoVisibilityModifierProvider &&
                    (
                        current.hasInternalModifier ||
                            current.hasPrivateModifier ||
                            current.hasProtectedModifier
                        )
                ) {
                    return false
                }
                if (current !is KoContainingDeclarationProvider) {
                    return true
                }
                if (current is KoIsTopLevelProvider && current.isTopLevel) {
                    return true
                }
                val next = current.containingDeclaration
                if (next === current) {
                    return true
                }
                current = next
                depth++
            }
            return true
        }

        fun publicApiFunctions(memberScope: List<KoFileDeclaration>): List<KoFunctionDeclaration> = memberScope
            .flatMap { it.functions() }
            .withPublicModifier()
            .withoutAnnotationOf(InternalCriolloApi::class, Deprecated::class)
            .filter { isPublishedPublicApiMember(it) }
            .filterNot { it.hasOverrideModifier || it.name in standardOverrideNames }

        fun publicApiProperties(memberScope: List<KoFileDeclaration>): List<KoPropertyDeclaration> = memberScope
            .flatMap { it.properties() }
            .withPublicModifier()
            .withoutAnnotationOf(InternalCriolloApi::class, Deprecated::class)
            .filter { isPublishedPublicApiMember(it) }
            .filterNot { it.hasOverrideModifier }
    }
}
