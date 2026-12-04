import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.register
import org.openapitools.generator.gradle.plugin.tasks.GenerateTask

/**
 * Generates Spring code from an OpenAPI spec during the build (API first) and adds it to the main sources.
 * library "spring-boot" = server interfaces, "spring-http-interface" = an HTTP interface client.
 */
fun Project.openApi(
    name: String,
    spec: String,
    library: String,
    apiPackage: String,
    modelPackage: String,
    configPackage: String? = null,
) {
    val outDir = layout.buildDirectory.dir("generated/openapi/$name")
    val task = tasks.register<GenerateTask>("openApi${name.split('-').joinToString("") { it.replaceFirstChar(Char::uppercase) }}") {
        generatorName.set("spring")
        inputSpec.set(file(spec).path)
        outputDir.set(outDir)
        this.library.set(library)
        this.apiPackage.set(apiPackage)
        this.modelPackage.set(modelPackage)
        generateApiTests.set(false)
        generateModelTests.set(false)
        generateApiDocumentation.set(false)
        generateModelDocumentation.set(false)
        configOptions.set(
            mapOf(
                "useSpringBoot4" to "true",
                "useJackson3" to "true",
                "interfaceOnly" to "true",
                "skipDefaultInterface" to "true",
                "useTags" to "true",
                "openApiNullable" to "false",
                "annotationLibrary" to "none",
                "documentationProvider" to "none",
                "useBeanValidation" to "true",
                "hideGenerationTimestamp" to "true",
            ) + listOfNotNull(configPackage?.let { "configPackage" to it })
        )
    }
    extensions.getByType<JavaPluginExtension>().sourceSets.named("main") {
        java.srcDir(files(outDir.map { it.dir("src/main/java") }).builtBy(task))
    }
}
