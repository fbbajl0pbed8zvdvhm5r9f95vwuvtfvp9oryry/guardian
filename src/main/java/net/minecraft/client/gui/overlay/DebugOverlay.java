package net.minecraft.client.gui.overlay;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.datafixers.DataFixUtils;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.FrameTimeLogger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.network.Connection;
import net.minecraft.resource.Identifier;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Property;
import net.minecraft.text.Formatting;
import net.minecraft.unmapped.C_04050123;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.HitResult;
import net.minecraft.world.LightType;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.dimension.DimensionType;

@Environment(EnvType.CLIENT)
public class DebugOverlay extends GuiElement {
    private static final Map<HeightMap.Type, String> f_28564749 = Utils.make(new EnumMap<>(HeightMap.Type.class), enumMap -> {
        enumMap.put(HeightMap.Type.WORLD_SURFACE_WORLDGEN, "SW");
        enumMap.put(HeightMap.Type.WORLD_SURFACE, "S");
        enumMap.put(HeightMap.Type.OCEAN_FLOOR_WORLDGEN, "OW");
        enumMap.put(HeightMap.Type.OCEAN_FLOOR, "O");
        enumMap.put(HeightMap.Type.MOTION_BLOCKING, "M");
        enumMap.put(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, "ML");
    });
    private final Minecraft minecraft;
    private final TextRenderer textRenderer;
    private HitResult f_85392259;
    private HitResult f_78594099;
    @Nullable
    private ChunkPos f_99616116;
    @Nullable
    private WorldChunk f_96358889;
    @Nullable
    private CompletableFuture<WorldChunk> f_07270911;

    public DebugOverlay(Minecraft minecraft) {
        this.minecraft = minecraft;
        this.textRenderer = minecraft.textRenderer;
    }

    public void m_45421484() {
        this.f_07270911 = null;
        this.f_96358889 = null;
    }

    public void render() {
        this.minecraft.m_04248554().push("debug");
        GlStateManager.pushMatrix();
        Entity entity = this.minecraft.getCamera();
        this.f_85392259 = entity.rayTrace(20.0, 0.0F, false);
        this.f_78594099 = entity.rayTrace(20.0, 0.0F, true);
        this.drawGameInfo();
        this.drawSystemInfo();
        GlStateManager.popMatrix();
        if (this.minecraft.options.debugTpsEnabled) {
            int i = this.minecraft.window.getGuiScaledWidth();
            this.m_68151160(this.minecraft.getFrameTimeLogger(), 0, i / 2, true);
            IntegratedServer integratedServer = this.minecraft.getServer();
            if (integratedServer != null) {
                this.m_68151160(integratedServer.m_14131051(), i - Math.min(i / 2, 240), i / 2, false);
            }
        }

        this.minecraft.m_04248554().pop();
    }

    protected void drawGameInfo() {
        List<String> list = this.getGameInfo();
        list.add("");
        boolean bl = this.minecraft.getServer() != null;
        list.add(
            "Debug: Pie [shift]: "
                + (this.minecraft.options.debugProfilerEnabled ? "visible" : "hidden")
                + (bl ? " FPS + TPS" : " FPS")
                + " [alt]: "
                + (this.minecraft.options.debugTpsEnabled ? "visible" : "hidden")
        );
        list.add("For help: press F3 + Q");

        for (int i = 0; i < list.size(); i++) {
            String string = list.get(i);
            if (!Strings.isNullOrEmpty(string)) {
                int j = 9;
                int k = this.textRenderer.getWidth(string);
                int l = 2;
                int m = 2 + j * i;
                fill(1, m - 1, 2 + k + 1, m + j - 1, -1873784752);
                this.textRenderer.draw(string, 2.0F, m, 14737632);
            }
        }
    }

    protected void drawSystemInfo() {
        List<String> list = this.getSystemInfo();

        for (int i = 0; i < list.size(); i++) {
            String string = list.get(i);
            if (!Strings.isNullOrEmpty(string)) {
                int j = 9;
                int k = this.textRenderer.getWidth(string);
                int l = this.minecraft.window.getGuiScaledWidth() - 2 - k;
                int m = 2 + j * i;
                fill(l - 1, m - 1, l + k + 1, m + j - 1, -1873784752);
                this.textRenderer.draw(string, l, m, 14737632);
            }
        }
    }

    protected List<String> getGameInfo() {
        IntegratedServer integratedServer = this.minecraft.getServer();
        Connection connection = this.minecraft.getNetworkHandler().getConnection();
        float f = connection.getAverageSent();
        float g = connection.getAverageRecevied();
        String string;
        if (integratedServer != null) {
            string = String.format("Integrated server @ %.0f ms ticks, %.0f tx, %.0f rx", integratedServer.getAverageTickTime(), f, g);
        } else {
            string = String.format("\"%s\" server, %.0f tx, %.0f rx", this.minecraft.player.getServerBrand(), f, g);
        }

        BlockPos blockPos = new BlockPos(this.minecraft.getCamera().x, this.minecraft.getCamera().getShape().minY, this.minecraft.getCamera().z);
        if (this.minecraft.hasReducedDebugInfo()) {
            return Lists.newArrayList(
                "Minecraft "
                    + SharedConstants.m_66841122().getName()
                    + " ("
                    + this.minecraft.getGameVersion()
                    + "/"
                    + ClientBrandRetriever.getClientModName()
                    + ")",
                this.minecraft.fpsDebugInfo,
                string,
                this.minecraft.worldRenderer.getChunkDebugInfo(),
                this.minecraft.worldRenderer.getEntityDebugInfo(),
                "P: " + this.minecraft.particleManager.getDebugInfo() + ". T: " + this.minecraft.world.m_59492290(),
                this.minecraft.world.getChunkSourceDebugInfo(),
                "",
                String.format("Chunk-relative: %d %d %d", blockPos.getX() & 15, blockPos.getY() & 15, blockPos.getZ() & 15)
            );
        }

        Entity entity = this.minecraft.getCamera();
        Direction direction = entity.getHorizontalFacing();
        String string3;
        switch (direction) {
            case NORTH:
                string3 = "Towards negative Z";
                break;
            case SOUTH:
                string3 = "Towards positive Z";
                break;
            case WEST:
                string3 = "Towards negative X";
                break;
            case EAST:
                string3 = "Towards positive X";
                break;
            default:
                string3 = "Invalid";
        }

        ChunkPos chunkPos = new ChunkPos(blockPos);
        if (!Objects.equals(this.f_99616116, chunkPos)) {
            this.f_99616116 = chunkPos;
            this.m_45421484();
        }

        World world = this.m_26087298();
        LongSet longSet = world instanceof ServerWorld ? ((ServerWorld)world).m_52868788() : LongSets.EMPTY_SET;
        List<String> list = Lists.newArrayList(
            "Minecraft "
                + SharedConstants.m_66841122().getName()
                + " ("
                + this.minecraft.getGameVersion()
                + "/"
                + ClientBrandRetriever.getClientModName()
                + ("release".equalsIgnoreCase(this.minecraft.getVersionType()) ? "" : "/" + this.minecraft.getVersionType())
                + ")",
            this.minecraft.fpsDebugInfo,
            string,
            this.minecraft.worldRenderer.getChunkDebugInfo(),
            this.minecraft.worldRenderer.getEntityDebugInfo(),
            "P: " + this.minecraft.particleManager.getDebugInfo() + ". T: " + this.minecraft.world.m_59492290(),
            this.minecraft.world.getChunkSourceDebugInfo()
        );
        String string8 = this.m_47616928();
        if (string8 != null) {
            list.add(string8);
        }

        list.add(DimensionType.getKey(this.minecraft.world.dimension.getType()).toString() + " FC: " + Integer.toString(longSet.size()));
        list.add("");
        list.add(
            String.format(
                Locale.ROOT, "XYZ: %.3f / %.5f / %.3f", this.minecraft.getCamera().x, this.minecraft.getCamera().getShape().minY, this.minecraft.getCamera().z
            )
        );
        list.add(String.format("Block: %d %d %d", blockPos.getX(), blockPos.getY(), blockPos.getZ()));
        list.add(
            String.format(
                "Chunk: %d %d %d in %d %d %d",
                blockPos.getX() & 15,
                blockPos.getY() & 15,
                blockPos.getZ() & 15,
                blockPos.getX() >> 4,
                blockPos.getY() >> 4,
                blockPos.getZ() >> 4
            )
        );
        list.add(
            String.format(
                Locale.ROOT, "Facing: %s (%s) (%.1f / %.1f)", direction, string3, MathHelper.wrapDegrees(entity.yaw), MathHelper.wrapDegrees(entity.pitch)
            )
        );
        if (this.minecraft.world != null) {
            if (this.minecraft.world.isChunkLoaded(blockPos)) {
                WorldChunk worldChunk = this.m_30569687();
                if (worldChunk.isEmpty()) {
                    list.add("Waiting for chunk...");
                } else {
                    list.add(
                        "Client Light: "
                            + worldChunk.getLight(blockPos, 0)
                            + " ("
                            + this.minecraft.world.getLight(LightType.SKY, blockPos)
                            + " sky, "
                            + this.minecraft.world.getLight(LightType.BLOCK, blockPos)
                            + " block)"
                    );
                    WorldChunk worldChunk2 = this.m_66518685();
                    if (worldChunk2 != null) {
                        C_04050123 c_04050123 = world.getChunkSource().m_42492483();
                        list.add(
                            "Server Light: ("
                                + c_04050123.m_29793286(LightType.SKY).m_01234367(blockPos)
                                + " sky, "
                                + c_04050123.m_29793286(LightType.BLOCK).m_01234367(blockPos)
                                + " block)"
                        );
                    }

                    StringBuilder stringBuilder = new StringBuilder("CH");

                    for (HeightMap.Type type : HeightMap.Type.values()) {
                        if (type.m_06313047()) {
                            stringBuilder.append(" ")
                                .append(f_28564749.get(type))
                                .append(": ")
                                .append(worldChunk.getHeight(type, blockPos.getX(), blockPos.getZ()));
                        }
                    }

                    list.add(stringBuilder.toString());
                    if (worldChunk2 != null) {
                        stringBuilder.setLength(0);
                        stringBuilder.append("SH");

                        for (HeightMap.Type type2 : HeightMap.Type.values()) {
                            if (type2.m_65423059()) {
                                stringBuilder.append(" ")
                                    .append(f_28564749.get(type2))
                                    .append(": ")
                                    .append(worldChunk2.getHeight(type2, blockPos.getX(), blockPos.getZ()));
                            }
                        }

                        list.add(stringBuilder.toString());
                    }

                    if (blockPos.getY() >= 0 && blockPos.getY() < 256) {
                        list.add("Biome: " + Registry.BIOME.getKey(worldChunk.m_60829861(blockPos)));
                        long l = 0L;
                        float h = 0.0F;
                        if (worldChunk2 != null) {
                            h = world.getMoonSize();
                            l = worldChunk2.getInhabitedTime();
                        }

                        LocalDifficulty localDifficulty = new LocalDifficulty(world.getDifficulty(), world.getTimeOfDay(), l, h);
                        list.add(
                            String.format(
                                Locale.ROOT,
                                "Local Difficulty: %.2f // %.2f (Day %d)",
                                localDifficulty.get(),
                                localDifficulty.getMultiplier(),
                                this.minecraft.world.getTimeOfDay() / 24000L
                            )
                        );
                    }
                }
            } else {
                list.add("Outside of world...");
            }
        } else {
            list.add("Outside of world...");
        }

        if (this.minecraft.gameRenderer != null && this.minecraft.gameRenderer.hasShader()) {
            list.add("Shader: " + this.minecraft.gameRenderer.getShader().getName());
        }

        if (this.f_85392259.getType() == HitResult.Type.BLOCK) {
            BlockPos blockPos2 = ((BlockHitResult)this.f_85392259).getPos();
            list.add(String.format("Looking at block: %d %d %d", blockPos2.getX(), blockPos2.getY(), blockPos2.getZ()));
        }

        if (this.f_78594099.getType() == HitResult.Type.BLOCK) {
            BlockPos blockPos3 = ((BlockHitResult)this.f_78594099).getPos();
            list.add(String.format("Looking at liquid: %d %d %d", blockPos3.getX(), blockPos3.getY(), blockPos3.getZ()));
        }

        list.add(this.minecraft.getSoundManager().m_89970307());
        return list;
    }

    @Nullable
    private String m_47616928() {
        IntegratedServer integratedServer = this.minecraft.getServer();
        if (integratedServer != null) {
            ServerWorld serverWorld = integratedServer.getWorld(this.minecraft.world.getDimension().getType());
            if (serverWorld != null) {
                return serverWorld.getChunkSourceDebugInfo();
            }
        }

        return null;
    }

    private World m_26087298() {
        return DataFixUtils.orElse(
            Optional.ofNullable(this.minecraft.getServer()).map(integratedServer -> integratedServer.getWorld(this.minecraft.world.dimension.getType())),
            this.minecraft.world
        );
    }

    @Nullable
    private WorldChunk m_66518685() {
        if (this.f_07270911 == null) {
            IntegratedServer integratedServer = this.minecraft.getServer();
            if (integratedServer != null) {
                ServerWorld serverWorld = integratedServer.getWorld(this.minecraft.world.dimension.getType());
                if (serverWorld != null) {
                    this.f_07270911 = serverWorld.getChunkSource()
                        .m_65050384(this.f_99616116.x, this.f_99616116.z, ChunkStatus.FULL_CHUNK, false)
                        .thenApply(either -> either.map(chunkAccess -> (WorldChunk)chunkAccess, c_79647026 -> null));
                }
            }

            if (this.f_07270911 == null) {
                this.f_07270911 = CompletableFuture.completedFuture(this.m_30569687());
            }
        }

        return this.f_07270911.getNow(null);
    }

    private WorldChunk m_30569687() {
        if (this.f_96358889 == null) {
            this.f_96358889 = this.minecraft.world.m_27928573(this.f_99616116.x, this.f_99616116.z);
        }

        return this.f_96358889;
    }

    protected List<String> getSystemInfo() {
        long l = Runtime.getRuntime().maxMemory();
        long m = Runtime.getRuntime().totalMemory();
        long n = Runtime.getRuntime().freeMemory();
        long o = m - n;
        List<String> list = Lists.newArrayList(
            String.format("Java: %s %dbit", System.getProperty("java.version"), this.minecraft.is64Bit() ? 64 : 32),
            String.format("Mem: % 2d%% %03d/%03dMB", o * 100L / l, convertBytesToMegaBytes(o), convertBytesToMegaBytes(l)),
            String.format("Allocated: % 2d%% %03dMB", m * 100L / l, convertBytesToMegaBytes(m)),
            "",
            String.format("CPU: %s", GLX.m_24812603()),
            "",
            String.format("Display: %dx%d (%s)", Minecraft.getInstance().window.getWidth(), Minecraft.getInstance().window.getHeight(), GLX.m_54460475()),
            GLX.m_79901666(),
            GLX.m_72438454()
        );
        if (this.minecraft.hasReducedDebugInfo()) {
            return list;
        }

        if (this.f_85392259.getType() == HitResult.Type.BLOCK) {
            BlockPos blockPos = ((BlockHitResult)this.f_85392259).getPos();
            BlockState blockState = this.minecraft.world.getBlockState(blockPos);
            list.add("");
            list.add(Formatting.UNDERLINE + "Targeted Block");
            list.add(String.valueOf(Registry.BLOCK.getKey(blockState.getBlock())));

            for (Entry<Property<?>, Comparable<?>> entry : blockState.values().entrySet()) {
                list.add(this.m_76037441(entry));
            }

            for (Identifier identifier : this.minecraft.getNetworkHandler().getTags().getBlockTags().getMatching(blockState.getBlock())) {
                list.add("#" + identifier);
            }
        }

        if (this.f_78594099.getType() == HitResult.Type.BLOCK) {
            BlockPos blockPos2 = ((BlockHitResult)this.f_78594099).getPos();
            FluidState fluidState = this.minecraft.world.getFluidState(blockPos2);
            list.add("");
            list.add(Formatting.UNDERLINE + "Targeted Fluid");
            list.add(String.valueOf(Registry.FLUID.getKey(fluidState.getFluid())));

            for (Entry<Property<?>, Comparable<?>> entry2 : fluidState.values().entrySet()) {
                list.add(this.m_76037441(entry2));
            }

            for (Identifier identifier2 : this.minecraft.getNetworkHandler().getTags().getFluidTags().getMatching(fluidState.getFluid())) {
                list.add("#" + identifier2);
            }
        }

        Entity entity = this.minecraft.targetEntity;
        if (entity != null) {
            list.add("");
            list.add(Formatting.UNDERLINE + "Targeted Entity");
            list.add(String.valueOf(Registry.ENTITY_TYPE.getKey(entity.getType())));
        }

        return list;
    }

    private String m_76037441(Entry<Property<?>, Comparable<?>> entry) {
        Property<?> property = entry.getKey();
        Comparable<?> comparable = entry.getValue();
        String string = Utils.getValueName(property, comparable);
        if (Boolean.TRUE.equals(comparable)) {
            string = Formatting.GREEN + string;
        } else if (Boolean.FALSE.equals(comparable)) {
            string = Formatting.RED + string;
        }

        return property.getName() + ": " + string;
    }

    private void m_68151160(FrameTimeLogger frameTimeLogger, int i, int j, boolean bl) {
        GlStateManager.disableDepth();
        int k = frameTimeLogger.getStartTime();
        int l = frameTimeLogger.getEndTime();
        long[] ls = frameTimeLogger.getFrameTimes();
        int m = k;
        int n = i;
        int o = Math.max(0, ls.length - j);
        int p = ls.length - o;
        m = frameTimeLogger.wrapIndex(m + o);
        long q = 0L;
        int r = Integer.MAX_VALUE;
        int s = Integer.MIN_VALUE;

        for (int t = 0; t < p; t++) {
            int u = (int)(ls[frameTimeLogger.wrapIndex(m + t)] / 1000000L);
            r = Math.min(r, u);
            s = Math.max(s, u);
            q += u;
        }

        int v = this.minecraft.window.getGuiScaledHeight();
        fill(i, v - 60, i + p, v, -1873784752);

        while (m != l) {
            int w = frameTimeLogger.scaleFrameTime(ls[m], bl ? 30 : 60, bl ? 60 : 20);
            int x = bl ? 100 : 60;
            int y = this.getFrameColor(MathHelper.clamp(w, 0, x), 0, x / 2, x);
            this.drawVerticalLine(n, v, v - w, y);
            n++;
            m = frameTimeLogger.wrapIndex(m + 1);
        }

        if (bl) {
            fill(i + 1, v - 30 + 1, i + 14, v - 30 + 10, -1873784752);
            this.textRenderer.draw("60 FPS", i + 2, v - 30 + 2, 14737632);
            this.drawHorizontalLine(i, i + p - 1, v - 30, -1);
            fill(i + 1, v - 60 + 1, i + 14, v - 60 + 10, -1873784752);
            this.textRenderer.draw("30 FPS", i + 2, v - 60 + 2, 14737632);
            this.drawHorizontalLine(i, i + p - 1, v - 60, -1);
        } else {
            fill(i + 1, v - 60 + 1, i + 14, v - 60 + 10, -1873784752);
            this.textRenderer.draw("20 TPS", i + 2, v - 60 + 2, 14737632);
            this.drawHorizontalLine(i, i + p - 1, v - 60, -1);
        }

        this.drawHorizontalLine(i, i + p - 1, v - 1, -1);
        this.drawVerticalLine(i, v - 60, v, -1);
        this.drawVerticalLine(i + p - 1, v - 60, v, -1);
        if (bl && this.minecraft.options.fpsLimit > 0 && this.minecraft.options.fpsLimit <= 250) {
            this.drawHorizontalLine(i, i + p - 1, v - 1 - (int)(1800.0 / this.minecraft.options.fpsLimit), -16711681);
        }

        String string = r + " ms min";
        String string2 = q / p + " ms avg";
        String string3 = s + " ms max";
        this.textRenderer.drawWithShadow(string, i + 2, v - 60 - 9, 14737632);
        this.textRenderer.drawWithShadow(string2, i + p / 2 - this.textRenderer.getWidth(string2) / 2, v - 60 - 9, 14737632);
        this.textRenderer.drawWithShadow(string3, i + p - this.textRenderer.getWidth(string3), v - 60 - 9, 14737632);
        GlStateManager.enableDepth();
    }

    private int getFrameColor(int i, int j, int k, int l) {
        return i < k ? this.lerpColor(-16711936, -256, (float)i / k) : this.lerpColor(-256, -65536, (float)(i - k) / (l - k));
    }

    private int lerpColor(int i, int j, float f) {
        int k = i >> 24 & 0xFF;
        int l = i >> 16 & 0xFF;
        int m = i >> 8 & 0xFF;
        int n = i & 0xFF;
        int o = j >> 24 & 0xFF;
        int p = j >> 16 & 0xFF;
        int q = j >> 8 & 0xFF;
        int r = j & 0xFF;
        int s = MathHelper.clamp((int)MathHelper.m_59757993(f, k, o), 0, 255);
        int t = MathHelper.clamp((int)MathHelper.m_59757993(f, l, p), 0, 255);
        int u = MathHelper.clamp((int)MathHelper.m_59757993(f, m, q), 0, 255);
        int v = MathHelper.clamp((int)MathHelper.m_59757993(f, n, r), 0, 255);
        return s << 24 | t << 16 | u << 8 | v;
    }

    private static long convertBytesToMegaBytes(long l) {
        return l / 1024L / 1024L;
    }
}

