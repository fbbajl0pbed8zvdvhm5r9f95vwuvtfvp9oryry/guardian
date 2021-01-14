package net.minecraft.client.renderer.entity;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix4f;
import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

@Environment(EnvType.CLIENT)
public class EntityRenderDispatcher {
    private static final RenderType SHADOW_RENDER_TYPE = RenderType.entityShadow(new ResourceLocation("textures/misc/shadow.png"));
    private final Map<EntityType<?>, EntityRenderer<?>> renderers = Maps.newHashMap();
    /**
     * lists the various player skin types with their associated Renderer class instances.
     */
    private final Map<String, PlayerRenderer> playerRenderers = Maps.newHashMap();
    private final PlayerRenderer defaultPlayerRenderer;
    private final Font font;
    public final TextureManager textureManager;
    private Level level;
    public Camera camera;
    private Quaternion cameraOrientation;
    public Entity crosshairPickEntity;
    public final Options options;
    private boolean shouldRenderShadow = true;
    private boolean renderHitBoxes;

    public <E extends Entity> int getPackedLightCoords(E entity, float partialTicks) {
        return this.getRenderer(entity).getPackedLightCoords(entity, partialTicks);
    }

    private <T extends Entity> void register(EntityType<T> entityType, EntityRenderer<? super T> entityRenderer) {
        this.renderers.put(entityType, entityRenderer);
    }

    private void registerRenderers(ItemRenderer itemRenderer, ReloadableResourceManager reloadableResourceManager) {
        this.register(EntityType.AREA_EFFECT_CLOUD, new AreaEffectCloudRenderer(this));
        this.register(EntityType.ARMOR_STAND, new ArmorStandRenderer(this));
        this.register(EntityType.ARROW, new TippableArrowRenderer(this));
        this.register(EntityType.BAT, new BatRenderer(this));
        this.register(EntityType.BEE, new BeeRenderer(this));
        this.register(EntityType.BLAZE, new BlazeRenderer(this));
        this.register(EntityType.BOAT, new BoatRenderer(this));
        this.register(EntityType.CAT, new CatRenderer(this));
        this.register(EntityType.CAVE_SPIDER, new CaveSpiderRenderer(this));
        this.register(EntityType.CHEST_MINECART, new MinecartRenderer<>(this));
        this.register(EntityType.CHICKEN, new ChickenRenderer(this));
        this.register(EntityType.COD, new CodRenderer(this));
        this.register(EntityType.COMMAND_BLOCK_MINECART, new MinecartRenderer<>(this));
        this.register(EntityType.COW, new CowRenderer(this));
        this.register(EntityType.CREEPER, new CreeperRenderer(this));
        this.register(EntityType.DOLPHIN, new DolphinRenderer(this));
        this.register(EntityType.DONKEY, new ChestedHorseRenderer<>(this, 0.87F));
        this.register(EntityType.DRAGON_FIREBALL, new DragonFireballRenderer(this));
        this.register(EntityType.DROWNED, new DrownedRenderer(this));
        this.register(EntityType.EGG, new ThrownItemRenderer<>(this, itemRenderer));
        this.register(EntityType.ELDER_GUARDIAN, new ElderGuardianRenderer(this));
        this.register(EntityType.END_CRYSTAL, new EndCrystalRenderer(this));
        this.register(EntityType.ENDER_DRAGON, new EnderDragonRenderer(this));
        this.register(EntityType.ENDERMAN, new EndermanRenderer(this));
        this.register(EntityType.ENDERMITE, new EndermiteRenderer(this));
        this.register(EntityType.ENDER_PEARL, new ThrownItemRenderer<>(this, itemRenderer));
        this.register(EntityType.EVOKER_FANGS, new EvokerFangsRenderer(this));
        this.register(EntityType.EVOKER, new EvokerRenderer<>(this));
        this.register(EntityType.EXPERIENCE_BOTTLE, new ThrownItemRenderer<>(this, itemRenderer));
        this.register(EntityType.EXPERIENCE_ORB, new ExperienceOrbRenderer(this));
        this.register(EntityType.EYE_OF_ENDER, new ThrownItemRenderer<>(this, itemRenderer, 1.0F, true));
        this.register(EntityType.FALLING_BLOCK, new FallingBlockRenderer(this));
        this.register(EntityType.FIREBALL, new ThrownItemRenderer<>(this, itemRenderer, 3.0F, true));
        this.register(EntityType.FIREWORK_ROCKET, new FireworkEntityRenderer(this, itemRenderer));
        this.register(EntityType.FISHING_BOBBER, new FishingHookRenderer(this));
        this.register(EntityType.FOX, new FoxRenderer(this));
        this.register(EntityType.FURNACE_MINECART, new MinecartRenderer<>(this));
        this.register(EntityType.GHAST, new GhastRenderer(this));
        this.register(EntityType.GIANT, new GiantMobRenderer(this, 6.0F));
        this.register(EntityType.GUARDIAN, new GuardianRenderer(this));
        this.register(EntityType.HOGLIN, new HoglinRenderer(this));
        this.register(EntityType.HOPPER_MINECART, new MinecartRenderer<>(this));
        this.register(EntityType.HORSE, new HorseRenderer(this));
        this.register(EntityType.HUSK, new HuskRenderer(this));
        this.register(EntityType.ILLUSIONER, new IllusionerRenderer(this));
        this.register(EntityType.IRON_GOLEM, new IronGolemRenderer(this));
        this.register(EntityType.ITEM, new ItemEntityRenderer(this, itemRenderer));
        this.register(EntityType.ITEM_FRAME, new ItemFrameRenderer(this, itemRenderer));
        this.register(EntityType.LEASH_KNOT, new LeashKnotRenderer(this));
        this.register(EntityType.LIGHTNING_BOLT, new LightningBoltRenderer(this));
        this.register(EntityType.LLAMA, new LlamaRenderer(this));
        this.register(EntityType.LLAMA_SPIT, new LlamaSpitRenderer(this));
        this.register(EntityType.MAGMA_CUBE, new MagmaCubeRenderer(this));
        this.register(EntityType.MINECART, new MinecartRenderer<>(this));
        this.register(EntityType.MOOSHROOM, new MushroomCowRenderer(this));
        this.register(EntityType.MULE, new ChestedHorseRenderer<>(this, 0.92F));
        this.register(EntityType.OCELOT, new OcelotRenderer(this));
        this.register(EntityType.PAINTING, new PaintingRenderer(this));
        this.register(EntityType.PANDA, new PandaRenderer(this));
        this.register(EntityType.PARROT, new ParrotRenderer(this));
        this.register(EntityType.PHANTOM, new PhantomRenderer(this));
        this.register(EntityType.PIG, new PigRenderer(this));
        this.register(EntityType.PIGLIN, new PiglinRenderer(this, false));
        this.register(EntityType.PIGLIN_BRUTE, new PiglinRenderer(this, false));
        this.register(EntityType.PILLAGER, new PillagerRenderer(this));
        this.register(EntityType.POLAR_BEAR, new PolarBearRenderer(this));
        this.register(EntityType.POTION, new ThrownItemRenderer<>(this, itemRenderer));
        this.register(EntityType.PUFFERFISH, new PufferfishRenderer(this));
        this.register(EntityType.RABBIT, new RabbitRenderer(this));
        this.register(EntityType.RAVAGER, new RavagerRenderer(this));
        this.register(EntityType.SALMON, new SalmonRenderer(this));
        this.register(EntityType.SHEEP, new SheepRenderer(this));
        this.register(EntityType.SHULKER_BULLET, new ShulkerBulletRenderer(this));
        this.register(EntityType.SHULKER, new ShulkerRenderer(this));
        this.register(EntityType.SILVERFISH, new SilverfishRenderer(this));
        this.register(EntityType.SKELETON_HORSE, new UndeadHorseRenderer(this));
        this.register(EntityType.SKELETON, new SkeletonRenderer(this));
        this.register(EntityType.SLIME, new SlimeRenderer(this));
        this.register(EntityType.SMALL_FIREBALL, new ThrownItemRenderer<>(this, itemRenderer, 0.75F, true));
        this.register(EntityType.SNOWBALL, new ThrownItemRenderer<>(this, itemRenderer));
        this.register(EntityType.SNOW_GOLEM, new SnowGolemRenderer(this));
        this.register(EntityType.SPAWNER_MINECART, new MinecartRenderer<>(this));
        this.register(EntityType.SPECTRAL_ARROW, new SpectralArrowRenderer(this));
        this.register(EntityType.SPIDER, new SpiderRenderer<>(this));
        this.register(EntityType.SQUID, new SquidRenderer(this));
        this.register(EntityType.STRAY, new StrayRenderer(this));
        this.register(EntityType.TNT_MINECART, new TntMinecartRenderer(this));
        this.register(EntityType.TNT, new TntRenderer(this));
        this.register(EntityType.TRADER_LLAMA, new LlamaRenderer(this));
        this.register(EntityType.TRIDENT, new ThrownTridentRenderer(this));
        this.register(EntityType.TROPICAL_FISH, new TropicalFishRenderer(this));
        this.register(EntityType.TURTLE, new TurtleRenderer(this));
        this.register(EntityType.VEX, new VexRenderer(this));
        this.register(EntityType.VILLAGER, new VillagerRenderer(this, reloadableResourceManager));
        this.register(EntityType.VINDICATOR, new VindicatorRenderer(this));
        this.register(EntityType.WANDERING_TRADER, new WanderingTraderRenderer(this));
        this.register(EntityType.WITCH, new WitchRenderer(this));
        this.register(EntityType.WITHER, new WitherBossRenderer(this));
        this.register(EntityType.WITHER_SKELETON, new WitherSkeletonRenderer(this));
        this.register(EntityType.WITHER_SKULL, new WitherSkullRenderer(this));
        this.register(EntityType.WOLF, new WolfRenderer(this));
        this.register(EntityType.ZOGLIN, new ZoglinRenderer(this));
        this.register(EntityType.ZOMBIE_HORSE, new UndeadHorseRenderer(this));
        this.register(EntityType.ZOMBIE, new ZombieRenderer(this));
        this.register(EntityType.ZOMBIFIED_PIGLIN, new PiglinRenderer(this, true));
        this.register(EntityType.ZOMBIE_VILLAGER, new ZombieVillagerRenderer(this, reloadableResourceManager));
        this.register(EntityType.STRIDER, new StriderRenderer(this));
    }

    public EntityRenderDispatcher(
        TextureManager textureManager, ItemRenderer itemRenderer, ReloadableResourceManager reloadableResourceManager, Font font, Options options
    ) {
        this.textureManager = textureManager;
        this.font = font;
        this.options = options;
        this.registerRenderers(itemRenderer, reloadableResourceManager);
        this.defaultPlayerRenderer = new PlayerRenderer(this);
        this.playerRenderers.put("default", this.defaultPlayerRenderer);
        this.playerRenderers.put("slim", new PlayerRenderer(this, true));

        for (EntityType<?> entityType : Registry.ENTITY_TYPE) {
            if (entityType != EntityType.PLAYER && !this.renderers.containsKey(entityType)) {
                throw new IllegalStateException("No renderer registered for " + Registry.ENTITY_TYPE.getKey(entityType));
            }
        }
    }

    public <T extends Entity> EntityRenderer<? super T> getRenderer(T entity) {
        if (entity instanceof AbstractClientPlayer) {
            String string = ((AbstractClientPlayer)entity).getModelName();
            PlayerRenderer playerRenderer = this.playerRenderers.get(string);
            return playerRenderer != null ? playerRenderer : this.defaultPlayerRenderer;
        } else {
            return (EntityRenderer<? super T>)this.renderers.get(entity.getType());
        }
    }

    public void prepare(Level level, Camera activeRenderInfo, Entity entity) {
        this.level = level;
        this.camera = activeRenderInfo;
        this.cameraOrientation = activeRenderInfo.rotation();
        this.crosshairPickEntity = entity;
    }

    public void overrideCameraOrientation(Quaternion quaternion) {
        this.cameraOrientation = quaternion;
    }

    public void setRenderShadow(boolean renderShadow) {
        this.shouldRenderShadow = renderShadow;
    }

    public void setRenderHitBoxes(boolean debugBoundingBox) {
        this.renderHitBoxes = debugBoundingBox;
    }

    public boolean shouldRenderHitBoxes() {
        return this.renderHitBoxes;
    }

    public <E extends Entity> boolean shouldRender(E entity, Frustum frustum, double camX, double camY, double camZ) {
        EntityRenderer<? super E> entityRenderer = this.getRenderer(entity);
        return entityRenderer.shouldRender(entity, frustum, camX, camY, camZ);
    }

    public <E extends Entity> void render(
        E entity, double x, double y, double z, float rotationYaw, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int packedLight
    ) {
        EntityRenderer<? super E> entityRenderer = this.getRenderer(entity);

        try {
            Vec3 vec3 = entityRenderer.getRenderOffset(entity, partialTicks);
            double d = x + vec3.x();
            double e = y + vec3.y();
            double f = z + vec3.z();
            matrixStack.pushPose();
            matrixStack.translate(d, e, f);
            entityRenderer.render(entity, rotationYaw, partialTicks, matrixStack, buffer, packedLight);
            if (entity.displayFireAnimation()) {
                this.renderFlame(matrixStack, buffer, entity);
            }

            matrixStack.translate(-vec3.x(), -vec3.y(), -vec3.z());
            if (this.options.entityShadows && this.shouldRenderShadow && entityRenderer.shadowRadius > 0.0F && !entity.isInvisible()) {
                double g = this.distanceToSqr(entity.getX(), entity.getY(), entity.getZ());
                float h = (float)((1.0 - g / 256.0) * entityRenderer.shadowStrength);
                if (h > 0.0F) {
                    renderShadow(matrixStack, buffer, entity, h, partialTicks, this.level, entityRenderer.shadowRadius);
                }
            }

            if (this.renderHitBoxes && !entity.isInvisible() && !Minecraft.getInstance().showOnlyReducedInfo()) {
                this.renderHitbox(matrixStack, buffer.getBuffer(RenderType.lines()), entity, partialTicks);
            }

            matrixStack.popPose();
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable(throwable, "Rendering entity in world");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Entity being rendered");
            entity.fillCrashReportCategory(crashReportCategory);
            CrashReportCategory crashReportCategory2 = crashReport.addCategory("Renderer details");
            crashReportCategory2.setDetail("Assigned renderer", entityRenderer);
            crashReportCategory2.setDetail("Location", CrashReportCategory.formatLocation(x, y, z));
            crashReportCategory2.setDetail("Rotation", rotationYaw);
            crashReportCategory2.setDetail("Delta", partialTicks);
            throw new ReportedException(crashReport);
        }
    }

    private void renderHitbox(PoseStack matrixStack, VertexConsumer buffer, Entity entity, float partialTicks) {
        float f = entity.getBbWidth() / 2.0F;
        this.renderBox(matrixStack, buffer, entity, 1.0F, 1.0F, 1.0F);
        if (entity instanceof EnderDragon) {
            double d = -Mth.lerp(partialTicks, entity.xOld, entity.getX());
            double e = -Mth.lerp(partialTicks, entity.yOld, entity.getY());
            double g = -Mth.lerp(partialTicks, entity.zOld, entity.getZ());

            for (EnderDragonPart enderDragonPart : ((EnderDragon)entity).getSubEntities()) {
                matrixStack.pushPose();
                double h = d + Mth.lerp(partialTicks, enderDragonPart.xOld, enderDragonPart.getX());
                double i = e + Mth.lerp(partialTicks, enderDragonPart.yOld, enderDragonPart.getY());
                double j = g + Mth.lerp(partialTicks, enderDragonPart.zOld, enderDragonPart.getZ());
                matrixStack.translate(h, i, j);
                this.renderBox(matrixStack, buffer, enderDragonPart, 0.25F, 1.0F, 0.0F);
                matrixStack.popPose();
            }
        }

        if (entity instanceof LivingEntity) {
            float k = 0.01F;
            LevelRenderer.renderLineBox(matrixStack, buffer, -f, entity.getEyeHeight() - 0.01F, -f, f, entity.getEyeHeight() + 0.01F, f, 1.0F, 0.0F, 0.0F, 1.0F);
        }

        Vec3 vec3 = entity.getViewVector(partialTicks);
        Matrix4f matrix4f = matrixStack.last().pose();
        buffer.vertex(matrix4f, 0.0F, entity.getEyeHeight(), 0.0F).color(0, 0, 255, 255).endVertex();
        buffer.vertex(matrix4f, (float)(vec3.x * 2.0), (float)(entity.getEyeHeight() + vec3.y * 2.0), (float)(vec3.z * 2.0)).color(0, 0, 255, 255).endVertex();
    }

    private void renderBox(PoseStack poseStack, VertexConsumer vertexConsumer, Entity entity, float f, float g, float h) {
        AABB aABB = entity.getBoundingBox().move(-entity.getX(), -entity.getY(), -entity.getZ());
        LevelRenderer.renderLineBox(poseStack, vertexConsumer, aABB, f, g, h, 1.0F);
    }

    private void renderFlame(PoseStack matrixStack, MultiBufferSource buffer, Entity entity) {
        TextureAtlasSprite textureAtlasSprite = ModelBakery.FIRE_0.sprite();
        TextureAtlasSprite textureAtlasSprite2 = ModelBakery.FIRE_1.sprite();
        matrixStack.pushPose();
        float f = entity.getBbWidth() * 1.4F;
        matrixStack.scale(f, f, f);
        float g = 0.5F;
        float h = 0.0F;
        float i = entity.getBbHeight() / f;
        float j = 0.0F;
        matrixStack.mulPose(Vector3f.YP.rotationDegrees(-this.camera.getYRot()));
        matrixStack.translate(0.0, 0.0, -0.3F + (int)i * 0.02F);
        float k = 0.0F;
        int l = 0;
        VertexConsumer vertexConsumer = buffer.getBuffer(Sheets.cutoutBlockSheet());
        PoseStack.Pose pose = matrixStack.last();

        while (i > 0.0F) {
            TextureAtlasSprite textureAtlasSprite3 = l % 2 == 0 ? textureAtlasSprite : textureAtlasSprite2;
            float m = textureAtlasSprite3.getU0();
            float n = textureAtlasSprite3.getV0();
            float o = textureAtlasSprite3.getU1();
            float p = textureAtlasSprite3.getV1();
            if (l / 2 % 2 == 0) {
                float q = o;
                o = m;
                m = q;
            }

            fireVertex(pose, vertexConsumer, g - 0.0F, 0.0F - j, k, o, p);
            fireVertex(pose, vertexConsumer, -g - 0.0F, 0.0F - j, k, m, p);
            fireVertex(pose, vertexConsumer, -g - 0.0F, 1.4F - j, k, m, n);
            fireVertex(pose, vertexConsumer, g - 0.0F, 1.4F - j, k, o, n);
            i -= 0.45F;
            j -= 0.45F;
            g *= 0.9F;
            k += 0.03F;
            l++;
        }

        matrixStack.popPose();
    }

    private static void fireVertex(PoseStack.Pose matrixEntry, VertexConsumer buffer, float x, float y, float z, float texU, float texV) {
        buffer.vertex(matrixEntry.pose(), x, y, z)
            .color(255, 255, 255, 255)
            .uv(texU, texV)
            .overlayCoords(0, 10)
            .uv2(240)
            .normal(matrixEntry.normal(), 0.0F, 1.0F, 0.0F)
            .endVertex();
    }

    private static void renderShadow(
        PoseStack matrixStack, MultiBufferSource buffer, Entity entity, float weight, float partialTicks, LevelReader level, float size
    ) {
        float f = size;
        if (entity instanceof Mob) {
            Mob mob = (Mob)entity;
            if (mob.isBaby()) {
                f *= 0.5F;
            }
        }

        double d = Mth.lerp(partialTicks, entity.xOld, entity.getX());
        double e = Mth.lerp(partialTicks, entity.yOld, entity.getY());
        double g = Mth.lerp(partialTicks, entity.zOld, entity.getZ());
        int i = Mth.floor(d - f);
        int j = Mth.floor(d + f);
        int k = Mth.floor(e - f);
        int l = Mth.floor(e);
        int m = Mth.floor(g - f);
        int n = Mth.floor(g + f);
        PoseStack.Pose pose = matrixStack.last();
        VertexConsumer vertexConsumer = buffer.getBuffer(SHADOW_RENDER_TYPE);

        for (BlockPos blockPos : BlockPos.betweenClosed(new BlockPos(i, k, m), new BlockPos(j, l, n))) {
            renderBlockShadow(pose, vertexConsumer, level, blockPos, d, e, g, f, weight);
        }
    }

    private static void renderBlockShadow(
        PoseStack.Pose matrixEntry, VertexConsumer buffer, LevelReader level, BlockPos blockPos, double x, double y, double z, float size, float weight
    ) {
        BlockPos blockPos2 = blockPos.below();
        BlockState blockState = level.getBlockState(blockPos2);
        if (blockState.getRenderShape() != RenderShape.INVISIBLE && level.getMaxLocalRawBrightness(blockPos) > 3) {
            if (blockState.isCollisionShapeFullBlock(level, blockPos2)) {
                VoxelShape voxelShape = blockState.getShape(level, blockPos.below());
                if (!voxelShape.isEmpty()) {
                    float f = (float)((weight - (y - blockPos.getY()) / 2.0) * 0.5 * level.getBrightness(blockPos));
                    if (f >= 0.0F) {
                        if (f > 1.0F) {
                            f = 1.0F;
                        }

                        AABB aABB = voxelShape.bounds();
                        double d = blockPos.getX() + aABB.minX;
                        double e = blockPos.getX() + aABB.maxX;
                        double g = blockPos.getY() + aABB.minY;
                        double h = blockPos.getZ() + aABB.minZ;
                        double i = blockPos.getZ() + aABB.maxZ;
                        float j = (float)(d - x);
                        float k = (float)(e - x);
                        float l = (float)(g - y);
                        float m = (float)(h - z);
                        float n = (float)(i - z);
                        float o = -j / 2.0F / size + 0.5F;
                        float p = -k / 2.0F / size + 0.5F;
                        float q = -m / 2.0F / size + 0.5F;
                        float r = -n / 2.0F / size + 0.5F;
                        shadowVertex(matrixEntry, buffer, f, j, l, m, o, q);
                        shadowVertex(matrixEntry, buffer, f, j, l, n, o, r);
                        shadowVertex(matrixEntry, buffer, f, k, l, n, p, r);
                        shadowVertex(matrixEntry, buffer, f, k, l, m, p, q);
                    }
                }
            }
        }
    }

    private static void shadowVertex(PoseStack.Pose matrixEntry, VertexConsumer buffer, float alpha, float x, float y, float z, float texU, float texV) {
        buffer.vertex(matrixEntry.pose(), x, y, z)
            .color(1.0F, 1.0F, 1.0F, alpha)
            .uv(texU, texV)
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(15728880)
            .normal(matrixEntry.normal(), 0.0F, 1.0F, 0.0F)
            .endVertex();
    }

    /**
     * World sets this RenderManager's worldObj to the world provided
     */
    public void setLevel(@Nullable Level level) {
        this.level = level;
        if (level == null) {
            this.camera = null;
        }
    }

    public double distanceToSqr(Entity entity) {
        return this.camera.getPosition().distanceToSqr(entity.position());
    }

    public double distanceToSqr(double x, double y, double z) {
        return this.camera.getPosition().distanceToSqr(x, y, z);
    }

    public Quaternion cameraOrientation() {
        return this.cameraOrientation;
    }

    public Font getFont() {
        return this.font;
    }
}

