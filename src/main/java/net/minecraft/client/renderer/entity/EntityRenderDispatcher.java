package net.minecraft.client.renderer.entity;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Matrix3f;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

@Environment(EnvType.CLIENT)
public class EntityRenderDispatcher implements ResourceManagerReloadListener {
    private static final RenderType SHADOW_RENDER_TYPE = RenderType.entityShadow(new ResourceLocation("textures/misc/shadow.png"));
    private Map<EntityType<?>, EntityRenderer<?>> renderers = ImmutableMap.of();
    /**
     * lists the various player skin types with their associated Renderer class instances.
     */
    private Map<String, EntityRenderer<? extends Player>> playerRenderers = ImmutableMap.of();
    public final TextureManager textureManager;
    private Level level;
    public Camera camera;
    private Quaternion cameraOrientation;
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
        if (entity instanceof AbstractClientPlayer) {
            String string = ((AbstractClientPlayer)entity).getModelName();
            EntityRenderer<? extends Player> entityRenderer = this.playerRenderers.get(string);
            return (EntityRenderer<? super T>)(entityRenderer != null ? entityRenderer : this.playerRenderers.get("default"));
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
            if (this.options.entityShadows().get() && this.shouldRenderShadow && entityRenderer.shadowRadius > 0.0F && !entity.isInvisible()) {
                double g = this.distanceToSqr(entity.getX(), entity.getY(), entity.getZ());
                float h = (float)((1.0 - g / 256.0) * entityRenderer.shadowStrength);
                if (h > 0.0F) {
                    renderShadow(matrixStack, buffer, entity, h, partialTicks, this.level, entityRenderer.shadowRadius);
                }
            }

            if (this.renderHitBoxes && !entity.isInvisible() && !Minecraft.getInstance().showOnlyReducedInfo()) {
                renderHitbox(matrixStack, buffer.getBuffer(RenderType.lines()), entity, partialTicks);
            }

            matrixStack.popPose();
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

    private static void renderHitbox(PoseStack matrixStack, VertexConsumer buffer, Entity entity, float partialTicks) {
        AABB aABB = entity.getBoundingBox().move(-entity.getX(), -entity.getY(), -entity.getZ());
        LevelRenderer.renderLineBox(matrixStack, buffer, aABB, 1.0F, 1.0F, 1.0F, 1.0F);
        if (entity instanceof EnderDragon) {
            double d = -Mth.lerp(partialTicks, entity.xOld, entity.getX());
            double e = -Mth.lerp(partialTicks, entity.yOld, entity.getY());
            double f = -Mth.lerp(partialTicks, entity.zOld, entity.getZ());

            for (EnderDragonPart enderDragonPart : ((EnderDragon)entity).getSubEntities()) {
                matrixStack.pushPose();
                double g = d + Mth.lerp(partialTicks, enderDragonPart.xOld, enderDragonPart.getX());
                double h = e + Mth.lerp(partialTicks, enderDragonPart.yOld, enderDragonPart.getY());
                double i = f + Mth.lerp(partialTicks, enderDragonPart.zOld, enderDragonPart.getZ());
                matrixStack.translate(g, h, i);
                LevelRenderer.renderLineBox(
                    matrixStack,
                    buffer,
                    enderDragonPart.getBoundingBox().move(-enderDragonPart.getX(), -enderDragonPart.getY(), -enderDragonPart.getZ()),
                    0.25F,
                    1.0F,
                    0.0F,
                    1.0F
                );
                matrixStack.popPose();
            }
        }

        if (entity instanceof LivingEntity) {
            float j = 0.01F;
            LevelRenderer.renderLineBox(
                matrixStack,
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

        Vec3 vec3 = entity.getViewVector(partialTicks);
        Matrix4f matrix4f = matrixStack.last().pose();
        Matrix3f matrix3f = matrixStack.last().normal();
        buffer.vertex(matrix4f, 0.0F, entity.getEyeHeight(), 0.0F)
            .color(0, 0, 255, 255)
            .normal(matrix3f, (float)vec3.x, (float)vec3.y, (float)vec3.z)
            .endVertex();
        buffer.vertex(matrix4f, (float)(vec3.x * 2.0), (float)(entity.getEyeHeight() + vec3.y * 2.0), (float)(vec3.z * 2.0))
            .color(0, 0, 255, 255)
            .normal(matrix3f, (float)vec3.x, (float)vec3.y, (float)vec3.z)
            .endVertex();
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
        if (entity instanceof Mob mob && mob.isBaby()) {
            f *= 0.5F;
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
                    float f = LightTexture.getBrightness(level.dimensionType(), level.getMaxLocalRawBrightness(blockPos));
                    float g = (float)((weight - (y - blockPos.getY()) / 2.0) * 0.5 * f);
                    if (g >= 0.0F) {
                        if (g > 1.0F) {
                            g = 1.0F;
                        }

                        AABB aABB = voxelShape.bounds();
                        double d = blockPos.getX() + aABB.minX;
                        double e = blockPos.getX() + aABB.maxX;
                        double h = blockPos.getY() + aABB.minY;
                        double i = blockPos.getZ() + aABB.minZ;
                        double j = blockPos.getZ() + aABB.maxZ;
                        float k = (float)(d - x);
                        float l = (float)(e - x);
                        float m = (float)(h - y);
                        float n = (float)(i - z);
                        float o = (float)(j - z);
                        float p = -k / 2.0F / size + 0.5F;
                        float q = -l / 2.0F / size + 0.5F;
                        float r = -n / 2.0F / size + 0.5F;
                        float s = -o / 2.0F / size + 0.5F;
                        shadowVertex(matrixEntry, buffer, g, k, m, n, p, r);
                        shadowVertex(matrixEntry, buffer, g, k, m, o, p, s);
                        shadowVertex(matrixEntry, buffer, g, l, m, o, q, s);
                        shadowVertex(matrixEntry, buffer, g, l, m, n, q, r);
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

