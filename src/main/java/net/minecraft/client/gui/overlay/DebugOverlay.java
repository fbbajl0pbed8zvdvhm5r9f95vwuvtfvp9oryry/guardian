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
import net.minecraft.client.resource.model.BakedModel;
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
            "Minecraft 14w21a (" + this.minecraft.fpsDebugInfo + ")",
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
            var5.add(
                String.format(
                    "Local Difficulty: %.2f (Day %d)", this.minecraft.world.getLocalDifficulty(var1).get(), this.minecraft.world.getTimeOfDay() / 24000L
                )
            );
        }

        if (this.minecraft.gameRenderer != null && this.minecraft.gameRenderer.hasShader()) {
            var5.add("Shader: " + this.minecraft.gameRenderer.getShader().getName());
        }

        if (this.minecraft.crosshairTarget != null
            && this.minecraft.crosshairTarget.type == HitResult__Type.BLOCK
            && this.minecraft.crosshairTarget.getPos() != null) {
            BlockPos var7 = this.minecraft.crosshairTarget.getPos();
            var5.add(String.format("Looking at: %d %d %d", var7.getX(), var7.getY(), var7.getZ()));
        }

        return var5;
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
            int var12 = this.minecraft.world.getBlockMetadata(var10);
            BlockState var13 = var11.getStateFromMetadata(this.minecraft.world, var10, var12);
            BakedModel var14 = this.minecraft.getBlockRenderDispatcher().getModelShaper().getModel(var11, var12, this.minecraft.world, var10);
            var9.add("");
            var9.add("Block: " + Block.REGISTRY.getKey(var11) + "/" + var12);
            if (var14 == null) {
                var9.add("Model: " + Formatting.RED + "null");
            } else {
                var9.add("Model: " + var14.getId());
            }

            if (var13 == null) {
                var9.add("State: " + Formatting.RED + "null");
            } else {
                for (Entry var16 : var13.values().entrySet()) {
                    Serializable var17 = var16.getValue().toString();
                    if (var16.getValue() == Boolean.TRUE) {
                        var17 = Formatting.GREEN + var17;
                    } else if (var16.getValue() == Boolean.FALSE) {
                        var17 = Formatting.RED + var17;
                    }

                    var9.add(((Property)var16.getKey()).getName() + ": " + var17);
                }
            }

            try {
                int var22 = var13 == null ? 0 : var11.getMetadataFromState(var13);
                if (var22 != var12) {
                    var9.add("");
                    Formatting var24 = Minecraft.getTime() / 500L % 2L == 0L ? Formatting.LIGHT_PURPLE : Formatting.DARK_PURPLE;
                    var9.add(var24 + "Round trip different");
                    var9.add("A | E");

                    for (int var25 = 0; var25 < 4; var25++) {
                        int var18 = 1 << var25;
                        int var19 = (var12 & var18) >> var25;
                        int var20 = (var22 & var18) >> var25;
                        if (var19 == var20) {
                            var9.add("0x" + Integer.toHexString(var18) + ": " + Formatting.GREEN.toString() + var19 + " | " + var20);
                        } else {
                            var9.add("0x" + Integer.toHexString(var18) + ": " + Formatting.RED.toString() + var19 + " | " + var20);
                        }
                    }
                }
            } catch (Throwable var21) {
                var9.add("");
                Formatting var23 = Minecraft.getTime() / 500L % 2L == 0L ? Formatting.RED : Formatting.DARK_RED;
                var9.add(var23 + "Round trip failed");
                var9.add(var21.getClass().getSimpleName());
            }
        }

        return var9;
    }

    private static long convertBytesToMegaBytes(long var0) {
        return var0 / 1024L / 1024L;
    }
}

