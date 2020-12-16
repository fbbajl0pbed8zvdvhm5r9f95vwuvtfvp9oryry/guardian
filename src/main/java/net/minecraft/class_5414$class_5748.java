package net.minecraft;

import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

public class class_5414$class_5748 {
    private final Map<Identifier, IntList> field_28304;

    private class_5414$class_5748(Map<Identifier, IntList> map) {
        this.field_28304 = map;
    }

    public void method_33159(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeVarInt(this.field_28304.size());

        for (Entry<Identifier, IntList> entry : this.field_28304.entrySet()) {
            packetByteBuf.writeIdentifier(entry.getKey());
            packetByteBuf.writeVarInt(entry.getValue().size());
            entry.getValue().forEach(packetByteBuf::writeVarInt);
        }
    }

    public static class_5414$class_5748 method_33160(PacketByteBuf packetByteBuf) {
        Map<Identifier, IntList> map = Maps.newHashMap();
        int i = packetByteBuf.readVarInt();

        for (int j = 0; j < i; j++) {
            Identifier identifier = packetByteBuf.readIdentifier();
            int k = packetByteBuf.readVarInt();
            IntList intList = new IntArrayList(k);

            for (int l = 0; l < k; l++) {
                intList.add(packetByteBuf.readVarInt());
            }

            map.put(identifier, intList);
        }

        return new class_5414$class_5748(map);
    }
}

