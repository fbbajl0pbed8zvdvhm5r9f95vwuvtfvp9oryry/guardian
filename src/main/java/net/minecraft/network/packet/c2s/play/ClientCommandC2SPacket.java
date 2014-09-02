package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2590;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class ClientCommandC2SPacket implements Packet {
    private int entityId;
    private class_2590 field_11715;
    private int mountJumpHeight;

    public ClientCommandC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ClientCommandC2SPacket(Entity var1, class_2590 var2) {
        this(var1, var2, 0);
    }

    @Environment(EnvType.CLIENT)
    public ClientCommandC2SPacket(Entity var1, class_2590 var2, int var3) {
        this.entityId = var1.getEntityId();
        this.field_11715 = var2;
        this.mountJumpHeight = var3;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.entityId = var1.readVarInt();
        this.field_11715 = (class_2590)var1.readEnumConstant(class_2590.class);
        this.mountJumpHeight = var1.readVarInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.entityId);
        var1.writeEnum(this.field_11715);
        var1.writeVarInt(this.mountJumpHeight);
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onClientCommand(this);
    }

    public class_2590 method_8020() {
        return this.field_11715;
    }

    public int getMountJumpHeight() {
        return this.mountJumpHeight;
    }
}

