package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2062;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.world.World;

public class PlayerInteractEntityC2SPacket extends Packet {
    private int entityId;
    private class_2062 field_8789;

    public PlayerInteractEntityC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerInteractEntityC2SPacket(Entity var1, class_2062 var2) {
        this.entityId = var1.getEntityId();
        this.field_8789 = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.entityId = var1.readInt();
        this.field_8789 = class_2062.method_7985()[var1.readByte() % class_2062.method_7985().length];
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.entityId);
        var1.writeByte(class_2062.method_7986(this.field_8789));
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onPlayerInteractEntity(this);
    }

    public Entity getEntity(World var1) {
        return var1.getEntityById(this.entityId);
    }

    public class_2062 method_7984() {
        return this.field_8789;
    }
}

