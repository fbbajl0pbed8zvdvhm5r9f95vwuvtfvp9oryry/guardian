package net.minecraft.tag;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.IdRegistry;

public class SerializableTagCollection<T> extends TagCollection<T> {
    private final IdRegistry<Identifier, T> registry;

    public SerializableTagCollection(IdRegistry<Identifier, T> idRegistry, String string) {
        super(idRegistry::get, string, false);
        this.registry = idRegistry;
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

            this.getAll().put(identifier, new Tag<>(identifier, list, false));
        }
    }
}

