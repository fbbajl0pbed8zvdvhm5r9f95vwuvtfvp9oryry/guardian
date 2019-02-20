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
import net.minecraft.unmapped.C_5079592;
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
    private final Minecraft f_6731418 = Minecraft.getInstance();
    private final WorldChunk empty;
    private final C_5079592 f_6983895;
    private volatile ClientChunkCache.C_0026473 f_7152168 = new ClientChunkCache.C_0026473(3);
    private int f_0919140;
    private volatile int f_2653356;
    private volatile int f_5146091;
    private final ClientWorld f_0087004;

    public ClientChunkCache(ClientWorld clientWorld) {
        this.f_0087004 = clientWorld;
        this.empty = new EmptyChunk(clientWorld, new ChunkPos(0, 0));
        this.f_6983895 = new C_5079592(this, true, clientWorld.getDimension().hasSkyLight());
    }

    private static boolean m_0763203(int i, int j, int k, int l, int m) {
        return Math.abs(i - k) <= m && Math.abs(j - l) <= m;
    }

    @Override
    public C_5079592 m_4366730() {
        return this.f_6983895;
    }

    public void unloadChunk(int i, int j) {
        if (this.f_7152168.m_6930223(i, j)) {
            this.f_7152168.m_5932625(this.f_7152168.m_2779511(i, j), null);
        }
    }

    @Nullable
    public WorldChunk getChunk(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        WorldChunk worldChunk = this.f_7152168.m_2529594(i, j);
        if (worldChunk != null) {
            return worldChunk;
        } else {
            return bl ? this.empty : null;
        }
    }

    @Override
    public BlockView m_8827957() {
        return this.f_0087004;
    }

    @Nullable
    public WorldChunk m_0605006(World world, int i, int j, PacketByteBuf packetByteBuf, NbtCompound nbtCompound, int k, boolean bl) {
        this.m_5622906();
        if (!this.f_7152168.m_6930223(i, j)) {
            LOGGER.warn("Ignoring chunk since it's not in the view range: {}, {}", i, j);
            return null;
        }

        int l = this.f_7152168.m_2779511(i, j);
        WorldChunk worldChunk = this.f_7152168.f_6742984.get(l);
        if (worldChunk == null) {
            if (!bl) {
                LOGGER.warn("Ignoring chunk since we don't have complete data: {}, {}", i, j);
                return null;
            }

            worldChunk = new WorldChunk(world, new ChunkPos(i, j), new Biome[256]);
            worldChunk.update(packetByteBuf, nbtCompound, k, bl);
            this.f_7152168.m_5932625(l, worldChunk);
            this.f_0919140++;
        } else {
            worldChunk.update(packetByteBuf, nbtCompound, k, bl);
        }

        WorldChunkSection[] worldChunkSections = worldChunk.getSections();
        C_5079592 c_5079592 = this.m_4366730();

        for (int m = 0; m < worldChunkSections.length; m++) {
            WorldChunkSection worldChunkSection = worldChunkSections[m];
            c_5079592.m_3567210(SectionPos.of(i, m, j), WorldChunkSection.m_4623511(worldChunkSection));
        }

        return worldChunk;
    }

    @Override
    public void tick(BooleanSupplier booleanSupplier) {
        this.m_5622906();
    }

    private void m_5622906() {
        int i = this.f_7152168.f_0438530;
        int j = Math.max(2, this.f_6731418.options.viewDistance + -2) + 2;
        if (i != j) {
            ClientChunkCache.C_0026473 c_0026473 = new ClientChunkCache.C_0026473(j);

            for (int k = this.f_5146091 - i; k <= this.f_5146091 + i; k++) {
                for (int l = this.f_2653356 - i; l <= this.f_2653356 + i; l++) {
                    WorldChunk worldChunk = this.f_7152168.f_6742984.get(this.f_7152168.m_2779511(l, k));
                    if (worldChunk != null) {
                        if (!m_0763203(l, k, this.f_2653356, this.f_5146091, j)) {
                            this.f_0919140--;
                        } else {
                            c_0026473.f_6742984.set(c_0026473.m_2779511(l, k), worldChunk);
                        }
                    }
                }
            }

            this.f_7152168 = c_0026473;
        }

        int m = MathHelper.floor(this.f_6731418.player.x) >> 4;
        int n = MathHelper.floor(this.f_6731418.player.z) >> 4;
        if (this.f_2653356 != m || this.f_5146091 != n) {
            for (int o = this.f_5146091 - j; o <= this.f_5146091 + j; o++) {
                for (int p = this.f_2653356 - j; p <= this.f_2653356 + j; p++) {
                    if (!m_0763203(p, o, m, n, j)) {
                        this.f_7152168.m_5932625(this.f_7152168.m_2779511(p, o), null);
                    }
                }
            }

            this.f_2653356 = m;
            this.f_5146091 = n;
        }
    }

    @Override
    public String getDebugInfo() {
        return "MultiplayerChunkCache: " + this.f_7152168.f_6742984.length() + ", " + this.f_0919140;
    }

    @Override
    public AbstractChunkGenerator<?> getGenerator() {
        return null;
    }

    @Override
    public void m_9405110(LightType lightType, SectionPos sectionPos) {
        Minecraft.getInstance().worldRenderer.m_3074343(sectionPos.x(), sectionPos.y(), sectionPos.z());
    }

    @Environment(EnvType.CLIENT)
    final class C_0026473 {
        private final AtomicReferenceArray<WorldChunk> f_6742984;
        private final int f_0438530;
        private final int f_3262896;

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
                ClientChunkCache.this.f_0919140--;
                ClientChunkCache.this.f_0087004.m_6564039(worldChunk2);
            }
        }

        private boolean m_6930223(int i, int j) {
            return ClientChunkCache.m_0763203(i, j, ClientChunkCache.this.f_2653356, ClientChunkCache.this.f_5146091, this.f_0438530);
        }

        @Nullable
        protected WorldChunk m_2529594(int i, int j) {
            return this.m_6930223(i, j) ? this.f_6742984.get(this.m_2779511(i, j)) : null;
        }
    }
}

