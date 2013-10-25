package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class OpenScreenS2CPacket extends Packet {
    private int id;
    private int field_8605;
    private String name;
    private int slots;
    private boolean field_8608;
    private int entityId;

    public OpenScreenS2CPacket() {
    }

    public OpenScreenS2CPacket(int var1, int var2, String var3, int var4, boolean var5) {
        this.id = var1;
        this.field_8605 = var2;
        this.name = var3;
        this.slots = var4;
        this.field_8608 = var5;
    }

    public OpenScreenS2CPacket(int var1, int var2, String var3, int var4, boolean var5, int var6) {
        this(var1, var2, var3, var4, var5);
        this.entityId = var6;
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onOpenScreen(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readUnsignedByte();
        this.field_8605 = var1.readUnsignedByte();
        this.name = var1.readString(32);
        this.slots = var1.readUnsignedByte();
        this.field_8608 = var1.readBoolean();
        if (this.field_8605 == 11) {
            this.entityId = var1.readInt();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.id);
        var1.writeByte(this.field_8605);
        var1.method_7423(this.name);
        var1.writeByte(this.slots);
        var1.writeBoolean(this.field_8608);
        if (this.field_8605 == 11) {
            var1.writeInt(this.entityId);
        }
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public int method_7716() {
        return this.field_8605;
    }

    @Environment(EnvType.CLIENT)
    public String getName() {
        return this.name;
    }

    @Environment(EnvType.CLIENT)
    public int getSlotCount() {
        return this.slots;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasSlots() {
        return this.field_8608;
    }

    @Environment(EnvType.CLIENT)
    public int getEntityId() {
        return this.entityId;
    }
}

