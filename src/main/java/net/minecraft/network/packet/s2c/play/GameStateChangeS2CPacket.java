package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class GameStateChangeS2CPacket extends Packet {
    public static final String[] REASON_MESSAGES = new String[]{"tile.bed.notValid", null, null, "gameMode.changed"};
    private int changeType;
    private float value;

    public GameStateChangeS2CPacket() {
    }

    public GameStateChangeS2CPacket(int var1, float var2) {
        this.changeType = var1;
        this.value = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.changeType = var1.readUnsignedByte();
        this.value = var1.readFloat();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.changeType);
        var1.writeFloat(this.value);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onGameStateChange(this);
    }

    @Environment(EnvType.CLIENT)
    public int getChangeType() {
        return this.changeType;
    }

    @Environment(EnvType.CLIENT)
    public float getValue() {
        return this.value;
    }
}

