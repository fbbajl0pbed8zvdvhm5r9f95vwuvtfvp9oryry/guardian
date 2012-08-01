package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class PlaySoundS2CPacket extends Packet {
    private String sound;
    private int fixedX;
    private int fixedY = Integer.MAX_VALUE;
    private int fixedZ;
    private float volume;
    private int pitch;

    public PlaySoundS2CPacket() {
    }

    public PlaySoundS2CPacket(String var1, double var2, double var4, double var6, float var8, float var9) {
        this.sound = var1;
        this.fixedX = (int)(var2 * 8.0);
        this.fixedY = (int)(var4 * 8.0);
        this.fixedZ = (int)(var6 * 8.0);
        this.volume = var8;
        this.pitch = (int)(var9 * 63.0F);
        if (this.pitch < 0) {
            this.pitch = 0;
        }

        if (this.pitch > 255) {
            this.pitch = 255;
        }
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.sound = getString(var1, 32);
        this.fixedX = var1.readInt();
        this.fixedY = var1.readInt();
        this.fixedZ = var1.readInt();
        this.volume = var1.readFloat();
        this.pitch = var1.readUnsignedByte();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        putString(this.sound, var1);
        var1.writeInt(this.fixedX);
        var1.writeInt(this.fixedY);
        var1.writeInt(this.fixedZ);
        var1.writeFloat(this.volume);
        var1.writeByte(this.pitch);
    }

    @Environment(EnvType.CLIENT)
    public String getSound() {
        return this.sound;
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

    @Override
    public void apply(PacketListener var1) {
        var1.onPlaySound(this);
    }

    @Override
    public int getSize() {
        return 24;
    }
}

