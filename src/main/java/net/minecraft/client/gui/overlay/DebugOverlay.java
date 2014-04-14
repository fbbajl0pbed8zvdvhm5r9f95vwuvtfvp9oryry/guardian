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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.Window;
import net.minecraft.entity.Entity;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.HitResult__Type;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.WorldChunk;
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
        GL11.glPushMatrix();
        this.drawGameInfo();
        this.drawSystemInfo(var1);
        GL11.glPopMatrix();
        this.minecraft.profiler.pop();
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
        Entity var2 = this.minecraft.getCamera();
        Direction var3 = var2.getHorizontalFacing();
        ArrayList var4 = Lists.newArrayList(
            "Minecraft 14w11b (" + this.minecraft.fpsDebugInfo + ")",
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
            String.format("Facing: %s (%.1f / %.1f)", var3, MathHelper.wrapDegrees(var2.yaw), MathHelper.wrapDegrees(var2.pitch))
        );
        if (this.minecraft.world != null && this.minecraft.world.isChunkLoaded(var1)) {
            WorldChunk var5 = this.minecraft.world.getChunk(var1);
            var4.add("Biome: " + var5.getBiome(var1, this.minecraft.world.getBiomeSource()).name);
            var4.add(
                "Light: " + var5.getLight(var1, 0) + " (" + var5.getLight(LightType.SKY, var1) + " sky, " + var5.getLight(LightType.BLOCK, var1) + " block)"
            );
            var4.add(
                String.format(
                    "Local Difficulty: %.2f (Day %d)", this.minecraft.world.getLocalDifficulty(var1).get(), this.minecraft.world.getTimeOfDay() / 24000L
                )
            );
        }

        if (this.minecraft.gameRenderer != null && this.minecraft.gameRenderer.hasShader()) {
            var4.add("Shader: " + this.minecraft.gameRenderer.getShader().getName());
        }

        if (this.minecraft.crosshairTarget != null
            && this.minecraft.crosshairTarget.type == HitResult__Type.BLOCK
            && this.minecraft.crosshairTarget.getPos() != null) {
            BlockPos var6 = this.minecraft.crosshairTarget.getPos();
            var4.add(String.format("Looking at: %d %d %d", var6.getX(), var6.getY(), var6.getZ()));
        }

        return var4;
    }

    protected List getSystemInfo() {
        long var1 = Runtime.getRuntime().maxMemory();
        long var3 = Runtime.getRuntime().totalMemory();
        long var5 = Runtime.getRuntime().freeMemory();
        long var7 = var3 - var5;
        ArrayList var9 = Lists.newArrayList(
            String.format("Used: % 2d%% (%03dMB) of %03dMB", var7 * 100L / var1, convertBytesToMegaBytes(var7), convertBytesToMegaBytes(var1)),
            String.format("Allocated: % 2d%% (%03dMB)", var3 * 100L / var1, convertBytesToMegaBytes(var3))
        );
        if (this.minecraft.crosshairTarget != null
            && this.minecraft.crosshairTarget.type == HitResult__Type.BLOCK
            && this.minecraft.crosshairTarget.getPos() != null) {
            BlockPos var10 = this.minecraft.crosshairTarget.getPos();
            Block var11 = this.minecraft.world.getBlock(var10);
            BlockState var12 = var11.getStateFromMetadata(this.minecraft.world, var10);
            var9.add("");
            var9.add("Block: " + Block.REGISTRY.getKey(var11) + "/" + this.minecraft.world.getBlockMetadata(var10));
            if (var12 == null) {
                var9.add("State: " + Formatting.RED + "null");
            } else {
                for (Entry var14 : var12.values().entrySet()) {
                    Serializable var15 = var14.getValue().toString();
                    if (var14.getValue() == Boolean.TRUE) {
                        var15 = Formatting.GREEN + var15;
                    } else if (var14.getValue() == Boolean.FALSE) {
                        var15 = Formatting.RED + var15;
                    }

                    var9.add(((Property)var14.getKey()).getName() + ": " + var15);
                }
            }
        }

        return var9;
    }

    private static long convertBytesToMegaBytes(long var0) {
        return var0 / 1024L / 1024L;
    }
}

