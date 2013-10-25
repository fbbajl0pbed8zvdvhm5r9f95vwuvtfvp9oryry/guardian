package net.minecraft.client.render.block.entity;

import com.mojang.blaze3d.platform.GLX;
import java.util.HashMap;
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
import net.minecraft.block.entity.PistonBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BlockEntityRenderDispatcher {
    private Map renderers = new HashMap();
    public static BlockEntityRenderDispatcher INSTANCE = new BlockEntityRenderDispatcher();
    private TextRenderer textRenderer;
    public static double CAMERA_X;
    public static double CAMERA_Y;
    public static double CAMERA_Z;
    public TextureManager textureManager;
    public World world;
    public LivingEntity field_6603;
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

    public boolean hasRenderer(BlockEntity var1) {
        return this.getRenderer(var1) != null;
    }

    public BlockEntityRenderer getRenderer(BlockEntity var1) {
        return var1 == null ? null : this.render(var1.getClass());
    }

    public void method_1629(World var1, TextureManager var2, TextRenderer var3, LivingEntity var4, float var5) {
        if (this.world != var1) {
            this.setWorld(var1);
        }

        this.textureManager = var2;
        this.field_6603 = var4;
        this.textRenderer = var3;
        this.cameraYaw = var4.prevYaw + (var4.yaw - var4.prevYaw) * var5;
        this.cameraPitch = var4.prevPitch + (var4.pitch - var4.prevPitch) * var5;
        this.cameraX = var4.prevTickX + (var4.x - var4.prevTickX) * var5;
        this.cameraY = var4.prevTickY + (var4.y - var4.prevTickY) * var5;
        this.cameraZ = var4.prevTickZ + (var4.z - var4.prevTickZ) * var5;
    }

    public void render(BlockEntity var1, float var2) {
        if (var1.getSquaredDistance(this.cameraX, this.cameraY, this.cameraZ) < var1.getSquaredRenderDistance()) {
            int var3 = this.world.getLightmapCoordinates(var1.x, var1.y, var1.z, 0);
            int var4 = var3 % 65536;
            int var5 = var3 / 65536;
            GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var4 / 1.0F, var5 / 1.0F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.renderBlockEntity(var1, var1.x - CAMERA_X, var1.y - CAMERA_Y, var1.z - CAMERA_Z, var2);
        }
    }

    public void renderBlockEntity(BlockEntity var1, double var2, double var4, double var6, float var8) {
        BlockEntityRenderer var9 = this.getRenderer(var1);
        if (var9 != null) {
            try {
                var9.render(var1, var2, var4, var6, var8);
            } catch (Throwable var13) {
                CrashReport var11 = CrashReport.create(var13, "Rendering Block Entity");
                CrashReportSection var12 = var11.addElement("Block Entity Details");
                var1.populateCrashReport(var12);
                throw new CrashException(var11);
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

