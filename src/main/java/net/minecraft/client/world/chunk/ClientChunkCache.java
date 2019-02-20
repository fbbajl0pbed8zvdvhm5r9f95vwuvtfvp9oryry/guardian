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
    private volatile ClientChunkCache.C_91483361 f_04399089 = new ClientChunkCache.C_91483361(3);
    private int f_54013038;
    private volatile int f_06078117;
    private volatile int f_08745139;
    private final ClientWorld f_18175975;

    public ClientChunkCache(ClientWorld clientWorld) {
        this.f_18175975 = clientWorld;
        this.empty = new EmptyChunk(clientWorld, new ChunkPos(0, 0));
        this.f_07270262 = new C_04050123(this, true, clientWorld.getDimension().hasSkyLight());
    }

    private static boolean m_25451369(int i, int j, int k, int l, int m) {
        return Math.abs(i - k) <= m && Math.abs(j - l) <= m;
    }

    @Override
    public C_04050123 m_42492483() {
        return this.f_07270262;
    }

    public void unloadChunk(int i, int j) {
        if (this.f_04399089.m_91919144(i, j)) {
            this.f_04399089.m_73251762(this.f_04399089.m_72314333(i, j), null);
        }
    }

    @Nullable
    public WorldChunk getChunk(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        WorldChunk worldChunk = this.f_04399089.m_92667001(i, j);
        if (worldChunk != null) {
            return worldChunk;
        } else {
            return bl ? this.empty : null;
        }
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
        if (worldChunk == null) {
            if (!bl) {
                LOGGER.warn("Ignoring chunk since we don't have complete data: {}, {}", i, j);
                return null;
            }

            worldChunk = new WorldChunk(world, new ChunkPos(i, j), new Biome[256]);
            worldChunk.update(packetByteBuf, nbtCompound, k, bl);
            this.f_04399089.m_73251762(l, worldChunk);
            this.f_54013038++;
        } else {
            worldChunk.update(packetByteBuf, nbtCompound, k, bl);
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
        int i = this.f_04399089.f_21046475;
        int j = Math.max(2, this.f_89517217.options.viewDistance + -2) + 2;
        if (i != j) {
            ClientChunkCache.C_91483361 c_91483361 = new ClientChunkCache.C_91483361(j);

            for (int k = this.f_08745139 - i; k <= this.f_08745139 + i; k++) {
                for (int l = this.f_06078117 - i; l <= this.f_06078117 + i; l++) {
                    WorldChunk worldChunk = this.f_04399089.f_92851324.get(this.f_04399089.m_72314333(l, k));
                    if (worldChunk != null) {
                        if (!m_25451369(l, k, this.f_06078117, this.f_08745139, j)) {
                            this.f_54013038--;
                        } else {
                            c_91483361.f_92851324.set(c_91483361.m_72314333(l, k), worldChunk);
                        }
                    }
                }
            }

            this.f_04399089 = c_91483361;
        }

        int m = MathHelper.floor(this.f_89517217.player.x) >> 4;
        int n = MathHelper.floor(this.f_89517217.player.z) >> 4;
        if (this.f_06078117 != m || this.f_08745139 != n) {
            for (int o = this.f_08745139 - j; o <= this.f_08745139 + j; o++) {
                for (int p = this.f_06078117 - j; p <= this.f_06078117 + j; p++) {
                    if (!m_25451369(p, o, m, n, j)) {
                        this.f_04399089.m_73251762(this.f_04399089.m_72314333(p, o), null);
                    }
                }
            }

            this.f_06078117 = m;
            this.f_08745139 = n;
        }
    }

    @Override
    public String getDebugInfo() {
        return "MultiplayerChunkCache: " + this.f_04399089.f_92851324.length() + ", " + this.f_54013038;
    }

    @Override
    public AbstractChunkGenerator<?> getGenerator() {
        return null;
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
                ClientChunkCache.this.f_54013038--;
                ClientChunkCache.this.f_18175975.m_31703470(worldChunk2);
            }
        }

        private boolean m_91919144(int i, int j) {
            return ClientChunkCache.m_25451369(i, j, ClientChunkCache.this.f_06078117, ClientChunkCache.this.f_08745139, this.f_21046475);
        }

        @Nullable
        protected WorldChunk m_92667001(int i, int j) {
            return this.m_91919144(i, j) ? this.f_92851324.get(this.m_72314333(i, j)) : null;
        }
    }
}

