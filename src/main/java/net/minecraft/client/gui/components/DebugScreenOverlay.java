package net.minecraft.client.gui.components;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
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
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Map.Entry;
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
    private static final Map<Heightmap.Types, String> HEIGHTMAP_NAMES = Util.make(new EnumMap<>(Heightmap.Types.class), enumMap -> {
        enumMap.put(Heightmap.Types.WORLD_SURFACE_WG, "SW");
        enumMap.put(Heightmap.Types.WORLD_SURFACE, "S");
        enumMap.put(Heightmap.Types.OCEAN_FLOOR_WG, "OW");
        enumMap.put(Heightmap.Types.OCEAN_FLOOR, "O");
        enumMap.put(Heightmap.Types.MOTION_BLOCKING, "M");
        enumMap.put(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, "ML");
    });
    private final Minecraft minecraft;
    private final DebugScreenOverlay.AllocationRateCalculator allocationRateCalculator;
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
        this.allocationRateCalculator = new DebugScreenOverlay.AllocationRateCalculator();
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
        list.add(
            "Debug: Pie [shift]: "
                + (this.minecraft.options.renderDebugCharts ? "visible" : "hidden")
                + (bl ? " FPS + TPS" : " FPS")
                + " [alt]: "
                + (this.minecraft.options.renderFpsChart ? "visible" : "hidden")
        );
        list.add("For help: press F3 + Q");

        for (int i = 0; i < list.size(); i++) {
            String string = list.get(i);
            if (!Strings.isNullOrEmpty(string)) {
                int j = 9;
                int k = this.font.width(string);
                int l = 2;
                int m = 2 + j * i;
                fill(poseStack, 1, m - 1, 2 + k + 1, m + j - 1, -1873784752);
                this.font.draw(poseStack, string, 2.0F, m, 14737632);
            }
        }
    }

    protected void drawSystemInformation(PoseStack poseStack) {
        List<String> list = this.getSystemInformation();

        for (int i = 0; i < list.size(); i++) {
            String string = list.get(i);
            if (!Strings.isNullOrEmpty(string)) {
                int j = 9;
                int k = this.font.width(string);
                int l = this.minecraft.getWindow().getGuiScaledWidth() - 2 - k;
                int m = 2 + j * i;
                fill(poseStack, l - 1, m - 1, l + k + 1, m + j - 1, -1873784752);
                this.font.draw(poseStack, string, l, m, 14737632);
            }
        }
    }

    protected List<String> getGameInformation() {
        IntegratedServer integratedServer = this.minecraft.getSingleplayerServer();
        Connection connection = this.minecraft.getConnection().getConnection();
        float f = connection.getAverageSentPackets();
        float g = connection.getAverageReceivedPackets();
        String string;
        if (integratedServer != null) {
            string = String.format(Locale.ROOT, "Integrated server @ %.0f ms ticks, %.0f tx, %.0f rx", integratedServer.getAverageTickTime(), f, g);
        } else {
            string = String.format(Locale.ROOT, "\"%s\" server, %.0f tx, %.0f rx", this.minecraft.player.getServerBrand(), f, g);
        }

        BlockPos blockPos = this.minecraft.getCameraEntity().blockPosition();
        if (this.minecraft.showOnlyReducedInfo()) {
            return Lists.newArrayList(
                "Minecraft "
                    + SharedConstants.getCurrentVersion().getName()
                    + " ("
                    + this.minecraft.getLaunchedVersion()
                    + "/"
                    + ClientBrandRetriever.getClientModName()
                    + ")",
                this.minecraft.fpsString,
                string,
                this.minecraft.levelRenderer.getChunkStatistics(),
                this.minecraft.levelRenderer.getEntityStatistics(),
                "P: " + this.minecraft.particleEngine.countParticles() + ". T: " + this.minecraft.level.getEntityCount(),
                this.minecraft.level.gatherChunkSourceStats(),
                "",
                String.format(Locale.ROOT, "Chunk-relative: %d %d %d", blockPos.getX() & 15, blockPos.getY() & 15, blockPos.getZ() & 15)
            );
        }

        Entity entity = this.minecraft.getCameraEntity();
        Direction direction = entity.getDirection();

        String string7 = switch (direction) {
            case NORTH -> "Towards negative Z";
            case SOUTH -> "Towards positive Z";
            case WEST -> "Towards negative X";
            case EAST -> "Towards positive X";
            default -> "Invalid";
        };
        ChunkPos chunkPos = new ChunkPos(blockPos);
        if (!Objects.equals(this.lastPos, chunkPos)) {
            this.lastPos = chunkPos;
            this.clearChunkCache();
        }

        Level level = this.getLevel();
        LongSet longSet = level instanceof ServerLevel ? ((ServerLevel)level).getForcedChunks() : LongSets.EMPTY_SET;
        List<String> list = Lists.newArrayList(
            "Minecraft "
                + SharedConstants.getCurrentVersion().getName()
                + " ("
                + this.minecraft.getLaunchedVersion()
                + "/"
                + ClientBrandRetriever.getClientModName()
                + ("release".equalsIgnoreCase(this.minecraft.getVersionType()) ? "" : "/" + this.minecraft.getVersionType())
                + ")",
            this.minecraft.fpsString,
            string,
            this.minecraft.levelRenderer.getChunkStatistics(),
            this.minecraft.levelRenderer.getEntityStatistics(),
            "P: " + this.minecraft.particleEngine.countParticles() + ". T: " + this.minecraft.level.getEntityCount(),
            this.minecraft.level.gatherChunkSourceStats()
        );
        String string8 = this.getServerChunkStats();
        if (string8 != null) {
            list.add(string8);
        }

        list.add(this.minecraft.level.dimension().location() + " FC: " + longSet.size());
        list.add("");
        list.add(
            String.format(
                Locale.ROOT,
                "XYZ: %.3f / %.5f / %.3f",
                this.minecraft.getCameraEntity().getX(),
                this.minecraft.getCameraEntity().getY(),
                this.minecraft.getCameraEntity().getZ()
            )
        );
        list.add(
            String.format(
                Locale.ROOT,
                "Block: %d %d %d [%d %d %d]",
                blockPos.getX(),
                blockPos.getY(),
                blockPos.getZ(),
                blockPos.getX() & 15,
                blockPos.getY() & 15,
                blockPos.getZ() & 15
            )
        );
        list.add(
            String.format(
                Locale.ROOT,
                "Chunk: %d %d %d [%d %d in r.%d.%d.mca]",
                chunkPos.x,
                SectionPos.blockToSectionCoord(blockPos.getY()),
                chunkPos.z,
                chunkPos.getRegionLocalX(),
                chunkPos.getRegionLocalZ(),
                chunkPos.getRegionX(),
                chunkPos.getRegionZ()
            )
        );
        list.add(
            String.format(
                Locale.ROOT, "Facing: %s (%s) (%.1f / %.1f)", direction, string7, Mth.wrapDegrees(entity.getYRot()), Mth.wrapDegrees(entity.getXRot())
            )
        );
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

            for (Heightmap.Types types : Heightmap.Types.values()) {
                if (types.sendToClient()) {
                    stringBuilder.append(" ")
                        .append(HEIGHTMAP_NAMES.get(types))
                        .append(": ")
                        .append(levelChunk.getHeight(types, blockPos.getX(), blockPos.getZ()));
                }
            }

            list.add(stringBuilder.toString());
            stringBuilder.setLength(0);
            stringBuilder.append("SH");

            for (Heightmap.Types types2 : Heightmap.Types.values()) {
                if (types2.keepAfterWorldgen()) {
                    stringBuilder.append(" ").append(HEIGHTMAP_NAMES.get(types2)).append(": ");
                    if (levelChunk2 != null) {
                        stringBuilder.append(levelChunk2.getHeight(types2, blockPos.getX(), blockPos.getZ()));
                    } else {
                        stringBuilder.append("??");
                    }
                }
            }

            list.add(stringBuilder.toString());
            if (blockPos.getY() >= this.minecraft.level.getMinBuildHeight() && blockPos.getY() < this.minecraft.level.getMaxBuildHeight()) {
                list.add("Biome: " + printBiome(this.minecraft.level.getBiome(blockPos)));
                long l = 0L;
                float h = 0.0F;
                if (levelChunk2 != null) {
                    h = level.getMoonBrightness();
                    l = levelChunk2.getInhabitedTime();
                }

                DifficultyInstance difficultyInstance = new DifficultyInstance(level.getDifficulty(), level.getDayTime(), l, h);
                list.add(
                    String.format(
                        Locale.ROOT,
                        "Local Difficulty: %.2f // %.2f (Day %d)",
                        difficultyInstance.getEffectiveDifficulty(),
                        difficultyInstance.getSpecialMultiplier(),
                        this.minecraft.level.getDayTime() / 24000L
                    )
                );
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
                list.add(
                    "SC: "
                        + m
                        + ", "
                        + Stream.of(MobCategory.values())
                            .map(mobCategory -> Character.toUpperCase(mobCategory.getName().charAt(0)) + ": " + object2IntMap.getInt(mobCategory))
                            .collect(Collectors.joining(", "))
                );
            } else {
                list.add("SC: N/A");
            }
        }

        PostChain postChain = this.minecraft.gameRenderer.currentEffect();
        if (postChain != null) {
            list.add("Shader: " + postChain.getName());
        }

        list.add(
            this.minecraft.getSoundManager().getDebugString()
                + String.format(Locale.ROOT, " (Mood %d%%)", Math.round(this.minecraft.player.getCurrentMood() * 100.0F))
        );
        return list;
    }

    private static String printBiome(Holder<Biome> biomeHolder) {
        return biomeHolder.unwrap().map(biomeKey -> biomeKey.location().toString(), biome -> "[unregistered " + biome + "]");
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
        return DataFixUtils.orElse(
            Optional.ofNullable(this.minecraft.getSingleplayerServer())
                .flatMap(integratedServer -> Optional.ofNullable(integratedServer.getLevel(this.minecraft.level.dimension()))),
            this.minecraft.level
        );
    }

    @Nullable
    private LevelChunk getServerChunk() {
        if (this.serverChunk == null) {
            ServerLevel serverLevel = this.getServerLevel();
            if (serverLevel != null) {
                this.serverChunk = serverLevel.getChunkSource()
                    .getChunkFuture(this.lastPos.x, this.lastPos.z, ChunkStatus.FULL, false)
                    .thenApply(either -> either.map(chunkAccess -> (LevelChunk)chunkAccess, chunkLoadingFailure -> null));
            }

            if (this.serverChunk == null) {
                this.serverChunk = CompletableFuture.completedFuture(this.getClientChunk());
            }
        }

        return this.serverChunk.getNow(null);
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
        List<String> list = Lists.newArrayList(
            String.format(Locale.ROOT, "Java: %s %dbit", System.getProperty("java.version"), this.minecraft.is64Bit() ? 64 : 32),
            String.format(Locale.ROOT, "Mem: % 2d%% %03d/%03dMB", o * 100L / l, bytesToMegabytes(o), bytesToMegabytes(l)),
            String.format(Locale.ROOT, "Allocation rate: %03dMB /s", bytesToMegabytes(this.allocationRateCalculator.bytesAllocatedPerSecond(o))),
            String.format(Locale.ROOT, "Allocated: % 2d%% %03dMB", m * 100L / l, bytesToMegabytes(m)),
            "",
            String.format(Locale.ROOT, "CPU: %s", GlUtil.getCpuInfo()),
            "",
            String.format(
                Locale.ROOT,
                "Display: %dx%d (%s)",
                Minecraft.getInstance().getWindow().getWidth(),
                Minecraft.getInstance().getWindow().getHeight(),
                GlUtil.getVendor()
            ),
            GlUtil.getRenderer(),
            GlUtil.getOpenGLVersion()
        );
        if (this.minecraft.showOnlyReducedInfo()) {
            return list;
        }

        if (this.block.getType() == HitResult.Type.BLOCK) {
            BlockPos blockPos = ((BlockHitResult)this.block).getBlockPos();
            BlockState blockState = this.minecraft.level.getBlockState(blockPos);
            list.add("");
            list.add(ChatFormatting.UNDERLINE + "Targeted Block: " + blockPos.getX() + ", " + blockPos.getY() + ", " + blockPos.getZ());
            list.add(String.valueOf(BuiltInRegistries.BLOCK.getKey(blockState.getBlock())));

            for (Entry<Property<?>, Comparable<?>> entry : blockState.getValues().entrySet()) {
                list.add(this.getPropertyValueString(entry));
            }

            blockState.getTags().map(tagKey -> "#" + tagKey.location()).forEach(list::add);
        }

        if (this.liquid.getType() == HitResult.Type.BLOCK) {
            BlockPos blockPos2 = ((BlockHitResult)this.liquid).getBlockPos();
            FluidState fluidState = this.minecraft.level.getFluidState(blockPos2);
            list.add("");
            list.add(ChatFormatting.UNDERLINE + "Targeted Fluid: " + blockPos2.getX() + ", " + blockPos2.getY() + ", " + blockPos2.getZ());
            list.add(String.valueOf(BuiltInRegistries.FLUID.getKey(fluidState.getType())));

            for (Entry<Property<?>, Comparable<?>> entry2 : fluidState.getValues().entrySet()) {
                list.add(this.getPropertyValueString(entry2));
            }

            fluidState.getTags().map(tagKey -> "#" + tagKey.location()).forEach(list::add);
        }

        Entity entity = this.minecraft.crosshairPickEntity;
        if (entity != null) {
            list.add("");
            list.add(ChatFormatting.UNDERLINE + "Targeted Entity");
            list.add(String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType())));
        }

        return list;
    }

    private String getPropertyValueString(Entry<Property<?>, Comparable<?>> entry) {
        Property<?> property = entry.getKey();
        Comparable<?> comparable = entry.getValue();
        String string = Util.getPropertyName(property, comparable);
        if (Boolean.TRUE.equals(comparable)) {
            string = ChatFormatting.GREEN + string;
        } else if (Boolean.FALSE.equals(comparable)) {
            string = ChatFormatting.RED + string;
        }

        return property.getName() + ": " + string;
    }

    /**
     * @param drawForFps If set to true, will draw debugChart for FPS. If set to false, will draw for TPS.
     */
    private void drawChart(PoseStack poseStack, FrameTimer frameTimer, int i, int j, boolean drawForFps) {
        RenderSystem.disableDepthTest();
        int k = frameTimer.getLogStart();
        int l = frameTimer.getLogEnd();
        long[] ls = frameTimer.getLog();
        int m = k;
        int n = i;
        int o = Math.max(0, ls.length - j);
        int p = ls.length - o;
        m = frameTimer.wrapIndex(m + o);
        long q = 0L;
        int r = Integer.MAX_VALUE;
        int s = Integer.MIN_VALUE;

        for (int t = 0; t < p; t++) {
            int u = (int)(ls[frameTimer.wrapIndex(m + t)] / 1000000L);
            r = Math.min(r, u);
            s = Math.max(s, u);
            q += u;
        }

        int v = this.minecraft.getWindow().getGuiScaledHeight();
        fill(poseStack, i, v - 60, i + p, v, -1873784752);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
        RenderSystem.enableBlend();
        RenderSystem.disableTexture();
        RenderSystem.defaultBlendFunc();
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        Matrix4f matrix4f = Transformation.identity().getMatrix();

        while (m != l) {
            int w = frameTimer.scaleSampleTo(ls[m], drawForFps ? 30 : 60, drawForFps ? 60 : 20);
            int x = drawForFps ? 100 : 60;
            int y = this.getSampleColor(Mth.clamp(w, 0, x), 0, x / 2, x);
            int z = y >> 24 & 0xFF;
            int ab = y >> 16 & 0xFF;
            int bb = y >> 8 & 0xFF;
            int cb = y & 0xFF;
            bufferBuilder.vertex(matrix4f, n + 1, v, 0.0F).color(ab, bb, cb, z).endVertex();
            bufferBuilder.vertex(matrix4f, n + 1, v - w + 1, 0.0F).color(ab, bb, cb, z).endVertex();
            bufferBuilder.vertex(matrix4f, n, v - w + 1, 0.0F).color(ab, bb, cb, z).endVertex();
            bufferBuilder.vertex(matrix4f, n, v, 0.0F).color(ab, bb, cb, z).endVertex();
            n++;
            m = frameTimer.wrapIndex(m + 1);
        }

        BufferUploader.drawWithShader(bufferBuilder.end());
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
        if (drawForFps) {
            fill(poseStack, i + 1, v - 30 + 1, i + 14, v - 30 + 10, -1873784752);
            this.font.draw(poseStack, "60 FPS", i + 2, v - 30 + 2, 14737632);
            this.hLine(poseStack, i, i + p - 1, v - 30, -1);
            fill(poseStack, i + 1, v - 60 + 1, i + 14, v - 60 + 10, -1873784752);
            this.font.draw(poseStack, "30 FPS", i + 2, v - 60 + 2, 14737632);
            this.hLine(poseStack, i, i + p - 1, v - 60, -1);
        } else {
            fill(poseStack, i + 1, v - 60 + 1, i + 14, v - 60 + 10, -1873784752);
            this.font.draw(poseStack, "20 TPS", i + 2, v - 60 + 2, 14737632);
            this.hLine(poseStack, i, i + p - 1, v - 60, -1);
        }

        this.hLine(poseStack, i, i + p - 1, v - 1, -1);
        this.vLine(poseStack, i, v - 60, v, -1);
        this.vLine(poseStack, i + p - 1, v - 60, v, -1);
        int db = this.minecraft.options.framerateLimit().get();
        if (drawForFps && db > 0 && db <= 250) {
            this.hLine(poseStack, i, i + p - 1, v - 1 - (int)(1800.0 / db), -16711681);
        }

        String string = r + " ms min";
        String string2 = q / p + " ms avg";
        String string3 = s + " ms max";
        this.font.drawShadow(poseStack, string, i + 2, v - 60 - 9, 14737632);
        this.font.drawShadow(poseStack, string2, i + p / 2 - this.font.width(string2) / 2, v - 60 - 9, 14737632);
        this.font.drawShadow(poseStack, string3, i + p - this.font.width(string3), v - 60 - 9, 14737632);
        RenderSystem.enableDepthTest();
    }

    private int getSampleColor(int height, int heightMin, int heightMid, int heightMax) {
        return height < heightMid
            ? this.colorLerp(-16711936, -256, (float)height / heightMid)
            : this.colorLerp(-256, -65536, (float)(height - heightMid) / (heightMax - heightMid));
    }

    private int colorLerp(int col1, int col2, float factor) {
        int i = col1 >> 24 & 0xFF;
        int j = col1 >> 16 & 0xFF;
        int k = col1 >> 8 & 0xFF;
        int l = col1 & 0xFF;
        int m = col2 >> 24 & 0xFF;
        int n = col2 >> 16 & 0xFF;
        int o = col2 >> 8 & 0xFF;
        int p = col2 & 0xFF;
        int q = Mth.clamp((int)Mth.lerp(factor, i, m), 0, 255);
        int r = Mth.clamp((int)Mth.lerp(factor, j, n), 0, 255);
        int s = Mth.clamp((int)Mth.lerp(factor, k, o), 0, 255);
        int t = Mth.clamp((int)Mth.lerp(factor, l, p), 0, 255);
        return q << 24 | r << 16 | s << 8 | t;
    }

    private static long bytesToMegabytes(long bytes) {
        return bytes / 1024L / 1024L;
    }

    @Environment(EnvType.CLIENT)
    static class AllocationRateCalculator {
        private static final int UPDATE_INTERVAL_MS = 500;
        private static final List<GarbageCollectorMXBean> GC_MBEANS = ManagementFactory.getGarbageCollectorMXBeans();
        private long lastTime = 0L;
        private long lastHeapUsage = -1L;
        private long lastGcCounts = -1L;
        private long lastRate = 0L;

        long bytesAllocatedPerSecond(long l) {
            long m = System.currentTimeMillis();
            if (m - this.lastTime < 500L) {
                return this.lastRate;
            }

            long n = gcCounts();
            if (this.lastTime != 0L && n == this.lastGcCounts) {
                double d = (double)TimeUnit.SECONDS.toMillis(1L) / (m - this.lastTime);
                long o = l - this.lastHeapUsage;
                this.lastRate = Math.round(o * d);
            }

            this.lastTime = m;
            this.lastHeapUsage = l;
            this.lastGcCounts = n;
            return this.lastRate;
        }

        private static long gcCounts() {
            long l = 0L;

            for (GarbageCollectorMXBean garbageCollectorMXBean : GC_MBEANS) {
                l += garbageCollectorMXBean.getCollectionCount();
            }

            return l;
        }
    }
}

