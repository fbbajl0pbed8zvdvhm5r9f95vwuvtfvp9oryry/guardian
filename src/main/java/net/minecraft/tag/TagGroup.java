package net.minecraft.tag;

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
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5414$class_5748;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

/**
 * Contains the set of tags all of the same type.
 */
public interface TagGroup<T> {
    Map<Identifier, Tag<T>> getTags();

    @Nullable
    default Tag<T> getTag(Identifier id) {
        return this.getTags().get(id);
    }

    Tag<T> getTagOrEmpty(Identifier id);

    @Nullable
    Identifier getUncheckedTagId(Tag<T> tag);

    default Collection<Identifier> getTagIds() {
        return this.getTags().keySet();
    }

    /**
     * Gets the identifiers of all tags an object is applicable to.
     */
    @Environment(EnvType.CLIENT)
    default Collection<Identifier> getTagsFor(T object) {
        List<Identifier> list = Lists.newArrayList();

        for (Entry<Identifier, Tag<T>> entry : this.getTags().entrySet()) {
            if (entry.getValue().contains(object)) {
                list.add(entry.getKey());
            }
        }

        return list;
    }

    default class_5414$class_5748 toPacket(Registry<T> registry) {
        Map<Identifier, Tag<T>> map = this.getTags();
        Map<Identifier, IntList> map2 = Maps.newHashMapWithExpectedSize(map.size());
        map.forEach((identifier, tag) -> {
            List<T> list = tag.values();
            IntList intList = new IntArrayList(list.size());

            for (T object : list) {
                intList.add(registry.getRawId(object));
            }

            map2.put(identifier, intList);
        });
        return new class_5414$class_5748(map2);
    }

    static <T> TagGroup<T> createEmpty() {
        return create(ImmutableBiMap.of());
    }

    @Environment(EnvType.CLIENT)
    static <T> TagGroup<T> method_33155(class_5414$class_5748 lvt0, Registry<? extends T> registry) {
        Map<Identifier, Tag<T>> map = Maps.newHashMapWithExpectedSize(class_5414$class_5748.method_33158(lvt0).size());
        class_5414$class_5748.method_33158(lvt0).forEach((identifier, intList) -> {
            Builder<T> builder = ImmutableSet.builder();

            for (int i : intList) {
                builder.add((T)registry.get(i));
            }

            map.put(identifier, Tag.of(builder.build()));
        });
        return create(map);
    }

    static <T> TagGroup<T> create(Map<Identifier, Tag<T>> tags) {
        final BiMap<Identifier, Tag<T>> biMap = ImmutableBiMap.copyOf(tags);
        return new TagGroup<T>() {
            private final Tag<T> emptyTag = SetTag.empty();

            @Override
            public Tag<T> getTagOrEmpty(Identifier id) {
                return biMap.getOrDefault(id, this.emptyTag);
            }

            @Nullable
            @Override
            public Identifier getUncheckedTagId(Tag<T> tag) {
                return tag instanceof Tag.Identified ? ((Tag.Identified)tag).getId() : biMap.inverse().get(tag);
            }

            @Override
            public Map<Identifier, Tag<T>> getTags() {
                return biMap;
            }
        };
    }
}

