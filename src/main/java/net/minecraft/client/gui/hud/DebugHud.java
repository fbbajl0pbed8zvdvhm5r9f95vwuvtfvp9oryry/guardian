package net.minecraft.client.gui.hud;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.util.Window;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.state.property.Property;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.level.LevelGeneratorType;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class DebugHud extends DrawableHelper {
    private final MinecraftClient client;
    private final TextRenderer renderer;

    public DebugHud(MinecraftClient var1) {
        this.client = var1;
        this.renderer = var1.textRenderer;
    }

    public void render(Window var1) {
        this.client.profiler.push("debug");
        GlStateManager.pushMatrix();
        this.renderLeftText();
        this.renderRightText(var1);
        GlStateManager.popMatrix();
        this.client.profiler.pop();
    }

    private boolean hasReducedDebugInfo() {
        return this.client.player.getReducedDebugInfo() || this.client.options.reducedDebugInfo;
    }

    protected void renderLeftText() {
        List var1 = this.getLeftText();

        for (int var2 = 0; var2 < var1.size(); var2++) {
            String var3 = (String)var1.get(var2);
            if (!Strings.isNullOrEmpty(var3)) {
                int var4 = this.renderer.fontHeight;
                int var5 = this.renderer.getStringWidth(var3);
                byte var6 = 2;
                int var7 = 2 + var4 * var2;
                fill(1, var7 - 1, 2 + var5 + 1, var7 + var4 - 1, -1873784752);
                this.renderer.draw(var3, 2, var7, 14737632);
            }
        }
    }

    protected void renderRightText(Window var1) {
        List var2 = this.getRightText();

        for (int var3 = 0; var3 < var2.size(); var3++) {
            String var4 = (String)var2.get(var3);
            if (!Strings.isNullOrEmpty(var4)) {
                int var5 = this.renderer.fontHeight;
                int var6 = this.renderer.getStringWidth(var4);
                int var7 = var1.getWidth() - 2 - var6;
                int var8 = 2 + var5 * var3;
                fill(var7 - 1, var8 - 1, var7 + var6 + 1, var8 + var5 - 1, -1873784752);
                this.renderer.draw(var4, var7, var8, 14737632);
            }
        }
    }

    protected List getLeftText() {
        BlockPos var1 = new BlockPos(this.client.getCameraEntity().x, this.client.getCameraEntity().getBoundingBox().minY, this.client.getCameraEntity().z);
        if (this.hasReducedDebugInfo()) {
            return Lists.newArrayList(
                "Minecraft 1.8.1-pre3 (" + this.client.getGameVersion() + "/" + ClientBrandRetriever.getClientModName() + ")",
                this.client.fpsDebugString,
                this.client.worldRenderer.getChunksDebugString(),
                this.client.worldRenderer.getEntitiesDebugString(),
                "P: " + this.client.particleManager.getDebugString() + ". T: " + this.client.world.addDetailsToCrashReport(),
                this.client.world.getDebugString(),
                "",
                String.format("Chunk-relative: %d %d %d", var1.getX() & 15, var1.getY() & 15, var1.getZ() & 15)
            );
        }

        Entity var2 = this.client.getCameraEntity();
        Direction var3 = var2.getHorizontalDirection();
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
            "Minecraft 1.8.1-pre3 (" + this.client.getGameVersion() + "/" + ClientBrandRetriever.getClientModName() + ")",
            this.client.fpsDebugString,
            this.client.worldRenderer.getChunksDebugString(),
            this.client.worldRenderer.getEntitiesDebugString(),
            "P: " + this.client.particleManager.getDebugString() + ". T: " + this.client.world.addDetailsToCrashReport(),
            this.client.world.getDebugString(),
            "",
            String.format(
                "XYZ: %.3f / %.5f / %.3f",
                this.client.getCameraEntity().x,
                this.client.getCameraEntity().getBoundingBox().minY,
                this.client.getCameraEntity().z
            ),
            String.format("Block: %d %d %d", var1.getX(), var1.getY(), var1.getZ()),
            String.format(
                "Chunk: %d %d %d in %d %d %d", var1.getX() & 15, var1.getY() & 15, var1.getZ() & 15, var1.getX() >> 4, var1.getY() >> 4, var1.getZ() >> 4
            ),
            String.format("Facing: %s (%s) (%.1f / %.1f)", var3, var4, MathHelper.wrapDegrees(var2.yaw), MathHelper.wrapDegrees(var2.pitch))
        );
        if (this.client.world != null && this.client.world.blockExists(var1)) {
            Chunk var6 = this.client.world.getChunk(var1);
            var5.add("Biome: " + var6.getBiomeAt(var1, this.client.world.getBiomeSource()).name);
            var5.add(
                "Light: "
                    + var6.getLightLevel(var1, 0)
                    + " ("
                    + var6.getLightAtPos(LightType.SKY, var1)
                    + " sky, "
                    + var6.getLightAtPos(LightType.BLOCK, var1)
                    + " block)"
            );
            LocalDifficulty var7 = this.client.world.getLocalDifficulty(var1);
            if (this.client.isIntegratedServerRunning() && this.client.getServer() != null) {
                ServerPlayerEntity var8 = this.client.getServer().getPlayerManager().getPlayer(this.client.player.getUuid());
                if (var8 != null) {
                    var7 = var8.world.getLocalDifficulty(new BlockPos(var8));
                }
            }

            var5.add(String.format("Local Difficulty: %.2f (Day %d)", var7.getLocalDifficulty(), this.client.world.getTimeOfDay() / 24000L));
        }

        if (this.client.gameRenderer != null && this.client.gameRenderer.areShadersSupported()) {
            var5.add("Shader: " + this.client.gameRenderer.getShader().getName());
        }

        if (this.client.result != null && this.client.result.hitResult == HitResultType.BLOCK && this.client.result.getBlockPos() != null) {
            BlockPos var9 = this.client.result.getBlockPos();
            var5.add(String.format("Looking at: %d %d %d", var9.getX(), var9.getY(), var9.getZ()));
        }

        return var5;
    }

    protected List getRightText() {
        long var1 = Runtime.getRuntime().maxMemory();
        long var3 = Runtime.getRuntime().totalMemory();
        long var5 = Runtime.getRuntime().freeMemory();
        long var7 = var3 - var5;
        ArrayList var9 = Lists.newArrayList(
            String.format("Java: %s %dbit", System.getProperty("java.version"), this.client.is64Bit() ? 64 : 32),
            String.format("Mem: % 2d%% %03d/%03dMB", var7 * 100L / var1, toMiB(var7), toMiB(var1)),
            String.format("Allocated: % 2d%% %03dMB", var3 * 100L / var1, toMiB(var3)),
            "",
            String.format("Display: %dx%d (%s)", Display.getWidth(), Display.getHeight(), GL11.glGetString(7936)),
            GL11.glGetString(7937),
            GL11.glGetString(7938)
        );
        if (this.hasReducedDebugInfo()) {
            return var9;
        }

        if (this.client.result != null && this.client.result.hitResult == HitResultType.BLOCK && this.client.result.getBlockPos() != null) {
            BlockPos var10 = this.client.result.getBlockPos();
            BlockState var11 = this.client.world.getBlockState(var10);
            if (this.client.world.getGeneratorType() != LevelGeneratorType.DEBUG) {
                var11 = var11.getBlock().getBlockState(var11, this.client.world, var10);
            }

            var9.add("");
            var9.add(String.valueOf(Block.REGISTRY.getIdentifier(var11.getBlock())));

            for (Entry var13 : var11.getPropertyMap().entrySet()) {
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

    private static long toMiB(long var0) {
        return var0 / 1024L / 1024L;
    }
}

