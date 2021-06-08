package net.minecraft.tags;

import com.google.common.collect.BiMap;
import com.google.common.collect.ImmutableBiMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.ImmutableSet.Builder;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public interface TagCollection<T> {
    Map<ResourceLocation, Tag<T>> getAllTags();

    @Nullable
    default Tag<T> getTag(ResourceLocation id) {
        return this.getAllTags().get(id);
    }

    Tag<T> getTagOrEmpty(ResourceLocation id);

    @Nullable
    default ResourceLocation getId(Tag.Named<T> tag) {
        return tag.getName();
    }

    @Nullable
    ResourceLocation getId(Tag<T> tag);

    default boolean hasTag(ResourceLocation id) {
        return this.getAllTags().containsKey(id);
    }

    default Collection<ResourceLocation> getAvailableTags() {
        return this.getAllTags().keySet();
    }

    default Collection<ResourceLocation> getMatchingTags(T item) {
        List<ResourceLocation> list = Lists.newArrayList();

        for (Entry<ResourceLocation, Tag<T>> entry : this.getAllTags().entrySet()) {
            if (entry.getValue().contains(item)) {
                list.add(entry.getKey());
            }
        }

        return list;
    }

    default TagCollection.NetworkPayload serializeToNetwork(Registry<T> registry) {
        Map<ResourceLocation, Tag<T>> map = this.getAllTags();
        Map<ResourceLocation, IntList> map2 = Maps.newHashMapWithExpectedSize(map.size());
        map.forEach((resourceLocation, tag) -> {
            List<T> list = tag.getValues();
            IntList intList = new IntArrayList(list.size());

            for (T object : list) {
                intList.add(registry.getId(object));
            }

            map2.put(resourceLocation, intList);
        });
        return new TagCollection.NetworkPayload(map2);
    }

    static <T> TagCollection<T> createFromNetwork(TagCollection.NetworkPayload payload, Registry<? extends T> registry) {
        Map<ResourceLocation, Tag<T>> map = Maps.newHashMapWithExpectedSize(payload.tags.size());
        payload.tags.forEach((resourceLocation, intList) -> {
            Builder<T> builder = ImmutableSet.builder();

            for (int i : intList) {
                builder.add((T)registry.byId(i));
            }

            map.put(resourceLocation, Tag.fromSet(builder.build()));
        });
        return of(map);
    }

    static <T> TagCollection<T> empty() {
        return of(ImmutableBiMap.of());
    }

    static <T> TagCollection<T> of(Map<ResourceLocation, Tag<T>> idTagMap) {
        final BiMap<ResourceLocation, Tag<T>> biMap = ImmutableBiMap.copyOf(idTagMap);
        return new TagCollection<T>() {
            private final Tag<T> empty = SetTag.empty();

            @Override
            public Tag<T> getTagOrEmpty(ResourceLocation id) {
                return biMap.getOrDefault(id, this.empty);
            }

            @Nullable
            @Override
            public ResourceLocation getId(Tag<T> tag) {
                return tag instanceof Tag.Named ? ((Tag.Named)tag).getName() : biMap.inverse().get(tag);
            }

            @Override
            public Map<ResourceLocation, Tag<T>> getAllTags() {
                return biMap;
            }
        };
    }

    class NetworkPayload {
        final Map<ResourceLocation, IntList> tags;

        NetworkPayload(Map<ResourceLocation, IntList> tags) {
            this.tags = tags;
        }

        public void write(FriendlyByteBuf buffer) {
            buffer.writeMap(this.tags, FriendlyByteBuf::writeResourceLocation, FriendlyByteBuf::writeIntIdList);
        }

        public static TagCollection.NetworkPayload read(FriendlyByteBuf buffer) {
            return new TagCollection.NetworkPayload(buffer.readMap(FriendlyByteBuf::readResourceLocation, FriendlyByteBuf::readIntIdList));
        }
    }
}

