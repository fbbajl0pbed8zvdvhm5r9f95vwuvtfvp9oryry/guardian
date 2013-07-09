package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.network.PacketHandler;

public class EntityAttributesPacket extends Packet {
    private int id;
    private final List entries = new ArrayList();

    public EntityAttributesPacket() {
    }

    public EntityAttributesPacket(int var1, Collection var2) {
        this.id = var1;

        for (EntityAttributeInstance var4 : var2) {
            this.entries.add(new EntityAttributesPacket__Entry(this, var4.getAttribute().getName(), var4.getBase(), var4.getModifiers()));
        }
    }

    @Override
    public void read(DataInput var1) {
        this.id = var1.readInt();
        int var2 = var1.readInt();

        for (int var3 = 0; var3 < var2; var3++) {
            String var4 = readString(var1, 64);
            double var5 = var1.readDouble();
            ArrayList var7 = new ArrayList();
            short var8 = var1.readShort();

            for (int var9 = 0; var9 < var8; var9++) {
                UUID var10 = new UUID(var1.readLong(), var1.readLong());
                var7.add(new AttributeModifier(var10, "Unknown synced attribute modifier", var1.readDouble(), var1.readByte()));
            }

            this.entries.add(new EntityAttributesPacket__Entry(this, var4, var5, var7));
        }
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeInt(this.id);
        var1.writeInt(this.entries.size());

        for (EntityAttributesPacket__Entry var3 : this.entries) {
            writeString(var3.getId(), var1);
            var1.writeDouble(var3.getBaseValue());
            var1.writeShort(var3.getModifiers().size());

            for (AttributeModifier var5 : var3.getModifiers()) {
                var1.writeLong(var5.getId().getMostSignificantBits());
                var1.writeLong(var5.getId().getLeastSignificantBits());
                var1.writeDouble(var5.get());
                var1.writeByte(var5.getOperation());
            }
        }
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleEntityAttributes(this);
    }

    @Override
    public int getSize() {
        return 8 + this.entries.size() * 24;
    }

    @Environment(EnvType.CLIENT)
    public int getEntityId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public List getEntries() {
        return this.entries;
    }
}

