package net.minecraft.client.render.entity;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.entity.AreaEffectCloudEntity;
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
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.SnowGolemEntity;
import net.minecraft.entity.living.mob.ambient.BatEntity;
import net.minecraft.entity.living.mob.monster.BlazeEntity;
import net.minecraft.entity.living.mob.monster.CaveSpiderEntity;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.entity.living.mob.monster.DrownedEntity;
import net.minecraft.entity.living.mob.monster.ElderGuardianEntity;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.entity.living.mob.monster.EndermiteEntity;
import net.minecraft.entity.living.mob.monster.GhastEntity;
import net.minecraft.entity.living.mob.monster.GiantEntity;
import net.minecraft.entity.living.mob.monster.GuardianEntity;
import net.minecraft.entity.living.mob.monster.HuskEntity;
import net.minecraft.entity.living.mob.monster.MagmaCubeEntity;
import net.minecraft.entity.living.mob.monster.PhantomEntity;
import net.minecraft.entity.living.mob.monster.ShulkerEntity;
import net.minecraft.entity.living.mob.monster.SilverfishEntity;
import net.minecraft.entity.living.mob.monster.SkeletonEntity;
import net.minecraft.entity.living.mob.monster.SlimeEntity;
import net.minecraft.entity.living.mob.monster.SpiderEntity;
import net.minecraft.entity.living.mob.monster.StrayEntity;
import net.minecraft.entity.living.mob.monster.WitchEntity;
import net.minecraft.entity.living.mob.monster.WitherSkeletonEntity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.mob.monster.ZombiePigmanEntity;
import net.minecraft.entity.living.mob.monster.ZombieVillagerEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.entity.living.mob.monster.illager.EvokerEntity;
import net.minecraft.entity.living.mob.monster.illager.EvokerFangsEntity;
import net.minecraft.entity.living.mob.monster.illager.IllusionerEntity;
import net.minecraft.entity.living.mob.monster.illager.VexEntity;
import net.minecraft.entity.living.mob.monster.illager.VindicatorEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.mob.passive.animal.ChickenEntity;
import net.minecraft.entity.living.mob.passive.animal.CowEntity;
import net.minecraft.entity.living.mob.passive.animal.DonkeyEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseEntity;
import net.minecraft.entity.living.mob.passive.animal.LlamaEntity;
import net.minecraft.entity.living.mob.passive.animal.MooshroomEntity;
import net.minecraft.entity.living.mob.passive.animal.MuleEntity;
import net.minecraft.entity.living.mob.passive.animal.PigEntity;
import net.minecraft.entity.living.mob.passive.animal.PolarBearEntity;
import net.minecraft.entity.living.mob.passive.animal.RabbitEntity;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.entity.living.mob.passive.animal.SkeletonHorseEntity;
import net.minecraft.entity.living.mob.passive.animal.TurtleEntity;
import net.minecraft.entity.living.mob.passive.animal.ZombieHorseEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.ParrotEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.entity.living.mob.water.CodEntity;
import net.minecraft.entity.living.mob.water.DolphinEntity;
import net.minecraft.entity.living.mob.water.PufferfishEntity;
import net.minecraft.entity.living.mob.water.SalmonEntity;
import net.minecraft.entity.living.mob.water.SquidEntity;
import net.minecraft.entity.living.mob.water.TropicalFishEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.DragonFireballEntity;
import net.minecraft.entity.projectile.EggEntity;
import net.minecraft.entity.projectile.EnderPearlEntity;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.entity.projectile.LlamaSpitEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.entity.projectile.ShulkerBulletEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.entity.projectile.SpectralArrowEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.entity.vehicle.SpawnerMinecartEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.item.Items;
import net.minecraft.unmapped.C_09852625;
import net.minecraft.unmapped.C_15958910;
import net.minecraft.unmapped.C_22685453;
import net.minecraft.unmapped.C_42161198;
import net.minecraft.unmapped.C_45492595;
import net.minecraft.unmapped.C_86013664;
import net.minecraft.unmapped.C_90948266;
import net.minecraft.unmapped.C_91679108;
import net.minecraft.unmapped.C_93955679;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class EntityRenderDispatcher {
    private final Map<Class<? extends Entity>, EntityRenderer<? extends Entity>> renderers = Maps.newHashMap();
    private final Map<String, PlayerRenderer> playerRenderers = Maps.newHashMap();
    private final PlayerRenderer defaultPlayerRenderer;
    private TextRenderer textRenderer;
    private double offsetX;
    private double offsetY;
    private double offsetZ;
    public TextureManager textureManager;
    public World world;
    public Entity camera;
    public Entity targetEntity;
    public float cameraYaw;
    public float cameraPitch;
    public GameOptions options;
    public double cameraX;
    public double cameraY;
    public double cameraZ;
    private boolean solidRender;
    private boolean renderShadow = true;
    private boolean renderHitboxes;

    public EntityRenderDispatcher(TextureManager textureManager, ItemRenderer itemRenderer) {
        this.textureManager = textureManager;
        this.renderers.put(CaveSpiderEntity.class, new CaveSpiderRenderer(this));
        this.renderers.put(SpiderEntity.class, new SpiderRenderer(this));
        this.renderers.put(PigEntity.class, new PigRenderer(this));
        this.renderers.put(SheepEntity.class, new SheepRenderer(this));
        this.renderers.put(CowEntity.class, new CowRenderer(this));
        this.renderers.put(MooshroomEntity.class, new MooshroomRenderer(this));
        this.renderers.put(WolfEntity.class, new WolfRenderer(this));
        this.renderers.put(ChickenEntity.class, new ChickenRenderer(this));
        this.renderers.put(C_45492595.class, new C_09852625(this));
        this.renderers.put(RabbitEntity.class, new RabbitRenderer(this));
        this.renderers.put(ParrotEntity.class, new ParrotRenderer(this));
        this.renderers.put(TurtleEntity.class, new TurtleRenderer(this));
        this.renderers.put(SilverfishEntity.class, new SilverfishRenderer(this));
        this.renderers.put(EndermiteEntity.class, new EndermiteRenderer(this));
        this.renderers.put(CreeperEntity.class, new CreeperRenderer(this));
        this.renderers.put(EndermanEntity.class, new EndermanRenderer(this));
        this.renderers.put(SnowGolemEntity.class, new SnowGolemRenderer(this));
        this.renderers.put(SkeletonEntity.class, new SkeletonRenderer(this));
        this.renderers.put(WitherSkeletonEntity.class, new WitherSkeletonRenderer(this));
        this.renderers.put(StrayEntity.class, new StrayRenderer(this));
        this.renderers.put(WitchEntity.class, new WitchRenderer(this));
        this.renderers.put(BlazeEntity.class, new BlazeRenderer(this));
        this.renderers.put(ZombiePigmanEntity.class, new ZombiePigmanRenderer(this));
        this.renderers.put(ZombieEntity.class, new ZombieRenderer(this));
        this.renderers.put(ZombieVillagerEntity.class, new ZombieVillagerRenderer(this));
        this.renderers.put(HuskEntity.class, new HuskRenderer(this));
        this.renderers.put(DrownedEntity.class, new DrownedRenderer(this));
        this.renderers.put(SlimeEntity.class, new SlimeRenderer(this));
        this.renderers.put(MagmaCubeEntity.class, new MagmaCubeRenderer(this));
        this.renderers.put(GiantEntity.class, new GiantRenderer(this, 6.0F));
        this.renderers.put(GhastEntity.class, new GhastRenderer(this));
        this.renderers.put(SquidEntity.class, new SquidRenderer(this));
        this.renderers.put(VillagerEntity.class, new VillagerRenderer(this));
        this.renderers.put(IronGolemEntity.class, new IronGolemRenderer(this));
        this.renderers.put(BatEntity.class, new BatRenderer(this));
        this.renderers.put(GuardianEntity.class, new GuardianRenderer(this));
        this.renderers.put(ElderGuardianEntity.class, new ElderGuardianRenderer(this));
        this.renderers.put(ShulkerEntity.class, new ShulkerRenderer(this));
        this.renderers.put(PolarBearEntity.class, new PolarBearRenderer(this));
        this.renderers.put(EvokerEntity.class, new EvokerRenderer(this));
        this.renderers.put(VindicatorEntity.class, new VindicatorRenderer(this));
        this.renderers.put(C_91679108.class, new C_86013664(this));
        this.renderers.put(C_22685453.class, new C_90948266(this));
        this.renderers.put(VexEntity.class, new VexRenderer(this));
        this.renderers.put(IllusionerEntity.class, new IllusionerRenderer(this));
        this.renderers.put(PhantomEntity.class, new PhantomRenderer(this));
        this.renderers.put(PufferfishEntity.class, new PufferfishRenderer(this));
        this.renderers.put(SalmonEntity.class, new SalmonRenderer(this));
        this.renderers.put(CodEntity.class, new CodRenderer(this));
        this.renderers.put(TropicalFishEntity.class, new TropicalFishRenderer(this));
        this.renderers.put(DolphinEntity.class, new DolphinRenderer(this));
        this.renderers.put(C_93955679.class, new C_42161198(this));
        this.renderers.put(OcelotEntity.class, new OcelotRenderer(this));
        this.renderers.put(EnderDragonEntity.class, new EnderDragonRenderer(this));
        this.renderers.put(EnderCrystalEntity.class, new EnderCrystalRenderer(this));
        this.renderers.put(WitherEntity.class, new WitherRenderer(this));
        this.renderers.put(Entity.class, new DefaultRenderer(this));
        this.renderers.put(PaintingEntity.class, new PaintingRenderer(this));
        this.renderers.put(ItemFrameEntity.class, new ItemFrameRenderer(this, itemRenderer));
        this.renderers.put(LeadKnotEntity.class, new LeadKnotRenderer(this));
        this.renderers.put(ArrowEntity.class, new ArrowRenderer(this));
        this.renderers.put(SpectralArrowEntity.class, new SpectralArrowRenderer(this));
        this.renderers.put(TridentEntity.class, new TridentRenderer(this));
        this.renderers.put(SnowballEntity.class, new ItemSpriteRenderer<>(this, Items.SNOWBALL, itemRenderer));
        this.renderers.put(EnderPearlEntity.class, new ItemSpriteRenderer<>(this, Items.ENDER_PEARL, itemRenderer));
        this.renderers.put(EnderEyeEntity.class, new ItemSpriteRenderer<>(this, Items.ENDER_EYE, itemRenderer));
        this.renderers.put(EggEntity.class, new ItemSpriteRenderer<>(this, Items.EGG, itemRenderer));
        this.renderers.put(PotionEntity.class, new PotionRenderer(this, itemRenderer));
        this.renderers.put(ExperienceBottleEntity.class, new ItemSpriteRenderer<>(this, Items.EXPERIENCE_BOTTLE, itemRenderer));
        this.renderers.put(FireworksEntity.class, new C_15958910(this, Items.FIREWORKS, itemRenderer));
        this.renderers.put(FireballEntity.class, new ProjectileRenderer(this, 2.0F));
        this.renderers.put(SmallFireballEntity.class, new ProjectileRenderer(this, 0.5F));
        this.renderers.put(DragonFireballEntity.class, new DragonFireBallRenderer(this));
        this.renderers.put(WitherSkullEntity.class, new WitherSkullRenderer(this));
        this.renderers.put(ShulkerBulletEntity.class, new ShulkerBulletRenderer(this));
        this.renderers.put(ItemEntity.class, new ItemEntityRenderer(this, itemRenderer));
        this.renderers.put(ExperienceOrbEntity.class, new ExperienceOrbRenderer(this));
        this.renderers.put(PrimedTntEntity.class, new PrimedTntRenderer(this));
        this.renderers.put(FallingBlockEntity.class, new FallingBlockRenderer(this));
        this.renderers.put(ArmorStandEntity.class, new ArmorStandRenderer(this));
        this.renderers.put(EvokerFangsEntity.class, new EvokerFangsRenderer(this));
        this.renderers.put(TntMinecartEntity.class, new TntMinecartRenderer(this));
        this.renderers.put(SpawnerMinecartEntity.class, new SpawnerMinecartRenderer(this));
        this.renderers.put(MinecartEntity.class, new MinecartRenderer(this));
        this.renderers.put(BoatEntity.class, new BoatRenderer(this));
        this.renderers.put(FishingBobberEntity.class, new FishingBobberRenderer(this));
        this.renderers.put(AreaEffectCloudEntity.class, new AreaEffectCloudRenderer(this));
        this.renderers.put(HorseEntity.class, new HorseRenderer(this));
        this.renderers.put(SkeletonHorseEntity.class, new UndeadHorseRenderer(this));
        this.renderers.put(ZombieHorseEntity.class, new UndeadHorseRenderer(this));
        this.renderers.put(MuleEntity.class, new HorseWithChestRenderer(this, 0.92F));
        this.renderers.put(DonkeyEntity.class, new HorseWithChestRenderer(this, 0.87F));
        this.renderers.put(LlamaEntity.class, new LlamaRenderer(this));
        this.renderers.put(LlamaSpitEntity.class, new LlamaSpitRenderer(this));
        this.renderers.put(LightningBoltEntity.class, new LightningBoltRenderer(this));
        this.defaultPlayerRenderer = new PlayerRenderer(this);
        this.playerRenderers.put("default", this.defaultPlayerRenderer);
        this.playerRenderers.put("slim", new PlayerRenderer(this, true));
    }

    public void setCameraPos(double d, double e, double f) {
        this.offsetX = d;
        this.offsetY = e;
        this.offsetZ = f;
    }

    public <T extends Entity> EntityRenderer<T> getRenderer(Class<? extends Entity> class_) {
        EntityRenderer<? extends Entity> entityRenderer = this.renderers.get(class_);
        if (entityRenderer == null && class_ != Entity.class) {
            entityRenderer = this.getRenderer((Class<? extends Entity>)class_.getSuperclass());
            this.renderers.put(class_, entityRenderer);
        }

        return (EntityRenderer<T>)entityRenderer;
    }

    @Nullable
    public <T extends Entity> EntityRenderer<T> getRenderer(Entity entity) {
        if (entity instanceof ClientPlayerEntity) {
            String string = ((ClientPlayerEntity)entity).getModelType();
            PlayerRenderer playerRenderer = this.playerRenderers.get(string);
            return playerRenderer != null ? playerRenderer : this.defaultPlayerRenderer;
        } else {
            return this.getRenderer((Class<? extends Entity>)entity.getClass());
        }
    }

    public void prepare(World world, TextRenderer textRenderer, Entity entity, Entity entity2, GameOptions gameOptions, float f) {
        this.world = world;
        this.options = gameOptions;
        this.camera = entity;
        this.targetEntity = entity2;
        this.textRenderer = textRenderer;
        if (entity instanceof LivingEntity && ((LivingEntity)entity).isSleeping()) {
            BlockState blockState = world.getBlockState(new BlockPos(entity));
            Block block = blockState.getBlock();
            if (block instanceof BedBlock) {
                int i = blockState.get(BedBlock.FACING).getIdHorizontal();
                this.cameraYaw = i * 90 + 180;
                this.cameraPitch = 0.0F;
            }
        } else {
            this.cameraYaw = MathHelper.m_59757993(f, entity.lastYaw, entity.yaw);
            this.cameraPitch = MathHelper.m_59757993(f, entity.lastPitch, entity.pitch);
        }

        if (gameOptions.perspective == 2) {
            this.cameraYaw += 180.0F;
        }

        this.cameraX = MathHelper.m_23874002(f, entity.prevX, entity.x);
        this.cameraY = MathHelper.m_23874002(f, entity.prevY, entity.y);
        this.cameraZ = MathHelper.m_23874002(f, entity.prevZ, entity.z);
    }

    public void setCameraYaw(float f) {
        this.cameraYaw = f;
    }

    public boolean shouldRenderShadow() {
        return this.renderShadow;
    }

    public void setRenderShadow(boolean bl) {
        this.renderShadow = bl;
    }

    public void setRenderHitboxes(boolean bl) {
        this.renderHitboxes = bl;
    }

    public boolean shouldRenderHitboxes() {
        return this.renderHitboxes;
    }

    public boolean shouldRenderSecondPass(Entity entity) {
        return this.getRenderer(entity).hasSecondPass();
    }

    public boolean shouldRender(Entity entity, Culler culler, double d, double e, double f) {
        EntityRenderer<Entity> entityRenderer = this.getRenderer(entity);
        return entityRenderer != null && entityRenderer.shouldRender(entity, culler, d, e, f);
    }

    public void render(Entity entity, float f, boolean bl) {
        if (entity.ticks == 0) {
            entity.prevX = entity.x;
            entity.prevY = entity.y;
            entity.prevZ = entity.z;
        }

        double d = MathHelper.m_23874002(f, entity.prevX, entity.x);
        double e = MathHelper.m_23874002(f, entity.prevY, entity.y);
        double g = MathHelper.m_23874002(f, entity.prevZ, entity.z);
        float h = MathHelper.m_59757993(f, entity.lastYaw, entity.yaw);
        int i = entity.getLightLevel();
        if (entity.isOnFire()) {
            i = 15728880;
        }

        int j = i % 65536;
        int k = i / 65536;
        GLX.multiTexCoord(GLX.GL_TEXTURE1, j, k);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.render(entity, d - this.offsetX, e - this.offsetY, g - this.offsetZ, h, f, bl);
    }

    public void render(Entity entity, double d, double e, double f, float g, float h, boolean bl) {
        EntityRenderer<Entity> entityRenderer = null;

        try {
            entityRenderer = this.getRenderer(entity);
            if (entityRenderer != null && this.textureManager != null) {
                try {
                    entityRenderer.setSolidRender(this.solidRender);
                    entityRenderer.render(entity, d, e, f, g, h);
                } catch (Throwable throwable) {
                    throw new CrashException(CrashReport.of(throwable, "Rendering entity in world"));
                }

                try {
                    if (!this.solidRender) {
                        entityRenderer.postRender(entity, d, e, f, g, h);
                    }
                } catch (Throwable throwable2) {
                    throw new CrashException(CrashReport.of(throwable2, "Post-rendering entity in world"));
                }

                if (this.renderHitboxes && !entity.isInvisible() && !bl && !Minecraft.getInstance().hasReducedDebugInfo()) {
                    try {
                        this.renderHitbox(entity, d, e, f, g, h);
                    } catch (Throwable throwable3) {
                        throw new CrashException(CrashReport.of(throwable3, "Rendering entity hitbox in world"));
                    }
                }
            }
        } catch (Throwable throwable4) {
            CrashReport crashReport = CrashReport.of(throwable4, "Rendering entity in world");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Entity being rendered");
            entity.populateCrashReport(crashReportCategory);
            CrashReportCategory crashReportCategory2 = crashReport.addCategory("Renderer details");
            crashReportCategory2.add("Assigned renderer", entityRenderer);
            crashReportCategory2.add("Location", CrashReportCategory.formatPosition(d, e, f));
            crashReportCategory2.add("Rotation", g);
            crashReportCategory2.add("Delta", h);
            throw new CrashException(crashReport);
        }
    }

    public void renderSecondPass(Entity entity, float f) {
        if (entity.ticks == 0) {
            entity.prevX = entity.x;
            entity.prevY = entity.y;
            entity.prevZ = entity.z;
        }

        double d = MathHelper.m_23874002(f, entity.prevX, entity.x);
        double e = MathHelper.m_23874002(f, entity.prevY, entity.y);
        double g = MathHelper.m_23874002(f, entity.prevZ, entity.z);
        float h = MathHelper.m_59757993(f, entity.lastYaw, entity.yaw);
        int i = entity.getLightLevel();
        if (entity.isOnFire()) {
            i = 15728880;
        }

        int j = i % 65536;
        int k = i / 65536;
        GLX.multiTexCoord(GLX.GL_TEXTURE1, j, k);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        EntityRenderer<Entity> entityRenderer = this.getRenderer(entity);
        if (entityRenderer != null && this.textureManager != null) {
            entityRenderer.renderSecondPass(entity, d - this.offsetX, e - this.offsetY, g - this.offsetZ, h, f);
        }
    }

    private void renderHitbox(Entity entity, double d, double e, double f, float g, float h) {
        GlStateManager.depthMask(false);
        GlStateManager.disableBoundTexture();
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.disableBlend();
        float i = entity.width / 2.0F;
        Box box = entity.getShape();
        WorldRenderer.renderOutlineShape(
            box.minX - entity.x + d,
            box.minY - entity.y + e,
            box.minZ - entity.z + f,
            box.maxX - entity.x + d,
            box.maxY - entity.y + e,
            box.maxZ - entity.z + f,
            1.0F,
            1.0F,
            1.0F,
            1.0F
        );
        Entity[] entitys = entity.getParts();
        if (entitys != null) {
            for (Entity entity2 : entitys) {
                double j = (entity2.x - entity2.lastX) * h;
                double k = (entity2.y - entity2.lastY) * h;
                double l = (entity2.z - entity2.lastZ) * h;
                Box box2 = entity2.getShape();
                WorldRenderer.renderOutlineShape(
                    box2.minX - this.offsetX + j,
                    box2.minY - this.offsetY + k,
                    box2.minZ - this.offsetZ + l,
                    box2.maxX - this.offsetX + j,
                    box2.maxY - this.offsetY + k,
                    box2.maxZ - this.offsetZ + l,
                    0.25F,
                    1.0F,
                    0.0F,
                    1.0F
                );
            }
        }

        if (entity instanceof LivingEntity) {
            float m = 0.01F;
            WorldRenderer.renderOutlineShape(
                d - i, e + entity.getEyeHeight() - 0.01F, f - i, d + i, e + entity.getEyeHeight() + 0.01F, f + i, 1.0F, 0.0F, 0.0F, 1.0F
            );
        }

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        Vec3d vec3d = entity.getRotationVec(h);
        bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);
        bufferBuilder.vertex(d, e + entity.getEyeHeight(), f).color(0, 0, 255, 255).nextVertex();
        bufferBuilder.vertex(d + vec3d.x * 2.0, e + entity.getEyeHeight() + vec3d.y * 2.0, f + vec3d.z * 2.0).color(0, 0, 255, 255).nextVertex();
        tessellator.end();
        GlStateManager.enableBoundTexture();
        GlStateManager.enableLighting();
        GlStateManager.enableCull();
        GlStateManager.disableBlend();
        GlStateManager.depthMask(true);
    }

    public void setWorld(@Nullable World world) {
        this.world = world;
        if (world == null) {
            this.camera = null;
        }
    }

    public double squaredDistanceToCamera(double d, double e, double f) {
        double g = d - this.cameraX;
        double h = e - this.cameraY;
        double i = f - this.cameraZ;
        return g * g + h * h + i * i;
    }

    public TextRenderer getTextRenderer() {
        return this.textRenderer;
    }

    public void setSolidRender(boolean bl) {
        this.solidRender = bl;
    }
}

