package net.minecraft.client.renderer.debug;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientChunkCache;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;

@Environment(EnvType.CLIENT)
public class ChunkDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private double lastUpdateTime = Double.MIN_VALUE;
    private final int radius = 12;
    @Nullable
    private ChunkData data;

    public ChunkDebugRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, double d, double e, double f, long l) {
        double g = (double)Util.getNanos();
        if (g - this.lastUpdateTime > 3.0E9) {
            this.lastUpdateTime = g;
            IntegratedServer integratedServer = this.minecraft.getSingleplayerServer();
            if (integratedServer != null) {
                this.data = new ChunkData(integratedServer, d, f);
            } else {
                this.data = null;
            }
        }

        if (this.data != null) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.lineWidth(2.0F);
            RenderSystem.disableTexture();
            RenderSystem.depthMask(false);
            Map<ChunkPos, String> map = (Map)this.data.serverData.getNow((Object)null);
            double h = this.minecraft.gameRenderer.getMainCamera().getPosition().y * 0.85;
            Iterator var16 = this.data.clientData.entrySet().iterator();

            while(var16.hasNext()) {
                Map.Entry<ChunkPos, String> entry = (Map.Entry)var16.next();
                ChunkPos chunkPos = (ChunkPos)entry.getKey();
                String string = (String)entry.getValue();
                if (map != null) {
                    string = string + (String)map.get(chunkPos);
                }

                String[] strings = string.split("\n");
                int i = 0;
                String[] var22 = strings;
                int var23 = strings.length;

                for(int var24 = 0; var24 < var23; ++var24) {
                    String string2 = var22[var24];
                    DebugRenderer.renderFloatingText(string2, (double)((chunkPos.x << 4) + 8), h + (double)i, (double)((chunkPos.z << 4) + 8), -1, 0.15F);
                    i -= 2;
                }
            }

            RenderSystem.depthMask(true);
            RenderSystem.enableTexture();
            RenderSystem.disableBlend();
        }

    }

    @Environment(EnvType.CLIENT)
    final class ChunkData {
        private final Map<ChunkPos, String> clientData;
        private final CompletableFuture<Map<ChunkPos, String>> serverData;

        private ChunkData(IntegratedServer integratedServer, double d, double e) {
            ClientLevel clientLevel = ChunkDebugRenderer.this.minecraft.level;
            DimensionType dimensionType = ChunkDebugRenderer.this.minecraft.level.dimension.getType();
            ServerLevel serverLevel2;
            if (integratedServer.getLevel(dimensionType) != null) {
                serverLevel2 = integratedServer.getLevel(dimensionType);
            } else {
                serverLevel2 = null;
            }

            int i = (int)d >> 4;
            int j = (int)e >> 4;
            ImmutableMap.Builder<ChunkPos, String> builder = ImmutableMap.builder();
            ClientChunkCache clientChunkCache = clientLevel.getChunkSource();

            for(int k = i - 12; k <= i + 12; ++k) {
                for(int l = j - 12; l <= j + 12; ++l) {
                    ChunkPos chunkPos = new ChunkPos(k, l);
                    String string = "";
                    LevelChunk levelChunk = clientChunkCache.getChunk(k, l, false);
                    string = string + "Client: ";
                    if (levelChunk == null) {
                        string = string + "0n/a\n";
                    } else {
                        string = string + (levelChunk.isEmpty() ? " E" : "");
                        string = string + "\n";
                    }

                    builder.put(chunkPos, string);
                }
            }

            this.clientData = builder.build();
            this.serverData = integratedServer.submit(() -> {
                ImmutableMap.Builder<ChunkPos, String> builder = ImmutableMap.builder();
                ServerChunkCache serverChunkCache = serverLevel2.getChunkSource();

                for(int k = i - 12; k <= i + 12; ++k) {
                    for(int l = j - 12; l <= j + 12; ++l) {
                        ChunkPos chunkPos = new ChunkPos(k, l);
                        builder.put(chunkPos, "Server: " + serverChunkCache.getChunkDebugData(chunkPos));
                    }
                }

                return builder.build();
            });
        }
    }
}

