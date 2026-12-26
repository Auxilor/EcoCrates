package wiki.ecohub.ecocrates.core.permission

import org.bukkit.Bukkit
import org.bukkit.permissions.Permission
import org.bukkit.permissions.PermissionDefault
import wiki.ecohub.core.platform.registerPermission

/** Registers the per-entry permissions crates, rewards and pouches add under a wildcard parent. */
object ChildPermissions {
    /**
     * Gets the permission called [name], registering it under [parent] if it is new.
     *
     * Reusing a registered permission matters: linking a parent recalculates every online
     * player's permissions, so doing it again on each reload makes reloads slow.
     */
    fun getOrRegister(name: String, description: String, parent: String): Permission {
        val pluginManager = Bukkit.getPluginManager()

        pluginManager.getPermission(name)?.let { return it }

        val permission = Permission(name, description, PermissionDefault.TRUE)
        pluginManager.registerPermission(permission, pluginManager.getPermission(parent))

        return permission
    }
}
