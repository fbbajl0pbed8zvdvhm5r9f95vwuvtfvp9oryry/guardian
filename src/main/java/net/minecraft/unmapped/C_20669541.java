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

public class C_20669541<R extends C_32694969> extends RegionIo {
    private static final Logger f_78269616 = LogManager.getLogger();
    private final Long2ObjectMap<Optional<R>> f_62057738 = new Long2ObjectOpenHashMap<>();
    private final LongLinkedOpenHashSet f_22020301 = new LongLinkedOpenHashSet();
    private final BiFunction<Runnable, Dynamic<?>, R> f_79167868;
    private final Function<Runnable, R> f_49733788;

    public C_20669541(File file, BiFunction<Runnable, Dynamic<?>, R> biFunction, Function<Runnable, R> function) {
        super(file);
        this.f_79167868 = biFunction;
        this.f_49733788 = function;
    }

    protected void m_60023528(BooleanSupplier booleanSupplier) {
        while (!this.f_22020301.isEmpty() && booleanSupplier.getAsBoolean()) {
            ChunkPos chunkPos = SectionPos.fromLong(this.f_22020301.firstLong()).toChunkPos();
            NbtCompound nbtCompound = new NbtCompound();

            for (int i = 0; i < 16; i++) {
                long l = SectionPos.of(chunkPos, i).toLong();
                this.f_22020301.remove(l);
                Optional<R> optional = this.f_62057738.get(l);
                if (optional != null && optional.isPresent()) {
                    nbtCompound.put(Integer.toString(i), optional.get().m_66868116(NbtOps.INSTANCE));
                }
            }

            try {
                this.m_69077461(chunkPos, nbtCompound);
            } catch (IOException iOException) {
                f_78269616.error("Error writing data to disk", iOException);
            }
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
        try {
            NbtCompound nbtCompound = this.m_46246189(chunkPos);

            for (int i = 0; i < 16; i++) {
                long l = SectionPos.of(chunkPos, i).toLong();
                this.f_62057738.put(l, Optional.empty());
                if (nbtCompound != null) {
                    try {
                        NbtElement nbtElement = nbtCompound.get(Integer.toString(i));
                        if (nbtElement != null) {
                            this.f_62057738.put(l, Optional.of(this.f_79167868.apply(() -> this.m_62874200(l), new Dynamic<>(NbtOps.INSTANCE, nbtElement))));
                            this.m_16482071(l);
                        }
                    } catch (NumberFormatException numberFormatException) {
                        f_78269616.error("Error reading data from disk", numberFormatException);
                    }
                }
            }
        } catch (IOException iOException) {
            f_78269616.error("Error reading data from disk", iOException);
        }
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
}

