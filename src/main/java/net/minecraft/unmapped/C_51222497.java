package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import com.mojang.datafixers.util.Pair;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.registry.Registry;

public class C_51222497<E extends LivingEntity> implements C_32694969 {
    private final Map<C_72847347<?>, Optional<?>> f_65255915 = Maps.newHashMap();
    private final Map<C_42064137<? extends C_49935367<? super E>>, C_49935367<? super E>> f_53158296 = Maps.newLinkedHashMap();
    private final Map<Integer, Map<C_39532271, Set<C_87953623<? super E>>>> f_63220718 = Maps.newTreeMap();
    private C_03262695 f_58962769 = C_03262695.f_06549581;
    private final Map<C_39532271, Set<Pair<C_72847347<?>, C_10635490>>> f_95363122 = Maps.newHashMap();
    private Set<C_39532271> f_43808490 = Sets.newHashSet();
    private final Set<C_39532271> f_54643644 = Sets.newHashSet();
    private C_39532271 f_01274309 = C_39532271.IDLE;
    private long f_10766988 = 0L;

    public <T> C_51222497(Collection<C_72847347<?>> collection, Collection<C_42064137<? extends C_49935367<? super E>>> collection2, Dynamic<T> dynamic) {
        collection.forEach(c_72847347 -> {
            Optional var10000 = this.f_65255915.put((C_72847347<?>)c_72847347, Optional.empty());
        });
        collection2.forEach(c_42064137 -> {
            C_49935367 var10000 = this.f_53158296.put((C_42064137<? extends C_49935367<? super E>>)c_42064137, (C_49935367<? super E>)c_42064137.m_73127748());
        });
        this.f_53158296.values().forEach(c_49935367 -> {
            for (C_72847347<?> c_72847347 : c_49935367.m_70018758()) {
                this.f_65255915.put(c_72847347, Optional.empty());
            }
        });

        for (Entry<Dynamic<T>, Dynamic<T>> entry : dynamic.get("memories").asMap(Function.identity(), Function.identity()).entrySet()) {
            this.m_35340578(Registry.f_28758062.getOrDefault(new Identifier(entry.getKey().asString(""))), entry.getValue());
        }
    }

    public boolean m_04079643(C_72847347<?> c_72847347) {
        return this.m_87756437(c_72847347, C_10635490.VALUE_PRESENT);
    }

    private <T, U> void m_35340578(C_72847347<U> c_72847347, Dynamic<T> dynamic) {
        this.m_67864849(c_72847347, c_72847347.m_43025915().orElseThrow(RuntimeException::new).apply(dynamic));
    }

    public void m_23697047(C_72847347<?> c_72847347) {
        this.m_08908582(c_72847347, Optional.empty());
    }

    public <U> void m_67864849(C_72847347<U> c_72847347, @Nullable U object) {
        this.m_08908582(c_72847347, Optional.ofNullable(object));
    }

    public <U> void m_08908582(C_72847347<U> c_72847347, Optional<U> optional) {
        if (this.f_65255915.containsKey(c_72847347)) {
            if (optional.isPresent() && this.m_77926182(optional.get())) {
                this.m_23697047(c_72847347);
            } else {
                this.f_65255915.put(c_72847347, optional);
            }
        }
    }

    public <U> Optional<U> m_55745361(C_72847347<U> c_72847347) {
        Optional<?> optional = this.f_65255915.get(c_72847347);
        if (optional == null) {
            throw new IllegalStateException("No memory of type " + c_72847347.m_95751621() + " found");
        } else {
            return (Optional<U>)optional;
        }
    }

    public <U> Optional<U> m_82945195(C_72847347<U> c_72847347) {
        return (Optional<U>)this.f_65255915.getOrDefault(c_72847347, Optional.empty());
    }

    public boolean m_87756437(C_72847347<?> c_72847347, C_10635490 c_10635490) {
        Optional<?> optional = this.f_65255915.get(c_72847347);
        return optional == null
            ? false
            : c_10635490 == C_10635490.REGISTERED
                || c_10635490 == C_10635490.VALUE_PRESENT && optional.isPresent()
                || c_10635490 == C_10635490.VALUE_ABSENT && !optional.isPresent();
    }

    public C_03262695 m_96304991() {
        return this.f_58962769;
    }

    public void m_18222571(C_03262695 c_03262695) {
        this.f_58962769 = c_03262695;
    }

    public void m_47439859(Set<C_39532271> set) {
        this.f_43808490 = set;
    }

    @Deprecated
    public Stream<C_87953623<? super E>> m_18870613() {
        return this.f_63220718
            .values()
            .stream()
            .flatMap(map -> map.values().stream())
            .flatMap(Collection::stream)
            .filter(c_87953623 -> c_87953623.m_02292951() == C_87953623.C_23805395.RUNNING);
    }

    public void m_21673066(C_39532271 c_39532271) {
        this.f_54643644.clear();
        this.f_54643644.addAll(this.f_43808490);
        boolean bl = this.f_95363122.keySet().contains(c_39532271) && this.m_80960668(c_39532271);
        this.f_54643644.add(bl ? c_39532271 : this.f_01274309);
    }

    public void m_06915433(long l, long m) {
        if (m - this.f_10766988 > 20L) {
            this.f_10766988 = m;
            C_39532271 c_39532271 = this.m_96304991().m_34556641((int)(l % 24000L));
            if (!this.f_54643644.contains(c_39532271)) {
                this.m_21673066(c_39532271);
            }
        }
    }

    public void m_49923402(C_39532271 c_39532271) {
        this.f_01274309 = c_39532271;
    }

    public void m_10747250(C_39532271 c_39532271, ImmutableList<Pair<Integer, ? extends C_87953623<? super E>>> immutableList) {
        this.m_98448079(c_39532271, immutableList, ImmutableSet.of());
    }

    public void m_98448079(
        C_39532271 c_39532271, ImmutableList<Pair<Integer, ? extends C_87953623<? super E>>> immutableList, Set<Pair<C_72847347<?>, C_10635490>> set
    ) {
        this.f_95363122.put(c_39532271, set);
        immutableList.forEach(
            pair -> this.f_63220718
                .computeIfAbsent(pair.getFirst(), integer -> Maps.newHashMap())
                .computeIfAbsent(c_39532271, c_39532271xx -> Sets.newLinkedHashSet())
                .add((C_87953623<? super E>)pair.getSecond())
        );
    }

    public boolean m_84743287(C_39532271 c_39532271) {
        return this.f_54643644.contains(c_39532271);
    }

    public C_51222497<E> m_34566159() {
        C_51222497<E> c_51222497 = new C_51222497<>(this.f_65255915.keySet(), this.f_53158296.keySet(), new Dynamic<>(NbtOps.INSTANCE, new NbtCompound()));
        this.f_65255915.forEach((c_72847347, optional) -> optional.ifPresent(object -> {
            Optional var10000 = c_51222497.f_65255915.put((C_72847347<?>)c_72847347, Optional.of(object));
        }));
        return c_51222497;
    }

    public void m_11396959(ServerWorld serverWorld, E livingEntity) {
        this.m_30707539(serverWorld, livingEntity);
        this.m_85262477(serverWorld, livingEntity);
        this.m_26144999(serverWorld, livingEntity);
    }

    public void m_95104532(ServerWorld serverWorld, E livingEntity) {
        long l = livingEntity.world.getTime();
        this.m_18870613().forEach(c_87953623 -> c_87953623.m_42205324(serverWorld, livingEntity, l));
    }

    @Override
    public <T> T m_66868116(DynamicOps<T> dynamicOps) {
        T object = dynamicOps.createMap(
            this.f_65255915
                .entrySet()
                .stream()
                .filter(entry -> entry.getKey().m_43025915().isPresent() && entry.getValue().isPresent())
                .map(
                    entry -> Pair.of(
                        dynamicOps.createString(entry.getKey().m_95751621().toString()), ((C_32694969)entry.getValue().get()).m_66868116(dynamicOps)
                    )
                )
                .collect(Collectors.toMap(Pair::getFirst, Pair::getSecond))
        );
        return dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("memories"), object));
    }

    private void m_30707539(ServerWorld serverWorld, E livingEntity) {
        this.f_53158296
            .values()
            .stream()
            .filter(c_49935367 -> c_49935367.m_72548938(serverWorld, livingEntity))
            .forEach(c_49935367 -> c_49935367.m_18266863(serverWorld, livingEntity));
    }

    private void m_85262477(ServerWorld serverWorld, E livingEntity) {
        long l = serverWorld.getTime();
        this.f_63220718
            .values()
            .stream()
            .flatMap(map -> map.entrySet().stream())
            .filter(entry -> this.f_54643644.contains(entry.getKey()))
            .map(Entry::getValue)
            .flatMap(Collection::stream)
            .filter(c_87953623 -> c_87953623.m_02292951() == C_87953623.C_23805395.STOPPED)
            .forEach(c_87953623 -> c_87953623.m_40767729(serverWorld, livingEntity, l));
    }

    private void m_26144999(ServerWorld serverWorld, E livingEntity) {
        long l = serverWorld.getTime();
        this.m_18870613().forEach(c_87953623 -> c_87953623.m_26808060(serverWorld, livingEntity, l));
    }

    private boolean m_80960668(C_39532271 c_39532271) {
        return this.f_95363122.get(c_39532271).stream().allMatch(pair -> {
            C_72847347<?> c_72847347 = pair.getFirst();
            C_10635490 c_10635490 = pair.getSecond();
            return this.m_87756437(c_72847347, c_10635490);
        });
    }

    private boolean m_77926182(Object object) {
        return object instanceof Collection && ((Collection)object).isEmpty();
    }
}

