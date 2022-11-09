package net.minecraft.client.gui.components;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.blaze3d.platform.GlUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.math.Transformation;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;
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
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.Connection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.FrameTimer;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class DebugScreenOverlay extends GuiComponent {
    private static final int COLOR_GREY = 14737632;
    private static final int MARGIN_RIGHT = 2;
    private static final int MARGIN_LEFT = 2;
    private static final int MARGIN_TOP = 2;
    private static final Map<Heightmap.Types, String> HEIGHTMAP_NAMES = (Map)Util.make(new EnumMap(Heightmap.Types.class), (enumMap) -> {
        enumMap.put(Heightmap.Types.WORLD_SURFACE_WG, "SW");
        enumMap.put(Heightmap.Types.WORLD_SURFACE, "S");
        enumMap.put(Heightmap.Types.OCEAN_FLOOR_WG, "OW");
        enumMap.put(Heightmap.Types.OCEAN_FLOOR, "O");
        enumMap.put(Heightmap.Types.MOTION_BLOCKING, "M");
        enumMap.put(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, "ML");
    });
    private final Minecraft minecraft;
    private final AllocationRateCalculator allocationRateCalculator;
    private final Font font;
    private HitResult block;
    private HitResult liquid;
    @Nullable
    private ChunkPos lastPos;
    @Nullable
    private LevelChunk clientChunk;
    @Nullable
    private CompletableFuture<LevelChunk> serverChunk;
    private static final int RED = -65536;
    private static final int YELLOW = -256;
    private static final int GREEN = -16711936;

    public DebugScreenOverlay(Minecraft minecraft) {
        this.minecraft = minecraft;
        this.allocationRateCalculator = new AllocationRateCalculator();
        this.font = minecraft.font;
    }

    public void clearChunkCache() {
        this.serverChunk = null;
        this.clientChunk = null;
    }

    public void render(PoseStack poseStack) {
        this.minecraft.getProfiler().push("debug");
        Entity entity = this.minecraft.getCameraEntity();
        this.block = entity.pick(20.0, 0.0F, false);
        this.liquid = entity.pick(20.0, 0.0F, true);
        this.drawGameInformation(poseStack);
        this.drawSystemInformation(poseStack);
        if (this.minecraft.options.renderFpsChart) {
            int i = this.minecraft.getWindow().getGuiScaledWidth();
            this.drawChart(poseStack, this.minecraft.getFrameTimer(), 0, i / 2, true);
            IntegratedServer integratedServer = this.minecraft.getSingleplayerServer();
            if (integratedServer != null) {
                this.drawChart(poseStack, integratedServer.getFrameTimer(), i - Math.min(i / 2, 240), i / 2, false);
            }
        }

        this.minecraft.getProfiler().pop();
    }

    protected void drawGameInformation(PoseStack poseStack) {
        List<String> list = this.getGameInformation();
        list.add("");
        boolean bl = this.minecraft.getSingleplayerServer() != null;
        String var10001 = this.minecraft.options.renderDebugCharts ? "visible" : "hidden";
        list.add("Debug: Pie [shift]: " + var10001 + (bl ? " FPS + TPS" : " FPS") + " [alt]: " + (this.minecraft.options.renderFpsChart ? "visible" : "hidden"));
        list.add("For help: press F3 + Q");

        for(int i = 0; i < list.size(); ++i) {
            String string = (String)list.get(i);
            if (!Strings.isNullOrEmpty(string)) {
                Objects.requireNonNull(this.font);
                int j = 9;
                int k = this.font.width(string);
                int l = true;
                int m = 2 + j * i;
                fill(poseStack, 1, m - 1, 2 + k + 1, m + j - 1, -1873784752);
                this.font.draw(poseStack, string, 2.0F, (float)m, 14737632);
            }
        }

    }

    protected void drawSystemInformation(PoseStack poseStack) {
        List<String> list = this.getSystemInformation();

        for(int i = 0; i < list.size(); ++i) {
            String string = (String)list.get(i);
            if (!Strings.isNullOrEmpty(string)) {
                Objects.requireNonNull(this.font);
                int j = 9;
                int k = this.font.width(string);
                int l = this.minecraft.getWindow().getGuiScaledWidth() - 2 - k;
                int m = 2 + j * i;
                fill(poseStack, l - 1, m - 1, l + k + 1, m + j - 1, -1873784752);
                this.font.draw(poseStack, string, (float)l, (float)m, 14737632);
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
            string2 = String.format(Locale.ROOT, "Integrated server @ %.0f ms ticks, %.0f tx, %.0f rx", integratedServer.getAverageTickTime(), f, g);
        } else {
            string2 = String.format(Locale.ROOT, "\"%s\" server, %.0f tx, %.0f rx", this.minecraft.player.getServerBrand(), f, g);
        }

        BlockPos blockPos = this.minecraft.getCameraEntity().blockPosition();
        String[] var10000;
        String var10003;
        if (this.minecraft.showOnlyReducedInfo()) {
            var10000 = new String[9];
            var10003 = SharedConstants.getCurrentVersion().getName();
            var10000[0] = "Minecraft " + var10003 + " (" + this.minecraft.getLaunchedVersion() + "/" + ClientBrandRetriever.getClientModName() + ")";
            var10000[1] = this.minecraft.fpsString;
            var10000[2] = string2;
            var10000[3] = this.minecraft.levelRenderer.getChunkStatistics();
            var10000[4] = this.minecraft.levelRenderer.getEntityStatistics();
            var10003 = this.minecraft.particleEngine.countParticles();
            var10000[5] = "P: " + var10003 + ". T: " + this.minecraft.level.getEntityCount();
            var10000[6] = this.minecraft.level.gatherChunkSourceStats();
            var10000[7] = "";
            var10000[8] = String.format(Locale.ROOT, "Chunk-relative: %d %d %d", blockPos.getX() & 15, blockPos.getY() & 15, blockPos.getZ() & 15);
            return Lists.newArrayList((Object[])var10000);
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
            var10000 = new String[7];
            var10003 = SharedConstants.getCurrentVersion().getName();
            var10000[0] = "Minecraft " + var10003 + " (" + this.minecraft.getLaunchedVersion() + "/" + ClientBrandRetriever.getClientModName() + ("release".equalsIgnoreCase(this.minecraft.getVersionType()) ? "" : "/" + this.minecraft.getVersionType()) + ")";
            var10000[1] = this.minecraft.fpsString;
            var10000[2] = string2;
            var10000[3] = this.minecraft.levelRenderer.getChunkStatistics();
            var10000[4] = this.minecraft.levelRenderer.getEntityStatistics();
            var10003 = this.minecraft.particleEngine.countParticles();
            var10000[5] = "P: " + var10003 + ". T: " + this.minecraft.level.getEntityCount();
            var10000[6] = this.minecraft.level.gatherChunkSourceStats();
            List<String> list = Lists.newArrayList((Object[])var10000);
            String string8 = this.getServerChunkStats();
            if (string8 != null) {
                list.add(string8);
            }

            ResourceLocation var10001 = this.minecraft.level.dimension().location();
            list.add("" + var10001 + " FC: " + ((LongSet)longSet).size());
            list.add("");
            list.add(String.format(Locale.ROOT, "XYZ: %.3f / %.5f / %.3f", this.minecraft.getCameraEntity().getX(), this.minecraft.getCameraEntity().getY(), this.minecraft.getCameraEntity().getZ()));
            list.add(String.format(Locale.ROOT, "Block: %d %d %d [%d %d %d]", blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX() & 15, blockPos.getY() & 15, blockPos.getZ() & 15));
            list.add(String.format(Locale.ROOT, "Chunk: %d %d %d [%d %d in r.%d.%d.mca]", chunkPos.x, SectionPos.blockToSectionCoord(blockPos.getY()), chunkPos.z, chunkPos.getRegionLocalX(), chunkPos.getRegionLocalZ(), chunkPos.getRegionX(), chunkPos.getRegionZ()));
            list.add(String.format(Locale.ROOT, "Facing: %s (%s) (%.1f / %.1f)", direction, string7, Mth.wrapDegrees(entity.getYRot()), Mth.wrapDegrees(entity.getXRot())));
            LevelChunk levelChunk = this.getClientChunk();
            if (levelChunk.isEmpty()) {
                list.add("Waiting for chunk...");
            } else {
                int i = this.minecraft.level.getChunkSource().getLightEngine().getRawBrightness(blockPos, 0);
                int j = this.minecraft.level.getBrightness(LightLayer.SKY, blockPos);
                int k = this.minecraft.level.getBrightness(LightLayer.BLOCK, blockPos);
                list.add("Client Light: " + i + " (" + j + " sky, " + k + " block)");
                LevelChunk levelChunk2 = this.getServerChunk();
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
                if (blockPos.getY() >= this.minecraft.level.getMinBuildHeight() && blockPos.getY() < this.minecraft.level.getMaxBuildHeight()) {
                    Holder var27 = this.minecraft.level.getBiome(blockPos);
                    list.add("Biome: " + printBiome(var27));
                    long l = 0L;
                    float h = 0.0F;
                    if (levelChunk2 != null) {
                        h = level.getMoonBrightness();
                        l = levelChunk2.getInhabitedTime();
                    }

                    DifficultyInstance difficultyInstance = new DifficultyInstance(level.getDifficulty(), level.getDayTime(), l, h);
                    list.add(String.format(Locale.ROOT, "Local Difficulty: %.2f // %.2f (Day %d)", difficultyInstance.getEffectiveDifficulty(), difficultyInstance.getSpecialMultiplier(), this.minecraft.level.getDayTime() / 24000L));
                }

                if (levelChunk2 != null && levelChunk2.isOldNoiseGeneration()) {
                    list.add("Blending: Old");
                }
            }

            ServerLevel serverLevel = this.getServerLevel();
            if (serverLevel != null) {
                ServerChunkCache serverChunkCache = serverLevel.getChunkSource();
                ChunkGenerator chunkGenerator = serverChunkCache.getGenerator();
                RandomState randomState = serverChunkCache.randomState();
                chunkGenerator.addDebugScreenInfo(list, randomState, blockPos);
                Climate.Sampler sampler = randomState.sampler();
                BiomeSource biomeSource = chunkGenerator.getBiomeSource();
                biomeSource.addDebugInfo(list, blockPos, sampler);
                NaturalSpawner.SpawnState spawnState = serverChunkCache.getLastSpawnState();
                if (spawnState != null) {
                    Object2IntMap<MobCategory> object2IntMap = spawnState.getMobCategoryCounts();
                    int m = spawnState.getSpawnableChunkCount();
                    list.add("SC: " + m + ", " + (String)Stream.of(MobCategory.values()).map((mobCategory) -> {
                        char var10000 = Character.toUpperCase(mobCategory.getName().charAt(0));
                        return "" + var10000 + ": " + object2IntMap.getInt(mobCategory);
                    }).collect(Collectors.joining(", ")));
                } else {
                    list.add("SC: N/A");
                }
            }

            PostChain postChain = this.minecraft.gameRenderer.currentEffect();
            if (postChain != null) {
                list.add("Shader: " + postChain.getName());
            }

            String var29 = this.minecraft.getSoundManager().getDebugString();
            list.add(var29 + String.format(Locale.ROOT, " (Mood %d%%)", Math.round(this.minecraft.player.getCurrentMood() * 100.0F)));
            return list;
        }
    }

    private static String printBiome(Holder<Biome> holder) {
        return (String)holder.unwrap().map((resourceKey) -> {
            return resourceKey.location().toString();
        }, (biome) -> {
            return "[unregistered " + biome + "]";
        });
    }

    @Nullable
    private ServerLevel getServerLevel() {
        IntegratedServer integratedServer = this.minecraft.getSingleplayerServer();
        return integratedServer != null ? integratedServer.getLevel(this.minecraft.level.dimension()) : null;
    }

    @Nullable
    private String getServerChunkStats() {
        ServerLevel serverLevel = this.getServerLevel();
        return serverLevel != null ? serverLevel.gatherChunkSourceStats() : null;
    }

    private Level getLevel() {
        return (Level)DataFixUtils.orElse(Optional.ofNullable(this.minecraft.getSingleplayerServer()).flatMap((integratedServer) -> {
            return Optional.ofNullable(integratedServer.getLevel(this.minecraft.level.dimension()));
        }), this.minecraft.level);
    }

    @Nullable
    private LevelChunk getServerChunk() {
        if (this.serverChunk == null) {
            ServerLevel serverLevel = this.getServerLevel();
            if (serverLevel != null) {
                this.serverChunk = serverLevel.getChunkSource().getChunkFuture(this.lastPos.x, this.lastPos.z, ChunkStatus.FULL, false).thenApply((either) -> {
                    return (LevelChunk)either.map((chunkAccess) -> {
                        return (LevelChunk)chunkAccess;
                    }, (chunkLoadingFailure) -> {
                        return null;
                    });
                });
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
        List<String> list = Lists.newArrayList((Object[])(String.format(Locale.ROOT, "Java: %s %dbit", System.getProperty("java.version"), this.minecraft.is64Bit() ? 64 : 32), String.format(Locale.ROOT, "Mem: % 2d%% %03d/%03dMB", o * 100L / l, bytesToMegabytes(o), bytesToMegabytes(l)), String.format(Locale.ROOT, "Allocation rate: %03dMB /s", bytesToMegabytes(this.allocationRateCalculator.bytesAllocatedPerSecond(o))), String.format(Locale.ROOT, "Allocated: % 2d%% %03dMB", m * 100L / l, bytesToMegabytes(m)), "", String.format(Locale.ROOT, "CPU: %s", GlUtil.getCpuInfo()), "", String.format(Locale.ROOT, "Display: %dx%d (%s)", Minecraft.getInstance().getWindow().getWidth(), Minecraft.getInstance().getWindow().getHeight(), GlUtil.getVendor()), GlUtil.getRenderer(), GlUtil.getOpenGLVersion()));
        if (this.minecraft.showOnlyReducedInfo()) {
            return list;
        } else {
            BlockPos blockPos2;
            UnmodifiableIterator var12;
            Map.Entry entry2;
            Stream var10000;
            ChatFormatting var10001;
            if (this.block.getType() == HitResult.Type.BLOCK) {
                blockPos2 = ((BlockHitResult)this.block).getBlockPos();
                BlockState blockState = this.minecraft.level.getBlockState(blockPos2);
                list.add("");
                var10001 = ChatFormatting.UNDERLINE;
                list.add("" + var10001 + "Targeted Block: " + blockPos2.getX() + ", " + blockPos2.getY() + ", " + blockPos2.getZ());
                list.add(String.valueOf(BuiltInRegistries.BLOCK.getKey(blockState.getBlock())));
                var12 = blockState.getValues().entrySet().iterator();

                while(var12.hasNext()) {
                    entry2 = (Map.Entry)var12.next();
                    list.add(this.getPropertyValueString(entry2));
                }

                var10000 = blockState.getTags().map((tagKey) -> {
                    return "#" + tagKey.location();
                });
                Objects.requireNonNull(list);
                var10000.forEach(list::add);
            }

            if (this.liquid.getType() == HitResult.Type.BLOCK) {
                blockPos2 = ((BlockHitResult)this.liquid).getBlockPos();
                FluidState fluidState = this.minecraft.level.getFluidState(blockPos2);
                list.add("");
                var10001 = ChatFormatting.UNDERLINE;
                list.add("" + var10001 + "Targeted Fluid: " + blockPos2.getX() + ", " + blockPos2.getY() + ", " + blockPos2.getZ());
                list.add(String.valueOf(BuiltInRegistries.FLUID.getKey(fluidState.getType())));
                var12 = fluidState.getValues().entrySet().iterator();

                while(var12.hasNext()) {
                    entry2 = (Map.Entry)var12.next();
                    list.add(this.getPropertyValueString(entry2));
                }

                var10000 = fluidState.getTags().map((tagKey) -> {
                    return "#" + tagKey.location();
                });
                Objects.requireNonNull(list);
                var10000.forEach(list::add);
            }

            Entity entity = this.minecraft.crosshairPickEntity;
            if (entity != null) {
                list.add("");
                list.add(ChatFormatting.UNDERLINE + "Targeted Entity");
                list.add(String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType())));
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

        String var10000 = property.getName();
        return var10000 + ": " + string;
    }

    private void drawChart(PoseStack poseStack, FrameTimer frameTimer, int i, int j, boolean bl) {
        RenderSystem.disableDepthTest();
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
        fill(poseStack, i, v - 60, i + p, v, -1873784752);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
        RenderSystem.enableBlend();
        RenderSystem.disableTexture();
        RenderSystem.defaultBlendFunc();
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        int db;
        for(Matrix4f matrix4f = Transformation.identity().getMatrix(); m != l; m = frameTimer.wrapIndex(m + 1)) {
            db = frameTimer.scaleSampleTo(ls[m], bl ? 30 : 60, bl ? 60 : 20);
            int x = bl ? 100 : 60;
            int y = this.getSampleColor(Mth.clamp((int)db, (int)0, (int)x), 0, x / 2, x);
            int z = y >> 24 & 255;
            int ab = y >> 16 & 255;
            int bb = y >> 8 & 255;
            int cb = y & 255;
            bufferBuilder.vertex(matrix4f, (float)(n + 1), (float)v, 0.0F).color(ab, bb, cb, z).endVertex();
            bufferBuilder.vertex(matrix4f, (float)(n + 1), (float)(v - db + 1), 0.0F).color(ab, bb, cb, z).endVertex();
            bufferBuilder.vertex(matrix4f, (float)n, (float)(v - db + 1), 0.0F).color(ab, bb, cb, z).endVertex();
            bufferBuilder.vertex(matrix4f, (float)n, (float)v, 0.0F).color(ab, bb, cb, z).endVertex();
            ++n;
        }

        BufferUploader.drawWithShader(bufferBuilder.end());
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
        if (bl) {
            fill(poseStack, i + 1, v - 30 + 1, i + 14, v - 30 + 10, -1873784752);
            this.font.draw(poseStack, "60 FPS", (float)(i + 2), (float)(v - 30 + 2), 14737632);
            this.hLine(poseStack, i, i + p - 1, v - 30, -1);
            fill(poseStack, i + 1, v - 60 + 1, i + 14, v - 60 + 10, -1873784752);
            this.font.draw(poseStack, "30 FPS", (float)(i + 2), (float)(v - 60 + 2), 14737632);
            this.hLine(poseStack, i, i + p - 1, v - 60, -1);
        } else {
            fill(poseStack, i + 1, v - 60 + 1, i + 14, v - 60 + 10, -1873784752);
            this.font.draw(poseStack, "20 TPS", (float)(i + 2), (float)(v - 60 + 2), 14737632);
            this.hLine(poseStack, i, i + p - 1, v - 60, -1);
        }

        this.hLine(poseStack, i, i + p - 1, v - 1, -1);
        this.vLine(poseStack, i, v - 60, v, -1);
        this.vLine(poseStack, i + p - 1, v - 60, v, -1);
        db = (Integer)this.minecraft.options.framerateLimit().get();
        if (bl && db > 0 && db <= 250) {
            this.hLine(poseStack, i, i + p - 1, v - 1 - (int)(1800.0 / (double)db), -16711681);
        }

        String string = "" + r + " ms min";
        String string2 = q / (long)p + " ms avg";
        String string3 = "" + s + " ms max";
        Font var10000 = this.font;
        float var10003 = (float)(i + 2);
        int var10004 = v - 60;
        Objects.requireNonNull(this.font);
        var10000.drawShadow(poseStack, string, var10003, (float)(var10004 - 9), 14737632);
        var10000 = this.font;
        var10003 = (float)(i + p / 2 - this.font.width(string2) / 2);
        var10004 = v - 60;
        Objects.requireNonNull(this.font);
        var10000.drawShadow(poseStack, string2, var10003, (float)(var10004 - 9), 14737632);
        var10000 = this.font;
        var10003 = (float)(i + p - this.font.width(string3));
        var10004 = v - 60;
        Objects.requireNonNull(this.font);
        var10000.drawShadow(poseStack, string3, var10003, (float)(var10004 - 9), 14737632);
        RenderSystem.enableDepthTest();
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
        int s = Mth.clamp((int)((int)Mth.lerp(f, (float)k, (float)o)), (int)0, (int)255);
        int t = Mth.clamp((int)((int)Mth.lerp(f, (float)l, (float)p)), (int)0, (int)255);
        int u = Mth.clamp((int)((int)Mth.lerp(f, (float)m, (float)q)), (int)0, (int)255);
        int v = Mth.clamp((int)((int)Mth.lerp(f, (float)n, (float)r)), (int)0, (int)255);
        return s << 24 | t << 16 | u << 8 | v;
    }

    private static long bytesToMegabytes(long l) {
        return l / 1024L / 1024L;
    }

    @Environment(EnvType.CLIENT)
    private static class AllocationRateCalculator {
        private static final int UPDATE_INTERVAL_MS = 500;
        private static final List<GarbageCollectorMXBean> GC_MBEANS = ManagementFactory.getGarbageCollectorMXBeans();
        private long lastTime = 0L;
        private long lastHeapUsage = -1L;
        private long lastGcCounts = -1L;
        private long lastRate = 0L;

        AllocationRateCalculator() {
        }

        long bytesAllocatedPerSecond(long l) {
            long m = System.currentTimeMillis();
            if (m - this.lastTime < 500L) {
                return this.lastRate;
            } else {
                long n = gcCounts();
                if (this.lastTime != 0L && n == this.lastGcCounts) {
                    double d = (double)TimeUnit.SECONDS.toMillis(1L) / (double)(m - this.lastTime);
                    long o = l - this.lastHeapUsage;
                    this.lastRate = Math.round((double)o * d);
                }

                this.lastTime = m;
                this.lastHeapUsage = l;
                this.lastGcCounts = n;
                return this.lastRate;
            }
        }

        private static long gcCounts() {
            long l = 0L;

            GarbageCollectorMXBean garbageCollectorMXBean;
            for(Iterator var2 = GC_MBEANS.iterator(); var2.hasNext(); l += garbageCollectorMXBean.getCollectionCount()) {
                garbageCollectorMXBean = (GarbageCollectorMXBean)var2.next();
            }

            return l;
        }
    }
}

