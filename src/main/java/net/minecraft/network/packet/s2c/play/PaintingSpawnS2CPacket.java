package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.decoration.painting.Painting;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class PaintingSpawnS2CPacket extends Packet {
    private int id;
    private int field_8554;
    private int field_8555;
    private int field_8556;
    private int field_8557;
    private String name;

    public PaintingSpawnS2CPacket() {
    }

    public PaintingSpawnS2CPacket(PaintingEntity var1) {
        this.id = var1.getEntityId();
        this.field_8554 = var1.field_5329;
        this.field_8555 = var1.field_5330;
        this.field_8556 = var1.field_5331;
        this.field_8557 = var1.field_5328;
        this.name = var1.field_3380.motive;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.name = var1.readString(Painting.MAX_MOTIVE_LENGTH);
        this.field_8554 = var1.readInt();
        this.field_8555 = var1.readInt();
        this.field_8556 = var1.readInt();
        this.field_8557 = var1.readInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.method_7423(this.name);
        var1.writeInt(this.field_8554);
        var1.writeInt(this.field_8555);
        var1.writeInt(this.field_8556);
        var1.writeInt(this.field_8557);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onPaintingSpawn(this);
    }

    @Override
    public String dataToString() {
        return String.format("id=%d, type=%s, x=%d, y=%d, z=%d", this.id, this.name, this.field_8554, this.field_8555, this.field_8556);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public int method_7655() {
        return this.field_8554;
    }

    @Environment(EnvType.CLIENT)
    public int method_7656() {
        return this.field_8555;
    }

    @Environment(EnvType.CLIENT)
    public int method_7657() {
        return this.field_8556;
    }

    @Environment(EnvType.CLIENT)
    public int method_7658() {
        return this.field_8557;
    }

    @Environment(EnvType.CLIENT)
    public String getName() {
        return this.name;
    }
}

