package org.moddedmite.extremeforgingadditions.mixin;

import org.moddedmite.extremeforgingadditions.api.EFAForgingSlots;
import org.moddedmite.extremeforgingadditions.logic.EFAForgingTableSlotsLogic;
import net.minecraft.ItemStack;
import net.xiaoyu233.mitemod.miteite.inventory.container.ForgingTableSlots;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ForgingTableSlots.class)
public abstract class ForgingTableSlotsMixin implements EFAForgingSlots {

    @Redirect(method = {"getNeedItems(Ljava/util/List;)Ljava/util/List;", "costItems(Ljava/util/List;)V"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/ItemStack;areItemStacksEqual(Lnet/minecraft/ItemStack;Lnet/minecraft/ItemStack;ZZZZ)Z"))
    private boolean matchTemplateMaterials(ItemStack required, ItemStack current, boolean ignoreStackSize, boolean ignoreQuality, boolean ignoreDamageButNotSubtype, boolean ignoreNBT) {
        return EFAForgingTableSlotsLogic.matchesRequired((ForgingTableSlots) (Object) this, required, current, ignoreStackSize, ignoreQuality, ignoreDamageButNotSubtype, ignoreNBT);
    }

    @Override
    public ItemStack efa$getTemplate() {
        return EFAForgingTableSlotsLogic.getTemplate((ForgingTableSlots) (Object) this);
    }

    @Override
    public boolean efa$hasAndConsumeUniversalEnhanceStone() {
        return EFAForgingTableSlotsLogic.consumeUniversalEnhanceStone((ForgingTableSlots) (Object) this);
    }
}
