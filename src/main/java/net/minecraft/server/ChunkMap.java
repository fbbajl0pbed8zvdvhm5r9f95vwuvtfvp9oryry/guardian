package net.minecraft.server;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.IntSupplier;
import net.minecraft.unmapped.C_04050123;
import net.minecraft.unmapped.C_14553362;
import net.minecraft.unmapped.C_23010493;
import net.minecraft.unmapped.C_27540468;
import net.minecraft.unmapped.C_38572019;
import net.minecraft.unmapped.C_60332046;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkNibbleStorage;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChunkMap extends C_04050123 implements AutoCloseable {
    private static final Logger f_97466611 = LogManager.getLogger();
    private final C_38572019<Runnable> f_31346825;
    private final ObjectList<Pair<ChunkMap.C_12911519, Runnable>> f_70618003 = new ObjectArrayList<>();
    private final C_60332046 f_06988845;
    private final C_27540468 f_01138237;
    private final C_38572019<Runnable> f_86964727;
    private volatile int f_36130631 = 5;

    public ChunkMap(C_23010493 c_23010493, C_60332046 c_60332046, boolean bl, Executor executor, C_27540468 c_27540468, C_38572019<Runnable> c_38572019) {
        super(c_23010493, true, bl);
        this.f_06988845 = c_60332046;
        this.f_01138237 = c_27540468;
        this.f_86964727 = c_38572019;
        this.f_31346825 = C_38572019.m_29112897(executor, "lightWork");
    }

    @Override
    public void close() {
        this.f_31346825.close();
    }

    @Override
    public int m_21235404(int i, boolean bl, boolean bl2) {
        throw new UnsupportedOperationException("Ran authomatically on a different thread!");
    }

    @Override
    public void m_53998397(BlockPos blockPos, int i) {
        throw new UnsupportedOperationException("Ran authomatically on a different thread!");
    }

    @Override
    public void m_19826746(BlockPos blockPos) {
        this.m_27827291(blockPos.getX() >> 4, blockPos.getZ() >> 4, ChunkMap.C_12911519.POST_UPDATE, () -> super.m_19826746(blockPos));
    }

    @Override
    public void m_45169760(int i, int j, int k, boolean bl) {
        this.m_63433597(i, k, () -> 0, ChunkMap.C_12911519.PRE_UPDATE, () -> super.m_45169760(i, j, k, bl));
    }

    @Override
    public void m_60985086(int i, int j, boolean bl) {
        this.m_27827291(i, j, ChunkMap.C_12911519.PRE_UPDATE, () -> super.m_60985086(i, j, bl));
    }

    @Override
    public void m_99490266(LightType lightType, int i, int j, int k, ChunkNibbleStorage chunkNibbleStorage) {
        this.m_27827291(i, k, ChunkMap.C_12911519.PRE_UPDATE, () -> super.m_99490266(lightType, i, j, k, chunkNibbleStorage));
    }

    private void m_27827291(int i, int j, ChunkMap.C_12911519 c_12911519, Runnable runnable) {
        this.m_63433597(i, j, () -> Math.min(this.f_06988845.m_97868794(ChunkPos.toLong(i, j)), C_14553362.f_15873912 - 1), c_12911519, runnable);
    }

    private void m_63433597(int i, int j, IntSupplier intSupplier, ChunkMap.C_12911519 c_12911519, Runnable runnable) {
        this.f_01138237.m_59621498(this.f_86964727, () -> this.f_31346825.m_60618623(() -> {
            this.f_70618003.add(Pair.of(c_12911519, runnable));
            if (this.f_70618003.size() >= this.f_36130631) {
                this.m_24100397();
            }
        }), new ChunkPos(i, j), intSupplier);
    }

    public CompletableFuture<ChunkAccess> m_08275675(ChunkAccess chunkAccess, int i, int j, boolean bl) {
        this.m_27827291(i, j, ChunkMap.C_12911519.PRE_UPDATE, () -> {
            if (!bl) {
                super.m_60985086(i, j, false);
            }

            WorldChunkSection[] worldChunkSections = chunkAccess.getSections();

            for (int k = 0; k < 16; k++) {
                WorldChunkSection worldChunkSection = worldChunkSections[k];
                boolean bl2 = worldChunkSection == WorldChunk.EMPTY || worldChunkSection.isEmpty();
                if (!bl2) {
                    super.m_45169760(i, k, j, false);
                }
            }

            if (!bl) {
                chunkAccess.getLights().forEach(blockPos -> super.m_53998397(blockPos, chunkAccess.getBlockLight(blockPos)));
            }
        });
        return CompletableFuture.supplyAsync(() -> chunkAccess, runnable -> this.m_27827291(i, j, ChunkMap.C_12911519.POST_UPDATE, runnable));
    }

    public void m_20819690() {
        this.f_31346825.m_60618623(this::m_24100397);
    }

    private void m_24100397() {
        if (!this.f_70618003.isEmpty() || super.m_56287915()) {
            int i = Math.min(this.f_70618003.size(), this.f_36130631);
            ObjectListIterator<Pair<ChunkMap.C_12911519, Runnable>> objectListIterator = this.f_70618003.iterator();

            int j;
            for (j = 0; objectListIterator.hasNext() && j < i; j++) {
                Pair<ChunkMap.C_12911519, Runnable> pair = objectListIterator.next();
                if (pair.getFirst() == ChunkMap.C_12911519.PRE_UPDATE) {
                    pair.getSecond().run();
                }
            }

            objectListIterator.back(j);
            super.m_21235404(Integer.MAX_VALUE, true, true);

            for (int var5 = 0; objectListIterator.hasNext() && var5 < i; var5++) {
                Pair<ChunkMap.C_12911519, Runnable> pair2 = objectListIterator.next();
                if (pair2.getFirst() == ChunkMap.C_12911519.POST_UPDATE) {
                    pair2.getSecond().run();
                }

                objectListIterator.remove();
            }

            this.m_20819690();
        }
    }

    public void m_53375474(int i) {
        this.f_36130631 = i;
    }

    enum C_12911519 {
        PRE_UPDATE,
        POST_UPDATE;
    }
}

