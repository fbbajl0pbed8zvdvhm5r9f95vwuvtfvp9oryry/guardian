package net.minecraft.tag;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public class SerializableTagCollection<T> extends TagCollection<T> {
    private final Registry<T> registry;

    public SerializableTagCollection(Registry<T> registry, String string, String string2) {
        super(registry::containsKey, registry::getOrDefault, string, false, string2);
        this.registry = registry;
    }

    public void serialize(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeVarInt(this.getAll().size());

        for (Entry<Identifier, Tag<T>> entry : this.getAll().entrySet()) {
            packetByteBuf.writeIdentifier(entry.getKey());
            packetByteBuf.writeVarInt(entry.getValue().values().size());

            for (T object : entry.getValue().values()) {
                packetByteBuf.writeVarInt(this.registry.getId(object));
            }
        }
    }

    public void deserialize(PacketByteBuf packetByteBuf) {
        int i = packetByteBuf.readVarInt();

        for (int j = 0; j < i; j++) {
            Identifier identifier = packetByteBuf.readIdentifier();
            int k = packetByteBuf.readVarInt();
            List<T> list = Lists.newArrayList();

            for (int l = 0; l < k; l++) {
                list.add(this.registry.get(packetByteBuf.readVarInt()));
            }

            this.getAll().put(identifier, Tag.Builder.<T>create().add(list).build(identifier));
        }
    }
}

