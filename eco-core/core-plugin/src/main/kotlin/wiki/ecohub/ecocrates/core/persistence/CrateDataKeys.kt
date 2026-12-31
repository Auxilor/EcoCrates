package wiki.ecohub.ecocrates.core.persistence

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType

/**
 * Every [PersistentDataKey] the plugin reads or writes, in one place, so the stored layout
 * can be checked at a glance. Each config entry asks for its own keys once, when it loads.
 */
class CrateDataKeys(private val plugin: EcoPlugin) {
    private val factory = KeyFactory(plugin)

    /** Rewards queued for a player's next join. */
    val pendingRewards: PersistentDataKey<List<String>> by lazy {
        PersistentDataKey(
            plugin.namespacedKeyFactory.create("pending_rewards"),
            PersistentDataKeyType.STRING_LIST,
            emptyList()
        )
    }

    fun crateOpens(crateId: String): PersistentDataKey<Int> = factory.intKey("${crateId}_opens")

    fun crateLastWinner(crateId: String): PersistentDataKey<String> = factory.stringKey("${crateId}_last_winner")

    fun crateLastReward(crateId: String): PersistentDataKey<String> = factory.stringKey("${crateId}_last_reward")

    fun virtualKeys(keyId: String): PersistentDataKey<Int> = factory.intKey("${keyId}_keys")

    fun keysToGet(keyId: String): PersistentDataKey<Int> = factory.intKey("${keyId}_to_get")

    fun rewardWins(rewardId: String): PersistentDataKey<Int> = factory.intKey("${rewardId}_wins")

    fun rewardTotalWins(rewardId: String): PersistentDataKey<Int> = factory.intKey("${rewardId}_total")

    fun pouchOpens(pouchId: String): PersistentDataKey<Int> = factory.intKey("pouch_${pouchId}_opens")

    fun pouchesToGet(pouchId: String): PersistentDataKey<Int> = factory.intKey("pouch_${pouchId}_to_get")

    fun flaresToGet(categoryId: String): PersistentDataKey<Int> = factory.intKey("${categoryId}_flares_to_get")

    fun compassesToGet(categoryId: String): PersistentDataKey<Int> = factory.intKey("${categoryId}_compasses_to_get")
}

/** Makes the plugin's namespaced data keys. */
private class KeyFactory(private val plugin: EcoPlugin) {
    fun intKey(key: String): PersistentDataKey<Int> = PersistentDataKey(
        plugin.namespacedKeyFactory.create(key),
        PersistentDataKeyType.INT,
        0
    )

    fun stringKey(key: String): PersistentDataKey<String> = PersistentDataKey(
        plugin.namespacedKeyFactory.create(key),
        PersistentDataKeyType.STRING,
        ""
    )
}
