package wiki.ecohub.ecocrates.rewards.service

import wiki.ecohub.ecocrates.api.reward.Reward as RewardApi

/**
 * Turns the reward an event listener left back into a loaded reward. A listener may set any
 * implementation of the API reward, so it is looked up by id, falling back to [fallback].
 */
class RewardResolver(private val find: (String) -> Reward?) {
    fun resolve(reward: RewardApi, fallback: Reward): Reward = reward as? Reward ?: find(reward.id) ?: fallback
}
