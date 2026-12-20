package org.moddedmite.extremeforgingadditions.logic;

import org.moddedmite.extremeforgingadditions.api.EFAForgingTable;
import org.moddedmite.extremeforgingadditions.item.EFAItemRegistry;
import org.moddedmite.extremeforgingadditions.item.ItemForgingTemplate;
import net.minecraft.ItemStack;
import net.minecraft.NBTTagCompound;
import net.minecraft.Slot;
import net.xiaoyu233.mitemod.miteite.api.forging.ForgingSlot;
import net.xiaoyu233.mitemod.miteite.inventory.container.ForgingTableSlot;
import net.xiaoyu233.mitemod.miteite.inventory.container.ForgingTableSlots;
import net.xiaoyu233.mitemod.miteite.item.MITEITEItemRegistryInit;

public final class EFAForgingTableSlotsLogic {

    public static boolean matchesRequired(ForgingTableSlots slots, ItemStack required, ItemStack current, boolean ignoreStackSize, boolean ignoreQuality, boolean ignoreDamageButNotSubtype, boolean ignoreNBT) {
        if (slots.getTileEntity() instanceof EFAForgingTable table && table.efa$getForgingMode() != EFAForgingTable.MODE_FORGING && required.getItem() instanceof ItemForgingTemplate) {
            return current.getItem() == required.getItem();
        }

        return ItemStack.areItemStacksEqual(required, current, ignoreStackSize, ignoreQuality, ignoreDamageButNotSubtype, ignoreNBT);
    }

    public static ItemStack findTemplate(ForgingTableSlots slots) {
        Slot slot = findTemplateSlot(slots);
        return slot == null ? null : copyTemplate(slot);
    }

    public static ItemStack getTemplate(ForgingTableSlots slots) {
        Slot slot = findTemplateSlot(slots);
        if (slot == null) {
            return null;
        }

        ItemStack template = copyTemplate(slot);
        consumeItem(slot);
        return template;
    }

    public static boolean consumeUniversalEnhanceStone(ForgingTableSlots slots) {
        for (ForgingTableSlot slot : slots.getForgingSlots()) {
            if (slot.getType() != ForgingSlot.MATERIAL) {
                continue;
            }
            ItemStack current = slot.getStack();
            if (current != null && current.getItem() == MITEITEItemRegistryInit.UNIVERSAL_ENHANCE_STONE) {
                consumeItem(slot);
                return true;
            }
        }

        return false;
    }

    public static boolean hasDefusableModifiers(ItemStack toolItem) {
        if (toolItem == null || toolItem.stackTagCompound == null) {
            return false;
        }

        NBTTagCompound modifiers = toolItem.stackTagCompound.getCompoundTag("modifiers");
        return modifiers != null && !modifiers.hasNoTags();
    }

    private static Slot findTemplateSlot(ForgingTableSlots slots) {
        ItemStack toolItem = slots.getToolItem();
        if (toolItem == null) {
            return null;
        }

        for (ForgingTableSlot slot : slots.getForgingSlots()) {
            if (slot.getType() == ForgingSlot.MATERIAL && EFAItemRegistry.isTemplateFor(slot.getStack(), toolItem.getItem().getMaterialForRepairs())) {
                return slot;
            }
        }

        return null;
    }

    private static ItemStack copyTemplate(Slot slot) {
        ItemStack template = slot.getStack().copy();
        template.stackSize = 1;
        return template;
    }

    private static void consumeItem(Slot slot) {
        ItemStack current = slot.getStack();
        if (current.stackSize > 1) {
            current.setStackSize(current.stackSize - 1);
        } else {
            slot.putStack(null);
        }
    }
}
