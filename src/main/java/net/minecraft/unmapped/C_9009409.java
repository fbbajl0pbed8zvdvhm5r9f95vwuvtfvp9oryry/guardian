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

public class C_9009409<E extends LivingEntity> implements C_1106167 {
    private final Map<C_9625670<?>, Optional<?>> f_9563613 = Maps.newHashMap();
    private final Map<C_5523643<? extends C_0209968<? super E>>, C_0209968<? super E>> f_4749640 = Maps.newLinkedHashMap();
    private final Map<Integer, Map<C_2900586, Set<C_2956943<? super E>>>> f_7366320 = Maps.newTreeMap();
    private C_9566064 f_5490918 = C_9566064.f_3897524;
    private final Map<C_2900586, Set<Pair<C_9625670<?>, C_6869777>>> f_2017843 = Maps.newHashMap();
    private Set<C_2900586> f_8826869 = Sets.newHashSet();
    private final Set<C_2900586> f_1252015 = Sets.newHashSet();
    private C_2900586 f_1591192 = C_2900586.f_9760839;
    private long f_2411643 = 0L;

    public <T> C_9009409(Collection<C_9625670<?>> collection, Collection<C_5523643<? extends C_0209968<? super E>>> collection2, Dynamic<T> dynamic) {
        collection.forEach(c_9625670 -> {
            Optional var10000 = this.f_9563613.put((C_9625670<?>)c_9625670, Optional.empty());
        });
        collection2.forEach(c_5523643 -> {
            C_0209968 var10000 = this.f_4749640.put((C_5523643<? extends C_0209968<? super E>>)c_5523643, (C_0209968<? super E>)c_5523643.m_0113407());
        });
        this.f_4749640.values().forEach(c_0209968 -> {
            for (C_9625670<?> c_9625670 : c_0209968.m_1475431()) {
                this.f_9563613.put(c_9625670, Optional.empty());
            }
        });

        for (Entry<Dynamic<T>, Dynamic<T>> entry : dynamic.get("memories").asMap(Function.identity(), Function.identity()).entrySet()) {
            this.m_6996039(Registry.f_5665685.getOrDefault(new Identifier(entry.getKey().asString(""))), entry.getValue());
        }
    }

    public boolean m_4613318(C_9625670<?> c_9625670) {
        return this.m_5561431(c_9625670, C_6869777.f_0436064);
    }

    private <T, U> void m_6996039(C_9625670<U> c_9625670, Dynamic<T> dynamic) {
        this.m_4814735(c_9625670, c_9625670.m_5081229().orElseThrow(RuntimeException::new).apply(dynamic));
    }

    public void m_7753808(C_9625670<?> c_9625670) {
        this.m_5713492(c_9625670, Optional.empty());
    }

    public <U> void m_4814735(C_9625670<U> c_9625670, @Nullable U object) {
        this.m_5713492(c_9625670, Optional.ofNullable(object));
    }

    public <U> void m_5713492(C_9625670<U> c_9625670, Optional<U> optional) {
        if (this.f_9563613.containsKey(c_9625670)) {
            if (optional.isPresent() && this.m_8008011(optional.get())) {
                this.m_7753808(c_9625670);
            } else {
                this.f_9563613.put(c_9625670, optional);
            }
        }
    }

    public <U> Optional<U> m_5688486(C_9625670<U> c_9625670) {
        Optional<?> optional = this.f_9563613.get(c_9625670);
        if (optional == null) {
            throw new IllegalStateException("No memory of type " + c_9625670.m_4993580() + " found");
        } else {
            return (Optional<U>)optional;
        }
    }

    public <U> Optional<U> m_4635818(C_9625670<U> c_9625670) {
        return (Optional<U>)this.f_9563613.getOrDefault(c_9625670, Optional.empty());
    }

    public boolean m_5561431(C_9625670<?> c_9625670, C_6869777 c_6869777) {
        Optional<?> optional = this.f_9563613.get(c_9625670);
        return optional == null
            ? false
            : c_6869777 == C_6869777.f_5419773
                || c_6869777 == C_6869777.f_0436064 && optional.isPresent()
                || c_6869777 == C_6869777.f_9124570 && !optional.isPresent();
    }

    public C_9566064 m_5130960() {
        return this.f_5490918;
    }

    public void m_3544496(C_9566064 c_9566064) {
        this.f_5490918 = c_9566064;
    }

    public void m_8537946(Set<C_2900586> set) {
        this.f_8826869 = set;
    }

    @Deprecated
    public Stream<C_2956943<? super E>> m_5748595() {
        return this.f_7366320
            .values()
            .stream()
            .flatMap(map -> map.values().stream())
            .flatMap(Collection::stream)
            .filter(c_2956943 -> c_2956943.m_4485686() == C_2956943.C_1099498.f_1230579);
    }

    public void m_1050966(C_2900586 c_2900586) {
        this.f_1252015.clear();
        this.f_1252015.addAll(this.f_8826869);
        boolean bl = this.f_2017843.keySet().contains(c_2900586) && this.m_5226831(c_2900586);
        this.f_1252015.add(bl ? c_2900586 : this.f_1591192);
    }

    public void m_6065326(long l, long m) {
        if (m - this.f_2411643 > 20L) {
            this.f_2411643 = m;
            C_2900586 c_2900586 = this.m_5130960().m_4354396((int)(l % 24000L));
            if (!this.f_1252015.contains(c_2900586)) {
                this.m_1050966(c_2900586);
            }
        }
    }

    public void m_3814462(C_2900586 c_2900586) {
        this.f_1591192 = c_2900586;
    }

    public void m_1288424(C_2900586 c_2900586, ImmutableList<Pair<Integer, ? extends C_2956943<? super E>>> immutableList) {
        this.m_5551967(c_2900586, immutableList, ImmutableSet.of());
    }

    public void m_5551967(
        C_2900586 c_2900586, ImmutableList<Pair<Integer, ? extends C_2956943<? super E>>> immutableList, Set<Pair<C_9625670<?>, C_6869777>> set
    ) {
        this.f_2017843.put(c_2900586, set);
        immutableList.forEach(
            pair -> this.f_7366320
                .computeIfAbsent(pair.getFirst(), integer -> Maps.newHashMap())
                .computeIfAbsent(c_2900586, c_2900586xx -> Sets.newLinkedHashSet())
                .add((C_2956943<? super E>)pair.getSecond())
        );
    }

    public boolean m_4998852(C_2900586 c_2900586) {
        return this.f_1252015.contains(c_2900586);
    }

    public C_9009409<E> m_1093229() {
        C_9009409<E> c_9009409 = new C_9009409<>(this.f_9563613.keySet(), this.f_4749640.keySet(), new Dynamic<>(NbtOps.INSTANCE, new NbtCompound()));
        this.f_9563613.forEach((c_9625670, optional) -> optional.ifPresent(object -> {
            Optional var10000 = c_9009409.f_9563613.put((C_9625670<?>)c_9625670, Optional.of(object));
        }));
        return c_9009409;
    }

    public void m_6177595(ServerWorld serverWorld, E livingEntity) {
        this.m_9302779(serverWorld, livingEntity);
        this.m_5669322(serverWorld, livingEntity);
        this.m_5013312(serverWorld, livingEntity);
    }

    public void m_2088611(ServerWorld serverWorld, E livingEntity) {
        long l = livingEntity.world.getTime();
        this.m_5748595().forEach(c_2956943 -> c_2956943.m_9728186(serverWorld, livingEntity, l));
    }

    @Override
    public <T> T m_0868415(DynamicOps<T> dynamicOps) {
        T object = dynamicOps.createMap(
            this.f_9563613
                .entrySet()
                .stream()
                .filter(entry -> entry.getKey().m_5081229().isPresent() && entry.getValue().isPresent())
                .map(
                    entry -> Pair.of(dynamicOps.createString(entry.getKey().m_4993580().toString()), ((C_1106167)entry.getValue().get()).m_0868415(dynamicOps))
                )
                .collect(Collectors.toMap(Pair::getFirst, Pair::getSecond))
        );
        return dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("memories"), object));
    }

    private void m_9302779(ServerWorld serverWorld, E livingEntity) {
        this.f_4749640
            .values()
            .stream()
            .filter(c_0209968 -> c_0209968.m_4171322(serverWorld, livingEntity))
            .forEach(c_0209968 -> c_0209968.m_6918443(serverWorld, livingEntity));
    }

    private void m_5669322(ServerWorld serverWorld, E livingEntity) {
        long l = serverWorld.getTime();
        this.f_7366320
            .values()
            .stream()
            .flatMap(map -> map.entrySet().stream())
            .filter(entry -> this.f_1252015.contains(entry.getKey()))
            .map(Entry::getValue)
            .flatMap(Collection::stream)
            .filter(c_2956943 -> c_2956943.m_4485686() == C_2956943.C_1099498.f_4099688)
            .forEach(c_2956943 -> c_2956943.m_8170809(serverWorld, livingEntity, l));
    }

    private void m_5013312(ServerWorld serverWorld, E livingEntity) {
        long l = serverWorld.getTime();
        this.m_5748595().forEach(c_2956943 -> c_2956943.m_3754711(serverWorld, livingEntity, l));
    }

    private boolean m_5226831(C_2900586 c_2900586) {
        return this.f_2017843.get(c_2900586).stream().allMatch(pair -> {
            C_9625670<?> c_9625670 = pair.getFirst();
            C_6869777 c_6869777 = pair.getSecond();
            return this.m_5561431(c_9625670, c_6869777);
        });
    }

    private boolean m_8008011(Object object) {
        return object instanceof Collection && ((Collection)object).isEmpty();
    }
}

