package dev.aaronhowser.mods.critterworks.datagen.language

object ModControlLang {

	const val CATEGORY = "key.critterworks.category"
	const val TENTACLE_TETHER = "key.critterworks.tentacle_tether"

	fun add(provider: ModLanguageProvider) {
		provider.add(CATEGORY, "Critterworks")
		provider.add(TENTACLE_TETHER, "Tentacle Tether")
	}

}