package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.SectionPos;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_82261543 implements C_32694969 {
    private static final Logger f_97236962 = LogManager.getLogger();
    private final Short2ObjectMap<C_86523096> f_92381736 = new Short2ObjectOpenHashMap<>();
    private final Map<C_99937716, Set<C_86523096>> f_42031970 = Maps.newHashMap();
    private final Runnable f_29580988;

    public C_82261543(Runnable runnable) {
        this.f_29580988 = runnable;
    }

    public <T> C_82261543(Runnable runnable, Dynamic<T> dynamic) {
        this(runnable);
        dynamic.asStream().forEach(dynamicx -> {
            C_86523096 c_86523096 = new C_86523096(dynamicx, runnable);
            this.f_92381736.put(SectionPos.blockToLocalPos(c_86523096.m_24181449()), c_86523096);
            this.f_42031970.computeIfAbsent(c_86523096.m_02431525(), c_99937716 -> Sets.newHashSet()).add(c_86523096);
        });
    }

    public Stream<C_86523096> m_58575556(Predicate<C_99937716> predicate, C_94545702.C_69834923 c_69834923) {
        return this.f_42031970
            .entrySet()
            .stream()
            .filter(entry -> predicate.test(entry.getKey()))
            .flatMap(entry -> entry.getValue().stream())
            .filter(c_69834923.m_08531326());
    }

    public void m_03079272(BlockPos blockPos, C_99937716 c_99937716) {
        short s = SectionPos.blockToLocalPos(blockPos);
        C_86523096 c_86523096 = this.f_92381736.get(s);
        if (c_86523096 != null) {
            if (!c_99937716.equals(c_86523096.m_02431525())) {
                throw new IllegalStateException("POI data mismatch: already registered at " + blockPos);
            }
        } else {
            C_86523096 c_865230962 = new C_86523096(blockPos, c_99937716, this.f_29580988);
            this.f_92381736.put(s, c_865230962);
            this.f_42031970.computeIfAbsent(c_99937716, c_99937716x -> Sets.newHashSet()).add(c_865230962);
            f_97236962.debug(String.format("Added POI of type %s @ %s", c_99937716, blockPos));
            this.f_29580988.run();
        }
    }

    public void m_64205676(BlockPos blockPos) {
        C_86523096 c_86523096 = this.f_92381736.remove(SectionPos.blockToLocalPos(blockPos));
        if (c_86523096 == null) {
            f_97236962.error("POI data mismatch: never registered at " + blockPos);
        } else {
            this.f_42031970.get(c_86523096.m_02431525()).remove(c_86523096);
            f_97236962.debug(String.format("Removed POI of type %s @ %s", c_86523096.m_02431525(), c_86523096.m_24181449()));
            this.f_29580988.run();
        }
    }

    public boolean m_18996856(BlockPos blockPos) {
        C_86523096 c_86523096 = this.f_92381736.get(SectionPos.blockToLocalPos(blockPos));
        if (c_86523096 == null) {
            throw new IllegalStateException("POI never registered at " + blockPos);
        }

        boolean bl = c_86523096.m_27971950();
        this.f_29580988.run();
        return bl;
    }

    public boolean m_64079618(BlockPos blockPos, Predicate<C_99937716> predicate) {
        short s = SectionPos.blockToLocalPos(blockPos);
        C_86523096 c_86523096 = this.f_92381736.get(s);
        return c_86523096 != null && predicate.test(c_86523096.m_02431525());
    }

    public Optional<C_99937716> m_50471046(BlockPos blockPos) {
        short s = SectionPos.blockToLocalPos(blockPos);
        C_86523096 c_86523096 = this.f_92381736.get(s);
        return c_86523096 != null ? Optional.of(c_86523096.m_02431525()) : Optional.empty();
    }

    @Override
    public <T> T m_66868116(DynamicOps<T> dynamicOps) {
        return dynamicOps.createList(this.f_92381736.values().stream().map(c_86523096 -> c_86523096.m_66868116(dynamicOps)));
    }
}

