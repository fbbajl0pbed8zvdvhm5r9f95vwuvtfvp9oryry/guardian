package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class PlayerSpawnPositionS2CPacket extends Packet {
    private int field_8738;
    private int field_8739;
    private int field_8740;

    public PlayerSpawnPositionS2CPacket() {
    }

    public PlayerSpawnPositionS2CPacket(int var1, int var2, int var3) {
        this.field_8738 = var1;
        this.field_8739 = var2;
        this.field_8740 = var3;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.field_8738 = var1.readInt();
        this.field_8739 = var1.readInt();
        this.field_8740 = var1.readInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.field_8738);
        var1.writeInt(this.field_8739);
        var1.writeInt(this.field_8740);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onPlayerSpawnPosition(this);
    }

    @Override
    public boolean method_7533() {
        return false;
    }

    @Override
    public String dataToString() {
        return String.format("x=%d, y=%d, z=%d", this.field_8738, this.field_8739, this.field_8740);
    }

    @Environment(EnvType.CLIENT)
    public int method_7899() {
        return this.field_8738;
    }

    @Environment(EnvType.CLIENT)
    public int method_7900() {
        return this.field_8739;
    }

    @Environment(EnvType.CLIENT)
    public int method_7901() {
        return this.field_8740;
    }
}

