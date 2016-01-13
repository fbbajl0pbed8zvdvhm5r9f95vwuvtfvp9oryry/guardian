package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.lang3.Validate;

public class CustomSoundEventS2CPacket implements Packet<ClientPlayPacketHandler> {
    private String name;
    private SoundCategory category;
    private int x;
    private int y = Integer.MAX_VALUE;
    private int z;
    private float volume;
    private int pitch;

    public CustomSoundEventS2CPacket() {
    }

    public CustomSoundEventS2CPacket(String string, SoundCategory soundCategory, double d, double e, double f, float g, float h) {
        Validate.notNull(string, "name");
        this.name = string;
        this.category = soundCategory;
        this.x = (int)(d * 8.0);
        this.y = (int)(e * 8.0);
        this.z = (int)(f * 8.0);
        this.volume = g;
        this.pitch = (int)(h * 63.0F);
        h = MathHelper.clamp(h, 0.0F, 255.0F);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.name = packetByteBuf.readString(256);
        this.category = packetByteBuf.readEnum(SoundCategory.class);
        this.x = packetByteBuf.readInt();
        this.y = packetByteBuf.readInt();
        this.z = packetByteBuf.readInt();
        this.volume = packetByteBuf.readFloat();
        this.pitch = packetByteBuf.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeString(this.name);
        packetByteBuf.writeEnum(this.category);
        packetByteBuf.writeInt(this.x);
        packetByteBuf.writeInt(this.y);
        packetByteBuf.writeInt(this.z);
        packetByteBuf.writeFloat(this.volume);
        packetByteBuf.writeByte(this.pitch);
    }

    @Environment(EnvType.CLIENT)
    public String getSound() {
        return this.name;
    }

    @Environment(EnvType.CLIENT)
    public SoundCategory getCategory() {
        return this.category;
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

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleCustomSoundEvent(this);
    }
}

