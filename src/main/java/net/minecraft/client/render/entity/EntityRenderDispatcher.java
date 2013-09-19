package net.minecraft.client.render.entity;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.ItemInHandRenderer;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.model.entity.ChickenModel;
import net.minecraft.client.render.model.entity.CowModel;
import net.minecraft.client.render.model.entity.HorseModel;
import net.minecraft.client.render.model.entity.OcelotModel;
import net.minecraft.client.render.model.entity.PigModel;
import net.minecraft.client.render.model.entity.SheepFurModel;
import net.minecraft.client.render.model.entity.SheepModel;
import net.minecraft.client.render.model.entity.SlimeModel;
import net.minecraft.client.render.model.entity.SquidModel;
import net.minecraft.client.render.model.entity.WolfModel;
import net.minecraft.client.render.model.entity.ZombieModel;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.entity.EnderEyeEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.FireworksEntity;
import net.minecraft.entity.FishingBobberEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.LeadKnotEntity;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.SnowGolemEntity;
import net.minecraft.entity.living.mob.ambient.BatEntity;
import net.minecraft.entity.living.mob.monster.BlazeEntity;
import net.minecraft.entity.living.mob.monster.CaveSpiderEntity;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.entity.living.mob.monster.GhastEntity;
import net.minecraft.entity.living.mob.monster.GiantEntity;
import net.minecraft.entity.living.mob.monster.MagmaCubeEntity;
import net.minecraft.entity.living.mob.monster.SilverfishEntity;
import net.minecraft.entity.living.mob.monster.SkeletonEntity;
import net.minecraft.entity.living.mob.monster.SlimeEntity;
import net.minecraft.entity.living.mob.monster.SpiderEntity;
import net.minecraft.entity.living.mob.monster.WitchEntity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.living.mob.passive.animal.CowEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.mob.passive.animal.MooshroomEntity;
import net.minecraft.entity.living.mob.passive.animal.PigEntity;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.entity.living.mob.water.SquidEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.EggEntity;
import net.minecraft.entity.projectile.EnderPearlEntity;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.entity.vehicle.SpawnerMinecartEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.item.Items;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class EntityRenderDispatcher {
    private Map renderers = new HashMap();
    public static EntityRenderDispatcher INSTANCE = new EntityRenderDispatcher();
    private TextRenderer textRenderer;
    public static double offsetX;
    public static double offsetY;
    public static double offsetZ;
    public TextureManager textureManager;
    public ItemInHandRenderer itemInHandRenderer;
    public World world;
    public LivingEntity camera;
    public Entity targetEntity;
    public float cameraYaw;
    public float cameraPitch;
    public GameOptions options;
    public double cameraX;
    public double cameraY;
    public double cameraZ;
    public static boolean renderHitboxes;

    private EntityRenderDispatcher() {
        this.renderers.put(CaveSpiderEntity.class, new CaveSpiderRenderer());
        this.renderers.put(SpiderEntity.class, new SpiderRenderer());
        this.renderers.put(PigEntity.class, new PigRenderer(new PigModel(), new PigModel(0.5F), 0.7F));
        this.renderers.put(SheepEntity.class, new SheepRenderer(new SheepModel(), new SheepFurModel(), 0.7F));
        this.renderers.put(CowEntity.class, new CowRenderer(new CowModel(), 0.7F));
        this.renderers.put(MooshroomEntity.class, new MooshroomRenderer(new CowModel(), 0.7F));
        this.renderers.put(WolfEntity.class, new WolfRenderer(new WolfModel(), new WolfModel(), 0.5F));
        this.renderers.put(ChickenEntity.class, new ChickenRenderer(new ChickenModel(), 0.3F));
        this.renderers.put(OcelotEntity.class, new OcelotRenderer(new OcelotModel(), 0.4F));
        this.renderers.put(SilverfishEntity.class, new SilverfishRenderer());
        this.renderers.put(CreeperEntity.class, new CreeperRenderer());
        this.renderers.put(EndermanEntity.class, new EndermanRenderer());
        this.renderers.put(SnowGolemEntity.class, new SnowGolemRenderer());
        this.renderers.put(SkeletonEntity.class, new SkeletonRenderer());
        this.renderers.put(WitchEntity.class, new WitchRenderer());
        this.renderers.put(BlazeEntity.class, new BlazeRenderer());
        this.renderers.put(ZombieEntity.class, new ZombieRenderer());
        this.renderers.put(SlimeEntity.class, new SlimeRenderer(new SlimeModel(16), new SlimeModel(0), 0.25F));
        this.renderers.put(MagmaCubeEntity.class, new MagmaCubeRenderer());
        this.renderers.put(PlayerEntity.class, new PlayerRenderer());
        this.renderers.put(GiantEntity.class, new GiantRenderer(new ZombieModel(), 0.5F, 6.0F));
        this.renderers.put(GhastEntity.class, new GhastRenderer());
        this.renderers.put(SquidEntity.class, new SquidRenderer(new SquidModel(), 0.7F));
        this.renderers.put(VillagerEntity.class, new VillagerRenderer());
        this.renderers.put(IronGolemEntity.class, new IronGolemRenderer());
        this.renderers.put(BatEntity.class, new BatRenderer());
        this.renderers.put(EnderDragonEntity.class, new EnderDragonRenderer());
        this.renderers.put(EnderCrystalEntity.class, new EnderCrystalRenderer());
        this.renderers.put(WitherEntity.class, new WitherRenderer());
        this.renderers.put(Entity.class, new DefaultRenderer());
        this.renderers.put(PaintingEntity.class, new PaintingRenderer().setStatic());
        this.renderers.put(ItemFrameEntity.class, new ItemFrameRenderer().setStatic());
        this.renderers.put(LeadKnotEntity.class, new LeadKnotRenderer());
        this.renderers.put(ArrowEntity.class, new ArrowRenderer());
        this.renderers.put(SnowballEntity.class, new ItemSpriteRenderer(Items.SNOWBALL));
        this.renderers.put(EnderPearlEntity.class, new ItemSpriteRenderer(Items.ENDER_PEARL));
        this.renderers.put(EnderEyeEntity.class, new ItemSpriteRenderer(Items.ENDER_EYE));
        this.renderers.put(EggEntity.class, new ItemSpriteRenderer(Items.EGG));
        this.renderers.put(PotionEntity.class, new ItemSpriteRenderer(Items.POTION, 16384));
        this.renderers.put(ExperienceBottleEntity.class, new ItemSpriteRenderer(Items.EXPERIENCE_BOTTLE));
        this.renderers.put(FireworksEntity.class, new ItemSpriteRenderer(Items.FIREWORKS));
        this.renderers.put(FireballEntity.class, new ProjectileRenderer(2.0F));
        this.renderers.put(SmallFireballEntity.class, new ProjectileRenderer(0.5F));
        this.renderers.put(WitherSkullEntity.class, new WitherSkullRenderer());
        this.renderers.put(ItemEntity.class, new ItemRenderer());
        this.renderers.put(ExperienceOrbEntity.class, new ExperienceOrbRenderer());
        this.renderers.put(PrimedTntEntity.class, new PrimedTntRenderer());
        this.renderers.put(FallingBlockEntity.class, new FallingBlockRenderer());
        this.renderers.put(TntMinecartEntity.class, new TntMinecartRenderer());
        this.renderers.put(SpawnerMinecartEntity.class, new SpawnerMinecartRenderer());
        this.renderers.put(MinecartEntity.class, new MinecartRenderer());
        this.renderers.put(BoatEntity.class, new BoatRenderer());
        this.renderers.put(FishingBobberEntity.class, new FishingBobberRenderer());
        this.renderers.put(HorseBaseEntity.class, new HorseRenderer(new HorseModel(), 0.75F));
        this.renderers.put(LightningBoltEntity.class, new LightningBoltRenderer());

        for (EntityRenderer var2 : this.renderers.values()) {
            var2.init(this);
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

    public void prepare(World var1, TextureManager var2, TextRenderer var3, LivingEntity var4, Entity var5, GameOptions var6, float var7) {
        this.world = var1;
        this.textureManager = var2;
        this.options = var6;
        this.camera = var4;
        this.targetEntity = var5;
        this.textRenderer = var3;
        if (var4.isSleeping()) {
            Block var8 = var1.getBlock(MathHelper.floor(var4.x), MathHelper.floor(var4.y), MathHelper.floor(var4.z));
            if (var8 == Blocks.BED) {
                int var9 = var1.getBlockMetadata(MathHelper.floor(var4.x), MathHelper.floor(var4.y), MathHelper.floor(var4.z));
                int var10 = var9 & 3;
                this.cameraYaw = var10 * 90 + 180;
                this.cameraPitch = 0.0F;
            }
        } else {
            this.cameraYaw = var4.lastYaw + (var4.yaw - var4.lastYaw) * var7;
            this.cameraPitch = var4.lastPitch + (var4.pitch - var4.lastPitch) * var7;
        }

        if (var6.perspective == 2) {
            this.cameraYaw += 180.0F;
        }

        this.cameraX = var4.prevX + (var4.x - var4.prevX) * var7;
        this.cameraY = var4.prevY + (var4.y - var4.prevY) * var7;
        this.cameraZ = var4.prevZ + (var4.z - var4.prevZ) * var7;
    }

    public boolean render(Entity var1, float var2) {
        return this.render(var1, var2, false);
    }

    public boolean render(Entity var1, float var2, boolean var3) {
        if (var1.ticks == 0) {
            var1.prevX = var1.x;
            var1.prevY = var1.y;
            var1.prevZ = var1.z;
        }

        double var4 = var1.prevX + (var1.x - var1.prevX) * var2;
        double var6 = var1.prevY + (var1.y - var1.prevY) * var2;
        double var8 = var1.prevZ + (var1.z - var1.prevZ) * var2;
        float var10 = var1.lastYaw + (var1.yaw - var1.lastYaw) * var2;
        int var11 = var1.getLightLevel(var2);
        if (var1.isOnFire()) {
            var11 = 15728880;
        }

        int var12 = var11 % 65536;
        int var13 = var11 / 65536;
        GLX.multiTexCoord2f(GLX.GL_TEXTURE1, var12 / 1.0F, var13 / 1.0F);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        return this.render(var1, var4 - offsetX, var6 - offsetY, var8 - offsetZ, var10, var2, var3);
    }

    public boolean render(Entity var1, double var2, double var4, double var6, float var8, float var9) {
        return this.render(var1, var2, var4, var6, var8, var9, false);
    }

    public boolean render(Entity var1, double var2, double var4, double var6, float var8, float var9, boolean var10) {
        EntityRenderer var11 = null;

        try {
            var11 = this.getRenderer(var1);
            if (var11 != null && this.textureManager != null) {
                if (renderHitboxes && !var1.isInvisible() && !var10) {
                    try {
                        this.renderHitbox(var1, var2, var4, var6, var8, var9);
                    } catch (Throwable var18) {
                        throw new CrashException(CrashReport.of(var18, "Rendering entity hitbox in world"));
                    }
                }

                if (!var11.isStatic() || var10) {
                    try {
                        var11.render(var1, var2, var4, var6, var8, var9);
                    } catch (Throwable var17) {
                        throw new CrashException(CrashReport.of(var17, "Rendering entity in world"));
                    }

                    try {
                        var11.postRender(var1, var2, var4, var6, var8, var9);
                    } catch (Throwable var16) {
                        throw new CrashException(CrashReport.of(var16, "Post-rendering entity in world"));
                    }
                }
            } else if (this.textureManager != null) {
                return false;
            }

            return true;
        } catch (Throwable var19) {
            CrashReport var13 = CrashReport.of(var19, "Rendering entity in world");
            CrashReportCategory var14 = var13.addCategory("Entity being rendered");
            var1.populateCrashReport(var14);
            CrashReportCategory var15 = var13.addCategory("Renderer details");
            var15.add("Assigned renderer", var11);
            var15.add("Location", CrashReportCategory.formatPosition(var2, var4, var6));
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
        GL11.glPushMatrix();
        Tesselator var10 = Tesselator.INSTANCE;
        var10.begin();
        var10.color(255, 255, 255, 32);
        double var11 = -var1.width / 2.0F;
        double var13 = -var1.width / 2.0F;
        double var15 = var1.width / 2.0F;
        double var17 = -var1.width / 2.0F;
        double var19 = -var1.width / 2.0F;
        double var21 = var1.width / 2.0F;
        double var23 = var1.width / 2.0F;
        double var25 = var1.width / 2.0F;
        double var27 = var1.height;
        var10.vertex(var2 + var11, var4 + var27, var6 + var13);
        var10.vertex(var2 + var11, var4, var6 + var13);
        var10.vertex(var2 + var15, var4, var6 + var17);
        var10.vertex(var2 + var15, var4 + var27, var6 + var17);
        var10.vertex(var2 + var23, var4 + var27, var6 + var25);
        var10.vertex(var2 + var23, var4, var6 + var25);
        var10.vertex(var2 + var19, var4, var6 + var21);
        var10.vertex(var2 + var19, var4 + var27, var6 + var21);
        var10.vertex(var2 + var15, var4 + var27, var6 + var17);
        var10.vertex(var2 + var15, var4, var6 + var17);
        var10.vertex(var2 + var23, var4, var6 + var25);
        var10.vertex(var2 + var23, var4 + var27, var6 + var25);
        var10.vertex(var2 + var19, var4 + var27, var6 + var21);
        var10.vertex(var2 + var19, var4, var6 + var21);
        var10.vertex(var2 + var11, var4, var6 + var13);
        var10.vertex(var2 + var11, var4 + var27, var6 + var13);
        var10.end();
        GL11.glPopMatrix();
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

    public void registerSprites(SpriteRegistry var1) {
        for (EntityRenderer var3 : this.renderers.values()) {
            var3.registerSprites(var1);
        }
    }
}

