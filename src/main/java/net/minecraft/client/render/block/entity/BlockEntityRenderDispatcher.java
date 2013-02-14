package net.minecraft.client.render.block.entity;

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
import net.minecraft.block.entity.MovingBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BlockEntityRenderDispatcher {
    private Map<Class<? extends BlockEntity>, BlockEntityRenderer<? extends BlockEntity>> renderers = new HashMap<>();
    public static BlockEntityRenderDispatcher INSTANCE = new BlockEntityRenderDispatcher();
    private TextRenderer textRenderer;
    public static double offsetX;
    public static double offsetY;
    public static double offsetZ;
    public TextureManager textureManager;
    public World world;
    public MobEntity camera;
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

    public <T extends BlockEntity> BlockEntityRenderer<T> getRenderer(Class<? extends BlockEntity> var1) {
        BlockEntityRenderer var2 = this.renderers.get(var1);
        if (var2 == null && var1 != BlockEntity.class) {
            var2 = this.getRenderer(var1.getSuperclass());
            this.renderers.put(var1, var2);
        }

        return var2;
    }

    public boolean hasRenderer(BlockEntity var1) {
        return this.getRenderer(var1) != null;
    }

    public <T extends BlockEntity> BlockEntityRenderer<T> getRenderer(BlockEntity var1) {
        return var1 == null ? null : this.getRenderer((Class<? extends BlockEntity>)var1.getClass());
    }

    public void prepare(World var1, TextureManager var2, TextRenderer var3, MobEntity var4, float var5) {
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

    public void render(BlockEntity var1, float var2) {
        if (var1.squaredDistanceTo(this.cameraX, this.cameraY, this.cameraZ) < var1.getSquaredViewDistance()) {
            int var3 = this.world.getLightColor(var1.x, var1.y, var1.z, 0);
            int var4 = var3 % 65536;
            int var5 = var3 / 65536;
            GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var4 / 1.0F, var5 / 1.0F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.render(var1, var1.x - offsetX, var1.y - offsetY, var1.z - offsetZ, var2);
        }
    }

    public void render(BlockEntity var1, double var2, double var4, double var6, float var8) {
        BlockEntityRenderer var9 = this.getRenderer(var1);
        if (var9 != null) {
            try {
                var9.render(var1, var2, var4, var6, var8);
            } catch (Throwable var13) {
                CrashReport var11 = CrashReport.of(var13, "Rendering Tile Entity");
                CrashReportCategory var12 = var11.addCategory("Tile Entity Details");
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

