package org.moddedmite.extremeforgingadditions.compat;

import org.moddedmite.extremeforgingadditions.api.EFAForgingTable;
import org.moddedmite.extremeforgingadditions.logic.EFAForgingChanceLogic;
import org.moddedmite.extremeforgingadditions.logic.EFAForgingTableOperationLogic;
import org.moddedmite.extremeforgingadditions.logic.EFAForgingTableSlotsLogic;
import org.moddedmite.extremeforgingadditions.recipe.EFAForgingRecipe;
import org.moddedmite.extremeforgingadditions.recipe.EFAForgingRecipes;
import net.minecraft.ItemStack;
import net.xiaoyu233.mitemod.miteite.api.ITEStack;
import net.xiaoyu233.mitemod.miteite.api.forging.ForgingContext;
import net.xiaoyu233.mitemod.miteite.api.forging.IForgingListener;
import net.xiaoyu233.mitemod.miteite.api.forging.IForgingRecipeProvider;
import net.xiaoyu233.mitemod.miteite.item.recipe.ForgingRecipe;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

final class EFAForgingIntegration implements IForgingRecipeProvider, IForgingListener {

    @Nullable
    @Override
    public ForgingRecipe findRecipe(@Nonnull ForgingContext context) {
        EFAForgingRecipe recipe = getModeRecipe(context);
        return recipe == null ? null : recipe.recipe();
    }

    @Override
    public void onRecipeResolved(@Nonnull ForgingContext context) {
        if (getMode(context) == EFAForgingTable.MODE_FORGING) {
            return;
        }

        EFAForgingRecipe recipe = getModeRecipe(context);
        if (recipe == null || context.getRecipe() != recipe.recipe()) {
            // A provider returning null lets ITE try its ordinary forging recipes.
            // Extended modes must not fall back to those recipes.
            context.setRecipe(null);
            context.setCancelled(true);
            return;
        }

        context.setUpgradeLevel(false);
        context.setFailureChance(EFAForgingChanceLogic.getExtendedModeFailureChance(context.getSlots(), recipe.recipe()));
        if (recipe.mode() == EFAForgingTable.MODE_DEFUSING) {
            // The output is a modifier template, which has no equipment quality.
            context.setQualityReward(null);
        }
        context.addSuccessEffect((ctx, result) -> {
            ItemStack output = EFAForgingTableOperationLogic.completeExtendedForging(ctx.getTileEntity(), result, recipe, ctx.getTileEntity().getWorldObj().rand);
            return output == null ? result : output;
        });
    }

    @Override
    public void beforeFailure(@Nonnull ForgingContext context) {
        if (EFAForgingTableSlotsLogic.consumeUniversalEnhanceStone(context.getSlots())) {
            context.getFailureEffects().clear();
        }
    }

    @Nullable
    private static EFAForgingRecipe getModeRecipe(ForgingContext context) {
        int mode = getMode(context);
        ItemStack tool = context.getToolStack();
        if (mode == EFAForgingTable.MODE_FORGING || tool == null) {
            return null;
        }
        if (mode == EFAForgingTable.MODE_DEFUSING && !EFAForgingTableSlotsLogic.hasDefusableModifiers(tool)) {
            return null;
        }

        return EFAForgingRecipes.getRecipe(tool.getItem().getMaterialForRepairs(), ((ITEStack) (Object) tool).getForgingGrade(), mode);
    }

    private static int getMode(ForgingContext context) {
        return context.getTileEntity() instanceof EFAForgingTable table ? table.efa$getForgingMode() : EFAForgingTable.MODE_FORGING;
    }
}
