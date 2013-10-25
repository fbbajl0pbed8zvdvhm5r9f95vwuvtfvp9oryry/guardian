package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class ClientCommandC2SPacket extends Packet {
    private int entityId;
    private int field_8817;
    private int mountJumpHeight;

    public ClientCommandC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ClientCommandC2SPacket(Entity var1, int var2) {
        this(var1, var2, 0);
    }

    @Environment(EnvType.CLIENT)
    public ClientCommandC2SPacket(Entity var1, int var2, int var3) {
        this.entityId = var1.getEntityId();
        this.field_8817 = var2;
        this.mountJumpHeight = var3;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.entityId = var1.readInt();
        this.field_8817 = var1.readByte();
        this.mountJumpHeight = var1.readInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.entityId);
        var1.writeByte(this.field_8817);
        var1.writeInt(this.mountJumpHeight);
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onClientCommand(this);
    }

    public int method_8020() {
        return this.field_8817;
    }

    public int getMountJumpHeight() {
        return this.mountJumpHeight;
    }
}

