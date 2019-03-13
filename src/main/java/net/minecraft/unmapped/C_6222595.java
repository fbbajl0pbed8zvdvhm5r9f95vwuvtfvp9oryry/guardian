package net.minecraft.unmapped;

import com.mojang.datafixers.Dynamic;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import java.io.File;
import java.io.IOException;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import javax.annotation.Nullable;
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

    public C_6222595(File file, BiFunction<Runnable, Dynamic<?>, R> biFunction, Function<Runnable, R> function) {
        super(file);
        this.f_9140576 = biFunction;
        this.f_7306672 = function;
    }

    protected void m_1340669(BooleanSupplier booleanSupplier) {
        while (!this.f_5827461.isEmpty() && booleanSupplier.getAsBoolean()) {
            ChunkPos chunkPos = SectionPos.fromLong(this.f_5827461.firstLong()).toChunkPos();
            NbtCompound nbtCompound = new NbtCompound();

            for (int i = 0; i < 16; i++) {
                long l = SectionPos.of(chunkPos, i).toLong();
                this.f_5827461.remove(l);
                Optional<R> optional = this.f_5875254.get(l);
                if (optional != null && optional.isPresent()) {
                    nbtCompound.put(Integer.toString(i), optional.get().m_0868415(NbtOps.INSTANCE));
                }
            }

            try {
                this.m_2859614(chunkPos, nbtCompound);
            } catch (IOException iOException) {
                f_0245073.error("Error writing data to disk", iOException);
            }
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
        try {
            NbtCompound nbtCompound = this.m_3127405(chunkPos);

            for (int i = 0; i < 16; i++) {
                long l = SectionPos.of(chunkPos, i).toLong();
                this.f_5875254.put(l, Optional.empty());
                if (nbtCompound != null) {
                    try {
                        NbtElement nbtElement = nbtCompound.get(Integer.toString(i));
                        if (nbtElement != null) {
                            this.f_5875254.put(l, Optional.of(this.f_9140576.apply(() -> this.m_3716717(l), new Dynamic<>(NbtOps.INSTANCE, nbtElement))));
                            this.m_1682345(l);
                        }
                    } catch (NumberFormatException numberFormatException) {
                        f_0245073.error("Error reading data from disk", numberFormatException);
                    }
                }
            }
        } catch (IOException iOException) {
            f_0245073.error("Error reading data from disk", iOException);
        }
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
}

