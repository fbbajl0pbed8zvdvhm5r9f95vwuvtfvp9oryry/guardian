package net.minecraft.client.gui.components;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.blaze3d.platform.GlUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.math.Matrix4f;
import com.mojang.math.Transformation;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.network.Connection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.FrameTimer;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

@Environment(EnvType.CLIENT)
public class DebugScreenOverlay extends GuiComponent {
    private static final Map<Heightmap.Types, String> HEIGHTMAP_NAMES = (Map)Util.make(new EnumMap(Heightmap.Types.class), (enumMap) -> {
        enumMap.put(Heightmap.Types.WORLD_SURFACE_WG, "SW");
        enumMap.put(Heightmap.Types.WORLD_SURFACE, "S");
        enumMap.put(Heightmap.Types.OCEAN_FLOOR_WG, "OW");
        enumMap.put(Heightmap.Types.OCEAN_FLOOR, "O");
        enumMap.put(Heightmap.Types.MOTION_BLOCKING, "M");
        enumMap.put(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, "ML");
    });
    private final Minecraft minecraft;
    private final Font font;
    private HitResult block;
    private HitResult liquid;
    @Nullable
    private ChunkPos lastPos;
    @Nullable
    private LevelChunk clientChunk;
    @Nullable
    private CompletableFuture<LevelChunk> serverChunk;

    public DebugScreenOverlay(Minecraft minecraft) {
        this.minecraft = minecraft;
        this.font = minecraft.font;
    }

    public void clearChunkCache() {
        this.serverChunk = null;
        this.clientChunk = null;
    }

    public void render() {
        this.minecraft.getProfiler().push("debug");
        RenderSystem.pushMatrix();
        RenderSystem.translatef(0.0F, 0.0F, -100.0F);
        RenderSystem.scalef(1.0F, 1.0F, -1.0F);
        Entity entity = this.minecraft.getCameraEntity();
        this.block = entity.pick(20.0, 0.0F, false);
        this.liquid = entity.pick(20.0, 0.0F, true);
        MultiBufferSource.BufferSource bufferSource = this.minecraft.renderBuffers().bufferSource();
        Matrix4f matrix4f = Transformation.identity().getMatrix();
        this.drawGameInformation(matrix4f, bufferSource);
        this.drawSystemInformation(matrix4f, bufferSource);
        if (this.minecraft.options.renderFpsChart) {
            int i = this.minecraft.getWindow().getGuiScaledWidth();
            this.drawChart(matrix4f, bufferSource, this.minecraft.getFrameTimer(), 0, i / 2, true);
            IntegratedServer integratedServer = this.minecraft.getSingleplayerServer();
            if (integratedServer != null) {
                this.drawChart(matrix4f, bufferSource, integratedServer.getFrameTimer(), i - Math.min(i / 2, 240), i / 2, false);
            }
        }

        bufferSource.endBatch();
        RenderSystem.popMatrix();
        this.minecraft.getProfiler().pop();
    }

    protected void drawGameInformation(Matrix4f matrix4f, MultiBufferSource.BufferSource bufferSource) {
        List<String> list = this.getGameInformation();
        list.add("");
        boolean bl = this.minecraft.getSingleplayerServer() != null;
        list.add("Debug: Pie [shift]: " + (this.minecraft.options.renderDebugCharts ? "visible" : "hidden") + (bl ? " FPS + TPS" : " FPS") + " [alt]: " + (this.minecraft.options.renderFpsChart ? "visible" : "hidden"));
        list.add("For help: press F3 + Q");

        for(int i = 0; i < list.size(); ++i) {
            String string = (String)list.get(i);
            if (!Strings.isNullOrEmpty(string)) {
                this.font.getClass();
                int j = 9 + 1;
                int k = 2 + j * i;
                this.font.drawInBatch(string, 2.0F, (float)k, 14737632, false, matrix4f, bufferSource, false, -1873784752, 15728880);
            }
        }

    }

    protected void drawSystemInformation(Matrix4f matrix4f, MultiBufferSource.BufferSource bufferSource) {
        List<String> list = this.getSystemInformation();

        for(int i = 0; i < list.size(); ++i) {
            String string = (String)list.get(i);
            if (!Strings.isNullOrEmpty(string)) {
                this.font.getClass();
                int j = 9 + 1;
                int k = this.font.width(string);
                int l = this.minecraft.getWindow().getGuiScaledWidth() - 2 - k;
                int m = 2 + j * i;
                this.font.drawInBatch(string, (float)l, (float)m, 14737632, false, matrix4f, bufferSource, false, -1873784752, 15728880);
            }
        }

    }

    protected List<String> getGameInformation() {
        IntegratedServer integratedServer = this.minecraft.getSingleplayerServer();
        Connection connection = this.minecraft.getConnection().getConnection();
        float f = connection.getAverageSentPackets();
        float g = connection.getAverageReceivedPackets();
        String string2;
        if (integratedServer != null) {
            string2 = String.format("Integrated server @ %.0f ms ticks, %.0f tx, %.0f rx", integratedServer.getAverageTickTime(), f, g);
        } else {
            string2 = String.format("\"%s\" server, %.0f tx, %.0f rx", this.minecraft.player.getServerBrand(), f, g);
        }

        BlockPos blockPos = new BlockPos(this.minecraft.getCameraEntity());
        if (this.minecraft.showOnlyReducedInfo()) {
            return Lists.newArrayList((Object[])("Minecraft " + SharedConstants.getCurrentVersion().getName() + " (" + this.minecraft.getLaunchedVersion() + "/" + ClientBrandRetriever.getClientModName() + ")", this.minecraft.fpsString, string2, this.minecraft.levelRenderer.getChunkStatistics(), this.minecraft.levelRenderer.getEntityStatistics(), "P: " + this.minecraft.particleEngine.countParticles() + ". T: " + this.minecraft.level.getEntityCount(), this.minecraft.level.gatherChunkSourceStats(), "", String.format("Chunk-relative: %d %d %d", blockPos.getX() & 15, blockPos.getY() & 15, blockPos.getZ() & 15)));
        } else {
            Entity entity = this.minecraft.getCameraEntity();
            Direction direction = entity.getDirection();
            String string7;
            switch (direction) {
                case NORTH:
                    string7 = "Towards negative Z";
                    break;
                case SOUTH:
                    string7 = "Towards positive Z";
                    break;
                case WEST:
                    string7 = "Towards negative X";
                    break;
                case EAST:
                    string7 = "Towards positive X";
                    break;
                default:
                    string7 = "Invalid";
            }

            ChunkPos chunkPos = new ChunkPos(blockPos);
            if (!Objects.equals(this.lastPos, chunkPos)) {
                this.lastPos = chunkPos;
                this.clearChunkCache();
            }

            Level level = this.getLevel();
            LongSet longSet = level instanceof ServerLevel ? ((ServerLevel)level).getForcedChunks() : LongSets.EMPTY_SET;
            List<String> list = Lists.newArrayList((Object[])("Minecraft " + SharedConstants.getCurrentVersion().getName() + " (" + this.minecraft.getLaunchedVersion() + "/" + ClientBrandRetriever.getClientModName() + ("release".equalsIgnoreCase(this.minecraft.getVersionType()) ? "" : "/" + this.minecraft.getVersionType()) + ")", this.minecraft.fpsString, string2, this.minecraft.levelRenderer.getChunkStatistics(), this.minecraft.levelRenderer.getEntityStatistics(), "P: " + this.minecraft.particleEngine.countParticles() + ". T: " + this.minecraft.level.getEntityCount(), this.minecraft.level.gatherChunkSourceStats()));
            String string8 = this.getServerChunkStats();
            if (string8 != null) {
                list.add(string8);
            }

            list.add(DimensionType.getName(this.minecraft.level.dimension.getType()).toString() + " FC: " + Integer.toString(((LongSet)longSet).size()));
            list.add("");
            list.add(String.format(Locale.ROOT, "XYZ: %.3f / %.5f / %.3f", this.minecraft.getCameraEntity().getX(), this.minecraft.getCameraEntity().getY(), this.minecraft.getCameraEntity().getZ()));
            list.add(String.format("Block: %d %d %d", blockPos.getX(), blockPos.getY(), blockPos.getZ()));
            list.add(String.format("Chunk: %d %d %d in %d %d %d", blockPos.getX() & 15, blockPos.getY() & 15, blockPos.getZ() & 15, blockPos.getX() >> 4, blockPos.getY() >> 4, blockPos.getZ() >> 4));
            list.add(String.format(Locale.ROOT, "Facing: %s (%s) (%.1f / %.1f)", direction, string7, Mth.wrapDegrees(entity.yRot), Mth.wrapDegrees(entity.xRot)));
            if (this.minecraft.level != null) {
                if (this.minecraft.level.hasChunkAt(blockPos)) {
                    LevelChunk levelChunk = this.getClientChunk();
                    if (levelChunk.isEmpty()) {
                        list.add("Waiting for chunk...");
                    } else {
                        int i = this.minecraft.level.getChunkSource().getLightEngine().getRawBrightness(blockPos, 0);
                        int j = this.minecraft.level.getBrightness(LightLayer.SKY, blockPos);
                        int k = this.minecraft.level.getBrightness(LightLayer.BLOCK, blockPos);
                        list.add("Client Light: " + i + " (" + j + " sky, " + k + " block)");
                        LevelChunk levelChunk2 = this.getServerChunk();
                        if (levelChunk2 != null) {
                            LevelLightEngine levelLightEngine = level.getChunkSource().getLightEngine();
                            list.add("Server Light: (" + levelLightEngine.getLayerListener(LightLayer.SKY).getLightValue(blockPos) + " sky, " + levelLightEngine.getLayerListener(LightLayer.BLOCK).getLightValue(blockPos) + " block)");
                        } else {
                            list.add("Server Light: (?? sky, ?? block)");
                        }

                        StringBuilder stringBuilder = new StringBuilder("CH");
                        Heightmap.Types[] var21 = Heightmap.Types.values();
                        int var22 = var21.length;

                        int var23;
                        Heightmap.Types types2;
                        for(var23 = 0; var23 < var22; ++var23) {
                            types2 = var21[var23];
                            if (types2.sendToClient()) {
                                stringBuilder.append(" ").append((String)HEIGHTMAP_NAMES.get(types2)).append(": ").append(levelChunk.getHeight(types2, blockPos.getX(), blockPos.getZ()));
                            }
                        }

                        list.add(stringBuilder.toString());
                        stringBuilder.setLength(0);
                        stringBuilder.append("SH");
                        var21 = Heightmap.Types.values();
                        var22 = var21.length;

                        for(var23 = 0; var23 < var22; ++var23) {
                            types2 = var21[var23];
                            if (types2.keepAfterWorldgen()) {
                                stringBuilder.append(" ").append((String)HEIGHTMAP_NAMES.get(types2)).append(": ");
                                if (levelChunk2 != null) {
                                    stringBuilder.append(levelChunk2.getHeight(types2, blockPos.getX(), blockPos.getZ()));
                                } else {
                                    stringBuilder.append("??");
                                }
                            }
                        }

                        list.add(stringBuilder.toString());
                        if (blockPos.getY() >= 0 && blockPos.getY() < 256) {
                            list.add("Biome: " + Registry.BIOME.getKey(this.minecraft.level.getBiome(blockPos)));
                            long l = 0L;
                            float h = 0.0F;
                            if (levelChunk2 != null) {
                                h = level.getMoonBrightness();
                                l = levelChunk2.getInhabitedTime();
                            }

                            DifficultyInstance difficultyInstance = new DifficultyInstance(level.getDifficulty(), level.getDayTime(), l, h);
                            list.add(String.format(Locale.ROOT, "Local Difficulty: %.2f // %.2f (Day %d)", difficultyInstance.getEffectiveDifficulty(), difficultyInstance.getSpecialMultiplier(), this.minecraft.level.getDayTime() / 24000L));
                        }
                    }
                } else {
                    list.add("Outside of world...");
                }
            } else {
                list.add("Outside of world...");
            }

            PostChain postChain = this.minecraft.gameRenderer.currentEffect();
            if (postChain != null) {
                list.add("Shader: " + postChain.getName());
            }

            BlockPos blockPos3;
            if (this.block.getType() == HitResult.Type.BLOCK) {
                blockPos3 = ((BlockHitResult)this.block).getBlockPos();
                list.add(String.format("Looking at block: %d %d %d", blockPos3.getX(), blockPos3.getY(), blockPos3.getZ()));
            }

            if (this.liquid.getType() == HitResult.Type.BLOCK) {
                blockPos3 = ((BlockHitResult)this.liquid).getBlockPos();
                list.add(String.format("Looking at liquid: %d %d %d", blockPos3.getX(), blockPos3.getY(), blockPos3.getZ()));
            }

            list.add(this.minecraft.getSoundManager().getDebugString());
            return list;
        }
    }

    @Nullable
    private String getServerChunkStats() {
        IntegratedServer integratedServer = this.minecraft.getSingleplayerServer();
        if (integratedServer != null) {
            ServerLevel serverLevel = integratedServer.getLevel(this.minecraft.level.getDimension().getType());
            if (serverLevel != null) {
                return serverLevel.gatherChunkSourceStats();
            }
        }

        return null;
    }

    private Level getLevel() {
        return (Level)DataFixUtils.orElse(Optional.ofNullable(this.minecraft.getSingleplayerServer()).map((integratedServer) -> {
            return integratedServer.getLevel(this.minecraft.level.dimension.getType());
        }), this.minecraft.level);
    }

    @Nullable
    private LevelChunk getServerChunk() {
        if (this.serverChunk == null) {
            IntegratedServer integratedServer = this.minecraft.getSingleplayerServer();
            if (integratedServer != null) {
                ServerLevel serverLevel = integratedServer.getLevel(this.minecraft.level.dimension.getType());
                if (serverLevel != null) {
                    this.serverChunk = serverLevel.getChunkSource().getChunkFuture(this.lastPos.x, this.lastPos.z, ChunkStatus.FULL, false).thenApply((either) -> {
                        return (LevelChunk)either.map((chunkAccess) -> {
                            return (LevelChunk)chunkAccess;
                        }, (chunkLoadingFailure) -> {
                            return null;
                        });
                    });
                }
            }

            if (this.serverChunk == null) {
                this.serverChunk = CompletableFuture.completedFuture(this.getClientChunk());
            }
        }

        return (LevelChunk)this.serverChunk.getNow((Object)null);
    }

    private LevelChunk getClientChunk() {
        if (this.clientChunk == null) {
            this.clientChunk = this.minecraft.level.getChunk(this.lastPos.x, this.lastPos.z);
        }

        return this.clientChunk;
    }

    protected List<String> getSystemInformation() {
        long l = Runtime.getRuntime().maxMemory();
        long m = Runtime.getRuntime().totalMemory();
        long n = Runtime.getRuntime().freeMemory();
        long o = m - n;
        List<String> list = Lists.newArrayList((Object[])(String.format("Java: %s %dbit", System.getProperty("java.version"), this.minecraft.is64Bit() ? 64 : 32), String.format("Mem: % 2d%% %03d/%03dMB", o * 100L / l, bytesToMegabytes(o), bytesToMegabytes(l)), String.format("Allocated: % 2d%% %03dMB", m * 100L / l, bytesToMegabytes(m)), "", String.format("CPU: %s", GlUtil.getCpuInfo()), "", String.format("Display: %dx%d (%s)", Minecraft.getInstance().getWindow().getWidth(), Minecraft.getInstance().getWindow().getHeight(), GlUtil.getVendor()), GlUtil.getRenderer(), GlUtil.getOpenGLVersion()));
        if (this.minecraft.showOnlyReducedInfo()) {
            return list;
        } else {
            BlockPos blockPos2;
            UnmodifiableIterator var12;
            Map.Entry entry2;
            Iterator var16;
            ResourceLocation resourceLocation2;
            if (this.block.getType() == HitResult.Type.BLOCK) {
                blockPos2 = ((BlockHitResult)this.block).getBlockPos();
                BlockState blockState = this.minecraft.level.getBlockState(blockPos2);
                list.add("");
                list.add(ChatFormatting.UNDERLINE + "Targeted Block");
                list.add(String.valueOf(Registry.BLOCK.getKey(blockState.getBlock())));
                var12 = blockState.getValues().entrySet().iterator();

                while(var12.hasNext()) {
                    entry2 = (Map.Entry)var12.next();
                    list.add(this.getPropertyValueString(entry2));
                }

                var16 = this.minecraft.getConnection().getTags().getBlocks().getMatchingTags(blockState.getBlock()).iterator();

                while(var16.hasNext()) {
                    resourceLocation2 = (ResourceLocation)var16.next();
                    list.add("#" + resourceLocation2);
                }
            }

            if (this.liquid.getType() == HitResult.Type.BLOCK) {
                blockPos2 = ((BlockHitResult)this.liquid).getBlockPos();
                FluidState fluidState = this.minecraft.level.getFluidState(blockPos2);
                list.add("");
                list.add(ChatFormatting.UNDERLINE + "Targeted Fluid");
                list.add(String.valueOf(Registry.FLUID.getKey(fluidState.getType())));
                var12 = fluidState.getValues().entrySet().iterator();

                while(var12.hasNext()) {
                    entry2 = (Map.Entry)var12.next();
                    list.add(this.getPropertyValueString(entry2));
                }

                var16 = this.minecraft.getConnection().getTags().getFluids().getMatchingTags(fluidState.getType()).iterator();

                while(var16.hasNext()) {
                    resourceLocation2 = (ResourceLocation)var16.next();
                    list.add("#" + resourceLocation2);
                }
            }

            Entity entity = this.minecraft.crosshairPickEntity;
            if (entity != null) {
                list.add("");
                list.add(ChatFormatting.UNDERLINE + "Targeted Entity");
                list.add(String.valueOf(Registry.ENTITY_TYPE.getKey(entity.getType())));
            }

            return list;
        }
    }

    private String getPropertyValueString(Map.Entry<Property<?>, Comparable<?>> entry) {
        Property<?> property = (Property)entry.getKey();
        Comparable<?> comparable = (Comparable)entry.getValue();
        String string = Util.getPropertyName(property, comparable);
        if (Boolean.TRUE.equals(comparable)) {
            string = ChatFormatting.GREEN + string;
        } else if (Boolean.FALSE.equals(comparable)) {
            string = ChatFormatting.RED + string;
        }

        return property.getName() + ": " + string;
    }

    private void drawChart(Matrix4f matrix4f, MultiBufferSource.BufferSource bufferSource, FrameTimer frameTimer, int i, int j, boolean bl) {
        int k = frameTimer.getLogStart();
        int l = frameTimer.getLogEnd();
        long[] ls = frameTimer.getLog();
        int n = i;
        int o = Math.max(0, ls.length - j);
        int p = ls.length - o;
        int m = frameTimer.wrapIndex(k + o);
        long q = 0L;
        int r = Integer.MAX_VALUE;
        int s = Integer.MIN_VALUE;

        int v;
        for(v = 0; v < p; ++v) {
            int u = (int)(ls[frameTimer.wrapIndex(m + v)] / 1000000L);
            r = Math.min(r, u);
            s = Math.max(s, u);
            q += (long)u;
        }

        v = this.minecraft.getWindow().getGuiScaledHeight();
        Matrix4f matrix4f2 = matrix4f.copy();
        matrix4f2.multiply(Matrix4f.createTranslateMatrix(0.0F, 0.0F, 100.0F));
        fill(matrix4f2, i, v - 60, i + p, v, -1873784752);
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
        RenderSystem.enableBlend();
        RenderSystem.disableTexture();
        RenderSystem.defaultBlendFunc();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_COLOR);

        int db;
        while(m != l) {
            int w = frameTimer.scaleSampleTo(ls[m], bl ? 30 : 60, bl ? 60 : 20);
            int x = bl ? 100 : 60;
            int y = this.getSampleColor(Mth.clamp(w, 0, x), 0, x / 2, x);
            db = y >> 24 & 255;
            int ab = y >> 16 & 255;
            int bb = y >> 8 & 255;
            int cb = y & 255;
            bufferBuilder.vertex(matrix4f, (float)(n + 1), (float)v, 0.0F).color(ab, bb, cb, db).endVertex();
            bufferBuilder.vertex(matrix4f, (float)n, (float)v, 0.0F).color(ab, bb, cb, db).endVertex();
            bufferBuilder.vertex(matrix4f, (float)n, (float)(v - w + 1), 0.0F).color(ab, bb, cb, db).endVertex();
            bufferBuilder.vertex(matrix4f, (float)(n + 1), (float)(v - w + 1), 0.0F).color(ab, bb, cb, db).endVertex();
            ++n;
            m = frameTimer.wrapIndex(m + 1);
        }

        bufferBuilder.end();
        BufferUploader.end(bufferBuilder);
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
        if (bl) {
            this.font.drawInBatch("60 FPS", (float)(i + 2), (float)(v - 30 + 2), 14737632, false, matrix4f, bufferSource, false, -1873784752, 15728880);
            this.hLine(i, i + p - 1, v - 30, -1);
            this.font.drawInBatch("30 FPS", (float)(i + 2), (float)(v - 60 + 2), 14737632, false, matrix4f, bufferSource, false, -1873784752, 15728880);
            this.hLine(i, i + p - 1, v - 60, -1);
        } else {
            this.font.drawInBatch("20 TPS", (float)(i + 2), (float)(v - 60 + 2), 14737632, false, matrix4f, bufferSource, false, -1873784752, 15728880);
            this.hLine(i, i + p - 1, v - 60, -1);
        }

        this.hLine(i, i + p - 1, v - 1, -1);
        this.vLine(i, v - 60, v, -1);
        this.vLine(i + p - 1, v - 60, v, -1);
        if (bl && this.minecraft.options.framerateLimit > 0 && this.minecraft.options.framerateLimit <= 250) {
            this.hLine(i, i + p - 1, v - 1 - (int)(1800.0 / (double)this.minecraft.options.framerateLimit), -16711681);
        }

        String string = r + " ms min";
        String string2 = q / (long)p + " ms avg";
        String string3 = s + " ms max";
        int var10000 = v - 60;
        this.font.getClass();
        db = var10000 - 9;
        this.font.drawInBatch(string, (float)(i + 2), (float)db, 14737632, false, matrix4f, bufferSource, false, -1873784752, 15728880);
        this.font.drawInBatch(string2, (float)(i + p / 2 - this.font.width(string2) / 2), (float)db, 14737632, false, matrix4f, bufferSource, false, -1873784752, 15728880);
        this.font.drawInBatch(string3, (float)(i + p - this.font.width(string3)), (float)db, 14737632, false, matrix4f, bufferSource, false, -1873784752, 15728880);
    }

    private int getSampleColor(int i, int j, int k, int l) {
        return i < k ? this.colorLerp(-16711936, -256, (float)i / (float)k) : this.colorLerp(-256, -65536, (float)(i - k) / (float)(l - k));
    }

    private int colorLerp(int i, int j, float f) {
        int k = i >> 24 & 255;
        int l = i >> 16 & 255;
        int m = i >> 8 & 255;
        int n = i & 255;
        int o = j >> 24 & 255;
        int p = j >> 16 & 255;
        int q = j >> 8 & 255;
        int r = j & 255;
        int s = Mth.clamp((int)Mth.lerp(f, (float)k, (float)o), 0, 255);
        int t = Mth.clamp((int)Mth.lerp(f, (float)l, (float)p), 0, 255);
        int u = Mth.clamp((int)Mth.lerp(f, (float)m, (float)q), 0, 255);
        int v = Mth.clamp((int)Mth.lerp(f, (float)n, (float)r), 0, 255);
        return s << 24 | t << 16 | u << 8 | v;
    }

    private static long bytesToMegabytes(long l) {
        return l / 1024L / 1024L;
    }
}

