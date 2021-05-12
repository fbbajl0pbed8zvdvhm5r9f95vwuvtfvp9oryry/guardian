package net.minecraft.tags;

import com.google.common.collect.BiMap;
import com.google.common.collect.ImmutableBiMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntListIterator;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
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
    default ResourceLocation getId(Tag.Named<T> named) {
        return named.getName();
    }

    @Nullable
    ResourceLocation getId(Tag<T> var1);

    default boolean hasTag(ResourceLocation resourceLocation) {
        return this.getAllTags().containsKey(resourceLocation);
    }

    default Collection<ResourceLocation> getAvailableTags() {
        return this.getAllTags().keySet();
    }

    default Collection<ResourceLocation> getMatchingTags(T object) {
        List<ResourceLocation> list = Lists.newArrayList();
        Iterator var3 = this.getAllTags().entrySet().iterator();

        while(var3.hasNext()) {
            Map.Entry<ResourceLocation, Tag<T>> entry = (Map.Entry)var3.next();
            if (((Tag)entry.getValue()).contains(object)) {
                list.add((ResourceLocation)entry.getKey());
            }
        }

        return list;
    }

    default NetworkPayload serializeToNetwork(Registry<T> registry) {
        Map<ResourceLocation, Tag<T>> map = this.getAllTags();
        Map<ResourceLocation, IntList> map2 = Maps.newHashMapWithExpectedSize(map.size());
        map.forEach((resourceLocation, tag) -> {
            List<T> list = tag.getValues();
            IntList intList = new IntArrayList(list.size());
            Iterator var6 = list.iterator();

            while(var6.hasNext()) {
                T object = var6.next();
                intList.add(registry.getId(object));
            }

            map2.put(resourceLocation, intList);
        });
        return new NetworkPayload(map2);
    }

    static <T> TagCollection<T> createFromNetwork(NetworkPayload networkPayload, Registry<? extends T> registry) {
        Map<ResourceLocation, Tag<T>> map = Maps.newHashMapWithExpectedSize(networkPayload.tags.size());
        networkPayload.tags.forEach((resourceLocation, intList) -> {
            ImmutableSet.Builder<T> builder = ImmutableSet.builder();
            IntListIterator var5 = intList.iterator();

            while(var5.hasNext()) {
                int i = (Integer)var5.next();
                builder.add(registry.byId(i));
            }

            map.put(resourceLocation, Tag.fromSet(builder.build()));
        });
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

    public static class NetworkPayload {
        final Map<ResourceLocation, IntList> tags;

        NetworkPayload(Map<ResourceLocation, IntList> map) {
            this.tags = map;
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeMap(this.tags, FriendlyByteBuf::writeResourceLocation, FriendlyByteBuf::writeIntIdList);
        }

        public static NetworkPayload read(FriendlyByteBuf friendlyByteBuf) {
            return new NetworkPayload(friendlyByteBuf.readMap(FriendlyByteBuf::readResourceLocation, FriendlyByteBuf::readIntIdList));
        }
    }
}

