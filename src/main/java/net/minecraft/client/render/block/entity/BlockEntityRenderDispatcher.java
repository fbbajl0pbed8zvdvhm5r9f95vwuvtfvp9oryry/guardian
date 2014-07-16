package net.minecraft.client.render.block.entity;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnchantingTableBlockEntity;
import net.minecraft.block.entity.EndPortalBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.MovingBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BlockEntityRenderDispatcher {
    private Map renderers = Maps.newHashMap();
    public static BlockEntityRenderDispatcher INSTANCE = new BlockEntityRenderDispatcher();
    private TextRenderer textRenderer;
    public static double offsetX;
    public static double offsetY;
    public static double offsetZ;
    public TextureManager textureManager;
    public World world;
    public Entity camera;
    public float cameraYaw;
    public float cameraPitch;
    public double cameraX;
    public double cameraY;
    public double cameraZ;

    private BlockEntityRenderDispatcher() {
        this.renderers.put(SignBlockEntity.class, new SignRenderer());
        this.renderers.put(MobSpawnerBlockEntity.class, new MobSpawnerRenderer());
        this.renderers.put(MovingBlockEntity.class, new MovingBlockRenderer());
        this.renderers.put(ChestBlockEntity.class, new ChestRenderer());
        this.renderers.put(EnderChestBlockEntity.class, new EnderChestRenderer());
        this.renderers.put(EnchantingTableBlockEntity.class, new EnchantingTableRenderer());
        this.renderers.put(EndPortalBlockEntity.class, new EndPortalRenderer());
        this.renderers.put(BeaconBlockEntity.class, new BeaconRenderer());
        this.renderers.put(SkullBlockEntity.class, new SkullRenderer());

        for (BlockEntityRenderer var2 : this.renderers.values()) {
            var2.init(this);
        }
    }

    public BlockEntityRenderer getRenderer(Class var1) {
        BlockEntityRenderer var2 = (BlockEntityRenderer)this.renderers.get(var1);
        if (var2 == null && var1 != BlockEntity.class) {
            var2 = this.getRenderer(var1.getSuperclass());
            this.renderers.put(var1, var2);
        }

        return var2;
    }

    public boolean hasRenderer(BlockEntity var1) {
        return this.getRenderer(var1) != null;
    }

    public BlockEntityRenderer getRenderer(BlockEntity var1) {
        return var1 == null ? null : this.getRenderer(var1.getClass());
    }

    public void prepare(World var1, TextureManager var2, TextRenderer var3, Entity var4, float var5) {
        if (this.world != var1) {
            this.setWorld(var1);
        }

        this.textureManager = var2;
        this.camera = var4;
        this.textRenderer = var3;
        this.cameraYaw = var4.lastYaw + (var4.yaw - var4.lastYaw) * var5;
        this.cameraPitch = var4.lastPitch + (var4.pitch - var4.lastPitch) * var5;
        this.cameraX = var4.prevX + (var4.x - var4.prevX) * var5;
        this.cameraY = var4.prevY + (var4.y - var4.prevY) * var5;
        this.cameraZ = var4.prevZ + (var4.z - var4.prevZ) * var5;
    }

    public void render(BlockEntity var1, float var2, int var3) {
        if (var1.squaredDistanceTo(this.cameraX, this.cameraY, this.cameraZ) < var1.getSquaredViewDistance()) {
            int var4 = this.world.getLightColor(var1.getPos(), 0);
            int var5 = var4 % 65536;
            int var6 = var4 / 65536;
            GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var5 / 1.0F, var6 / 1.0F);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            BlockPos var7 = var1.getPos();
            this.render(var1, var7.getX() - offsetX, var7.getY() - offsetY, var7.getZ() - offsetZ, var2, var3);
        }
    }

    public void render(BlockEntity var1, double var2, double var4, double var6, float var8) {
        this.render(var1, var2, var4, var6, var8, -1);
    }

    public void render(BlockEntity var1, double var2, double var4, double var6, float var8, int var9) {
        BlockEntityRenderer var10 = this.getRenderer(var1);
        if (var10 != null) {
            try {
                if (var9 >= 0) {
                    GlStateManager.matrixMode(5890);
                    GlStateManager.pushMatrix();
                    GlStateManager.scalef(4.0F, 2.0F, 1.0F);
                    GlStateManager.translatef(0.0625F, 0.0625F, 0.0625F);
                    GlStateManager.matrixMode(5888);
                }

                var10.render(var1, var2, var4, var6, var8, var9);
                if (var9 >= 0) {
                    GlStateManager.matrixMode(5890);
                    GlStateManager.popMatrix();
                    GlStateManager.matrixMode(5888);
                }
            } catch (Throwable var14) {
                CrashReport var12 = CrashReport.of(var14, "Rendering Block Entity");
                CrashReportCategory var13 = var12.addCategory("Block Entity Details");
                var1.populateCrashReport(var13);
                throw new CrashException(var12);
            }
        }
    }

    public void setWorld(World var1) {
        this.world = var1;

        for (BlockEntityRenderer var3 : this.renderers.values()) {
            if (var3 != null) {
                var3.setWorld(var1);
            }
        }
    }

    public TextRenderer getTextRenderer() {
        return this.textRenderer;
    }
}

