package net.minecraft.client.renderer.entity;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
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
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class EntityRenderDispatcher implements ResourceManagerReloadListener {
    private static final RenderType SHADOW_RENDER_TYPE = RenderType.entityShadow(new ResourceLocation("textures/misc/shadow.png"));
    private static final float MAX_SHADOW_RADIUS = 32.0F;
    private static final float SHADOW_POWER_FALLOFF_Y = 0.5F;
    private Map<EntityType<?>, EntityRenderer<?>> renderers = ImmutableMap.of();
    /**
     * lists the various player skin types with their associated Renderer class instances.
     */
    private Map<PlayerSkin.Model, EntityRenderer<? extends Player>> playerRenderers = Map.of();
    public final TextureManager textureManager;
    private Level level;
    public Camera camera;
    private Quaternionf cameraOrientation;
    public Entity crosshairPickEntity;
    private final ItemRenderer itemRenderer;
    private final BlockRenderDispatcher blockRenderDispatcher;
    private final ItemInHandRenderer itemInHandRenderer;
    private final Font font;
    public final Options options;
    private final EntityModelSet entityModels;
    private boolean shouldRenderShadow = true;
    private boolean renderHitBoxes;

    public <E extends Entity> int getPackedLightCoords(E entity, float partialTicks) {
        return this.getRenderer(entity).getPackedLightCoords(entity, partialTicks);
    }

    public EntityRenderDispatcher(
        Minecraft minecraft,
        TextureManager textureManager,
        ItemRenderer itemRenderer,
        BlockRenderDispatcher blockRenderDispatcher,
        Font font,
        Options options,
        EntityModelSet entityModels
    ) {
        this.textureManager = textureManager;
        this.itemRenderer = itemRenderer;
        this.itemInHandRenderer = new ItemInHandRenderer(minecraft, this, itemRenderer);
        this.blockRenderDispatcher = blockRenderDispatcher;
        this.font = font;
        this.options = options;
        this.entityModels = entityModels;
    }

    public <T extends Entity> EntityRenderer<? super T> getRenderer(T entity) {
        if (entity instanceof AbstractClientPlayer abstractClientPlayer) {
            PlayerSkin.Model model = abstractClientPlayer.getSkin().model();
            EntityRenderer<? extends Player> entityRenderer = this.playerRenderers.get(model);
            return (EntityRenderer<? super T>)(entityRenderer != null ? entityRenderer : this.playerRenderers.get(PlayerSkin.Model.WIDE));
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

    public void overrideCameraOrientation(Quaternionf cameraOrientation) {
        this.cameraOrientation = cameraOrientation;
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
        E entity, double x, double y, double z, float rotationYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight
    ) {
        EntityRenderer<? super E> entityRenderer = this.getRenderer(entity);

        try {
            Vec3 vec3 = entityRenderer.getRenderOffset(entity, partialTicks);
            double d = x + vec3.x();
            double e = y + vec3.y();
            double f = z + vec3.z();
            poseStack.pushPose();
            poseStack.translate(d, e, f);
            entityRenderer.render(entity, rotationYaw, partialTicks, poseStack, buffer, packedLight);
            if (entity.displayFireAnimation()) {
                this.renderFlame(poseStack, buffer, entity, Mth.rotationAroundAxis(Mth.Y_AXIS, this.cameraOrientation, new Quaternionf()));
            }

            poseStack.translate(-vec3.x(), -vec3.y(), -vec3.z());
            if (this.options.entityShadows().get() && this.shouldRenderShadow && entityRenderer.shadowRadius > 0.0F && !entity.isInvisible()) {
                double g = this.distanceToSqr(entity.getX(), entity.getY(), entity.getZ());
                float h = (float)((1.0 - g / 256.0) * entityRenderer.shadowStrength);
                if (h > 0.0F) {
                    renderShadow(poseStack, buffer, entity, h, partialTicks, this.level, Math.min(entityRenderer.shadowRadius, 32.0F));
                }
            }

            if (this.renderHitBoxes && !entity.isInvisible() && !Minecraft.getInstance().showOnlyReducedInfo()) {
                renderHitbox(poseStack, buffer.getBuffer(RenderType.lines()), entity, partialTicks);
            }

            poseStack.popPose();
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable(throwable, "Rendering entity in world");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Entity being rendered");
            entity.fillCrashReportCategory(crashReportCategory);
            CrashReportCategory crashReportCategory2 = crashReport.addCategory("Renderer details");
            crashReportCategory2.setDetail("Assigned renderer", entityRenderer);
            crashReportCategory2.setDetail("Location", CrashReportCategory.formatLocation(this.level, x, y, z));
            crashReportCategory2.setDetail("Rotation", rotationYaw);
            crashReportCategory2.setDetail("Delta", partialTicks);
            throw new ReportedException(crashReport);
        }
    }

    private static void renderHitbox(PoseStack poseStack, VertexConsumer buffer, Entity entity, float partialTicks) {
        AABB aABB = entity.getBoundingBox().move(-entity.getX(), -entity.getY(), -entity.getZ());
        LevelRenderer.renderLineBox(poseStack, buffer, aABB, 1.0F, 1.0F, 1.0F, 1.0F);
        if (entity instanceof EnderDragon) {
            double d = -Mth.lerp(partialTicks, entity.xOld, entity.getX());
            double e = -Mth.lerp(partialTicks, entity.yOld, entity.getY());
            double f = -Mth.lerp(partialTicks, entity.zOld, entity.getZ());

            for (EnderDragonPart enderDragonPart : ((EnderDragon)entity).getSubEntities()) {
                poseStack.pushPose();
                double g = d + Mth.lerp(partialTicks, enderDragonPart.xOld, enderDragonPart.getX());
                double h = e + Mth.lerp(partialTicks, enderDragonPart.yOld, enderDragonPart.getY());
                double i = f + Mth.lerp(partialTicks, enderDragonPart.zOld, enderDragonPart.getZ());
                poseStack.translate(g, h, i);
                LevelRenderer.renderLineBox(
                    poseStack,
                    buffer,
                    enderDragonPart.getBoundingBox().move(-enderDragonPart.getX(), -enderDragonPart.getY(), -enderDragonPart.getZ()),
                    0.25F,
                    1.0F,
                    0.0F,
                    1.0F
                );
                poseStack.popPose();
            }
        }

        if (entity instanceof LivingEntity) {
            float j = 0.01F;
            LevelRenderer.renderLineBox(
                poseStack,
                buffer,
                aABB.minX,
                entity.getEyeHeight() - 0.01F,
                aABB.minZ,
                aABB.maxX,
                entity.getEyeHeight() + 0.01F,
                aABB.maxZ,
                1.0F,
                0.0F,
                0.0F,
                1.0F
            );
        }

        Entity entity2 = entity.getVehicle();
        if (entity2 != null) {
            float k = Math.min(entity2.getBbWidth(), entity.getBbWidth()) / 2.0F;
            float l = 0.0625F;
            Vec3 vec3 = entity2.getPassengerRidingPosition(entity).subtract(entity.position());
            LevelRenderer.renderLineBox(poseStack, buffer, vec3.x - k, vec3.y, vec3.z - k, vec3.x + k, vec3.y + 0.0625, vec3.z + k, 1.0F, 1.0F, 0.0F, 1.0F);
        }

        Vec3 vec32 = entity.getViewVector(partialTicks);
        Matrix4f matrix4f = poseStack.last().pose();
        Matrix3f matrix3f = poseStack.last().normal();
        buffer.vertex(matrix4f, 0.0F, entity.getEyeHeight(), 0.0F)
            .color(0, 0, 255, 255)
            .normal(matrix3f, (float)vec32.x, (float)vec32.y, (float)vec32.z)
            .endVertex();
        buffer.vertex(matrix4f, (float)(vec32.x * 2.0), (float)(entity.getEyeHeight() + vec32.y * 2.0), (float)(vec32.z * 2.0))
            .color(0, 0, 255, 255)
            .normal(matrix3f, (float)vec32.x, (float)vec32.y, (float)vec32.z)
            .endVertex();
    }

    private void renderFlame(PoseStack poseStack, MultiBufferSource buffer, Entity entity, Quaternionf quaternion) {
        TextureAtlasSprite textureAtlasSprite = ModelBakery.FIRE_0.sprite();
        TextureAtlasSprite textureAtlasSprite2 = ModelBakery.FIRE_1.sprite();
        poseStack.pushPose();
        float f = entity.getBbWidth() * 1.4F;
        poseStack.scale(f, f, f);
        float g = 0.5F;
        float h = 0.0F;
        float i = entity.getBbHeight() / f;
        float j = 0.0F;
        poseStack.mulPose(quaternion);
        poseStack.translate(0.0F, 0.0F, -0.3F + (int)i * 0.02F);
        float k = 0.0F;
        int l = 0;
        VertexConsumer vertexConsumer = buffer.getBuffer(Sheets.cutoutBlockSheet());
        PoseStack.Pose pose = poseStack.last();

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

        poseStack.popPose();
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
        PoseStack poseStack, MultiBufferSource buffer, Entity entity, float weight, float partialTicks, LevelReader level, float size
    ) {
        float f = size;
        if (entity instanceof Mob mob && mob.isBaby()) {
            f *= 0.5F;
        }

        double d = Mth.lerp(partialTicks, entity.xOld, entity.getX());
        double e = Mth.lerp(partialTicks, entity.yOld, entity.getY());
        double g = Mth.lerp(partialTicks, entity.zOld, entity.getZ());
        float h = Math.min(weight / 0.5F, f);
        int i = Mth.floor(d - f);
        int j = Mth.floor(d + f);
        int k = Mth.floor(e - h);
        int l = Mth.floor(e);
        int m = Mth.floor(g - f);
        int n = Mth.floor(g + f);
        PoseStack.Pose pose = poseStack.last();
        VertexConsumer vertexConsumer = buffer.getBuffer(SHADOW_RENDER_TYPE);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int o = m; o <= n; o++) {
            for (int p = i; p <= j; p++) {
                mutableBlockPos.set(p, 0, o);
                ChunkAccess chunkAccess = level.getChunk(mutableBlockPos);

                for (int q = k; q <= l; q++) {
                    mutableBlockPos.setY(q);
                    float r = weight - (float)(e - mutableBlockPos.getY()) * 0.5F;
                    renderBlockShadow(pose, vertexConsumer, chunkAccess, level, mutableBlockPos, d, e, g, f, r);
                }
            }
        }
    }

    private static void renderBlockShadow(
        PoseStack.Pose pose,
        VertexConsumer vertexConsumer,
        ChunkAccess chunk,
        LevelReader level,
        BlockPos pos,
        double x,
        double y,
        double z,
        float size,
        float f
    ) {
        BlockPos blockPos = pos.below();
        BlockState blockState = chunk.getBlockState(blockPos);
        if (blockState.getRenderShape() != RenderShape.INVISIBLE && level.getMaxLocalRawBrightness(pos) > 3) {
            if (blockState.isCollisionShapeFullBlock(chunk, blockPos)) {
                VoxelShape voxelShape = blockState.getShape(chunk, blockPos);
                if (!voxelShape.isEmpty()) {
                    float g = LightTexture.getBrightness(level.dimensionType(), level.getMaxLocalRawBrightness(pos));
                    float h = f * 0.5F * g;
                    if (h >= 0.0F) {
                        if (h > 1.0F) {
                            h = 1.0F;
                        }

                        AABB aABB = voxelShape.bounds();
                        double d = pos.getX() + aABB.minX;
                        double e = pos.getX() + aABB.maxX;
                        double i = pos.getY() + aABB.minY;
                        double j = pos.getZ() + aABB.minZ;
                        double k = pos.getZ() + aABB.maxZ;
                        float l = (float)(d - x);
                        float m = (float)(e - x);
                        float n = (float)(i - y);
                        float o = (float)(j - z);
                        float p = (float)(k - z);
                        float q = -l / 2.0F / size + 0.5F;
                        float r = -m / 2.0F / size + 0.5F;
                        float s = -o / 2.0F / size + 0.5F;
                        float t = -p / 2.0F / size + 0.5F;
                        shadowVertex(pose, vertexConsumer, h, l, n, o, q, s);
                        shadowVertex(pose, vertexConsumer, h, l, n, p, q, t);
                        shadowVertex(pose, vertexConsumer, h, m, n, p, r, t);
                        shadowVertex(pose, vertexConsumer, h, m, n, o, r, s);
                    }
                }
            }
        }
    }

    private static void shadowVertex(PoseStack.Pose matrixEntry, VertexConsumer buffer, float alpha, float x, float y, float z, float texU, float texV) {
        Vector3f vector3f = matrixEntry.pose().transformPosition(x, y, z, new Vector3f());
        buffer.vertex(vector3f.x(), vector3f.y(), vector3f.z(), 1.0F, 1.0F, 1.0F, alpha, texU, texV, OverlayTexture.NO_OVERLAY, 15728880, 0.0F, 1.0F, 0.0F);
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

    public Quaternionf cameraOrientation() {
        return this.cameraOrientation;
    }

    public ItemInHandRenderer getItemInHandRenderer() {
        return this.itemInHandRenderer;
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        EntityRendererProvider.Context context = new EntityRendererProvider.Context(
            this, this.itemRenderer, this.blockRenderDispatcher, this.itemInHandRenderer, resourceManager, this.entityModels, this.font
        );
        this.renderers = EntityRenderers.createEntityRenderers(context);
        this.playerRenderers = EntityRenderers.createPlayerRenderers(context);
    }
}

