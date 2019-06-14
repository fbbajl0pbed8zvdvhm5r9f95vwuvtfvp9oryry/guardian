package net.minecraft.server;

import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.IntSupplier;
import javax.annotation.Nullable;
import net.minecraft.unmapped.C_04050123;
import net.minecraft.unmapped.C_23010493;
import net.minecraft.unmapped.C_27540468;
import net.minecraft.unmapped.C_38572019;
import net.minecraft.unmapped.C_60332046;
import net.minecraft.unmapped.C_70178026;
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

public class ChunkMap extends C_04050123 implements AutoCloseable {
    private static final Logger f_97466611 = LogManager.getLogger();
    private final C_38572019<Runnable> f_31346825;
    private final ObjectList<Pair<ChunkMap.C_12911519, Runnable>> f_70618003 = new ObjectArrayList<>();
    private final C_60332046 f_06988845;
    private final C_70178026<C_27540468.C_86767446<Runnable>> f_86964727;
    private volatile int f_36130631 = 5;
    private final AtomicBoolean f_89931766 = new AtomicBoolean();

    public ChunkMap(
        C_23010493 c_23010493, C_60332046 c_60332046, boolean bl, C_38572019<Runnable> c_38572019, C_70178026<C_27540468.C_86767446<Runnable>> c_70178026
    ) {
        super(c_23010493, true, bl);
        this.f_06988845 = c_60332046;
        this.f_86964727 = c_70178026;
        this.f_31346825 = c_38572019;
    }

    @Override
    public void close() {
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
        BlockPos blockPos2 = blockPos.immutable();
        this.m_27827291(
            blockPos.getX() >> 4,
            blockPos.getZ() >> 4,
            ChunkMap.C_12911519.POST_UPDATE,
            Utils.m_33086432(() -> super.m_19826746(blockPos2), () -> "checkBlock " + blockPos2)
        );
    }

    protected void m_99564577(ChunkPos chunkPos) {
        this.m_63433597(chunkPos.x, chunkPos.z, () -> 0, ChunkMap.C_12911519.PRE_UPDATE, Utils.m_33086432(() -> {
            super.m_78827258(chunkPos, false);
            super.m_60985086(chunkPos, false);

            for (int i = -1; i < 17; i++) {
                super.m_99490266(LightType.BLOCK, SectionPos.of(chunkPos, i), null);
                super.m_99490266(LightType.SKY, SectionPos.of(chunkPos, i), null);
            }

            for (int j = 0; j < 16; j++) {
                super.m_45169760(SectionPos.of(chunkPos, j), true);
            }
        }, () -> "updateChunkStatus " + chunkPos + " " + true));
    }

    @Override
    public void m_45169760(SectionPos sectionPos, boolean bl) {
        this.m_63433597(
            sectionPos.x(),
            sectionPos.z(),
            () -> 0,
            ChunkMap.C_12911519.PRE_UPDATE,
            Utils.m_33086432(() -> super.m_45169760(sectionPos, bl), () -> "updateSectionStatus " + sectionPos + " " + bl)
        );
    }

    @Override
    public void m_60985086(ChunkPos chunkPos, boolean bl) {
        this.m_27827291(
            chunkPos.x,
            chunkPos.z,
            ChunkMap.C_12911519.PRE_UPDATE,
            Utils.m_33086432(() -> super.m_60985086(chunkPos, bl), () -> "enableLight " + chunkPos + " " + bl)
        );
    }

    @Override
    public void m_99490266(LightType lightType, SectionPos sectionPos, @Nullable ChunkNibbleStorage chunkNibbleStorage) {
        this.m_63433597(
            sectionPos.x(),
            sectionPos.z(),
            () -> 0,
            ChunkMap.C_12911519.PRE_UPDATE,
            Utils.m_33086432(() -> super.m_99490266(lightType, sectionPos, chunkNibbleStorage), () -> "queueData " + sectionPos)
        );
    }

    private void m_27827291(int i, int j, ChunkMap.C_12911519 c_12911519, Runnable runnable) {
        this.m_63433597(i, j, this.f_06988845.m_60947495(ChunkPos.toLong(i, j)), c_12911519, runnable);
    }

    private void m_63433597(int i, int j, IntSupplier intSupplier, ChunkMap.C_12911519 c_12911519, Runnable runnable) {
        this.f_86964727.tell(C_27540468.m_41418943(() -> {
            this.f_70618003.add(Pair.of(c_12911519, runnable));
            if (this.f_70618003.size() >= this.f_36130631) {
                this.m_24100397();
            }
        }, ChunkPos.toLong(i, j), intSupplier));
    }

    @Override
    public void m_78827258(ChunkPos chunkPos, boolean bl) {
        this.m_63433597(
            chunkPos.x,
            chunkPos.z,
            () -> 0,
            ChunkMap.C_12911519.PRE_UPDATE,
            Utils.m_33086432(() -> super.m_78827258(chunkPos, bl), () -> "retainData " + chunkPos)
        );
    }

    public CompletableFuture<ChunkAccess> m_08275675(ChunkAccess chunkAccess, boolean bl) {
        ChunkPos chunkPos = chunkAccess.getPos();
        chunkAccess.setUpdateHeightMaps(false);
        this.m_27827291(chunkPos.x, chunkPos.z, ChunkMap.C_12911519.PRE_UPDATE, Utils.m_33086432(() -> {
            WorldChunkSection[] worldChunkSections = chunkAccess.getSections();

            for (int i = 0; i < 16; i++) {
                WorldChunkSection worldChunkSection = worldChunkSections[i];
                if (!WorldChunkSection.m_16309603(worldChunkSection)) {
                    super.m_45169760(SectionPos.of(chunkPos, i), false);
                }
            }

            super.m_60985086(chunkPos, true);
            if (!bl) {
                chunkAccess.getLights().forEach(blockPos -> super.m_53998397(blockPos, chunkAccess.getBlockLight(blockPos)));
            }

            this.f_06988845.m_00360788(chunkPos);
        }, () -> "lightChunk " + chunkPos + " " + bl));
        return CompletableFuture.supplyAsync(() -> {
            chunkAccess.setUpdateHeightMaps(true);
            super.m_78827258(chunkPos, false);
            return chunkAccess;
        }, runnable -> this.m_27827291(chunkPos.x, chunkPos.z, ChunkMap.C_12911519.POST_UPDATE, runnable));
    }

    public void m_20819690() {
        if ((!this.f_70618003.isEmpty() || super.m_56287915()) && this.f_89931766.compareAndSet(false, true)) {
            this.f_31346825.tell(() -> {
                this.m_24100397();
                this.f_89931766.set(false);
            });
        }
    }

    private void m_24100397() {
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
    }

    public void m_53375474(int i) {
        this.f_36130631 = i;
    }

    enum C_12911519 {
        PRE_UPDATE,
        POST_UPDATE;
    }
}

