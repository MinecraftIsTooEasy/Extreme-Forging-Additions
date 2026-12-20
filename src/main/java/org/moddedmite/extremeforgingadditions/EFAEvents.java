package org.moddedmite.extremeforgingadditions;

import com.google.common.eventbus.Subscribe;
import org.moddedmite.extremeforgingadditions.item.EFAItemRegistry;
import org.moddedmite.extremeforgingadditions.recipe.EFACraftingRecipes;
import net.xiaoyu233.fml.reload.event.ItemRegistryEvent;
import net.xiaoyu233.fml.reload.event.RecipeRegistryEvent;

public class EFAEvents {

    @Subscribe
    public void registerItems(ItemRegistryEvent event) {
        EFAItemRegistry.registerItems(event);
    }

    @Subscribe
    public void registerRecipes(RecipeRegistryEvent event) {
        EFACraftingRecipes.registerRecipes(event);
    }
}
