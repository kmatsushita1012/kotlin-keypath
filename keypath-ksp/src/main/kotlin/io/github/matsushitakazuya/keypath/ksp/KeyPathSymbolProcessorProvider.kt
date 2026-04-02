package io.github.matsushitakazuya.keypath.ksp

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.processing.SymbolProcessorEnvironment
import com.google.devtools.ksp.processing.SymbolProcessorProvider
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSPropertyDeclaration
import com.google.devtools.ksp.symbol.Modifier
import com.google.devtools.ksp.validate
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.ksp.toClassName
import com.squareup.kotlinpoet.ksp.toTypeName
import com.squareup.kotlinpoet.ksp.writeTo

private const val ANNOTATION_FQCN = "io.github.matsushitakazuya.keypath.KeyPathable"
private val KEYPATH_CLASS = ClassName("io.github.matsushitakazuya.keypath", "KeyPath")
private val GENERATED_KEYPATH_CLASS = ClassName("io.github.matsushitakazuya.keypath", "GeneratedKeyPath")

class KeyPathSymbolProcessorProvider : SymbolProcessorProvider {
    override fun create(environment: SymbolProcessorEnvironment): SymbolProcessor =
        KeyPathSymbolProcessor(environment.codeGenerator, environment.logger)
}

class KeyPathSymbolProcessor(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger
) : SymbolProcessor {
    override fun process(resolver: Resolver): List<KSAnnotated> {
        val symbols = resolver.getSymbolsWithAnnotation(ANNOTATION_FQCN)
        val deferred = mutableListOf<KSAnnotated>()

        symbols.forEach { symbol ->
            if (!symbol.validate()) {
                deferred += symbol
                return@forEach
            }

            val classDeclaration = symbol as? KSClassDeclaration
            if (classDeclaration == null) {
                logger.error("@KeyPathable can only be applied to classes.", symbol)
                return@forEach
            }

            if (!classDeclaration.modifiers.contains(Modifier.DATA)) {
                logger.error("@KeyPathable target must be a data class.", classDeclaration)
                return@forEach
            }

            val companion = findCompanionObject(classDeclaration)
            if (companion == null) {
                logger.error("@KeyPathable data class must declare a companion object.", classDeclaration)
                return@forEach
            }
            if (companion.simpleName.asString() != "Companion") {
                logger.error(
                    "@KeyPathable companion object must be unnamed. Use `companion object` to access paths as ClassName.property.",
                    companion
                )
                return@forEach
            }

            generateForClass(classDeclaration, companion)
        }

        return deferred
    }

    private fun generateForClass(
        classDeclaration: KSClassDeclaration,
        companionDeclaration: KSClassDeclaration
    ) {
        val packageName = classDeclaration.packageName.asString()
        val classType = classDeclaration.toClassName()
        val companionType = companionDeclaration.toClassName()
        val fqcn = classDeclaration.qualifiedName?.asString()

        if (fqcn == null) {
            logger.error("@KeyPathable class must have a qualified name.", classDeclaration)
            return
        }

        val primaryConstructorParams = classDeclaration.primaryConstructor
            ?.parameters
            ?.mapNotNull { it.name?.asString() }
            ?.toSet()
            ?: emptySet()

        if (primaryConstructorParams.isEmpty()) {
            logger.error("@KeyPathable data class must have a primary constructor.", classDeclaration)
            return
        }

        val properties: List<KSPropertyDeclaration> = classDeclaration
            .getAllProperties()
            .filter { it.parentDeclaration == classDeclaration }
            .filter { it.simpleName.asString() in primaryConstructorParams }
            .sortedBy { it.simpleName.asString() }
            .toList()

        val generatedFileName = fqcn
            .replace('.', '_')
            .replace('$', '_') + "_KeyPathsGenerated"
        val fileSpec = FileSpec.builder(packageName, generatedFileName)

        properties.forEach { property ->
            val propertyName = property.simpleName.asString()
            if (property.modifiers.contains(Modifier.PRIVATE)) {
                logger.warn("Private property '$propertyName' is ignored for KeyPath generation.", property)
                return@forEach
            }
            if (property.isMutable) {
                logger.warn("Mutable property '$propertyName' is ignored; only val is supported.", property)
                return@forEach
            }

            val propertyType: TypeName = property.type.resolve().toTypeName()
            val keyPathType = KEYPATH_CLASS.parameterizedBy(classType, propertyType)
            val generatedKeyPathType = GENERATED_KEYPATH_CLASS.parameterizedBy(classType, propertyType)
            val keyPathId = "$fqcn.$propertyName"

            val getterCode = CodeBlock.of(
                "return %T(id = %S, getter = { source -> source.%L }, setter = { source, value -> source.copy(%L = value) })",
                generatedKeyPathType,
                keyPathId,
                propertyName,
                propertyName
            )

            val propertySpec = PropertySpec.builder(propertyName, keyPathType)
                .receiver(companionType)
                .getter(
                    FunSpec.getterBuilder()
                        .addCode(getterCode)
                        .build()
                )
                .build()

            fileSpec.addProperty(propertySpec)
        }

        fileSpec.build().writeTo(
            codeGenerator = codeGenerator,
            aggregating = false,
            originatingKSFiles = listOfNotNull(classDeclaration.containingFile)
        )
    }

    private fun findCompanionObject(classDeclaration: KSClassDeclaration): KSClassDeclaration? =
        classDeclaration.declarations
            .filterIsInstance<KSClassDeclaration>()
            .firstOrNull { it.isCompanionObject }
}
