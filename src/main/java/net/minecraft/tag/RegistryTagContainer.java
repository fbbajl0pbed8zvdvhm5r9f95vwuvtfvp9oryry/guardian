package net.minecraft.tag;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.util.Identifier;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.registry.Registry;

public class RegistryTagContainer<T> extends TagContainer<T> {
    private final Registry<T> registry;

    public RegistryTagContainer(Registry<T> registry, String string, String string2) {
        super(registry::getOrEmpty, string, false, string2);
        this.registry = registry;
    }

    public void toPacket(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeVarInt(this.getEntries().size());

        for (Entry<Identifier, Tag<T>> entry : this.getEntries().entrySet()) {
            packetByteBuf.writeIdentifier(entry.getKey());
            packetByteBuf.writeVarInt(entry.getValue().values().size());

            for (T object : entry.getValue().values()) {
                packetByteBuf.writeVarInt(this.registry.getRawId(object));
            }
        }
    }

    public void fromPacket(PacketByteBuf packetByteBuf) {
        int i = packetByteBuf.readVarInt();

        for (int j = 0; j < i; j++) {
            Identifier identifier = packetByteBuf.readIdentifier();
            int k = packetByteBuf.readVarInt();
            List<T> list = Lists.newArrayList();

            for (int l = 0; l < k; l++) {
                list.add(this.registry.get(packetByteBuf.readVarInt()));
            }

            this.getEntries().put(identifier, Tag.Builder.<T>create().add(list).build(identifier));
        }
    }
}

