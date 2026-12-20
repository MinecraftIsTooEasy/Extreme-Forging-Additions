package org.moddedmite.extremeforgingadditions.mixin;

import org.moddedmite.extremeforgingadditions.api.EFAForgingTableContainer;
import org.moddedmite.extremeforgingadditions.logic.EFAForgingTableContainerLogic;
import org.moddedmite.extremeforgingadditions.mixin.accessor.ContainerForgingTableAccessor;
import net.xiaoyu233.mitemod.miteite.inventory.container.ContainerForgingTable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ContainerForgingTable.class)
public class ContainerForgingTableMixin implements EFAForgingTableContainer {

    @Override
    public void efa$switchMode() {
        EFAForgingTableContainerLogic.switchMode(((ContainerForgingTableAccessor) this).efa$getTileEntity());
    }
}
