package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.debug.DebugRenderer;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.world.chunk.ClientChunkCache;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.world.chunk.ServerChunkCache;
import net.minecraft.util.Utils;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.dimension.DimensionType;

@Environment(EnvType.CLIENT)
public class C_94774494 implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft f_46823788;
    private double f_64928984 = Double.MIN_VALUE;
    private final int f_40754443 = 12;
    @Nullable
    private C_94774494.C_20454345 f_85154498;

    public C_94774494(Minecraft minecraft) {
        this.f_46823788 = minecraft;
    }

    @Override
    public void render(float f, long l) {
        double d = Utils.getTimeNanos();
        if (d - this.f_64928984 > 3.0E9) {
            this.f_64928984 = d;
            IntegratedServer integratedServer = this.f_46823788.getServer();
            if (integratedServer != null) {
                this.f_85154498 = new C_94774494.C_20454345(integratedServer);
            } else {
                this.f_85154498 = null;
            }
        }

        if (this.f_85154498 != null) {
            GlStateManager.disableFog();
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
            );
            GlStateManager.m_16290917(2.0F);
            GlStateManager.disableTexture();
            GlStateManager.depthMask(false);
            Map<ChunkPos, String> map = this.f_85154498.f_88815346.getNow(null);
            double e = this.f_46823788.player.y * 0.85;

            for (Entry<ChunkPos, String> entry : this.f_85154498.f_59699166.entrySet()) {
                ChunkPos chunkPos = entry.getKey();
                String string = entry.getValue();
                if (map != null) {
                    string = string + map.get(chunkPos);
                }

                String[] strings = string.split("\n");
                int i = 0;

                for (String string2 : strings) {
                    DebugRenderer.renderText(string2, (chunkPos.x << 4) + 8, e + i, (chunkPos.z << 4) + 8, f, -1, 0.15F);
                    i -= 2;
                }
            }

            GlStateManager.depthMask(true);
            GlStateManager.enableTexture();
            GlStateManager.disableBlend();
            GlStateManager.enableFog();
        }
    }

    @Environment(EnvType.CLIENT)
    final class C_20454345 {
        private final Map<ChunkPos, String> f_59699166;
        private final CompletableFuture<Map<ChunkPos, String>> f_88815346;

        private C_20454345(IntegratedServer integratedServer) {
            ClientWorld clientWorld = C_94774494.this.f_46823788.world;
            DimensionType dimensionType = C_94774494.this.f_46823788.world.dimension.getType();
            ServerWorld serverWorld;
            if (integratedServer.getWorld(dimensionType) != null) {
                serverWorld = integratedServer.getWorld(dimensionType);
            } else {
                serverWorld = null;
            }

            LocalClientPlayerEntity localClientPlayerEntity = C_94774494.this.f_46823788.player;
            int i = (int)localClientPlayerEntity.x >> 4;
            int j = (int)localClientPlayerEntity.z >> 4;
            Builder<ChunkPos, String> builder = ImmutableMap.builder();
            ClientChunkCache clientChunkCache = clientWorld.getChunkSource();

            for (int k = i - 12; k <= i + 12; k++) {
                for (int l = j - 12; l <= j + 12; l++) {
                    ChunkPos chunkPos = new ChunkPos(k, l);
                    String string = "";
                    WorldChunk worldChunk = clientChunkCache.m_67323892(k, l, false);
                    string = string + "Client: ";
                    if (worldChunk == null) {
                        string = string + "0n/a\n";
                    } else {
                        string = string + (worldChunk.isEmpty() ? " E" : "");
                        string = string + "\n";
                    }

                    builder.put(chunkPos, string);
                }
            }

            this.f_59699166 = builder.build();
            this.f_88815346 = integratedServer.submit(() -> {
                Builder<ChunkPos, String> builderx = ImmutableMap.builder();
                ServerChunkCache serverChunkCache = serverWorld.getChunkSource();

                for (int kx = i - 12; kx <= i + 12; kx++) {
                    for (int lx = j - 12; lx <= j + 12; lx++) {
                        ChunkPos chunkPosx = new ChunkPos(kx, lx);
                        builderx.put(chunkPosx, "Server: " + serverChunkCache.m_37440671(chunkPosx));
                    }
                }

                return builderx.build();
            });
        }
    }
}

