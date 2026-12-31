package wiki.ecohub.ecocrates.conversion.integration

import wiki.ecohub.ecocrates.conversion.service.ConversionContext
import wiki.ecohub.ecocrates.conversion.service.Converter
import wiki.ecohub.ecocrates.conversion.service.Converters
import wiki.ecohub.provider.ExternalProviderLoader
import wiki.ecohub.provider.IntegrationInfo

/** Registers a converter for each other crate plugin that is installed. */
class ConverterLoaders(
    private val converters: Converters,
    private val context: ConversionContext
) {
    fun loaders(): List<ExternalProviderLoader> = listOf(
        @IntegrationInfo(description = "Converting its crates to EcoCrates")
        ExternalProviderLoader("CrateReloaded") { register(CrateReloadedConverter(context)) },
        @IntegrationInfo(description = "Converting its crates to EcoCrates")
        ExternalProviderLoader("ExcellentCrates") { register(ExcellentCratesConverter(context)) },
        @IntegrationInfo(description = "Converting its crates to EcoCrates")
        ExternalProviderLoader("CrazyCrates") { register(CrazyCratesConverter(context)) },
        @IntegrationInfo(description = "Converting its crates to EcoCrates")
        ExternalProviderLoader("SpecializedCrates") { register(SpecializedCratesConverter(context)) }
    )

    private fun register(converter: Converter): Nothing? {
        converters.register(converter)
        return null
    }
}
