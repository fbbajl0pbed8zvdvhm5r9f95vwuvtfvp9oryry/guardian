package net.minecraft.network.packet.s2c.play;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.class_1692;
import net.minecraft.entity.attribute.AttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class EntityAttributesS2CPacket extends Packet {
    private int entityId;
    private final List entries = new ArrayList();

    public EntityAttributesS2CPacket() {
    }

    public EntityAttributesS2CPacket(int var1, Collection var2) {
        this.entityId = var1;

        for (EntityAttributeInstance var4 : var2) {
            this.entries.add(new class_1692(this, var4.getAttribute().getId(), var4.getBaseValue(), var4.getModifiers()));
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.entityId = var1.readInt();
        int var2 = var1.readInt();

        for (int var3 = 0; var3 < var2; var3++) {
            String var4 = var1.readString(64);
            double var5 = var1.readDouble();
            ArrayList var7 = new ArrayList();
            short var8 = var1.readShort();

            for (int var9 = 0; var9 < var8; var9++) {
                UUID var10 = new UUID(var1.readLong(), var1.readLong());
                var7.add(new AttributeModifier(var10, "Unknown synced attribute modifier", var1.readDouble(), var1.readByte()));
            }

            this.entries.add(new class_1692(this, var4, var5, var7));
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.entityId);
        var1.writeInt(this.entries.size());

        for (class_1692 var3 : this.entries) {
            var1.method_7423(var3.method_6058());
            var1.writeDouble(var3.method_6059());
            var1.writeShort(var3.method_6060().size());

            for (AttributeModifier var5 : var3.method_6060()) {
                var1.writeLong(var5.getId().getMostSignificantBits());
                var1.writeLong(var5.getId().getLeastSignificantBits());
                var1.writeDouble(var5.getAmount());
                var1.writeByte(var5.getOperation());
            }
        }
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onEntityAttributes(this);
    }

    @Environment(EnvType.CLIENT)
    public int getEntityId() {
        return this.entityId;
    }

    @Environment(EnvType.CLIENT)
    public List getEntries() {
        return this.entries;
    }
}

