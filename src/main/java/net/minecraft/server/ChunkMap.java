package net.minecraft.server;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.IntSupplier;
import javax.annotation.Nullable;
import net.minecraft.unmapped.C_4983465;
import net.minecraft.unmapped.C_5079592;
import net.minecraft.unmapped.C_5409725;
import net.minecraft.unmapped.C_6600273;
import net.minecraft.unmapped.C_6792903;
import net.minecraft.unmapped.C_7154685;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.SectionPos;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkNibbleStorage;
import net.minecraft.world.chunk.WorldChunkSection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChunkMap extends C_5079592 implements AutoCloseable {
    private static final Logger f_8884322 = LogManager.getLogger();
    private final C_7154685<Runnable> f_9636326;
    private final ObjectList<Pair<ChunkMap.C_3698642, Runnable>> f_0529670 = new ObjectArrayList<>();
    private final C_6792903 f_7211200;
    private final C_6600273<C_5409725.C_6769437<Runnable>> f_6834561;
    private volatile int f_2235607 = 5;
    private final AtomicBoolean f_5351068 = new AtomicBoolean();

    public ChunkMap(C_4983465 c_4983465, C_6792903 c_6792903, boolean bl, C_7154685<Runnable> c_7154685, C_6600273<C_5409725.C_6769437<Runnable>> c_6600273) {
        super(c_4983465, true, bl);
        this.f_7211200 = c_6792903;
        this.f_6834561 = c_6600273;
        this.f_9636326 = c_7154685;
    }

    @Override
    public void close() {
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
        BlockPos blockPos2 = blockPos.immutable();
        this.m_1924295(
            blockPos.getX() >> 4,
            blockPos.getZ() >> 4,
            ChunkMap.C_3698642.f_2625626,
            Utils.m_5481761(() -> super.m_2065530(blockPos2), () -> "checkBlock " + blockPos2)
        );
    }

    protected void m_5296912(ChunkPos chunkPos) {
        this.m_7301876(chunkPos.x, chunkPos.z, () -> 0, ChunkMap.C_3698642.f_2723406, Utils.m_5481761(() -> {
            super.m_1948259(chunkPos, false);
            super.m_0306347(chunkPos, false);

            for (int i = -1; i < 17; i++) {
                super.m_2414596(LightType.BLOCK, SectionPos.of(chunkPos, i), null);
                super.m_2414596(LightType.SKY, SectionPos.of(chunkPos, i), null);
            }

            for (int j = 0; j < 16; j++) {
                super.m_3567210(SectionPos.of(chunkPos, j), true);
            }
        }, () -> "updateChunkStatus " + chunkPos + " " + true));
    }

    @Override
    public void m_3567210(SectionPos sectionPos, boolean bl) {
        this.m_7301876(
            sectionPos.x(),
            sectionPos.z(),
            () -> 0,
            ChunkMap.C_3698642.f_2723406,
            Utils.m_5481761(() -> super.m_3567210(sectionPos, bl), () -> "updateSectionStatus " + sectionPos + " " + bl)
        );
    }

    @Override
    public void m_0306347(ChunkPos chunkPos, boolean bl) {
        this.m_1924295(
            chunkPos.x,
            chunkPos.z,
            ChunkMap.C_3698642.f_2723406,
            Utils.m_5481761(() -> super.m_0306347(chunkPos, bl), () -> "enableLight " + chunkPos + " " + bl)
        );
    }

    @Override
    public void m_2414596(LightType lightType, SectionPos sectionPos, @Nullable ChunkNibbleStorage chunkNibbleStorage) {
        this.m_7301876(
            sectionPos.x(),
            sectionPos.z(),
            () -> 0,
            ChunkMap.C_3698642.f_2723406,
            Utils.m_5481761(() -> super.m_2414596(lightType, sectionPos, chunkNibbleStorage), () -> "queueData " + sectionPos)
        );
    }

    private void m_1924295(int i, int j, ChunkMap.C_3698642 c_3698642, Runnable runnable) {
        this.m_7301876(i, j, this.f_7211200.m_6736554(ChunkPos.toLong(i, j)), c_3698642, runnable);
    }

    private void m_7301876(int i, int j, IntSupplier intSupplier, ChunkMap.C_3698642 c_3698642, Runnable runnable) {
        this.f_6834561.tell(C_5409725.m_8601513(() -> {
            this.f_0529670.add(Pair.of(c_3698642, runnable));
            if (this.f_0529670.size() >= this.f_2235607) {
                this.m_9888070();
            }
        }, ChunkPos.toLong(i, j), intSupplier));
    }

    @Override
    public void m_1948259(ChunkPos chunkPos, boolean bl) {
        this.m_7301876(
            chunkPos.x, chunkPos.z, () -> 0, ChunkMap.C_3698642.f_2723406, Utils.m_5481761(() -> super.m_1948259(chunkPos, bl), () -> "retainData " + chunkPos)
        );
    }

    public CompletableFuture<ChunkAccess> m_9701677(ChunkAccess chunkAccess, boolean bl) {
        ChunkPos chunkPos = chunkAccess.getPos();
        chunkAccess.setUpdateHeightMaps(false);
        this.m_1924295(chunkPos.x, chunkPos.z, ChunkMap.C_3698642.f_2723406, Utils.m_5481761(() -> {
            WorldChunkSection[] worldChunkSections = chunkAccess.getSections();

            for (int i = 0; i < 16; i++) {
                WorldChunkSection worldChunkSection = worldChunkSections[i];
                if (!WorldChunkSection.m_4623511(worldChunkSection)) {
                    super.m_3567210(SectionPos.of(chunkPos, i), false);
                }
            }

            super.m_0306347(chunkPos, true);
            if (!bl) {
                chunkAccess.getLights().forEach(blockPos -> super.m_6088664(blockPos, chunkAccess.getBlockLight(blockPos)));
            }

            this.f_7211200.m_8010063(chunkPos);
        }, () -> "lightChunk " + chunkPos + " " + bl));
        return CompletableFuture.supplyAsync(() -> {
            chunkAccess.setUpdateHeightMaps(true);
            super.m_1948259(chunkPos, false);
            return chunkAccess;
        }, runnable -> this.m_1924295(chunkPos.x, chunkPos.z, ChunkMap.C_3698642.f_2625626, runnable));
    }

    public void m_8792114() {
        if ((!this.f_0529670.isEmpty() || super.m_9257012()) && this.f_5351068.compareAndSet(false, true)) {
            this.f_9636326.tell(() -> {
                this.m_9888070();
                this.f_5351068.set(false);
            });
        }
    }

    private void m_9888070() {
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
    }

    public void m_7166481(int i) {
        this.f_2235607 = i;
    }

    enum C_3698642 {
        f_2723406,
        f_2625626;
    }
}

