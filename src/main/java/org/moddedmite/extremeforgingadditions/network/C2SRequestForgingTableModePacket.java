package org.moddedmite.extremeforgingadditions.network;

import org.moddedmite.extremeforgingadditions.logic.EFAForgingTablePacketLogic;
import moddedmite.rustedironcore.network.Packet;
import moddedmite.rustedironcore.network.PacketByteBuf;
import net.minecraft.EntityPlayer;
import net.minecraft.ResourceLocation;
import net.minecraft.ServerPlayer;

public class C2SRequestForgingTableModePacket implements Packet {

    public static final ResourceLocation CHANNEL = new ResourceLocation("efa", "req_mode");

    private final int x;
    private final int y;
    private final int z;

    public C2SRequestForgingTableModePacket(PacketByteBuf buf) {
        this(buf.readInt(), buf.readInt(), buf.readInt());
    }

    public C2SRequestForgingTableModePacket(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public void write(PacketByteBuf buf) {
        buf.writeInt(this.x);
        buf.writeInt(this.y);
        buf.writeInt(this.z);
    }

    @Override
    public void apply(EntityPlayer player) {
        if (player instanceof ServerPlayer serverPlayer) {
            EFAForgingTablePacketLogic.processRequestForgingTableModePacket(serverPlayer, this.x, this.y, this.z);
        }
    }

    @Override
    public ResourceLocation getChannel() {
        return CHANNEL;
    }
}
