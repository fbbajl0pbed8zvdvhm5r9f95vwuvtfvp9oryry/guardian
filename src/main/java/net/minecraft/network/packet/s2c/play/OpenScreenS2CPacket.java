package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.text.Text;
import net.minecraft.util.PacketByteBuf;

public class OpenScreenS2CPacket implements Packet {
    private int id;
    private String name;
    private Text text;
    private int slots;
    private int entityId;

    public OpenScreenS2CPacket() {
    }

    public OpenScreenS2CPacket(int var1, String var2, Text var3) {
        this(var1, var2, var3, 0);
    }

    public OpenScreenS2CPacket(int var1, String var2, Text var3, int var4) {
        this.id = var1;
        this.name = var2;
        this.text = var3;
        this.slots = var4;
    }

    public OpenScreenS2CPacket(int var1, String var2, Text var3, int var4, int var5) {
        this(var1, var2, var3, var4);
        this.entityId = var5;
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onOpenScreen(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readUnsignedByte();
        this.name = var1.readString(32);
        this.text = var1.readText();
        this.slots = var1.readUnsignedByte();
        if (this.name.equals("EntityHorse")) {
            this.entityId = var1.readInt();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.id);
        var1.writeString(this.name);
        var1.writeText(this.text);
        var1.writeByte(this.slots);
        if (this.name.equals("EntityHorse")) {
            var1.writeInt(this.entityId);
        }
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public String getName() {
        return this.name;
    }

    @Environment(EnvType.CLIENT)
    public Text getText() {
        return this.text;
    }

    @Environment(EnvType.CLIENT)
    public int getSlotCount() {
        return this.slots;
    }

    @Environment(EnvType.CLIENT)
    public int getEntityId() {
        return this.entityId;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasSlots() {
        return this.slots > 0;
    }
}

