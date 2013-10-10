package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import org.apache.commons.lang3.Validate;

public class SoundEventS2CPacket extends Packet {
    private String name;
    private int x;
    private int y = Integer.MAX_VALUE;
    private int z;
    private float volume;
    private int pitch;
    private SoundCategory category;

    public SoundEventS2CPacket() {
    }

    public SoundEventS2CPacket(String var1, double var2, double var4, double var6, float var8, float var9, SoundCategory var10) {
        Validate.notNull(var1, "name");
        Validate.notNull(var10, "category");
        this.name = var1;
        this.x = (int)(var2 * 8.0);
        this.y = (int)(var4 * 8.0);
        this.z = (int)(var6 * 8.0);
        this.volume = var8;
        this.pitch = (int)(var9 * 63.0F);
        this.category = var10;
        if (this.pitch < 0) {
            this.pitch = 0;
        }

        if (this.pitch > 255) {
            this.pitch = 255;
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.name = var1.readString(256);
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.volume = var1.readFloat();
        this.pitch = var1.readUnsignedByte();
        this.category = SoundCategory.byId(var1.readUnsignedByte());
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.name);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.writeFloat(this.volume);
        var1.writeByte(this.pitch);
        var1.writeByte(this.category.getId());
    }

    @Environment(EnvType.CLIENT)
    public String getSound() {
        return this.name;
    }

    @Environment(EnvType.CLIENT)
    public double getX() {
        return this.x / 8.0F;
    }

    @Environment(EnvType.CLIENT)
    public double getY() {
        return this.y / 8.0F;
    }

    @Environment(EnvType.CLIENT)
    public double getZ() {
        return this.z / 8.0F;
    }

    @Environment(EnvType.CLIENT)
    public float getVolume() {
        return this.volume;
    }

    @Environment(EnvType.CLIENT)
    public float getPitch() {
        return this.pitch / 63.0F;
    }

    @Environment(EnvType.CLIENT)
    public SoundCategory getCategory() {
        return this.category;
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleSoundEvent(this);
    }
}

