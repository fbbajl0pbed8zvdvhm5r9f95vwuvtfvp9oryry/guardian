package net.minecraft.network.packet.s2c.play;

import java.io.DataInput;
import java.io.DataOutput;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class EntityAttributesS2CPacket extends Packet {
    private int entityId;
    private final Map field_6720 = new HashMap();

    public EntityAttributesS2CPacket() {
    }

    public EntityAttributesS2CPacket(int var1, Collection var2) {
        this.entityId = var1;

        for (EntityAttributeInstance var4 : var2) {
            this.field_6720.put(var4.getAttribute().getId(), var4.getValue());
        }
    }

    @Override
    public void read(DataInput var1) {
        this.entityId = var1.readInt();
        int var2 = var1.readInt();

        for (int var3 = 0; var3 < var2; var3++) {
            this.field_6720.put(readString(var1, 64), var1.readDouble());
        }
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeInt(this.entityId);
        var1.writeInt(this.field_6720.size());

        for (Entry var3 : this.field_6720.entrySet()) {
            writeString((String)var3.getKey(), var1);
            var1.writeDouble((Double)var3.getValue());
        }
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onEntityAttributes(this);
    }

    @Override
    public int getSize() {
        return 8 + this.field_6720.size() * 24;
    }

    @Environment(EnvType.CLIENT)
    public int getEntityId() {
        return this.entityId;
    }

    @Environment(EnvType.CLIENT)
    public Map method_6057() {
        return this.field_6720;
    }
}

