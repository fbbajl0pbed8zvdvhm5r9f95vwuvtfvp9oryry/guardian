package net.minecraft.server;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.IntSupplier;
import net.minecraft.unmapped.C_2369076;
import net.minecraft.unmapped.C_4983465;
import net.minecraft.unmapped.C_5079592;
import net.minecraft.unmapped.C_5409725;
import net.minecraft.unmapped.C_6792903;
import net.minecraft.unmapped.C_7154685;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkNibbleStorage;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChunkMap extends C_5079592 implements AutoCloseable {
    private static final Logger f_8884322 = LogManager.getLogger();
    private final C_7154685<Runnable> f_9636326;
    private final ObjectList<Pair<ChunkMap.C_3698642, Runnable>> f_0529670 = new ObjectArrayList<>();
    private final C_6792903 f_7211200;
    private final C_5409725 f_3876234;
    private final C_7154685<Runnable> f_6834561;
    private volatile int f_2235607 = 5;

    public ChunkMap(C_4983465 c_4983465, C_6792903 c_6792903, boolean bl, Executor executor, C_5409725 c_5409725, C_7154685<Runnable> c_7154685) {
        super(c_4983465, true, bl);
        this.f_7211200 = c_6792903;
        this.f_3876234 = c_5409725;
        this.f_6834561 = c_7154685;
        this.f_9636326 = C_7154685.m_6029101(executor, "lightWork");
    }

    @Override
    public void close() {
        this.f_9636326.close();
    }

    @Override
    public int m_6588904(int i, boolean bl, boolean bl2) {
        throw new UnsupportedOperationException("Ran authomatically on a different thread!");
    }

    @Override
    public void m_6088664(BlockPos blockPos, int i) {
        throw new UnsupportedOperationException("Ran authomatically on a different thread!");
    }

    @Override
    public void m_2065530(BlockPos blockPos) {
        this.m_1924295(blockPos.getX() >> 4, blockPos.getZ() >> 4, ChunkMap.C_3698642.f_2625626, () -> super.m_2065530(blockPos));
    }

    @Override
    public void m_3567210(int i, int j, int k, boolean bl) {
        this.m_7301876(i, k, () -> 0, ChunkMap.C_3698642.f_2723406, () -> super.m_3567210(i, j, k, bl));
    }

    @Override
    public void m_0306347(int i, int j, boolean bl) {
        this.m_1924295(i, j, ChunkMap.C_3698642.f_2723406, () -> super.m_0306347(i, j, bl));
    }

    @Override
    public void m_2414596(LightType lightType, int i, int j, int k, ChunkNibbleStorage chunkNibbleStorage) {
        this.m_1924295(i, k, ChunkMap.C_3698642.f_2723406, () -> super.m_2414596(lightType, i, j, k, chunkNibbleStorage));
    }

    private void m_1924295(int i, int j, ChunkMap.C_3698642 c_3698642, Runnable runnable) {
        this.m_7301876(i, j, () -> Math.min(this.f_7211200.m_7572405(ChunkPos.toLong(i, j)), C_2369076.f_9708739 - 1), c_3698642, runnable);
    }

    private void m_7301876(int i, int j, IntSupplier intSupplier, ChunkMap.C_3698642 c_3698642, Runnable runnable) {
        this.f_3876234.m_1783500(this.f_6834561, () -> this.f_9636326.m_6685206(() -> {
            this.f_0529670.add(Pair.of(c_3698642, runnable));
            if (this.f_0529670.size() >= this.f_2235607) {
                this.m_9888070();
            }
        }), new ChunkPos(i, j), intSupplier);
    }

    public CompletableFuture<ChunkAccess> m_9701677(ChunkAccess chunkAccess, int i, int j, boolean bl) {
        this.m_1924295(i, j, ChunkMap.C_3698642.f_2723406, () -> {
            if (!bl) {
                super.m_0306347(i, j, false);
            }

            WorldChunkSection[] worldChunkSections = chunkAccess.getSections();

            for (int k = 0; k < 16; k++) {
                WorldChunkSection worldChunkSection = worldChunkSections[k];
                boolean bl2 = worldChunkSection == WorldChunk.EMPTY || worldChunkSection.isEmpty();
                if (!bl2) {
                    super.m_3567210(i, k, j, false);
                }
            }

            if (!bl) {
                chunkAccess.getLights().forEach(blockPos -> super.m_6088664(blockPos, chunkAccess.getBlockLight(blockPos)));
            }
        });
        return CompletableFuture.supplyAsync(() -> chunkAccess, runnable -> this.m_1924295(i, j, ChunkMap.C_3698642.f_2625626, runnable));
    }

    public void m_8792114() {
        this.f_9636326.m_6685206(this::m_9888070);
    }

    private void m_9888070() {
        if (!this.f_0529670.isEmpty() || super.m_9257012()) {
            int i = Math.min(this.f_0529670.size(), this.f_2235607);
            ObjectListIterator<Pair<ChunkMap.C_3698642, Runnable>> objectListIterator = this.f_0529670.iterator();

            int j;
            for (j = 0; objectListIterator.hasNext() && j < i; j++) {
                Pair<ChunkMap.C_3698642, Runnable> pair = objectListIterator.next();
                if (pair.getFirst() == ChunkMap.C_3698642.f_2723406) {
                    pair.getSecond().run();
                }
            }

            objectListIterator.back(j);
            super.m_6588904(Integer.MAX_VALUE, true, true);

            for (int var5 = 0; objectListIterator.hasNext() && var5 < i; var5++) {
                Pair<ChunkMap.C_3698642, Runnable> pair2 = objectListIterator.next();
                if (pair2.getFirst() == ChunkMap.C_3698642.f_2625626) {
                    pair2.getSecond().run();
                }

                objectListIterator.remove();
            }

            this.m_8792114();
        }
    }

    public void m_7166481(int i) {
        this.f_2235607 = i;
    }

    enum C_3698642 {
        f_2723406,
        f_2625626;
    }
}

