package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.network.PacketHandler;

public class EntityAttributesPacket extends Packet {
    private int id;
    private final Map entries = new HashMap();

    public EntityAttributesPacket() {
    }

    public EntityAttributesPacket(int var1, Collection var2) {
        this.id = var1;

        for (EntityAttributeInstance var4 : var2) {
            this.entries.put(var4.getAttribute().getName(), var4.get());
        }
    }

    @Override
    public void read(DataInput var1) {
        this.id = var1.readInt();
        int var2 = var1.readInt();

        for (int var3 = 0; var3 < var2; var3++) {
            this.entries.put(readString(var1, 64), var1.readDouble());
        }
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeInt(this.id);
        var1.writeInt(this.entries.size());

        for (Entry var3 : this.entries.entrySet()) {
            writeString((String)var3.getKey(), var1);
            var1.writeDouble((Double)var3.getValue());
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
    public Map getEntries() {
        return this.entries;
    }
}

