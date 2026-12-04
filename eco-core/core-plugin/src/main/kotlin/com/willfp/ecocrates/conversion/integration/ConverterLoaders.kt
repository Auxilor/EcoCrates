package com.willfp.ecocrates.conversion.integration

import com.willfp.ecocrates.conversion.service.ConversionContext
import com.willfp.ecocrates.conversion.service.Converter
import com.willfp.ecocrates.conversion.service.Converters
import wiki.ecohub.provider.ExternalProviderLoader

/** Registers a converter for each other crate plugin that is installed. */
class ConverterLoaders(
    private val converters: Converters,
    private val context: ConversionContext
) {
    fun loaders(): List<ExternalProviderLoader> = listOf(
        ExternalProviderLoader("CrateReloaded") { register(CrateReloadedConverter(context)) },
        ExternalProviderLoader("ExcellentCrates") { register(ExcellentCratesConverter(context)) },
        ExternalProviderLoader("CrazyCrates") { register(CrazyCratesConverter(context)) },
        ExternalProviderLoader("SpecializedCrates") { register(SpecializedCratesConverter(context)) }
    )

    private fun register(converter: Converter): Nothing? {
        converters.register(converter)
        return null
    }
}
