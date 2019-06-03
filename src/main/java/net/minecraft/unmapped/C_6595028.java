package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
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
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.util.Utils;

public class C_6595028 {
    private final Map<UUID, C_6595028.C_9909401> f_5428567 = Maps.newHashMap();

    public void m_7189136() {
        Iterator<C_6595028.C_9909401> iterator = this.f_5428567.values().iterator();

        while (iterator.hasNext()) {
            C_6595028.C_9909401 c_9909401 = iterator.next();
            c_9909401.m_7366941();
            if (c_9909401.m_5574233()) {
                iterator.remove();
            }
        }
    }

    private Stream<C_6595028.C_8542861> m_5614485() {
        return this.f_5428567.entrySet().stream().flatMap(entry -> entry.getValue().m_3933431(entry.getKey()));
    }

    private Collection<C_6595028.C_8542861> m_2463387(Random random, int i) {
        List<C_6595028.C_8542861> list = this.m_5614485().collect(Collectors.toList());
        if (list.isEmpty()) {
            return Collections.emptyList();
        }

        int[] is = new int[list.size()];
        int j = 0;

        for (int k = 0; k < list.size(); k++) {
            C_6595028.C_8542861 c_8542861 = list.get(k);
            j += Math.abs(c_8542861.m_7802677());
            is[k] = j - 1;
        }

        Set<C_6595028.C_8542861> set = Sets.newIdentityHashSet();

        for (int l = 0; l < i; l++) {
            int m = random.nextInt(j);
            int n = Arrays.binarySearch(is, m);
            set.add(list.get(n < 0 ? -n - 1 : n));
        }

        return set;
    }

    private C_6595028.C_9909401 m_4283723(UUID uUID) {
        return this.f_5428567.computeIfAbsent(uUID, uUIDx -> new C_6595028.C_9909401());
    }

    public void m_4502223(C_6595028 c_6595028, Random random, int i) {
        Collection<C_6595028.C_8542861> collection = c_6595028.m_2463387(random, i);
        collection.forEach(c_8542861 -> {
            int ix = c_8542861.f_5290368 - c_8542861.f_6799135.f_1330545;
            if (ix >= 2) {
                this.m_4283723(c_8542861.f_1337235).f_7905395.mergeInt(c_8542861.f_6799135, ix, C_6595028::m_6589334);
            }
        });
    }

    public int m_1620421(UUID uUID, Predicate<C_1098427> predicate) {
        C_6595028.C_9909401 c_9909401 = this.f_5428567.get(uUID);
        return c_9909401 != null ? c_9909401.m_2375902(predicate) : 0;
    }

    public void m_4385597(UUID uUID, C_1098427 c_1098427, int i) {
        C_6595028.C_9909401 c_9909401 = this.m_4283723(uUID);
        c_9909401.f_7905395.mergeInt(c_1098427, i, (integer, integer2) -> this.m_8991589(c_1098427, integer, integer2));
        c_9909401.m_1253844(c_1098427);
        if (c_9909401.m_5574233()) {
            this.f_5428567.remove(uUID);
        }
    }

    public <T> Dynamic<T> m_8128284(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.createList(this.m_5614485().map(c_8542861 -> c_8542861.m_9936564(dynamicOps)).map(Dynamic::getValue)));
    }

    public void m_7944082(Dynamic<?> dynamic) {
        dynamic.asStream()
            .map(C_6595028.C_8542861::m_7105160)
            .flatMap(Utils::m_5133138)
            .forEach(c_8542861 -> this.m_4283723(c_8542861.f_1337235).f_7905395.put(c_8542861.f_6799135, c_8542861.f_5290368));
    }

    private static int m_6589334(int i, int j) {
        return Math.max(i, j);
    }

    private int m_8991589(C_1098427 c_1098427, int i, int j) {
        int k = i + j;
        return k > c_1098427.f_9222896 ? Math.max(c_1098427.f_9222896, i) : k;
    }

    static class C_8542861 {
        public final UUID f_1337235;
        public final C_1098427 f_6799135;
        public final int f_5290368;

        public C_8542861(UUID uUID, C_1098427 c_1098427, int i) {
            this.f_1337235 = uUID;
            this.f_6799135 = c_1098427;
            this.f_5290368 = i;
        }

        public int m_7802677() {
            return this.f_5290368 * this.f_6799135.f_8910424;
        }

        @Override
        public String toString() {
            return "GossipEntry{target=" + this.f_1337235 + ", type=" + this.f_6799135 + ", value=" + this.f_5290368 + '}';
        }

        public <T> Dynamic<T> m_9936564(DynamicOps<T> dynamicOps) {
            return Utils.m_7620863(
                "Target",
                this.f_1337235,
                new Dynamic<>(
                    dynamicOps,
                    dynamicOps.createMap(
                        ImmutableMap.of(
                            dynamicOps.createString("Type"),
                            dynamicOps.createString(this.f_6799135.f_4783344),
                            dynamicOps.createString("Value"),
                            dynamicOps.createInt(this.f_5290368)
                        )
                    )
                )
            );
        }

        public static Optional<C_6595028.C_8542861> m_7105160(Dynamic<?> dynamic) {
            return dynamic.get("Type")
                .asString()
                .map(C_1098427::m_0882400)
                .flatMap(
                    c_1098427 -> Utils.m_1760968("Target", dynamic)
                        .flatMap(uUID -> dynamic.get("Value").asNumber().map(number -> new C_6595028.C_8542861(uUID, c_1098427, number.intValue())))
                );
        }
    }

    static class C_9909401 {
        private final Object2IntMap<C_1098427> f_7905395 = new Object2IntOpenHashMap<>();

        private C_9909401() {
        }

        public int m_2375902(Predicate<C_1098427> predicate) {
            return this.f_7905395
                .object2IntEntrySet()
                .stream()
                .filter(entry -> predicate.test(entry.getKey()))
                .mapToInt(entry -> entry.getIntValue() * entry.getKey().f_8910424)
                .sum();
        }

        public Stream<C_6595028.C_8542861> m_3933431(UUID uUID) {
            return this.f_7905395.object2IntEntrySet().stream().map(entry -> new C_6595028.C_8542861(uUID, entry.getKey(), entry.getIntValue()));
        }

        public void m_7366941() {
            ObjectIterator<Entry<C_1098427>> objectIterator = this.f_7905395.object2IntEntrySet().iterator();

            while (objectIterator.hasNext()) {
                Entry<C_1098427> entry = objectIterator.next();
                int i = entry.getIntValue() - entry.getKey().f_5526324;
                if (i < 2) {
                    objectIterator.remove();
                } else {
                    entry.setValue(i);
                }
            }
        }

        public boolean m_5574233() {
            return this.f_7905395.isEmpty();
        }

        public void m_1253844(C_1098427 c_1098427) {
            int i = this.f_7905395.getInt(c_1098427);
            if (i > c_1098427.f_9222896) {
                this.f_7905395.put(c_1098427, c_1098427.f_9222896);
            }

            if (i < 2) {
                this.m_0619174(c_1098427);
            }
        }

        public void m_0619174(C_1098427 c_1098427) {
            this.f_7905395.removeInt(c_1098427);
        }
    }
}

