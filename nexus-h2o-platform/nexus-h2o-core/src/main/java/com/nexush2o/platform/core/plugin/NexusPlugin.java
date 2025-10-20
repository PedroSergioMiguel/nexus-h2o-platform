package com.nexush2o.platform.core.plugin;

import java.util.Collections;
import java.util.List;

public interface NexusPlugin {

    /**
     * Called when the plugin is installed.
     */
    void onInstall();

    /**
     * Called when the plugin is uninstalled.
     */
    void onUninstall();

    /**
     * Returns a list of menu items to be added to the main menu.
     *
     * @return a list of menu items
     */
    default List<MenuItem> getMenuItems() {
        return Collections.emptyList();
    }

    /**
     * Returns the path to the Angular module of the plugin.
     *
     * @return the path to the Angular module
     */
    String getFrontendModulePath();

    /**
     * Returns a list of required permissions for the plugin.
     *
     * @return a list of required permissions
     */
    default List<String> getRequiredPermissions() {
        return Collections.emptyList();
    }

    /**
     * Represents a menu item.
     */
    class MenuItem {
        private final String label;
        private final String icon;
        private final String routerLink;

        public MenuItem(String label, String icon, String routerLink) {
            this.label = label;
            this.icon = icon;
            this.routerLink = routerLink;
        }

        public String getLabel() {
            return label;
        }

        public String getIcon() {
            return icon;
        }

        public String getRouterLink() {
            return routerLink;
        }
    }
}
