package com.willfp.ecocrates.conversion.service

import wiki.ecohub.core.registry.Registrable

interface Converter : Registrable {
    val id: String
    fun convert()

    override fun getID(): String {
        return id
    }
}
