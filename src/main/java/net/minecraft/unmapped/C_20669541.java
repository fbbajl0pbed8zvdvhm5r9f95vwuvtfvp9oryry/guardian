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

public class C_20669541<R extends C_32694969> extends RegionIo {
    private static final Logger f_78269616 = LogManager.getLogger();
    private final Long2ObjectMap<Optional<R>> f_62057738 = new Long2ObjectOpenHashMap<>();
    private final LongLinkedOpenHashSet f_22020301 = new LongLinkedOpenHashSet();
    private final BiFunction<Runnable, Dynamic<?>, R> f_79167868;
    private final Function<Runnable, R> f_49733788;
    private final DataFixer f_44225303;
    private final C_49339849 f_29099707;

    public C_20669541(File file, BiFunction<Runnable, Dynamic<?>, R> biFunction, Function<Runnable, R> function, DataFixer dataFixer, C_49339849 c_49339849) {
        super(file);
        this.f_79167868 = biFunction;
        this.f_49733788 = function;
        this.f_44225303 = dataFixer;
        this.f_29099707 = c_49339849;
    }

    protected void m_60023528(BooleanSupplier booleanSupplier) {
        while (!this.f_22020301.isEmpty() && booleanSupplier.getAsBoolean()) {
            ChunkPos chunkPos = SectionPos.fromLong(this.f_22020301.firstLong()).toChunkPos();
            this.m_40629500(chunkPos);
        }
    }

    @Nullable
    protected Optional<R> m_76353228(long l) {
        return this.f_62057738.get(l);
    }

    protected Optional<R> m_86088926(long l) {
        SectionPos sectionPos = SectionPos.fromLong(l);
        if (this.m_16103851(sectionPos)) {
            return Optional.empty();
        } else {
            Optional<R> optional = this.m_76353228(l);
            if (optional != null) {
                return optional;
            } else {
                this.m_73060806(sectionPos.toChunkPos());
                optional = this.m_76353228(l);
                if (optional == null) {
                    throw new IllegalStateException();
                } else {
                    return optional;
                }
            }
        }
    }

    protected boolean m_16103851(SectionPos sectionPos) {
        return World.m_24420795(SectionPos.sectionToBlockCoord(sectionPos.y()));
    }

    protected R m_21978066(long l) {
        Optional<R> optional = this.m_86088926(l);
        if (optional.isPresent()) {
            return optional.get();
        }

        R c_32694969 = this.f_49733788.apply(() -> this.m_62874200(l));
        this.f_62057738.put(l, Optional.of(c_32694969));
        return c_32694969;
    }

    private void m_73060806(ChunkPos chunkPos) {
        this.m_73924146(chunkPos, NbtOps.INSTANCE, this.m_49937340(chunkPos));
    }

    @Nullable
    private NbtCompound m_49937340(ChunkPos chunkPos) {
        try {
            return this.m_46246189(chunkPos);
        } catch (IOException iOException) {
            f_78269616.error("Error reading chunk {} data from disk", chunkPos, iOException);
            return null;
        }
    }

    private <T> void m_73924146(ChunkPos chunkPos, DynamicOps<T> dynamicOps, @Nullable T object) {
        if (object == null) {
            for (int i = 0; i < 16; i++) {
                this.f_62057738.put(SectionPos.of(chunkPos, i).toLong(), Optional.empty());
            }
        } else {
            Dynamic<T> dynamic = new Dynamic<>(dynamicOps, object);
            int j = m_44027392(dynamic);
            int k = SharedConstants.m_66841122().getWorldVersion();
            boolean bl = j != k;
            Dynamic<T> dynamic2 = this.f_44225303.update(this.f_29099707.m_80683953(), dynamic, j, k);
            OptionalDynamic<T> optionalDynamic = dynamic2.get("Sections");

            for (int l = 0; l < 16; l++) {
                long m = SectionPos.of(chunkPos, l).toLong();
                Optional<R> optional = optionalDynamic.get(Integer.toString(l))
                    .get()
                    .map(dynamicx -> this.f_79167868.apply(() -> this.m_62874200(m), dynamicx));
                this.f_62057738.put(m, optional);
                optional.ifPresent(c_32694969 -> {
                    this.m_16482071(m);
                    if (bl) {
                        this.m_62874200(m);
                    }
                });
            }
        }
    }

    private void m_40629500(ChunkPos chunkPos) {
        Dynamic<NbtElement> dynamic = this.m_87460198(chunkPos, NbtOps.INSTANCE);
        NbtElement nbtElement = dynamic.getValue();
        if (nbtElement instanceof NbtCompound) {
            try {
                this.m_69077461(chunkPos, (NbtCompound)nbtElement);
            } catch (IOException iOException) {
                f_78269616.error("Error writing data to disk", iOException);
            }
        } else {
            f_78269616.error("Expected compound tag, got {}", nbtElement);
        }
    }

    private <T> Dynamic<T> m_87460198(ChunkPos chunkPos, DynamicOps<T> dynamicOps) {
        Map<T, T> map = Maps.newHashMap();

        for (int i = 0; i < 16; i++) {
            long l = SectionPos.of(chunkPos, i).toLong();
            this.f_22020301.remove(l);
            Optional<R> optional = this.f_62057738.get(l);
            if (optional != null && optional.isPresent()) {
                map.put(dynamicOps.createString(Integer.toString(i)), optional.get().m_66868116(dynamicOps));
            }
        }

        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("Sections"),
                    dynamicOps.createMap(map),
                    dynamicOps.createString("DataVersion"),
                    dynamicOps.createInt(SharedConstants.m_66841122().getWorldVersion())
                )
            )
        );
    }

    protected void m_16482071(long l) {
    }

    protected void m_62874200(long l) {
        Optional<R> optional = this.f_62057738.get(l);
        if (optional != null && optional.isPresent()) {
            this.f_22020301.add(l);
        } else {
            f_78269616.warn("No data for position: {}", SectionPos.fromLong(l));
        }
    }

    private static int m_44027392(Dynamic<?> dynamic) {
        return dynamic.get("DataVersion").asNumber().orElse(1945).intValue();
    }

    public void m_76401758(ChunkPos chunkPos) {
        if (!this.f_22020301.isEmpty()) {
            for (int i = 0; i < 16; i++) {
                long l = SectionPos.of(chunkPos, i).toLong();
                if (this.f_22020301.contains(l)) {
                    this.m_40629500(chunkPos);
                    return;
                }
            }
        }
    }
}

