package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.SectionPos;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_3782396 implements C_1106167 {
    private static final Logger f_0023897 = LogManager.getLogger();
    private final Short2ObjectMap<C_7624804> f_0319469 = new Short2ObjectOpenHashMap<>();
    private final Map<C_4402181, Set<C_7624804>> f_0350401 = Maps.newHashMap();
    private final Runnable f_0746564;
    private boolean f_0731029;

    public C_3782396(Runnable runnable) {
        this.f_0746564 = runnable;
        this.f_0731029 = true;
    }

    public <T> C_3782396(Runnable runnable, Dynamic<T> dynamic) {
        this.f_0746564 = runnable;

        try {
            this.f_0731029 = dynamic.get("Valid").asBoolean(false);
            dynamic.get("Records").asStream().forEach(dynamicx -> this.m_9169775(new C_7624804(dynamicx, runnable)));
        } catch (Exception exception) {
            f_0023897.error("Failed to load POI chunk", exception);
            this.m_7545211();
            this.f_0731029 = false;
        }
    }

    public Stream<C_7624804> m_3823240(Predicate<C_4402181> predicate, C_6863048.C_8566788 c_8566788) {
        return this.f_0350401
            .entrySet()
            .stream()
            .filter(entry -> predicate.test(entry.getKey()))
            .flatMap(entry -> entry.getValue().stream())
            .filter(c_8566788.m_7398215());
    }

    public void m_9866340(BlockPos blockPos, C_4402181 c_4402181) {
        if (this.m_9169775(new C_7624804(blockPos, c_4402181, this.f_0746564))) {
            f_0023897.debug(String.format("Added POI of type %s @ %s", c_4402181, blockPos));
            this.f_0746564.run();
        }
    }

    private boolean m_9169775(C_7624804 c_7624804) {
        BlockPos blockPos = c_7624804.m_9336560();
        C_4402181 c_4402181 = c_7624804.m_2794413();
        short s = SectionPos.blockToLocalPos(blockPos);
        C_7624804 c_76248042 = this.f_0319469.get(s);
        if (c_76248042 != null) {
            if (c_4402181.equals(c_76248042.m_2794413())) {
                return false;
            } else {
                throw new IllegalStateException("POI data mismatch: already registered at " + blockPos);
            }
        } else {
            this.f_0319469.put(s, c_7624804);
            this.f_0350401.computeIfAbsent(c_4402181, c_4402181x -> Sets.newHashSet()).add(c_7624804);
            return true;
        }
    }

    public void m_9291483(BlockPos blockPos) {
        C_7624804 c_7624804 = this.f_0319469.remove(SectionPos.blockToLocalPos(blockPos));
        if (c_7624804 == null) {
            f_0023897.error("POI data mismatch: never registered at " + blockPos);
        } else {
            this.f_0350401.get(c_7624804.m_2794413()).remove(c_7624804);
            f_0023897.debug(String.format("Removed POI of type %s @ %s", c_7624804.m_2794413(), c_7624804.m_9336560()));
            this.f_0746564.run();
        }
    }

    public boolean m_0220182(BlockPos blockPos) {
        C_7624804 c_7624804 = this.f_0319469.get(SectionPos.blockToLocalPos(blockPos));
        if (c_7624804 == null) {
            throw new IllegalStateException("POI never registered at " + blockPos);
        }

        boolean bl = c_7624804.m_3206026();
        this.f_0746564.run();
        return bl;
    }

    public boolean m_5928424(BlockPos blockPos, Predicate<C_4402181> predicate) {
        short s = SectionPos.blockToLocalPos(blockPos);
        C_7624804 c_7624804 = this.f_0319469.get(s);
        return c_7624804 != null && predicate.test(c_7624804.m_2794413());
    }

    public Optional<C_4402181> m_1501359(BlockPos blockPos) {
        short s = SectionPos.blockToLocalPos(blockPos);
        C_7624804 c_7624804 = this.f_0319469.get(s);
        return c_7624804 != null ? Optional.of(c_7624804.m_2794413()) : Optional.empty();
    }

    @Override
    public <T> T m_0868415(DynamicOps<T> dynamicOps) {
        T object = dynamicOps.createList(this.f_0319469.values().stream().map(c_7624804 -> c_7624804.m_0868415(dynamicOps)));
        return dynamicOps.createMap(
            ImmutableMap.of(dynamicOps.createString("Records"), object, dynamicOps.createString("Valid"), dynamicOps.createBoolean(this.f_0731029))
        );
    }

    public void m_2272458(Consumer<BiConsumer<BlockPos, C_4402181>> consumer) {
        if (!this.f_0731029) {
            Short2ObjectMap<C_7624804> short2ObjectMap = new Short2ObjectOpenHashMap<>(this.f_0319469);
            this.m_7545211();
            consumer.accept((blockPos, c_4402181) -> {
                short s = SectionPos.blockToLocalPos(blockPos);
                C_7624804 c_7624804 = short2ObjectMap.computeIfAbsent(s, i -> new C_7624804(blockPos, c_4402181, this.f_0746564));
                this.m_9169775(c_7624804);
            });
            this.f_0731029 = true;
            this.f_0746564.run();
        }
    }

    private void m_7545211() {
        this.f_0319469.clear();
        this.f_0350401.clear();
    }
}

