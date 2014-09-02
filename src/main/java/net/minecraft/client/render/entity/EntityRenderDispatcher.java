package net.minecraft.client.render.entity;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.CameraView;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.model.AbstractZombieModel;
import net.minecraft.client.render.entity.model.ChickenEntityModel;
import net.minecraft.client.render.entity.model.CowEntityModel;
import net.minecraft.client.render.entity.model.HorseBaseEntityModel;
import net.minecraft.client.render.entity.model.OcelotEntityModel;
import net.minecraft.client.render.entity.model.PigEntityModel;
import net.minecraft.client.render.entity.model.RabbitEntityModel;
import net.minecraft.client.render.entity.model.SheepEntityModel;
import net.minecraft.client.render.entity.model.SlimeEntityModel;
import net.minecraft.client.render.entity.model.SquidEntityModel;
import net.minecraft.client.render.entity.model.WolfEntityModel;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.entity.EndCrystalEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.FireworkRocketEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LightningBoltEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.LeashKnotEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.mob.BlazeEntity;
import net.minecraft.entity.mob.CaveSpiderEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.EndermiteEntity;
import net.minecraft.entity.mob.GhastEntity;
import net.minecraft.entity.mob.GiantEntity;
import net.minecraft.entity.mob.GuardianEntity;
import net.minecraft.entity.mob.MagmaCubeEntity;
import net.minecraft.entity.mob.SilverfishEntity;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.mob.WitchEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.mob.ZombiePigmanEntity;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.MooshroomEntity;
import net.minecraft.entity.passive.OcelotEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.passive.RabbitEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.entity.thrown.EggEntity;
import net.minecraft.entity.thrown.EnderPearlEntity;
import net.minecraft.entity.thrown.ExperienceBottleEntity;
import net.minecraft.entity.thrown.EyeOfEnderEntity;
import net.minecraft.entity.thrown.PotionEntity;
import net.minecraft.entity.thrown.SnowballEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.SpawnerMinecartEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.item.Items;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class EntityRenderDispatcher {
    private Map renderers = Maps.newHashMap();
    private Map modelRenderers = Maps.newHashMap();
    private PlayerEntityRenderer playerRenderer;
    private TextRenderer textRenderer;
    private double CAMERA_X;
    private double CAMERA_Y;
    private double CAMERA_Z;
    public TextureManager textureManager;
    public World world;
    public Entity field_11098;
    public Entity field_7998;
    public float yaw;
    public float pitch;
    public GameOptions options;
    public double cameraX;
    public double cameraY;
    public double cameraZ;
    private boolean field_11101 = false;
    private boolean renderShadows = true;
    private boolean renderHitboxes = false;

    public EntityRenderDispatcher(TextureManager var1, ItemRenderer var2) {
        this.textureManager = var1;
        this.renderers.put(CaveSpiderEntity.class, new CaveSpiderEntityRenderer(this));
        this.renderers.put(SpiderEntity.class, new SpiderEntityRenderer(this));
        this.renderers.put(PigEntity.class, new PigEntityRenderer(this, new PigEntityModel(), 0.7F));
        this.renderers.put(SheepEntity.class, new SheepEntityRenderer(this, new SheepEntityModel(), 0.7F));
        this.renderers.put(CowEntity.class, new CowEntityRenderer(this, new CowEntityModel(), 0.7F));
        this.renderers.put(MooshroomEntity.class, new MooshroomEntityRenderer(this, new CowEntityModel(), 0.7F));
        this.renderers.put(WolfEntity.class, new WolfEntityRenderer(this, new WolfEntityModel(), 0.5F));
        this.renderers.put(ChickenEntity.class, new ChickenEntityRenderer(this, new ChickenEntityModel(), 0.3F));
        this.renderers.put(OcelotEntity.class, new CatEntityRenderer(this, new OcelotEntityModel(), 0.4F));
        this.renderers.put(RabbitEntity.class, new RabbitEntityRenderer(this, new RabbitEntityModel(), 0.3F));
        this.renderers.put(SilverfishEntity.class, new SilverfishEntityRenderer(this));
        this.renderers.put(EndermiteEntity.class, new EndermiteEntityRenderer(this));
        this.renderers.put(CreeperEntity.class, new CreeperEntityRenderer(this));
        this.renderers.put(EndermanEntity.class, new EndermanEntityRenderer(this));
        this.renderers.put(SnowGolemEntity.class, new SnowGolemEntityRenderer(this));
        this.renderers.put(SkeletonEntity.class, new SkeletonEntityRenderer(this));
        this.renderers.put(WitchEntity.class, new WitchEntityRenderer(this));
        this.renderers.put(BlazeEntity.class, new BlazeEntityRenderer(this));
        this.renderers.put(ZombiePigmanEntity.class, new ZombiePigmanEntityRenderer(this));
        this.renderers.put(ZombieEntity.class, new ZombieBaseEntityRenderer(this));
        this.renderers.put(SlimeEntity.class, new SlimeEntityRenderer(this, new SlimeEntityModel(16), 0.25F));
        this.renderers.put(MagmaCubeEntity.class, new MagmaCubeEntityRenderer(this));
        this.renderers.put(GiantEntity.class, new GiantEntityRenderer(this, new AbstractZombieModel(), 0.5F, 6.0F));
        this.renderers.put(GhastEntity.class, new GhastEntityRenderer(this));
        this.renderers.put(SquidEntity.class, new SquidEntityRenderer(this, new SquidEntityModel(), 0.7F));
        this.renderers.put(VillagerEntity.class, new VillagerEntityRenderer(this));
        this.renderers.put(IronGolemEntity.class, new IronGolemEntityRenderer(this));
        this.renderers.put(BatEntity.class, new BatEntityRenderer(this));
        this.renderers.put(GuardianEntity.class, new GuardianEntityRenderer(this));
        this.renderers.put(EnderDragonEntity.class, new EnderDragonEntityRenderer(this));
        this.renderers.put(EndCrystalEntity.class, new EnderCrystalEntityRenderer(this));
        this.renderers.put(WitherEntity.class, new WitherEntityRenderer(this));
        this.renderers.put(Entity.class, new AreaEffectCloudEntityRenderer(this));
        this.renderers.put(PaintingEntity.class, new PaintingEntityRenderer(this));
        this.renderers.put(ItemFrameEntity.class, new ItemFrameEntityRenderer(this, var2));
        this.renderers.put(LeashKnotEntity.class, new LeashKnotEntityRenderer(this));
        this.renderers.put(AbstractArrowEntity.class, new BaseArrowEntityRenderer(this));
        this.renderers.put(SnowballEntity.class, new FlyingItemEntityRenderer(this, Items.SNOWBALL, var2));
        this.renderers.put(EnderPearlEntity.class, new FlyingItemEntityRenderer(this, Items.ENDER_PEARL, var2));
        this.renderers.put(EyeOfEnderEntity.class, new FlyingItemEntityRenderer(this, Items.EYE_OF_ENDER, var2));
        this.renderers.put(EggEntity.class, new FlyingItemEntityRenderer(this, Items.EGG, var2));
        this.renderers.put(PotionEntity.class, new FlyingPotionEntityRenderer(this, var2));
        this.renderers.put(ExperienceBottleEntity.class, new FlyingItemEntityRenderer(this, Items.EXPERIENCE_BOTTLE, var2));
        this.renderers.put(FireworkRocketEntity.class, new FlyingItemEntityRenderer(this, Items.FIREWORKS, var2));
        this.renderers.put(FireballEntity.class, new FireballEntityRenderer(this, 2.0F));
        this.renderers.put(SmallFireballEntity.class, new FireballEntityRenderer(this, 0.5F));
        this.renderers.put(WitherSkullEntity.class, new WitherSkullEntityRenderer(this));
        this.renderers.put(ItemEntity.class, new ItemEntityRenderer(this, var2));
        this.renderers.put(ExperienceOrbEntity.class, new ExperienceOrbEntityRenderer(this));
        this.renderers.put(TntEntity.class, new TntEntityRenderer(this));
        this.renderers.put(FallingBlockEntity.class, new FallingBlockEntityRenderer(this));
        this.renderers.put(ArmorStandEntity.class, new ArmorStandEntityRenderer(this));
        this.renderers.put(TntMinecartEntity.class, new TntMinecartEntityRenderer(this));
        this.renderers.put(SpawnerMinecartEntity.class, new SpawnerMinecartEntityRenderer(this));
        this.renderers.put(AbstractMinecartEntity.class, new MinecartEntityRenderer(this));
        this.renderers.put(BoatEntity.class, new BoatEntityRenderer(this));
        this.renderers.put(FishingBobberEntity.class, new FishingBobberEntityRenderer(this));
        this.renderers.put(HorseBaseEntity.class, new HorseBaseEntityRenderer(this, new HorseBaseEntityModel(), 0.75F));
        this.renderers.put(LightningBoltEntity.class, new LightningEntityRenderer(this));
        this.playerRenderer = new PlayerEntityRenderer(this);
        this.modelRenderers.put("default", this.playerRenderer);
        this.modelRenderers.put("slim", new PlayerEntityRenderer(this, true));
    }

    public void updateCamera(double var1, double var3, double var5) {
        this.CAMERA_X = var1;
        this.CAMERA_Y = var3;
        this.CAMERA_Z = var5;
    }

    public EntityRenderer getRenderer(Class var1) {
        EntityRenderer var2 = (EntityRenderer)this.renderers.get(var1);
        if (var2 == null && var1 != Entity.class) {
            var2 = this.getRenderer(var1.getSuperclass());
            this.renderers.put(var1, var2);
        }

        return var2;
    }

    public EntityRenderer getRenderer(Entity var1) {
        if (var1 instanceof AbstractClientPlayerEntity) {
            String var2 = ((AbstractClientPlayerEntity)var1).getModel();
            PlayerEntityRenderer var3 = (PlayerEntityRenderer)this.modelRenderers.get(var2);
            return var3 != null ? var3 : this.playerRenderer;
        } else {
            return this.getRenderer(var1.getClass());
        }
    }

    public void updateCamera(World var1, TextRenderer var2, Entity var3, Entity var4, GameOptions var5, float var6) {
        this.world = var1;
        this.options = var5;
        this.field_11098 = var3;
        this.field_7998 = var4;
        this.textRenderer = var2;
        if (var3 instanceof LivingEntity && ((LivingEntity)var3).isSleeping()) {
            BlockState var7 = var1.getBlockState(new BlockPos(var3));
            Block var8 = var7.getBlock();
            if (var8 == Blocks.BED) {
                int var9 = ((Direction)var7.get(BedBlock.FACING)).getHorizontal();
                this.yaw = var9 * 90 + 180;
                this.pitch = 0.0F;
            }
        } else {
            this.yaw = var3.prevYaw + (var3.yaw - var3.prevYaw) * var6;
            this.pitch = var3.prevPitch + (var3.pitch - var3.prevPitch) * var6;
        }

        if (var5.perspective == 2) {
            this.yaw += 180.0F;
        }

        this.cameraX = var3.prevTickX + (var3.x - var3.prevTickX) * var6;
        this.cameraY = var3.prevTickY + (var3.y - var3.prevTickY) * var6;
        this.cameraZ = var3.prevTickZ + (var3.z - var3.prevTickZ) * var6;
    }

    public void setYaw(float var1) {
        this.yaw = var1;
    }

    public boolean shouldRenderShadows() {
        return this.renderShadows;
    }

    public void setRenderShadows(boolean var1) {
        this.renderShadows = var1;
    }

    public void setRenderHitboxes(boolean var1) {
        this.renderHitboxes = var1;
    }

    public boolean getRenderHitboxes() {
        return this.renderHitboxes;
    }

    public boolean renderEntity(Entity var1, float var2) {
        return this.method_6915(var1, var2, false);
    }

    public boolean shouldRender(Entity var1, CameraView var2, double var3, double var5, double var7) {
        EntityRenderer var9 = this.getRenderer(var1);
        return var9 != null && var9.shouldRender(var1, var2, var3, var5, var7);
    }

    public boolean method_6915(Entity var1, float var2, boolean var3) {
        if (var1.ticksAlive == 0) {
            var1.prevTickX = var1.x;
            var1.prevTickY = var1.y;
            var1.prevTickZ = var1.z;
        }

        double var4 = var1.prevTickX + (var1.x - var1.prevTickX) * var2;
        double var6 = var1.prevTickY + (var1.y - var1.prevTickY) * var2;
        double var8 = var1.prevTickZ + (var1.z - var1.prevTickZ) * var2;
        float var10 = var1.prevYaw + (var1.yaw - var1.prevYaw) * var2;
        int var11 = var1.getLightmapCoordinates(var2);
        if (var1.isOnFire()) {
            var11 = 15728880;
        }

        int var12 = var11 % 65536;
        int var13 = var11 / 65536;
        GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var12 / 1.0F, var13 / 1.0F);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        return this.method_6913(var1, var4 - this.CAMERA_X, var6 - this.CAMERA_Y, var8 - this.CAMERA_Z, var10, var2, var3);
    }

    public void method_10204(Entity var1, float var2) {
        double var3 = var1.prevTickX + (var1.x - var1.prevTickX) * var2;
        double var5 = var1.prevTickY + (var1.y - var1.prevTickY) * var2;
        double var7 = var1.prevTickZ + (var1.z - var1.prevTickZ) * var2;
        EntityRenderer var9 = this.getRenderer(var1);
        if (var9 != null && this.textureManager != null) {
            int var10 = var1.getLightmapCoordinates(var2);
            int var11 = var10 % 65536;
            int var12 = var10 / 65536;
            GLX.gl13MultiTexCoord2f(GLX.lightmapTextureUnit, var11 / 1.0F, var12 / 1.0F);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            var9.method_10208(var1, var3 - this.CAMERA_X, var5 - this.CAMERA_Y, var7 - this.CAMERA_Z);
        }
    }

    public boolean render(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        return this.method_6913(var1, var2, var4, var6, var8, var9, false);
    }

    public boolean method_6913(Entity var1, double var2, double var4, double var6, float var8, float var9, boolean var10) {
        EntityRenderer var11 = null;

        try {
            var11 = this.getRenderer(var1);
            if (var11 != null && this.textureManager != null) {
                try {
                    if (var11 instanceof LivingEntityRenderer) {
                        ((LivingEntityRenderer)var11).method_10253(this.field_11101);
                    }

                    var11.render(var1, var2, var4, var6, var8, var9);
                } catch (Throwable var18) {
                    throw new CrashException(CrashReport.create(var18, "Rendering entity in world"));
                }

                try {
                    if (!this.field_11101) {
                        var11.postRender(var1, var2, var4, var6, var8, var9);
                    }
                } catch (Throwable var17) {
                    throw new CrashException(CrashReport.create(var17, "Post-rendering entity in world"));
                }

                if (this.renderHitboxes && !var1.isInvisible() && !var10) {
                    try {
                        this.renderHitbox(var1, var2, var4, var6, var8, var9);
                    } catch (Throwable var16) {
                        throw new CrashException(CrashReport.create(var16, "Rendering entity hitbox in world"));
                    }
                }
            } else if (this.textureManager != null) {
                return false;
            }

            return true;
        } catch (Throwable var19) {
            CrashReport var13 = CrashReport.create(var19, "Rendering entity in world");
            CrashReportSection var14 = var13.addElement("Entity being rendered");
            var1.populateCrashReport(var14);
            CrashReportSection var15 = var13.addElement("Renderer details");
            var15.add("Assigned renderer", var11);
            var15.add("Location", CrashReportSection.createPositionString(var2, var4, var6));
            var15.add("Rotation", var8);
            var15.add("Delta", var9);
            throw new CrashException(var13);
        }
    }

    private void renderHitbox(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        GlStateManager.depthMask(false);
        GlStateManager.disableTexture();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.disableBlend();
        float var10 = var1.width / 2.0F;
        Box var11 = var1.getBoundingBox();
        Box var12 = new Box(
            var11.minX - var1.x + var2,
            var11.minY - var1.y + var4,
            var11.minZ - var1.z + var6,
            var11.maxX - var1.x + var2,
            var11.maxY - var1.y + var4,
            var11.maxZ - var1.z + var6
        );
        WorldRenderer.method_9896(var12, 16777215);
        if (var1 instanceof LivingEntity) {
            float var13 = 0.01F;
            WorldRenderer.method_9896(
                new Box(var2 - var10, var4 + var1.getEyeHeight() - 0.01F, var6 - var10, var2 + var10, var4 + var1.getEyeHeight() + 0.01F, var6 + var10),
                16711680
            );
        }

        Tessellator var16 = Tessellator.getInstance();
        BufferBuilder var14 = var16.getBuffer();
        Vec3d var15 = var1.getRotationVector(var9);
        var14.method_9737(3);
        var14.method_21807(255);
        var14.method_9742(var2, var4 + var1.getEyeHeight(), var6);
        var14.method_9742(var2 + var15.x * 2.0, var4 + var1.getEyeHeight() + var15.y * 2.0, var6 + var15.z * 2.0);
        var16.method_9927();
        GlStateManager.enableTexture();
        GlStateManager.enableLighting();
        GlStateManager.enableCull();
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
    }

    public void setWorld(World var1) {
        this.world = var1;
    }

    public double squaredDistanceToCamera(double var1, double var3, double var5) {
        double var7 = var1 - this.cameraX;
        double var9 = var3 - this.cameraY;
        double var11 = var5 - this.cameraZ;
        return var7 * var7 + var9 * var9 + var11 * var11;
    }

    public TextRenderer getTextRenderer() {
        return this.textRenderer;
    }

    public void method_10206(boolean var1) {
        this.field_11101 = var1;
    }
}

