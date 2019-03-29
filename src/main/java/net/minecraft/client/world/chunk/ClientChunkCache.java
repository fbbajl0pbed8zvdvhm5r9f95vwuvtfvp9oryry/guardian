package net.minecraft.client.world.chunk;

import java.util.concurrent.atomic.AtomicReferenceArray;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.unmapped.C_04050123;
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
    private final Minecraft f_89517217 = Minecraft.getInstance();
    private final WorldChunk empty;
    private final C_04050123 f_07270262;
    private volatile ClientChunkCache.C_91483361 f_04399089;
    private volatile int f_54013038;
    private volatile int f_08745139;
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

    private static boolean m_17450985(WorldChunk worldChunk, int i, int j) {
        ChunkPos chunkPos = worldChunk.getPos();
        return chunkPos.x == i && chunkPos.z == j;
    }

    public void unloadChunk(int i, int j) {
        if (this.f_04399089.m_91919144(i, j)) {
            int k = this.f_04399089.m_72314333(i, j);
            WorldChunk worldChunk = this.f_04399089.m_92667001(k);
            if (worldChunk != null && m_17450985(worldChunk, i, j)) {
                this.f_04399089.m_58698600(k, worldChunk, null);
            }
        }
    }

    @Nullable
    public WorldChunk getChunk(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        if (this.f_04399089.m_91919144(i, j)) {
            int k = this.f_04399089.m_72314333(i, j);
            WorldChunk worldChunk = this.f_04399089.m_92667001(k);
            if (worldChunk != null) {
                if (m_17450985(worldChunk, i, j)) {
                    return worldChunk;
                }

                this.f_04399089.m_58698600(k, worldChunk, null);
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
        this.m_25188719();
        if (!this.f_04399089.m_91919144(i, j)) {
            LOGGER.warn("Ignoring chunk since it's not in the view range: {}, {}", i, j);
            return null;
        }

        int l = this.f_04399089.m_72314333(i, j);
        WorldChunk worldChunk = this.f_04399089.f_92851324.get(l);
        if (worldChunk != null && m_17450985(worldChunk, i, j)) {
            worldChunk.update(packetByteBuf, nbtCompound, k, bl);
        } else {
            if (!bl) {
                LOGGER.warn("Ignoring chunk since we don't have complete data: {}, {}", i, j);
                return null;
            }

            worldChunk = new WorldChunk(world, new ChunkPos(i, j), new Biome[256]);
            worldChunk.update(packetByteBuf, nbtCompound, k, bl);
            this.f_04399089.m_73251762(l, worldChunk);
        }

        WorldChunkSection[] worldChunkSections = worldChunk.getSections();
        C_04050123 c_04050123 = this.m_42492483();

        for (int m = 0; m < worldChunkSections.length; m++) {
            WorldChunkSection worldChunkSection = worldChunkSections[m];
            c_04050123.m_45169760(SectionPos.of(i, m, j), WorldChunkSection.m_16309603(worldChunkSection));
        }

        return worldChunk;
    }

    @Override
    public void tick(BooleanSupplier booleanSupplier) {
        this.m_25188719();
    }

    private void m_25188719() {
        this.f_54013038 = MathHelper.floor(this.f_89517217.player.x) >> 4;
        this.f_08745139 = MathHelper.floor(this.f_89517217.player.z) >> 4;
    }

    public void m_49107435(int i) {
        this.m_25188719();
        int j = this.f_04399089.f_21046475;
        int k = m_53016842(i);
        if (j != k) {
            ClientChunkCache.C_91483361 c_91483361 = new ClientChunkCache.C_91483361(k);

            for (int l = this.f_08745139 - j; l <= this.f_08745139 + j; l++) {
                for (int m = this.f_54013038 - j; m <= this.f_54013038 + j; m++) {
                    WorldChunk worldChunk = this.f_04399089.f_92851324.get(this.f_04399089.m_72314333(m, l));
                    if (worldChunk != null) {
                        ChunkPos chunkPos = worldChunk.getPos();
                        if (c_91483361.m_91919144(chunkPos.x, chunkPos.z)) {
                            c_91483361.m_73251762(c_91483361.m_72314333(chunkPos.x, chunkPos.z), worldChunk);
                        }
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

    @Environment(EnvType.CLIENT)
    final class C_91483361 {
        private final AtomicReferenceArray<WorldChunk> f_92851324;
        private final int f_21046475;
        private final int f_25510537;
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
            return Math.abs(i - ClientChunkCache.this.f_54013038) <= this.f_21046475 && Math.abs(j - ClientChunkCache.this.f_08745139) <= this.f_21046475;
        }

        @Nullable
        protected WorldChunk m_92667001(int i) {
            return this.f_92851324.get(i);
        }
    }
}

