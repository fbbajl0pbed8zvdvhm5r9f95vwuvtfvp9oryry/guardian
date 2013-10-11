package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.MathHelper;

public class AddExperienceOrbS2CPacket extends Packet {
    private int id;
    private int x;
    private int y;
    private int z;
    private int xp;

    public AddExperienceOrbS2CPacket() {
    }

    public AddExperienceOrbS2CPacket(ExperienceOrbEntity var1) {
        this.id = var1.getNetworkId();
        this.x = MathHelper.floor(var1.x * 32.0);
        this.y = MathHelper.floor(var1.y * 32.0);
        this.z = MathHelper.floor(var1.z * 32.0);
        this.xp = var1.getXp();
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.xp = var1.readShort();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.writeShort(this.xp);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleAddExperienceOrb(this);
    }

    @Override
    public String asString() {
        return String.format("id=%d, value=%d, x=%.2f, y=%.2f, z=%.2f", this.id, this.xp, this.x / 32.0F, this.y / 32.0F, this.z / 32.0F);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public int getX() {
        return this.x;
    }

    @Environment(EnvType.CLIENT)
    public int getY() {
        return this.y;
    }

    @Environment(EnvType.CLIENT)
    public int getZ() {
        return this.z;
    }

    @Environment(EnvType.CLIENT)
    public int getXp() {
        return this.xp;
    }
}

