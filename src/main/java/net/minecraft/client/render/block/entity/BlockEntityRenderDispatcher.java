package net.minecraft.client.render.block.entity;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BedBlockEntity;
import net.minecraft.block.entity.BellBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CampfireBlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.ConduitBlockEntity;
import net.minecraft.block.entity.EnchantingTableBlockEntity;
import net.minecraft.block.entity.EndGatewayBlockEntity;
import net.minecraft.block.entity.EndPortalBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.LecternBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.entity.MovingBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.entity.StructureBlockEntity;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.model.entity.ShulkerModel;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.entity.Entity;
import net.minecraft.unmapped.C_09337827;
import net.minecraft.unmapped.C_71834696;
import net.minecraft.unmapped.C_95624390;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BlockEntityRenderDispatcher {
    private final Map<Class<? extends BlockEntity>, BlockEntityRenderer<? extends BlockEntity>> renderers = Maps.newHashMap();
    public static final BlockEntityRenderDispatcher INSTANCE = new BlockEntityRenderDispatcher();
    private TextRenderer textRenderer;
    public static double offsetX;
    public static double offsetY;
    public static double offsetZ;
    public TextureManager textureManager;
    public World world;
    public Entity camera;
    public float cameraYaw;
    public float cameraPitch;
    public HitResult crosshairTarget;
    public double cameraX;
    public double cameraY;
    public double cameraZ;

    private BlockEntityRenderDispatcher() {
        this.renderers.put(SignBlockEntity.class, new SignRenderer());
        this.renderers.put(MobSpawnerBlockEntity.class, new MobSpawnerRenderer());
        this.renderers.put(MovingBlockEntity.class, new MovingBlockRenderer());
        this.renderers.put(ChestBlockEntity.class, new ChestRenderer());
        this.renderers.put(EnderChestBlockEntity.class, new ChestRenderer());
        this.renderers.put(EnchantingTableBlockEntity.class, new EnchantingTableRenderer());
        this.renderers.put(LecternBlockEntity.class, new C_71834696());
        this.renderers.put(EndPortalBlockEntity.class, new EndPortalRenderer());
        this.renderers.put(EndGatewayBlockEntity.class, new EndGatewayRenderer());
        this.renderers.put(BeaconBlockEntity.class, new BeaconRenderer());
        this.renderers.put(SkullBlockEntity.class, new SkullRenderer());
        this.renderers.put(BannerBlockEntity.class, new BannerRenderer());
        this.renderers.put(StructureBlockEntity.class, new StructureBlockRenderer());
        this.renderers.put(ShulkerBoxBlockEntity.class, new ShulkerBoxRenderer(new ShulkerModel()));
        this.renderers.put(BedBlockEntity.class, new BedRenderer());
        this.renderers.put(ConduitBlockEntity.class, new ConduitRenderer());
        this.renderers.put(BellBlockEntity.class, new C_95624390());
        this.renderers.put(CampfireBlockEntity.class, new C_09337827());

        for (BlockEntityRenderer<?> blockEntityRenderer : this.renderers.values()) {
            blockEntityRenderer.init(this);
        }
    }

    public <T extends BlockEntity> BlockEntityRenderer<T> getRenderer(Class<? extends BlockEntity> class_) {
        BlockEntityRenderer<? extends BlockEntity> blockEntityRenderer = this.renderers.get(class_);
        if (blockEntityRenderer == null && class_ != BlockEntity.class) {
            blockEntityRenderer = this.getRenderer((Class<? extends BlockEntity>)class_.getSuperclass());
            this.renderers.put(class_, blockEntityRenderer);
        }

        return (BlockEntityRenderer<T>)blockEntityRenderer;
    }

    @Nullable
    public <T extends BlockEntity> BlockEntityRenderer<T> getRenderer(@Nullable BlockEntity blockEntity) {
        return blockEntity == null ? null : this.getRenderer((Class<? extends BlockEntity>)blockEntity.getClass());
    }

    public void prepare(World world, TextureManager textureManager, TextRenderer textRenderer, Entity entity, HitResult hitResult, float f) {
        if (this.world != world) {
            this.setWorld(world);
        }

        this.textureManager = textureManager;
        this.camera = entity;
        this.textRenderer = textRenderer;
        this.crosshairTarget = hitResult;
        this.cameraYaw = MathHelper.m_59757993(f, entity.lastYaw, entity.yaw);
        this.cameraPitch = MathHelper.m_59757993(f, entity.lastPitch, entity.pitch);
        this.cameraX = MathHelper.m_23874002(f, entity.prevX, entity.x);
        this.cameraY = MathHelper.m_23874002(f, entity.prevY, entity.y);
        this.cameraZ = MathHelper.m_23874002(f, entity.prevZ, entity.z);
    }

    public void render(BlockEntity blockEntity, float f, int i) {
        if (blockEntity.squaredDistanceTo(this.cameraX, this.cameraY, this.cameraZ) < blockEntity.getSquaredViewDistance()) {
            Lighting.turnOn();
            int j = this.world.getLightColor(blockEntity.getPos(), 0);
            int k = j % 65536;
            int l = j / 65536;
            GLX.multiTexCoord(GLX.GL_TEXTURE1, k, l);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            BlockPos blockPos = blockEntity.getPos();
            this.render(blockEntity, blockPos.getX() - offsetX, blockPos.getY() - offsetY, blockPos.getZ() - offsetZ, f, i, false);
        }
    }

    public void render(BlockEntity blockEntity, double d, double e, double f, float g) {
        this.render(blockEntity, d, e, f, g, -1, false);
    }

    public void render(BlockEntity blockEntity) {
        this.render(blockEntity, 0.0, 0.0, 0.0, 0.0F, -1, true);
    }

    public void render(BlockEntity blockEntity, double d, double e, double f, float g, int i, boolean bl) {
        BlockEntityRenderer<BlockEntity> blockEntityRenderer = this.getRenderer(blockEntity);
        if (blockEntityRenderer != null) {
            try {
                if (!bl && (!blockEntity.hasWorld() || !blockEntity.getBlockState().getBlock().hasBlockEntity())) {
                    return;
                }

                blockEntityRenderer.render(blockEntity, d, e, f, g, i);
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.of(throwable, "Rendering Block Entity");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Block Entity Details");
                blockEntity.populateCrashReport(crashReportCategory);
                throw new CrashException(crashReport);
            }
        }
    }

    public void setWorld(@Nullable World world) {
        this.world = world;
        if (world == null) {
            this.camera = null;
        }
    }

    public TextRenderer getTextRenderer() {
        return this.textRenderer;
    }
}

