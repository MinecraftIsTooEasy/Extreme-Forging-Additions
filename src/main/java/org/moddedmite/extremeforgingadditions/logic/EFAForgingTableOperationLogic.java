package org.moddedmite.extremeforgingadditions.logic;

import org.moddedmite.extremeforgingadditions.api.EFAForgingTable;
import org.moddedmite.extremeforgingadditions.item.EFAItemRegistry;
import org.moddedmite.extremeforgingadditions.recipe.EFAForgingRecipe;
import net.minecraft.EntityPlayer;
import net.minecraft.Item;
import net.minecraft.ItemArmor;
import net.minecraft.ItemStack;
import net.minecraft.ItemTool;
import net.minecraft.NBTTagCompound;
import net.minecraft.World;
import net.xiaoyu233.mitemod.miteite.api.ITEMaterial;
import net.xiaoyu233.mitemod.miteite.api.ITEStack;
import net.xiaoyu233.mitemod.miteite.api.IUpgradableItem;
import net.xiaoyu233.mitemod.miteite.item.ArmorModifierTypes;
import net.xiaoyu233.mitemod.miteite.item.ModifierUtils;
import net.xiaoyu233.mitemod.miteite.item.ToolModifierTypes;
import net.xiaoyu233.mitemod.miteite.tileentity.TileEntityForgingTable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class EFAForgingTableOperationLogic {

    private static final String MODIFIER_TAG = "modifiers";

    public static ItemStack completeExtendedForging(TileEntityForgingTable tile, ItemStack toolItem, EFAForgingRecipe recipe, Random random) {
        if (recipe == null) {
            return null;
        }

        if (recipe.mode() == EFAForgingTable.MODE_UPGRADING) {
            addExpForTool(tile, toolItem);
            return null;
        }

        if (recipe.mode() == EFAForgingTable.MODE_DEFUSING) {
            return defuseModifier(toolItem, random);
        }

        if (recipe.mode() == EFAForgingTable.MODE_APPLYING) {
            applyTemplate(tile, toolItem);
        }

        return null;
    }

    private static void addExpForTool(TileEntityForgingTable tile, ItemStack toolItem) {
        if (toolItem.stackTagCompound == null) {
            asITEStack(toolItem).fixNBT();
        }

        int exp = (int) Math.pow(3, ((ITEMaterial) toolItem.getMaterialForRepairs()).getMinHarvestLevel()) * 10;
        EntityPlayer player = getClosestPlayer(tile);
        if (player != null) {
            ((IUpgradableItem) toolItem.getItem()).addExpForTool(toolItem, player, exp);
        }
    }

    private static EntityPlayer getClosestPlayer(TileEntityForgingTable tile) {
        World world = tile.getWorldObj();
        EntityPlayer player = world.getClosestPlayer((double) tile.xCoord + 0.5D, (double) tile.yCoord + 0.5D, (double) tile.zCoord + 0.5D, 16.0D, false);
        if (player != null) {
            return player;
        }

        return world.getClosestPlayer((double) tile.xCoord + 0.5D, (double) tile.yCoord + 0.5D, (double) tile.zCoord + 0.5D, 64.0D, false);
    }

    private static ItemStack defuseModifier(ItemStack toolItem, Random random) {
        if (!EFAForgingTableSlotsLogic.hasDefusableModifiers(toolItem)) {
            return null;
        }

        Item templateItem = EFAItemRegistry.getTemplateFor(toolItem.getItem().getMaterialForRepairs());
        if (templateItem == null) {
            return null;
        }

        ItemStack templateStack = new ItemStack(templateItem);
        ensureModifierTag(templateStack);
        NBTTagCompound templateModifiers = getModifiers(templateStack);
        if (toolItem.getItem() instanceof ItemTool) {
            List<ToolModifierTypes> obtained = new ArrayList<>();
            NBTTagCompound toolModifiers = getModifiers(toolItem);
            for (ToolModifierTypes value : ToolModifierTypes.values()) {
                if (value.canApplyTo(toolItem) && toolModifiers.hasKey(value.nbtName)) {
                    obtained.add(value);
                }
            }

            if (!obtained.isEmpty()) {
                ToolModifierTypes modifier = obtained.get(random.nextInt(obtained.size()));
                templateModifiers.setInteger(modifier.nbtName, 1);
            }
        } else if (toolItem.getItem() instanceof ItemArmor) {
            List<ArmorModifierTypes> obtained = new ArrayList<>();
            NBTTagCompound armorModifiers = getModifiers(toolItem);
            for (ArmorModifierTypes value : ArmorModifierTypes.values()) {
                if (value.canApplyTo(toolItem) && armorModifiers.hasKey(value.nbtName)) {
                    obtained.add(value);
                }
            }

            if (!obtained.isEmpty()) {
                ArmorModifierTypes modifier = obtained.get(random.nextInt(obtained.size()));
                templateModifiers.setInteger(modifier.nbtName, 1);
            }
        }

        return templateStack;
    }

    private static void applyTemplate(TileEntityForgingTable tile, ItemStack toolItem) {
        // ITE consumes the recipe materials after applying success effects.
        ItemStack template = EFAForgingTableSlotsLogic.findTemplate(tile.getSlots());
        if (template == null) {
            return;
        }

        ensureModifierTag(toolItem);
        ensureModifierTag(template);
        NBTTagCompound toolModifiers = getModifiers(toolItem);
        NBTTagCompound templateModifiers = getModifiers(template);

        if (toolItem.getItem() instanceof ItemTool) {
            List<ToolModifierTypes> templateTypes = getToolTemplateModifiers(toolItem, templateModifiers);
            List<ToolModifierTypes> allTypes = ModifierUtils.getAllCanBeAppliedToolModifiers(toolItem);
            int cap = Math.min(ToolModifierTypes.values().length, 4 + asITEStack(toolItem).getForgingGrade() / 5);
            if (countOwnedToolModifiers(toolModifiers, allTypes) + templateTypes.size() <= cap) {
                for (ToolModifierTypes type : templateTypes) {
                    toolModifiers.setInteger(type.nbtName, Math.max(1, templateModifiers.getInteger(type.nbtName)));
                }
            }
        } else if (toolItem.getItem() instanceof ItemArmor) {
            List<ArmorModifierTypes> templateTypes = getArmorTemplateModifiers(toolItem, templateModifiers);
            List<ArmorModifierTypes> allTypes = ModifierUtils.getAllCanBeAppliedArmorModifiers(toolItem);
            int cap = Math.min(ArmorModifierTypes.values().length, 4 + asITEStack(toolItem).getForgingGrade() / 5);
            if (countOwnedArmorModifiers(toolModifiers, allTypes) + templateTypes.size() <= cap) {
                for (ArmorModifierTypes type : templateTypes) {
                    toolModifiers.setInteger(type.nbtName, Math.max(1, templateModifiers.getInteger(type.nbtName)));
                }
            }
        }
    }

    private static NBTTagCompound getModifiers(ItemStack stack) {
        ensureModifierTag(stack);
        return stack.stackTagCompound.getCompoundTag(MODIFIER_TAG);
    }

    private static void ensureModifierTag(ItemStack stack) {
        if (stack.stackTagCompound == null) {
            stack.stackTagCompound = new NBTTagCompound();
        }

        if (!stack.stackTagCompound.hasKey(MODIFIER_TAG)) {
            stack.stackTagCompound.setCompoundTag(MODIFIER_TAG, new NBTTagCompound());
        }
    }

    private static List<ToolModifierTypes> getToolTemplateModifiers(ItemStack toolItem, NBTTagCompound templateModifiers) {
        List<ToolModifierTypes> result = new ArrayList<>();
        for (ToolModifierTypes type : ModifierUtils.getAllCanBeAppliedToolModifiers(toolItem)) {
            if (templateModifiers.hasKey(type.nbtName)) {
                result.add(type);
            }
        }

        return result;
    }

    private static List<ArmorModifierTypes> getArmorTemplateModifiers(ItemStack toolItem, NBTTagCompound templateModifiers) {
        List<ArmorModifierTypes> result = new ArrayList<>();
        for (ArmorModifierTypes type : ModifierUtils.getAllCanBeAppliedArmorModifiers(toolItem)) {
            if (templateModifiers.hasKey(type.nbtName)) {
                result.add(type);
            }
        }

        return result;
    }

    private static int countOwnedToolModifiers(NBTTagCompound modifiers, List<ToolModifierTypes> allTypes) {
        int count = 0;
        for (ToolModifierTypes type : allTypes) {
            if (modifiers.hasKey(type.nbtName)) {
                count++;
            }
        }

        return count;
    }

    private static int countOwnedArmorModifiers(NBTTagCompound modifiers, List<ArmorModifierTypes> allTypes) {
        int count = 0;
        for (ArmorModifierTypes type : allTypes) {
            if (modifiers.hasKey(type.nbtName)) {
                count++;
            }
        }

        return count;
    }

    private static ITEStack asITEStack(ItemStack stack) {
        return (ITEStack) (Object) stack;
    }
}
