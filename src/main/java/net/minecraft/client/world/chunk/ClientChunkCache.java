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
import net.minecraft.unmapped.C_5079592;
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
    private final C_5079592 f_6983895;
    private volatile ClientChunkCache.C_0026473 f_7152168;
    private final ClientWorld f_0087004;

    public ClientChunkCache(ClientWorld clientWorld, int i) {
        this.f_0087004 = clientWorld;
        this.empty = new EmptyChunk(clientWorld, new ChunkPos(0, 0));
        this.f_6983895 = new C_5079592(this, true, clientWorld.getDimension().hasSkyLight());
        this.f_7152168 = new ClientChunkCache.C_0026473(m_7589759(i));
    }

    @Override
    public C_5079592 m_4366730() {
        return this.f_6983895;
    }

    private static boolean m_8633470(@Nullable WorldChunk worldChunk, int i, int j) {
        if (worldChunk == null) {
            return false;
        }

        ChunkPos chunkPos = worldChunk.getPos();
        return chunkPos.x == i && chunkPos.z == j;
    }

    public void unloadChunk(int i, int j) {
        if (this.f_7152168.m_6930223(i, j)) {
            int k = this.f_7152168.m_2779511(i, j);
            WorldChunk worldChunk = this.f_7152168.m_2529594(k);
            if (m_8633470(worldChunk, i, j)) {
                this.f_7152168.m_6745593(k, worldChunk, null);
            }
        }
    }

    @Nullable
    public WorldChunk getChunk(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        if (this.f_7152168.m_6930223(i, j)) {
            WorldChunk worldChunk = this.f_7152168.m_2529594(this.f_7152168.m_2779511(i, j));
            if (m_8633470(worldChunk, i, j)) {
                return worldChunk;
            }
        }

        return bl ? this.empty : null;
    }

    @Override
    public BlockView m_8827957() {
        return this.f_0087004;
    }

    @Nullable
    public WorldChunk m_0605006(World world, int i, int j, PacketByteBuf packetByteBuf, NbtCompound nbtCompound, int k, boolean bl) {
        if (!this.f_7152168.m_6930223(i, j)) {
            LOGGER.warn("Ignoring chunk since it's not in the view range: {}, {}", i, j);
            return null;
        }

        int l = this.f_7152168.m_2779511(i, j);
        WorldChunk worldChunk = this.f_7152168.f_6742984.get(l);
        if (!m_8633470(worldChunk, i, j)) {
            if (!bl) {
                LOGGER.warn("Ignoring chunk since we don't have complete data: {}, {}", i, j);
                return null;
            }

            worldChunk = new WorldChunk(world, new ChunkPos(i, j), new Biome[256]);
            worldChunk.update(packetByteBuf, nbtCompound, k, bl);
            this.f_7152168.m_5932625(l, worldChunk);
        } else {
            worldChunk.update(packetByteBuf, nbtCompound, k, bl);
        }

        WorldChunkSection[] worldChunkSections = worldChunk.getSections();
        C_5079592 c_5079592 = this.m_4366730();
        c_5079592.m_0306347(new ChunkPos(i, j), true);

        for (int m = 0; m < worldChunkSections.length; m++) {
            WorldChunkSection worldChunkSection = worldChunkSections[m];
            c_5079592.m_3567210(SectionPos.of(i, m, j), WorldChunkSection.m_4623511(worldChunkSection));
        }

        return worldChunk;
    }

    @Override
    public void tick(BooleanSupplier booleanSupplier) {
    }

    public void m_4251577(int i, int j) {
        this.f_7152168.f_5929351 = i;
        this.f_7152168.f_3381258 = j;
    }

    public void m_1073397(int i) {
        int j = this.f_7152168.f_0438530;
        int k = m_7589759(i);
        if (j != k) {
            ClientChunkCache.C_0026473 c_0026473 = new ClientChunkCache.C_0026473(k);
            c_0026473.f_5929351 = this.f_7152168.f_5929351;
            c_0026473.f_3381258 = this.f_7152168.f_3381258;

            for (int l = 0; l < this.f_7152168.f_6742984.length(); l++) {
                WorldChunk worldChunk = this.f_7152168.f_6742984.get(l);
                if (worldChunk != null) {
                    ChunkPos chunkPos = worldChunk.getPos();
                    if (c_0026473.m_6930223(chunkPos.x, chunkPos.z)) {
                        c_0026473.m_5932625(c_0026473.m_2779511(chunkPos.x, chunkPos.z), worldChunk);
                    }
                }
            }

            this.f_7152168 = c_0026473;
        }
    }

    private static int m_7589759(int i) {
        return Math.max(2, i) + 3;
    }

    @Override
    public String getDebugInfo() {
        return "MultiplayerChunkCache: " + this.f_7152168.f_6742984.length() + ", " + this.m_2178113();
    }

    @Override
    public AbstractChunkGenerator<?> getGenerator() {
        return null;
    }

    public int m_2178113() {
        return this.f_7152168.f_3267329;
    }

    @Override
    public void m_9405110(LightType lightType, SectionPos sectionPos) {
        Minecraft.getInstance().worldRenderer.m_3074343(sectionPos.x(), sectionPos.y(), sectionPos.z());
    }

    @Override
    public boolean m_1740465(BlockPos blockPos) {
        return this.m_1631706(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }

    @Override
    public boolean m_2278037(ChunkPos chunkPos) {
        return this.m_1631706(chunkPos.x, chunkPos.z);
    }

    @Override
    public boolean m_9814056(Entity entity) {
        return this.m_1631706(MathHelper.floor(entity.x) >> 4, MathHelper.floor(entity.z) >> 4);
    }

    @Environment(EnvType.CLIENT)
    final class C_0026473 {
        private final AtomicReferenceArray<WorldChunk> f_6742984;
        private final int f_0438530;
        private final int f_3262896;
        private volatile int f_5929351;
        private volatile int f_3381258;
        private int f_3267329;

        private C_0026473(int i) {
            this.f_0438530 = i;
            this.f_3262896 = i * 2 + 1;
            this.f_6742984 = new AtomicReferenceArray<>(this.f_3262896 * this.f_3262896);
        }

        private int m_2779511(int i, int j) {
            return Math.floorMod(j, this.f_3262896) * this.f_3262896 + Math.floorMod(i, this.f_3262896);
        }

        protected void m_5932625(int i, @Nullable WorldChunk worldChunk) {
            WorldChunk worldChunk2 = this.f_6742984.getAndSet(i, worldChunk);
            if (worldChunk2 != null) {
                this.f_3267329--;
                ClientChunkCache.this.f_0087004.m_6564039(worldChunk2);
            }

            if (worldChunk != null) {
                this.f_3267329++;
            }
        }

        protected WorldChunk m_6745593(int i, WorldChunk worldChunk, @Nullable WorldChunk worldChunk2) {
            if (this.f_6742984.compareAndSet(i, worldChunk, worldChunk2) && worldChunk2 == null) {
                this.f_3267329--;
            }

            ClientChunkCache.this.f_0087004.m_6564039(worldChunk);
            return worldChunk;
        }

        private boolean m_6930223(int i, int j) {
            return Math.abs(i - this.f_5929351) <= this.f_0438530 && Math.abs(j - this.f_3381258) <= this.f_0438530;
        }

        @Nullable
        protected WorldChunk m_2529594(int i) {
            return this.f_6742984.get(i);
        }
    }
}

