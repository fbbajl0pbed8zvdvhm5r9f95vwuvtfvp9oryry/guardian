package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.lang3.Validate;

public class PlaySoundIdS2CPacket implements Packet {
    private String name;
    private int fixedX;
    private int fixedY = Integer.MAX_VALUE;
    private int fixedZ;
    private float volume;
    private int pitch;

    public PlaySoundIdS2CPacket() {
    }

    public PlaySoundIdS2CPacket(String var1, double var2, double var4, double var6, float var8, float var9) {
        Validate.notNull(var1, "name");
        this.name = var1;
        this.fixedX = (int)(var2 * 8.0);
        this.fixedY = (int)(var4 * 8.0);
        this.fixedZ = (int)(var6 * 8.0);
        this.volume = var8;
        this.pitch = (int)(var9 * 63.0F);
        var9 = MathHelper.clamp(var9, 0.0F, 255.0F);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.name = var1.readString(256);
        this.fixedX = var1.readInt();
        this.fixedY = var1.readInt();
        this.fixedZ = var1.readInt();
        this.volume = var1.readFloat();
        this.pitch = var1.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.name);
        var1.writeInt(this.fixedX);
        var1.writeInt(this.fixedY);
        var1.writeInt(this.fixedZ);
        var1.writeFloat(this.volume);
        var1.writeByte(this.pitch);
    }

    @Environment(EnvType.CLIENT)
    public String getSound() {
        return this.name;
    }

    @Environment(EnvType.CLIENT)
    public double getX() {
        return this.fixedX / 8.0F;
    }

    @Environment(EnvType.CLIENT)
    public double getY() {
        return this.fixedY / 8.0F;
    }

    @Environment(EnvType.CLIENT)
    public double getZ() {
        return this.fixedZ / 8.0F;
    }

    @Environment(EnvType.CLIENT)
    public float getVolume() {
        return this.volume;
    }

    @Environment(EnvType.CLIENT)
    public float getPitch() {
        return this.pitch / 63.0F;
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onPlaySound(this);
    }
}

