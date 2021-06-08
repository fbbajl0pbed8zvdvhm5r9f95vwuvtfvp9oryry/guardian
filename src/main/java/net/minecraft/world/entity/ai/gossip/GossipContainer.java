package net.minecraft.world.entity.ai.gossip;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.function.DoublePredicate;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.core.SerializableUUID;
import net.minecraft.util.VisibleForDebug;

public class GossipContainer {
    public static final int DISCARD_THRESHOLD = 2;
    private final Map<UUID, GossipContainer.EntityGossips> gossips = Maps.newHashMap();

    @VisibleForDebug
    public Map<UUID, Object2IntMap<GossipType>> getGossipEntries() {
        Map<UUID, Object2IntMap<GossipType>> map = Maps.newHashMap();
        this.gossips.keySet().forEach(uUID -> {
            GossipContainer.EntityGossips entityGossips = this.gossips.get(uUID);
            map.put(uUID, entityGossips.entries);
        });
        return map;
    }

    public void decay() {
        Iterator<GossipContainer.EntityGossips> iterator = this.gossips.values().iterator();

        while (iterator.hasNext()) {
            GossipContainer.EntityGossips entityGossips = iterator.next();
            entityGossips.decay();
            if (entityGossips.isEmpty()) {
                iterator.remove();
            }
        }
    }

    private Stream<GossipContainer.GossipEntry> unpack() {
        return this.gossips.entrySet().stream().flatMap(entry -> entry.getValue().unpack(entry.getKey()));
    }

    private Collection<GossipContainer.GossipEntry> selectGossipsForTransfer(Random rand, int gossipAmount) {
        List<GossipContainer.GossipEntry> list = this.unpack().collect(Collectors.toList());
        if (list.isEmpty()) {
            return Collections.emptyList();
        }

        int[] is = new int[list.size()];
        int i = 0;

        for (int j = 0; j < list.size(); j++) {
            GossipContainer.GossipEntry gossipEntry = list.get(j);
            i += Math.abs(gossipEntry.weightedValue());
            is[j] = i - 1;
        }

        Set<GossipContainer.GossipEntry> set = Sets.newIdentityHashSet();

        for (int k = 0; k < gossipAmount; k++) {
            int l = rand.nextInt(i);
            int m = Arrays.binarySearch(is, l);
            set.add(list.get(m < 0 ? -m - 1 : m));
        }

        return set;
    }

    private GossipContainer.EntityGossips getOrCreate(UUID identifier) {
        return this.gossips.computeIfAbsent(identifier, uUID -> new GossipContainer.EntityGossips());
    }

    public void transferFrom(GossipContainer gossip, Random rand, int gossipAmount) {
        Collection<GossipContainer.GossipEntry> collection = gossip.selectGossipsForTransfer(rand, gossipAmount);
        collection.forEach(gossipEntry -> {
            int i = gossipEntry.value - gossipEntry.type.decayPerTransfer;
            if (i >= 2) {
                this.getOrCreate(gossipEntry.target).entries.mergeInt(gossipEntry.type, i, GossipContainer::mergeValuesForTransfer);
            }
        });
    }

    public int getReputation(UUID identifier, Predicate<GossipType> gossip) {
        GossipContainer.EntityGossips entityGossips = this.gossips.get(identifier);
        return entityGossips != null ? entityGossips.weightedValue(gossip) : 0;
    }

    public long getCountForType(GossipType gossipType, DoublePredicate doublePredicate) {
        return this.gossips
            .values()
            .stream()
            .filter(entityGossips -> doublePredicate.test(entityGossips.entries.getOrDefault(gossipType, 0) * gossipType.weight))
            .count();
    }

    public void add(UUID identifier, GossipType gossipType, int gossipValue) {
        GossipContainer.EntityGossips entityGossips = this.getOrCreate(identifier);
        entityGossips.entries.mergeInt(gossipType, gossipValue, (integer, integer2) -> this.mergeValuesForAddition(gossipType, integer, integer2));
        entityGossips.makeSureValueIsntTooLowOrTooHigh(gossipType);
        if (entityGossips.isEmpty()) {
            this.gossips.remove(identifier);
        }
    }

    public void remove(UUID uUID, GossipType gossipType, int i) {
        this.add(uUID, gossipType, -i);
    }

    public void remove(UUID uUID, GossipType gossipType) {
        GossipContainer.EntityGossips entityGossips = this.gossips.get(uUID);
        if (entityGossips != null) {
            entityGossips.remove(gossipType);
            if (entityGossips.isEmpty()) {
                this.gossips.remove(uUID);
            }
        }
    }

    public void remove(GossipType gossipType) {
        Iterator<GossipContainer.EntityGossips> iterator = this.gossips.values().iterator();

        while (iterator.hasNext()) {
            GossipContainer.EntityGossips entityGossips = iterator.next();
            entityGossips.remove(gossipType);
            if (entityGossips.isEmpty()) {
                iterator.remove();
            }
        }
    }

    public <T> Dynamic<T> store(DynamicOps<T> dynamic) {
        return new Dynamic<>(dynamic, dynamic.createList(this.unpack().map(gossipEntry -> gossipEntry.store(dynamic)).map(Dynamic::getValue)));
    }

    public void update(Dynamic<?> dynamic) {
        dynamic.asStream()
            .map(GossipContainer.GossipEntry::load)
            .flatMap(dataResult -> Util.toStream(dataResult.result()))
            .forEach(gossipEntry -> this.getOrCreate(gossipEntry.target).entries.put(gossipEntry.type, gossipEntry.value));
    }

    /**
     * Returns the greater of two int values
     */
    private static int mergeValuesForTransfer(int value1, int value2) {
        return Math.max(value1, value2);
    }

    private int mergeValuesForAddition(GossipType gossipType, int existing, int additive) {
        int i = existing + additive;
        return i > gossipType.max ? Math.max(gossipType.max, existing) : i;
    }

    static class EntityGossips {
        final Object2IntMap<GossipType> entries = new Object2IntOpenHashMap<>();

        public int weightedValue(Predicate<GossipType> gossipType) {
            return this.entries
                .object2IntEntrySet()
                .stream()
                .filter(entry -> gossipType.test(entry.getKey()))
                .mapToInt(entry -> entry.getIntValue() * entry.getKey().weight)
                .sum();
        }

        public Stream<GossipContainer.GossipEntry> unpack(UUID identifier) {
            return this.entries.object2IntEntrySet().stream().map(entry -> new GossipContainer.GossipEntry(identifier, entry.getKey(), entry.getIntValue()));
        }

        public void decay() {
            ObjectIterator<Entry<GossipType>> objectIterator = this.entries.object2IntEntrySet().iterator();

            while (objectIterator.hasNext()) {
                Entry<GossipType> entry = objectIterator.next();
                int i = entry.getIntValue() - entry.getKey().decayPerDay;
                if (i < 2) {
                    objectIterator.remove();
                } else {
                    entry.setValue(i);
                }
            }
        }

        public boolean isEmpty() {
            return this.entries.isEmpty();
        }

        public void makeSureValueIsntTooLowOrTooHigh(GossipType gossipType) {
            int i = this.entries.getInt(gossipType);
            if (i > gossipType.max) {
                this.entries.put(gossipType, gossipType.max);
            }

            if (i < 2) {
                this.remove(gossipType);
            }
        }

        public void remove(GossipType gossipType) {
            this.entries.removeInt(gossipType);
        }
    }

    static class GossipEntry {
        public static final String TAG_TARGET = "Target";
        public static final String TAG_TYPE = "Type";
        public static final String TAG_VALUE = "Value";
        public final UUID target;
        public final GossipType type;
        public final int value;

        public GossipEntry(UUID uUID, GossipType gossipType, int i) {
            this.target = uUID;
            this.type = gossipType;
            this.value = i;
        }

        public int weightedValue() {
            return this.value * this.type.weight;
        }

        @Override
        public String toString() {
            return "GossipEntry{target=" + this.target + ", type=" + this.type + ", value=" + this.value + "}";
        }

        public <T> Dynamic<T> store(DynamicOps<T> dynamic) {
            return new Dynamic<>(
                dynamic,
                dynamic.createMap(
                    ImmutableMap.of(
                        dynamic.createString("Target"),
                        SerializableUUID.CODEC.encodeStart(dynamic, this.target).result().orElseThrow(RuntimeException::new),
                        dynamic.createString("Type"),
                        dynamic.createString(this.type.id),
                        dynamic.createString("Value"),
                        dynamic.createInt(this.value)
                    )
                )
            );
        }

        public static DataResult<GossipContainer.GossipEntry> load(Dynamic<?> dynamic) {
            return DataResult.unbox(
                DataResult.instance()
                    .group(
                        dynamic.get("Target").read(SerializableUUID.CODEC),
                        dynamic.get("Type").asString().map(GossipType::byId),
                        dynamic.get("Value").asNumber().map(Number::intValue)
                    )
                    .apply(DataResult.instance(), GossipContainer.GossipEntry::new)
            );
        }
    }
}

