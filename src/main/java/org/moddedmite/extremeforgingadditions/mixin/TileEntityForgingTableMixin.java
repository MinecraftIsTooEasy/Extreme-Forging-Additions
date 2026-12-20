package org.moddedmite.extremeforgingadditions.mixin;

import org.moddedmite.extremeforgingadditions.api.EFAForgingTable;
import org.moddedmite.extremeforgingadditions.logic.EFAForgingTableModeLogic;
import net.minecraft.NBTTagCompound;
import net.minecraft.TileEntity;
import net.xiaoyu233.mitemod.miteite.tileentity.TileEntityForgingTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TileEntityForgingTable.class)
public abstract class TileEntityForgingTableMixin extends TileEntity implements EFAForgingTable {

    @Unique
    private int efa$forgingMode = EFAForgingTable.MODE_FORGING;

    @Shadow
    private boolean isForging;

    @Shadow
    public abstract void onInventoryChanged();

    @Override
    public int efa$getForgingMode() {
        return this.efa$forgingMode;
    }

    @Override
    public void efa$setForgingMode(int mode) {
        this.efa$forgingMode = EFAForgingTableModeLogic.normalizeMode(mode);
        if (this.worldObj != null && !this.worldObj.isRemote) {
            EFAForgingTableModeLogic.syncMode(this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.efa$forgingMode);
            this.onInventoryChanged();
        }
    }

    @Override
    public boolean efa$isForging() {
        return this.isForging;
    }

    @Inject(method = "openChest", at = @At("RETURN"))
    private void injectSyncModeWhenOpen(CallbackInfo ci) {
        if (this.worldObj != null && !this.worldObj.isRemote) {
            EFAForgingTableModeLogic.syncModeOnOpen(this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.efa$forgingMode);
        }
    }

    @Inject(method = "readFromNBT", at = @At("RETURN"))
    private void injectReadMode(NBTTagCompound nbt, CallbackInfo ci) {
        this.efa$forgingMode = EFAForgingTableModeLogic.readMode(nbt);
    }

    @Inject(method = "writeToNBT", at = @At("RETURN"))
    private void injectWriteMode(NBTTagCompound nbt, CallbackInfo ci) {
        EFAForgingTableModeLogic.writeMode(nbt, this.efa$forgingMode);
    }
}
