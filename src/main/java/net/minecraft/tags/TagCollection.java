package net.minecraft.tags;

import com.google.common.collect.BiMap;
import com.google.common.collect.ImmutableBiMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public interface TagCollection<T> {
    Map<ResourceLocation, Tag<T>> getAllTags();

    @Nullable
    default Tag<T> getTag(ResourceLocation resourceLocation) {
        return (Tag)this.getAllTags().get(resourceLocation);
    }

    Tag<T> getTagOrEmpty(ResourceLocation var1);

    @Nullable
    ResourceLocation getId(Tag<T> var1);

    default ResourceLocation getIdOrThrow(Tag<T> tag) {
        ResourceLocation resourceLocation = this.getId(tag);
        if (resourceLocation == null) {
            throw new IllegalStateException("Unrecognized tag");
        } else {
            return resourceLocation;
        }
    }

    default Collection<ResourceLocation> getAvailableTags() {
        return this.getAllTags().keySet();
    }

    @Environment(EnvType.CLIENT)
    default Collection<ResourceLocation> getMatchingTags(T object) {
        List<ResourceLocation> list = Lists.newArrayList();
        Iterator var3 = this.getAllTags().entrySet().iterator();

        while(var3.hasNext()) {
            Map.Entry<ResourceLocation, Tag<T>> entry = (Map.Entry)var3.next();
            if (((Tag)entry.getValue()).contains(object)) {
                list.add(entry.getKey());
            }
        }

        return list;
    }

    default void serializeToNetwork(FriendlyByteBuf friendlyByteBuf, DefaultedRegistry<T> defaultedRegistry) {
        Map<ResourceLocation, Tag<T>> map = this.getAllTags();
        friendlyByteBuf.writeVarInt(map.size());
        Iterator var4 = map.entrySet().iterator();

        while(var4.hasNext()) {
            Map.Entry<ResourceLocation, Tag<T>> entry = (Map.Entry)var4.next();
            friendlyByteBuf.writeResourceLocation((ResourceLocation)entry.getKey());
            friendlyByteBuf.writeVarInt(((Tag)entry.getValue()).getValues().size());
            Iterator var6 = ((Tag)entry.getValue()).getValues().iterator();

            while(var6.hasNext()) {
                T object = var6.next();
                friendlyByteBuf.writeVarInt(defaultedRegistry.getId(object));
            }
        }

    }

    static <T> TagCollection<T> loadFromNetwork(FriendlyByteBuf friendlyByteBuf, Registry<T> registry) {
        Map<ResourceLocation, Tag<T>> map = Maps.newHashMap();
        int i = friendlyByteBuf.readVarInt();

        for(int j = 0; j < i; ++j) {
            ResourceLocation resourceLocation = friendlyByteBuf.readResourceLocation();
            int k = friendlyByteBuf.readVarInt();
            ImmutableSet.Builder<T> builder = ImmutableSet.builder();

            for(int l = 0; l < k; ++l) {
                builder.add(registry.byId(friendlyByteBuf.readVarInt()));
            }

            map.put(resourceLocation, Tag.fromSet(builder.build()));
        }

        return of(map);
    }

    static <T> TagCollection<T> empty() {
        return of(ImmutableBiMap.of());
    }

    static <T> TagCollection<T> of(Map<ResourceLocation, Tag<T>> map) {
        final BiMap<ResourceLocation, Tag<T>> biMap = ImmutableBiMap.copyOf(map);
        return new TagCollection<T>() {
            private final Tag<T> empty = SetTag.empty();

            public Tag<T> getTagOrEmpty(ResourceLocation resourceLocation) {
                return (Tag)biMap.getOrDefault(resourceLocation, this.empty);
            }

            @Nullable
            public ResourceLocation getId(Tag<T> tag) {
                return tag instanceof Tag.Named ? ((Tag.Named)tag).getName() : (ResourceLocation)biMap.inverse().get(tag);
            }

            public Map<ResourceLocation, Tag<T>> getAllTags() {
                return biMap;
            }
        };
    }
}

