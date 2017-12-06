package net.minecraft.tag;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.registry.IdRegistry;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TagCollection<T> {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new Gson();
    private static final int EXTENSION_LENGTH = ".json".length();
    private final Map<Identifier, Tag<T>> tags = Maps.newHashMap();
    private final IdRegistry<Identifier, T> getter;
    private final String dir;

    public TagCollection(IdRegistry<Identifier, T> idRegistry, String string) {
        this.getter = idRegistry;
        this.dir = string;
    }

    public void add(Tag<T> tag) {
        if (this.tags.containsKey(tag.getId())) {
            throw new IllegalArgumentException("Duplicate tag '" + tag.getId() + "'");
        }

        this.tags.put(tag.getId(), tag);
    }

    @Nullable
    public Tag<T> get(Identifier identifier) {
        return this.tags.get(identifier);
    }

    public Tag<T> getOrEmpty(Identifier identifier) {
        Tag<T> tag = this.tags.get(identifier);
        return tag == null ? new Tag<>(identifier, Collections.emptyList()) : tag;
    }

    public Collection<Identifier> getKeys() {
        return this.tags.keySet();
    }

    @Environment(EnvType.CLIENT)
    public Collection<Identifier> getMatching(T object) {
        List<Identifier> list = Lists.newArrayList();

        for (Entry<Identifier, Tag<T>> entry : this.tags.entrySet()) {
            if (entry.getValue().contains(object)) {
                list.add(entry.getKey());
            }
        }

        return list;
    }

    public void clear() {
        this.tags.clear();
    }

    public void load(ResourceManager resourceManager) {
        for (Identifier identifier : resourceManager.listResources(this.dir, stringx -> stringx.endsWith(".json"))) {
            String string = identifier.getPath();
            Identifier identifier2 = new Identifier(identifier.getNamespace(), string.substring(this.dir.length() + 1, string.length() - EXTENSION_LENGTH));

            try (Resource resource = resourceManager.getResource(identifier)) {
                JsonObject jsonObject = JsonUtils.fromJson(GSON, IOUtils.toString(resource.asStream(), StandardCharsets.UTF_8), JsonObject.class);
                if (jsonObject == null) {
                    LOGGER.error("Couldn't load tag list " + identifier2 + " from " + identifier + " as it's empty or null");
                } else {
                    this.add(Tag.m_56493639(this.getter, identifier2, jsonObject));
                }
            } catch (IOException iOException) {
                LOGGER.error("Couldn't read tag list " + identifier2 + " from " + identifier, iOException);
            }
        }
    }

    public void m_76686831(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeVarInt(this.tags.size());

        for (Entry<Identifier, Tag<T>> entry : this.tags.entrySet()) {
            packetByteBuf.writeIdentifier(entry.getKey());
            packetByteBuf.writeVarInt(entry.getValue().values().size());

            for (T object : entry.getValue().values()) {
                packetByteBuf.writeVarInt(this.getter.getId(object));
            }
        }
    }

    public void m_41042709(PacketByteBuf packetByteBuf) {
        int i = packetByteBuf.readVarInt();

        for (int j = 0; j < i; j++) {
            Identifier identifier = packetByteBuf.readIdentifier();
            int k = packetByteBuf.readVarInt();
            List<T> list = Lists.newArrayList();

            for (int l = 0; l < k; l++) {
                list.add(this.getter.get(packetByteBuf.readVarInt()));
            }

            this.tags.put(identifier, new Tag<>(identifier, list));
        }
    }
}

