package net.minecraft.client.world.chunk;

import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.unmapped.C_04050123;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.SectionPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.EmptyChunk;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientChunkCache extends ChunkSource {
    private static final Logger LOGGER = LogManager.getLogger();
    private final WorldChunk empty;
    private final C_04050123 f_07270262;
    private volatile ClientChunkCache.C_91483361 f_04399089;
    private final ClientWorld f_18175975;

    public ClientChunkCache(ClientWorld clientWorld, int i) {
        this.f_18175975 = clientWorld;
        this.empty = new EmptyChunk(clientWorld, new ChunkPos(0, 0));
        this.f_07270262 = new C_04050123(this, true, clientWorld.getDimension().hasSkyLight());
        this.f_04399089 = new ClientChunkCache.C_91483361(m_53016842(i));
    }

    @Override
    public C_04050123 m_42492483() {
        return this.f_07270262;
    }

    private static boolean m_17450985(@Nullable WorldChunk worldChunk, int i, int j) {
        if (worldChunk == null) {
            return false;
        }

        ChunkPos chunkPos = worldChunk.getPos();
        return chunkPos.x == i && chunkPos.z == j;
    }

    public void unloadChunk(int i, int j) {
        if (this.f_04399089.m_91919144(i, j)) {
            int k = this.f_04399089.m_72314333(i, j);
            WorldChunk worldChunk = this.f_04399089.m_92667001(k);
            if (m_17450985(worldChunk, i, j)) {
                this.f_04399089.m_58698600(k, worldChunk, null);
            }
        }
    }

    @Nullable
    public WorldChunk getChunk(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        if (this.f_04399089.m_91919144(i, j)) {
            WorldChunk worldChunk = this.f_04399089.m_92667001(this.f_04399089.m_72314333(i, j));
            if (m_17450985(worldChunk, i, j)) {
                return worldChunk;
            }
        }

        return bl ? this.empty : null;
    }

    @Override
    public BlockView m_18984568() {
        return this.f_18175975;
    }

    @Nullable
    public WorldChunk m_70604962(World world, int i, int j, PacketByteBuf packetByteBuf, NbtCompound nbtCompound, int k, boolean bl) {
        if (!this.f_04399089.m_91919144(i, j)) {
            LOGGER.warn("Ignoring chunk since it's not in the view range: {}, {}", i, j);
            return null;
        }

        int l = this.f_04399089.m_72314333(i, j);
        WorldChunk worldChunk = this.f_04399089.f_92851324.get(l);
        if (!m_17450985(worldChunk, i, j)) {
            if (!bl) {
                LOGGER.warn("Ignoring chunk since we don't have complete data: {}, {}", i, j);
                return null;
            }

            worldChunk = new WorldChunk(world, new ChunkPos(i, j), new Biome[256]);
            worldChunk.update(packetByteBuf, nbtCompound, k, bl);
            this.f_04399089.m_73251762(l, worldChunk);
        } else {
            worldChunk.update(packetByteBuf, nbtCompound, k, bl);
        }

        WorldChunkSection[] worldChunkSections = worldChunk.getSections();
        C_04050123 c_04050123 = this.m_42492483();
        c_04050123.m_60985086(new ChunkPos(i, j), true);

        for (int m = 0; m < worldChunkSections.length; m++) {
            WorldChunkSection worldChunkSection = worldChunkSections[m];
            c_04050123.m_45169760(SectionPos.of(i, m, j), WorldChunkSection.m_16309603(worldChunkSection));
        }

        return worldChunk;
    }

    @Override
    public void tick(BooleanSupplier booleanSupplier) {
    }

    public void m_04374037(int i, int j) {
        this.f_04399089.f_12863945 = i;
        this.f_04399089.f_50867901 = j;
    }

    public void m_49107435(int i) {
        int j = this.f_04399089.f_21046475;
        int k = m_53016842(i);
        if (j != k) {
            ClientChunkCache.C_91483361 c_91483361 = new ClientChunkCache.C_91483361(k);
            c_91483361.f_12863945 = this.f_04399089.f_12863945;
            c_91483361.f_50867901 = this.f_04399089.f_50867901;

            for (int l = 0; l < this.f_04399089.f_92851324.length(); l++) {
                WorldChunk worldChunk = this.f_04399089.f_92851324.get(l);
                if (worldChunk != null) {
                    ChunkPos chunkPos = worldChunk.getPos();
                    if (c_91483361.m_91919144(chunkPos.x, chunkPos.z)) {
                        c_91483361.m_73251762(c_91483361.m_72314333(chunkPos.x, chunkPos.z), worldChunk);
                    }
                }
            }

            this.f_04399089 = c_91483361;
        }
    }

    private static int m_53016842(int i) {
        return Math.max(2, i) + 3;
    }

    @Override
    public String getDebugInfo() {
        return "MultiplayerChunkCache: " + this.f_04399089.f_92851324.length() + ", " + this.m_32725872();
    }

    @Override
    public AbstractChunkGenerator<?> getGenerator() {
        return null;
    }

    public int m_32725872() {
        return this.f_04399089.f_34209317;
    }

    @Override
    public void m_52243058(LightType lightType, SectionPos sectionPos) {
        Minecraft.getInstance().worldRenderer.m_83721126(sectionPos.x(), sectionPos.y(), sectionPos.z());
    }

    @Override
    public boolean m_08795432(BlockPos blockPos) {
        return this.m_78010890(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }

    @Override
    public boolean m_15297547(ChunkPos chunkPos) {
        return this.m_78010890(chunkPos.x, chunkPos.z);
    }

    @Override
    public boolean m_58065033(Entity entity) {
        return this.m_78010890(MathHelper.floor(entity.x) >> 4, MathHelper.floor(entity.z) >> 4);
    }

    @Environment(EnvType.CLIENT)
    final class C_91483361 {
        private final AtomicReferenceArray<WorldChunk> f_92851324;
        private final int f_21046475;
        private final int f_25510537;
        private volatile int f_12863945;
        private volatile int f_50867901;
        private int f_34209317;

        private C_91483361(int i) {
            this.f_21046475 = i;
            this.f_25510537 = i * 2 + 1;
            this.f_92851324 = new AtomicReferenceArray<>(this.f_25510537 * this.f_25510537);
        }

        private int m_72314333(int i, int j) {
            return Math.floorMod(j, this.f_25510537) * this.f_25510537 + Math.floorMod(i, this.f_25510537);
        }

        protected void m_73251762(int i, @Nullable WorldChunk worldChunk) {
            WorldChunk worldChunk2 = this.f_92851324.getAndSet(i, worldChunk);
            if (worldChunk2 != null) {
                this.f_34209317--;
                ClientChunkCache.this.f_18175975.m_31703470(worldChunk2);
            }

            if (worldChunk != null) {
                this.f_34209317++;
            }
        }

        protected WorldChunk m_58698600(int i, WorldChunk worldChunk, @Nullable WorldChunk worldChunk2) {
            if (this.f_92851324.compareAndSet(i, worldChunk, worldChunk2) && worldChunk2 == null) {
                this.f_34209317--;
            }

            ClientChunkCache.this.f_18175975.m_31703470(worldChunk);
            return worldChunk;
        }

        private boolean m_91919144(int i, int j) {
            return Math.abs(i - this.f_12863945) <= this.f_21046475 && Math.abs(j - this.f_50867901) <= this.f_21046475;
        }

        @Nullable
        protected WorldChunk m_92667001(int i) {
            return this.f_92851324.get(i);
        }
    }
}

