package org.moddedmite.extremeforgingadditions.compat;

import net.xiaoyu233.mitemod.miteite.api.ITEPlugin;
import net.xiaoyu233.mitemod.miteite.api.ITERegistry;

/**
 * Registers this mod's forging integration through the {@code mite_ite} entrypoint.
 * ITE invokes this on both sides during registry initialization, after its defaults
 * and before forging tables are created. No game-world state is accessed here.
 */
public final class ITEPluginImpl implements ITEPlugin {

    /**
     * Installs the mode recipe provider and its forging lifecycle listener.
     *
     * @param registry the non-null ITE registry supplied during plugin initialization
     */
    @Override
    public void register(ITERegistry registry) {
        EFAForgingIntegration integration = new EFAForgingIntegration();
        registry.registerForgingRecipeProvider(integration);
        registry.registerForgingListener(integration);
    }
}
