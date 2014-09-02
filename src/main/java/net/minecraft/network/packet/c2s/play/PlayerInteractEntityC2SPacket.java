package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2062;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class PlayerInteractEntityC2SPacket implements Packet {
    private int entityId;
    private class_2062 field_8789;
    private Vec3d hitPosition;

    public PlayerInteractEntityC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerInteractEntityC2SPacket(Entity var1, class_2062 var2) {
        this.entityId = var1.getEntityId();
        this.field_8789 = var2;
    }

    @Environment(EnvType.CLIENT)
    public PlayerInteractEntityC2SPacket(Entity var1, Vec3d var2) {
        this(var1, class_2062.INTERACT_AT);
        this.hitPosition = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.entityId = var1.readVarInt();
        this.field_8789 = (class_2062)var1.readEnumConstant(class_2062.class);
        if (this.field_8789 == class_2062.INTERACT_AT) {
            this.hitPosition = new Vec3d(var1.readFloat(), var1.readFloat(), var1.readFloat());
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.entityId);
        var1.writeEnum(this.field_8789);
        if (this.field_8789 == class_2062.INTERACT_AT) {
            var1.writeFloat((float)this.hitPosition.x);
            var1.writeFloat((float)this.hitPosition.y);
            var1.writeFloat((float)this.hitPosition.z);
        }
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

    public Vec3d getHitPosition() {
        return this.hitPosition;
    }
}

