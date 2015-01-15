package net.minecraft.client.gui.overlay;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Property;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.FrameTimeLogger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.HitResult__Type;
import net.minecraft.world.LightType;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.gen.WorldGeneratorType;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class DebugOverlay extends GuiElement {
    private final Minecraft minecraft;
    private final TextRenderer textRenderer;

    public DebugOverlay(Minecraft var1) {
        this.minecraft = var1;
        this.textRenderer = var1.textRenderer;
    }

    public void render(Window var1) {
        this.minecraft.profiler.push("debug");
        GlStateManager.pushMatrix();
        this.drawGameInfo();
        this.drawSystemInfo(var1);
        GlStateManager.popMatrix();
        if (this.minecraft.options.debugTpsEnabled) {
            this.drawTpsChart();
        }

        this.minecraft.profiler.pop();
    }

    private boolean showReducedInfo() {
        return this.minecraft.player.hasReducedDebugInfo() || this.minecraft.options.reducedDebugInfo;
    }

    protected void drawGameInfo() {
        List var1 = this.getGameInfo();

        for (int var2 = 0; var2 < var1.size(); var2++) {
            String var3 = (String)var1.get(var2);
            if (!Strings.isNullOrEmpty(var3)) {
                int var4 = this.textRenderer.fontHeight;
                int var5 = this.textRenderer.getWidth(var3);
                byte var6 = 2;
                int var7 = 2 + var4 * var2;
                fill(1, var7 - 1, 2 + var5 + 1, var7 + var4 - 1, -1873784752);
                this.textRenderer.draw(var3, 2, var7, 14737632);
            }
        }
    }

    protected void drawSystemInfo(Window var1) {
        List var2 = this.getSystemInfo();

        for (int var3 = 0; var3 < var2.size(); var3++) {
            String var4 = (String)var2.get(var3);
            if (!Strings.isNullOrEmpty(var4)) {
                int var5 = this.textRenderer.fontHeight;
                int var6 = this.textRenderer.getWidth(var4);
                int var7 = var1.getWidth() - 2 - var6;
                int var8 = 2 + var5 * var3;
                fill(var7 - 1, var8 - 1, var7 + var6 + 1, var8 + var5 - 1, -1873784752);
                this.textRenderer.draw(var4, var7, var8, 14737632);
            }
        }
    }

    protected List getGameInfo() {
        BlockPos var1 = new BlockPos(this.minecraft.getCamera().x, this.minecraft.getCamera().getShape().minY, this.minecraft.getCamera().z);
        if (this.showReducedInfo()) {
            return Lists.newArrayList(
                "Minecraft 1.8.2-pre3 (" + this.minecraft.getGameVersion() + "/" + ClientBrandRetriever.getClientModName() + ")",
                this.minecraft.fpsDebugInfo,
                this.minecraft.worldRenderer.getChunkDebugInfo(),
                this.minecraft.worldRenderer.getEntityDebugInfo(),
                "P: " + this.minecraft.particleManager.getDebugInfo() + ". T: " + this.minecraft.world.getDebugInfo(),
                this.minecraft.world.getChunkSourceDebugInfo(),
                "",
                String.format("Chunk-relative: %d %d %d", var1.getX() & 15, var1.getY() & 15, var1.getZ() & 15)
            );
        }

        Entity var2 = this.minecraft.getCamera();
        Direction var3 = var2.getHorizontalFacing();
        String var4 = "Invalid";
        switch (var3) {
            case NORTH:
                var4 = "Towards negative Z";
                break;
            case SOUTH:
                var4 = "Towards positive Z";
                break;
            case WEST:
                var4 = "Towards negative X";
                break;
            case EAST:
                var4 = "Towards positive X";
        }

        ArrayList var5 = Lists.newArrayList(
            "Minecraft 1.8.2-pre3 (" + this.minecraft.getGameVersion() + "/" + ClientBrandRetriever.getClientModName() + ")",
            this.minecraft.fpsDebugInfo,
            this.minecraft.worldRenderer.getChunkDebugInfo(),
            this.minecraft.worldRenderer.getEntityDebugInfo(),
            "P: " + this.minecraft.particleManager.getDebugInfo() + ". T: " + this.minecraft.world.getDebugInfo(),
            this.minecraft.world.getChunkSourceDebugInfo(),
            "",
            String.format("XYZ: %.3f / %.5f / %.3f", this.minecraft.getCamera().x, this.minecraft.getCamera().getShape().minY, this.minecraft.getCamera().z),
            String.format("Block: %d %d %d", var1.getX(), var1.getY(), var1.getZ()),
            String.format(
                "Chunk: %d %d %d in %d %d %d", var1.getX() & 15, var1.getY() & 15, var1.getZ() & 15, var1.getX() >> 4, var1.getY() >> 4, var1.getZ() >> 4
            ),
            String.format("Facing: %s (%s) (%.1f / %.1f)", var3, var4, MathHelper.wrapDegrees(var2.yaw), MathHelper.wrapDegrees(var2.pitch))
        );
        if (this.minecraft.world != null && this.minecraft.world.isChunkLoaded(var1)) {
            WorldChunk var6 = this.minecraft.world.getChunk(var1);
            var5.add("Biome: " + var6.getBiome(var1, this.minecraft.world.getBiomeSource()).name);
            var5.add(
                "Light: " + var6.getLight(var1, 0) + " (" + var6.getLight(LightType.SKY, var1) + " sky, " + var6.getLight(LightType.BLOCK, var1) + " block)"
            );
            LocalDifficulty var7 = this.minecraft.world.getLocalDifficulty(var1);
            if (this.minecraft.isIntegratedServerRunning() && this.minecraft.getServer() != null) {
                ServerPlayerEntity var8 = this.minecraft.getServer().getPlayerManager().get(this.minecraft.player.getUuid());
                if (var8 != null) {
                    var7 = var8.world.getLocalDifficulty(new BlockPos(var8));
                }
            }

            var5.add(String.format("Local Difficulty: %.2f (Day %d)", var7.get(), this.minecraft.world.getTimeOfDay() / 24000L));
        }

        if (this.minecraft.gameRenderer != null && this.minecraft.gameRenderer.hasShader()) {
            var5.add("Shader: " + this.minecraft.gameRenderer.getShader().getName());
        }

        if (this.minecraft.crosshairTarget != null
            && this.minecraft.crosshairTarget.type == HitResult__Type.BLOCK
            && this.minecraft.crosshairTarget.getPos() != null) {
            BlockPos var9 = this.minecraft.crosshairTarget.getPos();
            var5.add(String.format("Looking at: %d %d %d", var9.getX(), var9.getY(), var9.getZ()));
        }

        return var5;
    }

    protected List getSystemInfo() {
        long var1 = Runtime.getRuntime().maxMemory();
        long var3 = Runtime.getRuntime().totalMemory();
        long var5 = Runtime.getRuntime().freeMemory();
        long var7 = var3 - var5;
        ArrayList var9 = Lists.newArrayList(
            String.format("Java: %s %dbit", System.getProperty("java.version"), this.minecraft.is64Bit() ? 64 : 32),
            String.format("Mem: % 2d%% %03d/%03dMB", var7 * 100L / var1, convertBytesToMegaBytes(var7), convertBytesToMegaBytes(var1)),
            String.format("Allocated: % 2d%% %03dMB", var3 * 100L / var1, convertBytesToMegaBytes(var3)),
            "",
            String.format("Display: %dx%d (%s)", Display.getWidth(), Display.getHeight(), GL11.glGetString(7936)),
            GL11.glGetString(7937),
            GL11.glGetString(7938)
        );
        if (this.showReducedInfo()) {
            return var9;
        }

        if (this.minecraft.crosshairTarget != null
            && this.minecraft.crosshairTarget.type == HitResult__Type.BLOCK
            && this.minecraft.crosshairTarget.getPos() != null) {
            BlockPos var10 = this.minecraft.crosshairTarget.getPos();
            BlockState var11 = this.minecraft.world.getBlockState(var10);
            if (this.minecraft.world.getGeneratorType() != WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
                var11 = var11.getBlock().resolveVirtualProperties(var11, this.minecraft.world, var10);
            }

            var9.add("");
            var9.add(String.valueOf(Block.REGISTRY.getKey(var11.getBlock())));

            for (Entry var13 : var11.values().entrySet()) {
                Serializable var14 = ((Comparable)var13.getValue()).toString();
                if (var13.getValue() == Boolean.TRUE) {
                    var14 = Formatting.GREEN + var14;
                } else if (var13.getValue() == Boolean.FALSE) {
                    var14 = Formatting.RED + var14;
                }

                var9.add(((Property)var13.getKey()).getName() + ": " + var14);
            }
        }

        return var9;
    }

    private void drawTpsChart() {
        GlStateManager.disableDepthTest();
        FrameTimeLogger var1 = this.minecraft.getFrameTimeLogger();
        int var2 = var1.getStartTime();
        int var3 = var1.getEndTime();
        long[] var4 = var1.getFrameTimes();
        Window var5 = new Window(this.minecraft);
        int var6 = var2;
        int var7 = 0;
        fill(0, var5.getHeight() - 60, 240, var5.getHeight(), -1873784752);

        while (var6 != var3) {
            int var8 = var1.scaleFrameTime(var4[var6], 30);
            int var9 = this.getFrameColor(MathHelper.clamp(var8, 0, 60), 0, 30, 60);
            this.drawVerticalLine(var7, var5.getHeight(), var5.getHeight() - var8, var9);
            var7++;
            var6 = var1.wrapIndex(var6 + 1);
        }

        fill(1, var5.getHeight() - 30 + 1, 14, var5.getHeight() - 30 + 10, -1873784752);
        this.textRenderer.draw("60", 2, var5.getHeight() - 30 + 2, 14737632);
        this.drawHorizontalLine(0, 239, var5.getHeight() - 30, -1);
        fill(1, var5.getHeight() - 60 + 1, 14, var5.getHeight() - 60 + 10, -1873784752);
        this.textRenderer.draw("30", 2, var5.getHeight() - 60 + 2, 14737632);
        this.drawHorizontalLine(0, 239, var5.getHeight() - 60, -1);
        this.drawHorizontalLine(0, 239, var5.getHeight() - 1, -1);
        this.drawVerticalLine(0, var5.getHeight() - 60, var5.getHeight(), -1);
        this.drawVerticalLine(239, var5.getHeight() - 60, var5.getHeight(), -1);
        if (this.minecraft.options.fpsLimit <= 120) {
            this.drawHorizontalLine(0, 239, var5.getHeight() - 60 + this.minecraft.options.fpsLimit / 2, -16711681);
        }

        GlStateManager.enableDepthTest();
    }

    private int getFrameColor(int var1, int var2, int var3, int var4) {
        return var1 < var3 ? this.lerpColor(-16711936, -256, (float)var1 / var3) : this.lerpColor(-256, -65536, (float)(var1 - var3) / (var4 - var3));
    }

    private int lerpColor(int var1, int var2, float var3) {
        int var4 = var1 >> 24 & 0xFF;
        int var5 = var1 >> 16 & 0xFF;
        int var6 = var1 >> 8 & 0xFF;
        int var7 = var1 & 0xFF;
        int var8 = var2 >> 24 & 0xFF;
        int var9 = var2 >> 16 & 0xFF;
        int var10 = var2 >> 8 & 0xFF;
        int var11 = var2 & 0xFF;
        int var12 = MathHelper.clamp((int)(var4 + (var8 - var4) * var3), 0, 255);
        int var13 = MathHelper.clamp((int)(var5 + (var9 - var5) * var3), 0, 255);
        int var14 = MathHelper.clamp((int)(var6 + (var10 - var6) * var3), 0, 255);
        int var15 = MathHelper.clamp((int)(var7 + (var11 - var7) * var3), 0, 255);
        return var12 << 24 | var13 << 16 | var14 << 8 | var15;
    }

    private static long convertBytesToMegaBytes(long var0) {
        return var0 / 1024L / 1024L;
    }
}

