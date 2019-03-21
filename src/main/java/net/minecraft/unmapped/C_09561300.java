package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.function.DoublePredicate;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.util.Utils;

public class C_09561300 {
    private final Map<UUID, C_09561300.C_26450594> f_85546639 = Maps.newHashMap();

    private Stream<C_09561300.C_85657673> m_00580359() {
        return this.f_85546639.entrySet().stream().flatMap(entry -> entry.getValue().m_15201478(entry.getKey()));
    }

    private Collection<C_09561300.C_85657673> m_73099604(Random random, int i) {
        List<C_09561300.C_85657673> list = this.m_00580359().collect(Collectors.toList());
        if (list.isEmpty()) {
            return Collections.emptyList();
        }

        int[] is = new int[list.size()];
        int j = 0;

        for (int k = 0; k < list.size(); k++) {
            C_09561300.C_85657673 c_85657673 = list.get(k);
            j += Math.abs(c_85657673.m_26231527());
            is[k] = j - 1;
        }

        Set<C_09561300.C_85657673> set = Sets.newIdentityHashSet();

        for (int l = 0; l < i; l++) {
            int m = random.nextInt(j);
            int n = Arrays.binarySearch(is, m);
            set.add(list.get(n < 0 ? -n - 1 : n));
        }

        return set;
    }

    private C_09561300.C_26450594 m_58135746(UUID uUID) {
        return this.f_85546639.computeIfAbsent(uUID, uUIDx -> new C_09561300.C_26450594());
    }

    public void m_21250944(C_09561300 c_09561300, Random random, int i) {
        Collection<C_09561300.C_85657673> collection = c_09561300.m_73099604(random, i);
        collection.forEach(c_85657673 -> {
            int ix = c_85657673.f_26824010 - c_85657673.f_96508422.f_93311734;
            if (ix > 2) {
                this.m_58135746(c_85657673.f_09903585).f_68921449.mergeInt(c_85657673.f_96508422, ix, C_09561300::m_43110274);
            }
        });
    }

    public int m_81941611(UUID uUID, Predicate<C_63389796> predicate) {
        C_09561300.C_26450594 c_26450594 = this.f_85546639.get(uUID);
        return c_26450594 != null ? c_26450594.m_85262152(predicate) : 0;
    }

    public long m_89344811(C_63389796 c_63389796, DoublePredicate doublePredicate) {
        return this.f_85546639
            .values()
            .stream()
            .filter(c_26450594 -> doublePredicate.test(c_26450594.f_68921449.getOrDefault(c_63389796, 0) * c_63389796.f_78447467))
            .count();
    }

    public void m_03191078(UUID uUID, C_63389796 c_63389796, int i) {
        this.m_58135746(uUID).f_68921449.mergeInt(c_63389796, i, (integer, integer2) -> this.m_52735024(c_63389796, integer, integer2));
    }

    public <T> Dynamic<T> m_21699756(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.createList(this.m_00580359().map(c_85657673 -> c_85657673.m_18441045(dynamicOps)).map(Dynamic::getValue)));
    }

    public void m_11710197(Dynamic<?> dynamic) {
        dynamic.asStream()
            .map(C_09561300.C_85657673::m_38690948)
            .flatMap(Utils::m_96782896)
            .forEach(c_85657673 -> this.m_58135746(c_85657673.f_09903585).f_68921449.put(c_85657673.f_96508422, c_85657673.f_26824010));
    }

    private static int m_43110274(int i, int j) {
        return Math.max(i, j);
    }

    private int m_52735024(C_63389796 c_63389796, int i, int j) {
        int k = i + j;
        return k > c_63389796.f_47537913 ? Math.max(c_63389796.f_47537913, i) : k;
    }

    static class C_26450594 {
        private final Object2IntMap<C_63389796> f_68921449 = new Object2IntOpenHashMap<>();

        private C_26450594() {
        }

        public int m_85262152(Predicate<C_63389796> predicate) {
            return this.f_68921449
                .object2IntEntrySet()
                .stream()
                .filter(entry -> predicate.test(entry.getKey()))
                .mapToInt(entry -> entry.getIntValue() * entry.getKey().f_78447467)
                .sum();
        }

        public Stream<C_09561300.C_85657673> m_15201478(UUID uUID) {
            return this.f_68921449.object2IntEntrySet().stream().map(entry -> new C_09561300.C_85657673(uUID, entry.getKey(), entry.getIntValue()));
        }
    }

    static class C_85657673 {
        public final UUID f_09903585;
        public final C_63389796 f_96508422;
        public final int f_26824010;

        public C_85657673(UUID uUID, C_63389796 c_63389796, int i) {
            this.f_09903585 = uUID;
            this.f_96508422 = c_63389796;
            this.f_26824010 = i;
        }

        public int m_26231527() {
            return this.f_26824010 * this.f_96508422.f_78447467;
        }

        @Override
        public String toString() {
            return "GossipEntry{target=" + this.f_09903585 + ", type=" + this.f_96508422 + ", value=" + this.f_26824010 + '}';
        }

        public <T> Dynamic<T> m_18441045(DynamicOps<T> dynamicOps) {
            return Utils.m_49420303(
                "Target",
                this.f_09903585,
                new Dynamic<>(
                    dynamicOps,
                    dynamicOps.createMap(
                        ImmutableMap.of(
                            dynamicOps.createString("Type"),
                            dynamicOps.createString(this.f_96508422.f_55982137),
                            dynamicOps.createString("Value"),
                            dynamicOps.createInt(this.f_26824010)
                        )
                    )
                )
            );
        }

        public static Optional<C_09561300.C_85657673> m_38690948(Dynamic<?> dynamic) {
            return dynamic.get("Type")
                .asString()
                .map(C_63389796::m_45549255)
                .flatMap(
                    c_63389796 -> Utils.m_21519516("Target", dynamic)
                        .flatMap(uUID -> dynamic.get("Value").asNumber().map(number -> new C_09561300.C_85657673(uUID, c_63389796, number.intValue())))
                );
        }
    }
}

