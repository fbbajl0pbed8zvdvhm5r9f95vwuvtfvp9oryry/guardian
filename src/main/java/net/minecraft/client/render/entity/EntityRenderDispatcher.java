package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GLX;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.TextureRegistry;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.model.AbstractZombieModel;
import net.minecraft.client.render.entity.model.ChickenEntityModel;
import net.minecraft.client.render.entity.model.CowEntityModel;
import net.minecraft.client.render.entity.model.HorseBaseEntityModel;
import net.minecraft.client.render.entity.model.OcelotEntityModel;
import net.minecraft.client.render.entity.model.PigEntityModel;
import net.minecraft.client.render.entity.model.SheepEntityModel;
import net.minecraft.client.render.entity.model.SheepWoolEntityModel;
import net.minecraft.client.render.entity.model.SlimeEntityModel;
import net.minecraft.client.render.entity.model.SquidEntityModel;
import net.minecraft.client.render.entity.model.WolfEntityModel;
import net.minecraft.client.render.item.HeldItemRenderer;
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
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.LeashKnotEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.mob.BlazeEntity;
import net.minecraft.entity.mob.CaveSpiderEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.GhastEntity;
import net.minecraft.entity.mob.GiantEntity;
import net.minecraft.entity.mob.MagmaCubeEntity;
import net.minecraft.entity.mob.SilverfishEntity;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.mob.WitchEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.MooshroomEntity;
import net.minecraft.entity.passive.OcelotEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.passive.SnowGolemEntity;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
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
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class EntityRenderDispatcher {
    private Map renderers = new HashMap();
    public static EntityRenderDispatcher INSTANCE = new EntityRenderDispatcher();
    private TextRenderer textRenderer;
    public static double CAMERA_X;
    public static double CAMERA_Y;
    public static double CAMERA_Z;
    public TextureManager textureManager;
    public HeldItemRenderer heldItemRenderer;
    public World world;
    public LivingEntity field_6482;
    public Entity field_7998;
    public float yaw;
    public float pitch;
    public GameOptions options;
    public double cameraX;
    public double cameraY;
    public double cameraZ;
    public static boolean renderHitboxes;

    private EntityRenderDispatcher() {
        this.renderers.put(CaveSpiderEntity.class, new CaveSpiderEntityRenderer());
        this.renderers.put(SpiderEntity.class, new SpiderEntityRenderer());
        this.renderers.put(PigEntity.class, new PigEntityRenderer(new PigEntityModel(), new PigEntityModel(0.5F), 0.7F));
        this.renderers.put(SheepEntity.class, new SheepEntityRenderer(new SheepEntityModel(), new SheepWoolEntityModel(), 0.7F));
        this.renderers.put(CowEntity.class, new CowEntityRenderer(new CowEntityModel(), 0.7F));
        this.renderers.put(MooshroomEntity.class, new MooshroomEntityRenderer(new CowEntityModel(), 0.7F));
        this.renderers.put(WolfEntity.class, new WolfEntityRenderer(new WolfEntityModel(), new WolfEntityModel(), 0.5F));
        this.renderers.put(ChickenEntity.class, new ChickenEntityRenderer(new ChickenEntityModel(), 0.3F));
        this.renderers.put(OcelotEntity.class, new CatEntityRenderer(new OcelotEntityModel(), 0.4F));
        this.renderers.put(SilverfishEntity.class, new SilverfishEntityRenderer());
        this.renderers.put(CreeperEntity.class, new CreeperEntityRenderer());
        this.renderers.put(EndermanEntity.class, new EndermanEntityRenderer());
        this.renderers.put(SnowGolemEntity.class, new SnowGolemEntityRenderer());
        this.renderers.put(SkeletonEntity.class, new SkeletonEntityRenderer());
        this.renderers.put(WitchEntity.class, new WitchEntityRenderer());
        this.renderers.put(BlazeEntity.class, new BlazeEntityRenderer());
        this.renderers.put(ZombieEntity.class, new ZombieBaseEntityRenderer());
        this.renderers.put(SlimeEntity.class, new SlimeEntityRenderer(new SlimeEntityModel(16), new SlimeEntityModel(0), 0.25F));
        this.renderers.put(MagmaCubeEntity.class, new MagmaCubeEntityRenderer());
        this.renderers.put(PlayerEntity.class, new PlayerEntityRenderer());
        this.renderers.put(GiantEntity.class, new GiantEntityRenderer(new AbstractZombieModel(), 0.5F, 6.0F));
        this.renderers.put(GhastEntity.class, new GhastEntityRenderer());
        this.renderers.put(SquidEntity.class, new SquidEntityRenderer(new SquidEntityModel(), 0.7F));
        this.renderers.put(VillagerEntity.class, new VillagerEntityRenderer());
        this.renderers.put(IronGolemEntity.class, new IronGolemEntityRenderer());
        this.renderers.put(BatEntity.class, new BatEntityRenderer());
        this.renderers.put(EnderDragonEntity.class, new EnderDragonEntityRenderer());
        this.renderers.put(EndCrystalEntity.class, new EnderCrystalEntityRenderer());
        this.renderers.put(WitherEntity.class, new WitherEntityRenderer());
        this.renderers.put(Entity.class, new AreaEffectCloudEntityRenderer());
        this.renderers.put(PaintingEntity.class, new PaintingEntityRenderer());
        this.renderers.put(ItemFrameEntity.class, new ItemFrameEntityRenderer());
        this.renderers.put(LeashKnotEntity.class, new LeashKnotEntityRenderer());
        this.renderers.put(AbstractArrowEntity.class, new BaseArrowEntityRenderer());
        this.renderers.put(SnowballEntity.class, new FlyingItemEntityRenderer(Items.SNOWBALL));
        this.renderers.put(EnderPearlEntity.class, new FlyingItemEntityRenderer(Items.ENDER_PEARL));
        this.renderers.put(EyeOfEnderEntity.class, new FlyingItemEntityRenderer(Items.EYE_OF_ENDER));
        this.renderers.put(EggEntity.class, new FlyingItemEntityRenderer(Items.EGG));
        this.renderers.put(PotionEntity.class, new FlyingItemEntityRenderer(Items.POTION, 16384));
        this.renderers.put(ExperienceBottleEntity.class, new FlyingItemEntityRenderer(Items.EXPERIENCE_BOTTLE));
        this.renderers.put(FireworkRocketEntity.class, new FlyingItemEntityRenderer(Items.FIREWORKS));
        this.renderers.put(FireballEntity.class, new FireballEntityRenderer(2.0F));
        this.renderers.put(SmallFireballEntity.class, new FireballEntityRenderer(0.5F));
        this.renderers.put(WitherSkullEntity.class, new WitherSkullEntityRenderer());
        this.renderers.put(ItemEntity.class, new ItemRenderer());
        this.renderers.put(ExperienceOrbEntity.class, new ExperienceOrbEntityRenderer());
        this.renderers.put(TntEntity.class, new TntEntityRenderer());
        this.renderers.put(FallingBlockEntity.class, new FallingBlockEntityRenderer());
        this.renderers.put(TntMinecartEntity.class, new TntMinecartEntityRenderer());
        this.renderers.put(SpawnerMinecartEntity.class, new SpawnerMinecartEntityRenderer());
        this.renderers.put(AbstractMinecartEntity.class, new MinecartEntityRenderer());
        this.renderers.put(BoatEntity.class, new BoatEntityRenderer());
        this.renderers.put(FishingBobberEntity.class, new FishingBobberEntityRenderer());
        this.renderers.put(HorseBaseEntity.class, new HorseBaseEntityRenderer(new HorseBaseEntityModel(), 0.75F));
        this.renderers.put(LightningBoltEntity.class, new LightningEntityRenderer());

        for (EntityRenderer var2 : this.renderers.values()) {
            var2.setRenderDispatcher(this);
        }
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
        return this.getRenderer(var1.getClass());
    }

    public void method_1523(World var1, TextureManager var2, TextRenderer var3, LivingEntity var4, Entity var5, GameOptions var6, float var7) {
        this.world = var1;
        this.textureManager = var2;
        this.options = var6;
        this.field_6482 = var4;
        this.field_7998 = var5;
        this.textRenderer = var3;
        if (var4.isSleeping()) {
            Block var8 = var1.getBlock(MathHelper.floor(var4.x), MathHelper.floor(var4.y), MathHelper.floor(var4.z));
            if (var8 == Blocks.BED) {
                int var9 = var1.getBlockData(MathHelper.floor(var4.x), MathHelper.floor(var4.y), MathHelper.floor(var4.z));
                int var10 = var9 & 3;
                this.yaw = var10 * 90 + 180;
                this.pitch = 0.0F;
            }
        } else {
            this.yaw = var4.prevYaw + (var4.yaw - var4.prevYaw) * var7;
            this.pitch = var4.prevPitch + (var4.pitch - var4.prevPitch) * var7;
        }

        if (var6.perspective == 2) {
            this.yaw += 180.0F;
        }

        this.cameraX = var4.prevTickX + (var4.x - var4.prevTickX) * var7;
        this.cameraY = var4.prevTickY + (var4.y - var4.prevTickY) * var7;
        this.cameraZ = var4.prevTickZ + (var4.z - var4.prevTickZ) * var7;
    }

    public boolean renderEntity(Entity var1, float var2) {
        return this.method_6915(var1, var2, false);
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
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        return this.method_6913(var1, var4 - CAMERA_X, var6 - CAMERA_Y, var8 - CAMERA_Z, var10, var2, var3);
    }

    public boolean render(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        return this.method_6913(var1, var2, var4, var6, var8, var9, false);
    }

    public boolean method_6913(Entity var1, double var2, double var4, double var6, float var8, float var9, boolean var10) {
        EntityRenderer var11 = null;

        try {
            var11 = this.getRenderer(var1);
            if (var11 != null && this.textureManager != null) {
                if (!var11.method_6916() || var10) {
                    try {
                        var11.render(var1, var2, var4, var6, var8, var9);
                    } catch (Throwable var18) {
                        throw new CrashException(CrashReport.create(var18, "Rendering entity in world"));
                    }

                    try {
                        var11.postRender(var1, var2, var4, var6, var8, var9);
                    } catch (Throwable var17) {
                        throw new CrashException(CrashReport.create(var17, "Post-rendering entity in world"));
                    }

                    if (renderHitboxes && !var1.isInvisible() && !var10) {
                        try {
                            this.renderHitbox(var1, var2, var4, var6, var8, var9);
                        } catch (Throwable var16) {
                            throw new CrashException(CrashReport.create(var16, "Rendering entity hitbox in world"));
                        }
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
        GL11.glDepthMask(false);
        GL11.glDisable(3553);
        GL11.glDisable(2896);
        GL11.glDisable(2884);
        GL11.glDisable(3042);
        float var10 = var1.width / 2.0F;
        Box var11 = Box.method_22400().method_22403(var2 - var10, var4, var6 - var10, var2 + var10, var4 + var1.height, var6 + var10);
        WorldRenderer.method_6886(var11, 16777215);
        GL11.glEnable(3553);
        GL11.glEnable(2896);
        GL11.glEnable(2884);
        GL11.glDisable(3042);
        GL11.glDepthMask(true);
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

    public void method_5175(TextureRegistry var1) {
        for (EntityRenderer var3 : this.renderers.values()) {
            var3.method_5176(var1);
        }
    }
}

