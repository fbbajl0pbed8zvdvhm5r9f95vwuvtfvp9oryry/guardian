package net.minecraft.client.render.block.entity;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnchantingTableBlockEntity;
import net.minecraft.block.entity.EndPortalBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.PistonBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BlockEntityRenderDispatcher {
    private Map renderers = Maps.newHashMap();
    public static BlockEntityRenderDispatcher INSTANCE = new BlockEntityRenderDispatcher();
    private TextRenderer textRenderer;
    public static double CAMERA_X;
    public static double CAMERA_Y;
    public static double CAMERA_Z;
    public TextureManager textureManager;
    public World world;
    public Entity entity;
    public float cameraYaw;
    public float cameraPitch;
    public double cameraX;
    public double cameraY;
    public double cameraZ;

    private BlockEntityRenderDispatcher() {
        this.renderers.put(SignBlockEntity.class, new SignBlockEntityRenderer());
        this.renderers.put(MobSpawnerBlockEntity.class, new MobSpawnerBlockEntityRenderer());
        this.renderers.put(PistonBlockEntity.class, new PistonBlockEntityRenderer());
        this.renderers.put(ChestBlockEntity.class, new ChestBlockEntityRenderer());
        this.renderers.put(EnderChestBlockEntity.class, new EnderChestBlockEntityRenderer());
        this.renderers.put(EnchantingTableBlockEntity.class, new EnchantingTableBlockEntityRenderer());
        this.renderers.put(EndPortalBlockEntity.class, new EndPortalBlockEntityRenderer());
        this.renderers.put(BeaconBlockEntity.class, new BeaconBlockEntityRenderer());
        this.renderers.put(SkullBlockEntity.class, new SkullBlockEntityRenderer());
        this.renderers.put(BannerBlockEntity.class, new BannerBlockEntityRenderer());

        for (BlockEntityRenderer var2 : this.renderers.values()) {
            var2.setDispatcher(this);
        }
    }

    public BlockEntityRenderer render(Class var1) {
        BlockEntityRenderer var2 = (BlockEntityRenderer)this.renderers.get(var1);
        if (var2 == null && var1 != BlockEntity.class) {
            var2 = this.render(var1.getSuperclass());
            this.renderers.put(var1, var2);
        }

        return var2;
    }

    public boolean method_21840(BlockEntity var1) {
        return this.getRenderer(var1) != null;
    }

    public BlockEntityRenderer getRenderer(BlockEntity var1) {
        return var1 == null ? null : this.render(var1.getClass());
    }

    public void updateCamera(World var1, TextureManager var2, TextRenderer var3, Entity var4, float var5) {
        if (this.world != var1) {
            this.setWorld(var1);
        }

        this.textureManager = var2;
        this.entity = var4;
        this.textRenderer = var3;
        this.cameraYaw = var4.prevYaw + (var4.yaw - var4.prevYaw) * var5;
        this.cameraPitch = var4.prevPitch + (var4.pitch - var4.prevPitch) * var5;
        this.cameraX = var4.prevTickX + (var4.x - var4.prevTickX) * var5;
        this.cameraY = var4.prevTickY + (var4.y - var4.prevTickY) * var5;
        this.cameraZ = var4.prevTickZ + (var4.z - var4.prevTickZ) * var5;
    }

    public void renderEntity(BlockEntity var1, float var2, int var3) {
        if (var1.getSquaredDistance(this.cameraX, this.cameraY, this.cameraZ) < var1.getSquaredRenderDistance()) {
            int var4 = this.world.getLight(var1.getPos(), 0);
            int var5 = var4 % 65536;
            int var6 = var4 / 65536;
            GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var5 / 1.0F, var6 / 1.0F);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            BlockPos var7 = var1.getPos();
            this.renderEntity(var1, var7.getX() - CAMERA_X, var7.getY() - CAMERA_Y, var7.getZ() - CAMERA_Z, var2, var3);
        }
    }

    public void renderBlockEntity(BlockEntity var1, double var2, double var4, double var6, float var8) {
        this.renderEntity(var1, var2, var4, var6, var8, -1);
    }

    public void renderEntity(BlockEntity var1, double var2, double var4, double var6, float var8, int var9) {
        BlockEntityRenderer var10 = this.getRenderer(var1);
        if (var10 != null) {
            try {
                var10.render(var1, var2, var4, var6, var8, var9);
            } catch (Throwable var14) {
                CrashReport var12 = CrashReport.create(var14, "Rendering Block Entity");
                CrashReportSection var13 = var12.addElement("Block Entity Details");
                var1.populateCrashReport(var13);
                throw new CrashException(var12);
            }
        }
    }

    public void setWorld(World var1) {
        this.world = var1;
    }

    public TextRenderer getTextRenderer() {
        return this.textRenderer;
    }
}

