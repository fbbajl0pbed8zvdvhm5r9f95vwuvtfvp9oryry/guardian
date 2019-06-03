package net.minecraft.tag;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class SerializableTagCollection<T> extends TagCollection<T> {
    private final Registry<T> registry;

    public SerializableTagCollection(Registry<T> registry, String string, String string2) {
        super(registry::m_45772998, string, false, string2);
        this.registry = registry;
    }

    public void serialize(PacketByteBuf packetByteBuf) {
        Map<Identifier, Tag<T>> map = this.getAll();
        packetByteBuf.writeVarInt(map.size());

        for (Entry<Identifier, Tag<T>> entry : map.entrySet()) {
            packetByteBuf.writeIdentifier(entry.getKey());
            packetByteBuf.writeVarInt(entry.getValue().values().size());

            for (T object : entry.getValue().values()) {
                packetByteBuf.writeVarInt(this.registry.getId(object));
            }
        }
    }

    public void deserialize(PacketByteBuf packetByteBuf) {
        Map<Identifier, Tag<T>> map = Maps.newHashMap();
        int i = packetByteBuf.readVarInt();

        for (int j = 0; j < i; j++) {
            Identifier identifier = packetByteBuf.readIdentifier();
            int k = packetByteBuf.readVarInt();
            Tag.Builder<T> builder = Tag.Builder.create();

            for (int l = 0; l < k; l++) {
                builder.add(this.registry.get(packetByteBuf.readVarInt()));
            }

            map.put(identifier, builder.build(identifier));
        }

        this.m_79337830(map);
    }
}

