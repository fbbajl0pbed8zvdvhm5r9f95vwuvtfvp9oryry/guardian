package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.OptionalDynamic;
import com.mojang.datafixers.types.DynamicOps;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.SectionPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.storage.RegionIo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_6222595<R extends C_1106167> extends RegionIo {
    private static final Logger f_0245073 = LogManager.getLogger();
    private final Long2ObjectMap<Optional<R>> f_5875254 = new Long2ObjectOpenHashMap<>();
    private final LongLinkedOpenHashSet f_5827461 = new LongLinkedOpenHashSet();
    private final BiFunction<Runnable, Dynamic<?>, R> f_9140576;
    private final Function<Runnable, R> f_7306672;
    private final DataFixer f_6927883;
    private final C_2536913 f_5444194;

    public C_6222595(File file, BiFunction<Runnable, Dynamic<?>, R> biFunction, Function<Runnable, R> function, DataFixer dataFixer, C_2536913 c_2536913) {
        super(file);
        this.f_9140576 = biFunction;
        this.f_7306672 = function;
        this.f_6927883 = dataFixer;
        this.f_5444194 = c_2536913;
    }

    protected void m_1340669(BooleanSupplier booleanSupplier) {
        while (!this.f_5827461.isEmpty() && booleanSupplier.getAsBoolean()) {
            ChunkPos chunkPos = SectionPos.fromLong(this.f_5827461.firstLong()).toChunkPos();
            this.m_4525190(chunkPos);
        }
    }

    @Nullable
    protected Optional<R> m_1647069(long l) {
        return this.f_5875254.get(l);
    }

    protected Optional<R> m_6105818(long l) {
        SectionPos sectionPos = SectionPos.fromLong(l);
        if (this.m_3731708(sectionPos)) {
            return Optional.empty();
        } else {
            Optional<R> optional = this.m_1647069(l);
            if (optional != null) {
                return optional;
            } else {
                this.m_9901912(sectionPos.toChunkPos());
                optional = this.m_1647069(l);
                if (optional == null) {
                    throw new IllegalStateException();
                } else {
                    return optional;
                }
            }
        }
    }

    protected boolean m_3731708(SectionPos sectionPos) {
        return World.m_1227698(SectionPos.sectionToBlockCoord(sectionPos.y()));
    }

    protected R m_2564937(long l) {
        Optional<R> optional = this.m_6105818(l);
        if (optional.isPresent()) {
            return optional.get();
        }

        R c_1106167 = this.f_7306672.apply(() -> this.m_3716717(l));
        this.f_5875254.put(l, Optional.of(c_1106167));
        return c_1106167;
    }

    private void m_9901912(ChunkPos chunkPos) {
        this.m_4984216(chunkPos, NbtOps.INSTANCE, this.m_7137901(chunkPos));
    }

    @Nullable
    private NbtCompound m_7137901(ChunkPos chunkPos) {
        try {
            return this.m_3127405(chunkPos);
        } catch (IOException iOException) {
            f_0245073.error("Error reading chunk {} data from disk", chunkPos, iOException);
            return null;
        }
    }

    private <T> void m_4984216(ChunkPos chunkPos, DynamicOps<T> dynamicOps, @Nullable T object) {
        if (object == null) {
            for (int i = 0; i < 16; i++) {
                this.f_5875254.put(SectionPos.of(chunkPos, i).toLong(), Optional.empty());
            }
        } else {
            Dynamic<T> dynamic = new Dynamic<>(dynamicOps, object);
            int j = m_5627955(dynamic);
            int k = SharedConstants.m_0171173().getWorldVersion();
            boolean bl = j != k;
            Dynamic<T> dynamic2 = this.f_6927883.update(this.f_5444194.m_2097804(), dynamic, j, k);
            OptionalDynamic<T> optionalDynamic = dynamic2.get("Sections");

            for (int l = 0; l < 16; l++) {
                long m = SectionPos.of(chunkPos, l).toLong();
                Optional<R> optional = optionalDynamic.get(Integer.toString(l)).get().map(dynamicx -> this.f_9140576.apply(() -> this.m_3716717(m), dynamicx));
                this.f_5875254.put(m, optional);
                optional.ifPresent(c_1106167 -> {
                    this.m_1682345(m);
                    if (bl) {
                        this.m_3716717(m);
                    }
                });
            }
        }
    }

    private void m_4525190(ChunkPos chunkPos) {
        Dynamic<NbtElement> dynamic = this.m_4222078(chunkPos, NbtOps.INSTANCE);
        NbtElement nbtElement = dynamic.getValue();
        if (nbtElement instanceof NbtCompound) {
            try {
                this.m_2859614(chunkPos, (NbtCompound)nbtElement);
            } catch (IOException iOException) {
                f_0245073.error("Error writing data to disk", iOException);
            }
        } else {
            f_0245073.error("Expected compound tag, got {}", nbtElement);
        }
    }

    private <T> Dynamic<T> m_4222078(ChunkPos chunkPos, DynamicOps<T> dynamicOps) {
        Map<T, T> map = Maps.newHashMap();

        for (int i = 0; i < 16; i++) {
            long l = SectionPos.of(chunkPos, i).toLong();
            this.f_5827461.remove(l);
            Optional<R> optional = this.f_5875254.get(l);
            if (optional != null && optional.isPresent()) {
                map.put(dynamicOps.createString(Integer.toString(i)), optional.get().m_0868415(dynamicOps));
            }
        }

        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("Sections"),
                    dynamicOps.createMap(map),
                    dynamicOps.createString("DataVersion"),
                    dynamicOps.createInt(SharedConstants.m_0171173().getWorldVersion())
                )
            )
        );
    }

    protected void m_1682345(long l) {
    }

    protected void m_3716717(long l) {
        Optional<R> optional = this.f_5875254.get(l);
        if (optional != null && optional.isPresent()) {
            this.f_5827461.add(l);
        } else {
            f_0245073.warn("No data for position: {}", SectionPos.fromLong(l));
        }
    }

    private static int m_5627955(Dynamic<?> dynamic) {
        return dynamic.get("DataVersion").asNumber().orElse(1945).intValue();
    }

    public void m_5431152(ChunkPos chunkPos) {
        if (!this.f_5827461.isEmpty()) {
            for (int i = 0; i < 16; i++) {
                long l = SectionPos.of(chunkPos, i).toLong();
                if (this.f_5827461.contains(l)) {
                    this.m_4525190(chunkPos);
                    return;
                }
            }
        }
    }
}

