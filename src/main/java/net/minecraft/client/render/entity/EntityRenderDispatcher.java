package net.minecraft.client.render.entity;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10932;
import net.minecraft.class_10933;
import net.minecraft.class_10934;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.MapRenderer;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.debug.DebugRenderer;
import net.minecraft.client.render.entity.equipment.EquipmentModelLoader;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.ModelBaker;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.SynchronousResourceReloader;
import net.minecraft.util.Colors;
import net.minecraft.util.Identifier;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.chunk.Chunk;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class EntityRenderDispatcher implements SynchronousResourceReloader {
    private static final RenderLayer SHADOW_LAYER = RenderLayer.getEntityShadow(Identifier.ofVanilla("textures/misc/shadow.png"));
    private static final float field_43377 = 32.0F;
    private static final float field_43378 = 0.5F;
    private Map<EntityType<?>, EntityRenderer<?, ?>> renderers = ImmutableMap.of();
    private Map<SkinTextures.Model, EntityRenderer<? extends PlayerEntity, ?>> modelRenderers = Map.of();
    public final TextureManager textureManager;
    private World world;
    public Camera camera;
    private Quaternionf rotation;
    public Entity targetedEntity;
    private final ItemModelManager itemModelManager;
    private final MapRenderer mapRenderer;
    private final BlockRenderManager blockRenderManager;
    private final HeldItemRenderer heldItemRenderer;
    private final TextRenderer textRenderer;
    public final GameOptions gameOptions;
    private final Supplier<LoadedEntityModels> entityModelsGetter;
    private final EquipmentModelLoader equipmentModelLoader;
    private boolean renderShadows = true;
    private boolean renderHitboxes;

    public <E extends Entity> int getLight(E entity, float tickProgress) {
        return this.getRenderer(entity).getLight(entity, tickProgress);
    }

    public EntityRenderDispatcher(
        MinecraftClient client,
        TextureManager textureManager,
        ItemModelManager itemModelManager,
        ItemRenderer itemRenderer,
        MapRenderer mapRenderer,
        BlockRenderManager blockRenderManager,
        TextRenderer textRenderer,
        GameOptions gameOptions,
        Supplier<LoadedEntityModels> entityModelsGetter,
        EquipmentModelLoader equipmentModelLoader
    ) {
        this.textureManager = textureManager;
        this.itemModelManager = itemModelManager;
        this.mapRenderer = mapRenderer;
        this.heldItemRenderer = new HeldItemRenderer(client, this, itemRenderer, itemModelManager);
        this.blockRenderManager = blockRenderManager;
        this.textRenderer = textRenderer;
        this.gameOptions = gameOptions;
        this.entityModelsGetter = entityModelsGetter;
        this.equipmentModelLoader = equipmentModelLoader;
    }

    public <T extends Entity> EntityRenderer<? super T, ?> getRenderer(T entity) {
        if (entity instanceof AbstractClientPlayerEntity abstractClientPlayerEntity) {
            SkinTextures.Model model = abstractClientPlayerEntity.getSkinTextures().model();
            EntityRenderer<? extends PlayerEntity, ?> entityRenderer = this.modelRenderers.get(model);
            return (EntityRenderer<? super T, ?>)(entityRenderer != null ? entityRenderer : this.modelRenderers.get(SkinTextures.Model.WIDE));
        } else {
            return (EntityRenderer<? super T, ?>)this.renderers.get(entity.getType());
        }
    }

    public <S extends EntityRenderState> EntityRenderer<?, ? super S> method_68832(S entityRenderState) {
        if (entityRenderState instanceof PlayerEntityRenderState playerEntityRenderState) {
            SkinTextures.Model model = playerEntityRenderState.skinTextures.model();
            EntityRenderer<? extends PlayerEntity, ?> entityRenderer = this.modelRenderers.get(model);
            return (EntityRenderer<?, ? super S>)(entityRenderer != null ? entityRenderer : (EntityRenderer)this.modelRenderers.get(SkinTextures.Model.WIDE));
        } else {
            return (EntityRenderer<?, ? super S>)this.renderers.get(entityRenderState.field_58171);
        }
    }

    public void configure(World world, Camera camera, Entity target) {
        this.world = world;
        this.camera = camera;
        this.rotation = camera.getRotation();
        this.targetedEntity = target;
    }

    public void setRotation(Quaternionf rotation) {
        this.rotation = rotation;
    }

    public void setRenderShadows(boolean renderShadows) {
        this.renderShadows = renderShadows;
    }

    public void setRenderHitboxes(boolean renderHitboxes) {
        this.renderHitboxes = renderHitboxes;
    }

    public boolean shouldRenderHitboxes() {
        return this.renderHitboxes;
    }

    public <E extends Entity> boolean shouldRender(E entity, Frustum frustum, double x, double y, double z) {
        EntityRenderer<? super E, ?> entityRenderer = this.getRenderer(entity);
        return entityRenderer.shouldRender(entity, frustum, x, y, z);
    }

    public <E extends Entity> void render(
        E entity, double x, double y, double z, float tickProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light
    ) {
        EntityRenderer<? super E, ?> entityRenderer = this.getRenderer(entity);
        this.render(entity, x, y, z, tickProgress, matrices, vertexConsumers, light, entityRenderer);
    }

    private <E extends Entity, S extends EntityRenderState> void render(
        E entity,
        double x,
        double y,
        double z,
        float tickProgress,
        MatrixStack matrixStack,
        VertexConsumerProvider vertexConsumers,
        int light,
        EntityRenderer<? super E, S> entityRenderer
    ) {
        S entityRenderState;
        try {
            entityRenderState = entityRenderer.getAndUpdateRenderState(entity, tickProgress);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.create(throwable, "Extracting render state for an entity in world");
            CrashReportSection crashReportSection = crashReport.addElement("Entity being extracted");
            entity.populateCrashReport(crashReportSection);
            CrashReportSection crashReportSection2 = this.method_68829(x, y, z, entityRenderer, crashReport);
            crashReportSection2.add("Delta", tickProgress);
            throw new CrashException(crashReport);
        }

        try {
            this.method_68834(entityRenderState, x, y, z, matrixStack, vertexConsumers, light, entityRenderer);
        } catch (Throwable throwable2) {
            CrashReport crashReport2 = CrashReport.create(throwable2, "Rendering entity in world");
            CrashReportSection crashReportSection3 = crashReport2.addElement("Entity being rendered");
            entity.populateCrashReport(crashReportSection3);
            throw new CrashException(crashReport2);
        }
    }

    public <S extends EntityRenderState> void method_68833(
        S entityRenderState, double d, double e, double f, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i
    ) {
        EntityRenderer<?, ? super S> entityRenderer = this.method_68832(entityRenderState);
        this.method_68834(entityRenderState, d, e, f, matrixStack, vertexConsumerProvider, i, entityRenderer);
    }

    private <S extends EntityRenderState> void method_68834(
        S entityRenderState,
        double d,
        double e,
        double f,
        MatrixStack matrixStack,
        VertexConsumerProvider vertexConsumerProvider,
        int i,
        EntityRenderer<?, S> entityRenderer
    ) {
        try {
            Vec3d vec3d = entityRenderer.getPositionOffset(entityRenderState);
            double g = d + vec3d.getX();
            double h = e + vec3d.getY();
            double j = f + vec3d.getZ();
            matrixStack.push();
            matrixStack.translate(g, h, j);
            entityRenderer.render(entityRenderState, matrixStack, vertexConsumerProvider, i);
            if (entityRenderState.onFire) {
                this.renderFire(
                    matrixStack, vertexConsumerProvider, entityRenderState, MathHelper.rotateAround(MathHelper.Y_AXIS, this.rotation, new Quaternionf())
                );
            }

            if (entityRenderState instanceof PlayerEntityRenderState) {
                matrixStack.translate(-vec3d.getX(), -vec3d.getY(), -vec3d.getZ());
            }

            if (this.gameOptions.getEntityShadows().getValue() && this.renderShadows && !entityRenderState.invisible) {
                float k = entityRenderer.getShadowRadius(entityRenderState);
                if (k > 0.0F) {
                    double l = entityRenderState.squaredDistanceToCamera;
                    float m = (float)((1.0 - l / 256.0) * entityRenderer.getShadowOpacity(entityRenderState));
                    if (m > 0.0F) {
                        renderShadow(matrixStack, vertexConsumerProvider, entityRenderState, m, this.world, Math.min(k, 32.0F));
                    }
                }
            }

            if (!(entityRenderState instanceof PlayerEntityRenderState)) {
                matrixStack.translate(-vec3d.getX(), -vec3d.getY(), -vec3d.getZ());
            }

            if (entityRenderState.field_58169 != null) {
                this.method_68830(matrixStack, entityRenderState, entityRenderState.field_58169, vertexConsumerProvider);
            }

            matrixStack.pop();
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.create(throwable, "Rendering entity in world");
            CrashReportSection crashReportSection = crashReport.addElement("EntityRenderState being rendered");
            entityRenderState.method_68839(crashReportSection);
            this.method_68829(d, e, f, entityRenderer, crashReport);
            throw new CrashException(crashReport);
        }
    }

    private <S extends EntityRenderState> CrashReportSection method_68829(
        double d, double e, double f, EntityRenderer<?, S> entityRenderer, CrashReport crashReport
    ) {
        CrashReportSection crashReportSection = crashReport.addElement("Renderer details");
        crashReportSection.add("Assigned renderer", entityRenderer);
        crashReportSection.add("Location", CrashReportSection.createPositionString(this.world, d, e, f));
        return crashReportSection;
    }

    private void method_68830(MatrixStack matrixStack, EntityRenderState entityRenderState, class_10933 record, VertexConsumerProvider vertexConsumerProvider) {
        VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(RenderLayer.getLines());
        method_68831(matrixStack, record, vertexConsumer, entityRenderState.standingEyeHeight);
        class_10934 record2 = entityRenderState.field_58170;
        if (record2 != null) {
            if (record2.missing()) {
                class_10932 record3 = record.hitboxes().getFirst();
                DebugRenderer.drawString(
                    matrixStack, vertexConsumerProvider, "Missing", entityRenderState.x, record3.y1() + 1.5, entityRenderState.z, Colors.RED
                );
            } else if (record2.hitboxes() != null) {
                matrixStack.push();
                matrixStack.translate(
                    record2.serverEntityX() - entityRenderState.x, record2.serverEntityY() - entityRenderState.y, record2.serverEntityZ() - entityRenderState.z
                );
                method_68831(matrixStack, record2.hitboxes(), vertexConsumer, record2.eyeHeight());
                Vec3d vec3d = new Vec3d(record2.deltaMovementX(), record2.deltaMovementY(), record2.deltaMovementZ());
                VertexRendering.drawVector(matrixStack, vertexConsumer, new Vector3f(), vec3d, -256);
                matrixStack.pop();
            }
        }
    }

    private static void method_68831(MatrixStack matrixStack, class_10933 record, VertexConsumer vertexConsumer, float f) {
        for (class_10932 record2 : record.hitboxes()) {
            renderHitbox(matrixStack, vertexConsumer, record2);
        }

        Vec3d vec3d = new Vec3d(record.viewX(), record.viewY(), record.viewZ());
        VertexRendering.drawVector(matrixStack, vertexConsumer, new Vector3f(0.0F, f, 0.0F), vec3d.multiply(2.0), -16776961);
    }

    private static void renderHitbox(MatrixStack matrixStack, VertexConsumer vertexConsumer, class_10932 record) {
        matrixStack.push();
        matrixStack.translate(record.offsetX(), record.offsetY(), record.offsetZ());
        VertexRendering.drawBox(
            matrixStack,
            vertexConsumer,
            record.x0(),
            record.y0(),
            record.z0(),
            record.x1(),
            record.y1(),
            record.z1(),
            record.red(),
            record.green(),
            record.blue(),
            1.0F
        );
        matrixStack.pop();
    }

    private void renderFire(MatrixStack matrices, VertexConsumerProvider vertexConsumers, EntityRenderState renderState, Quaternionf rotation) {
        Sprite sprite = ModelBaker.FIRE_0.getSprite();
        Sprite sprite2 = ModelBaker.FIRE_1.getSprite();
        matrices.push();
        float f = renderState.width * 1.4F;
        matrices.scale(f, f, f);
        float g = 0.5F;
        float h = 0.0F;
        float i = renderState.height / f;
        float j = 0.0F;
        matrices.multiply(rotation);
        matrices.translate(0.0F, 0.0F, 0.3F - (int)i * 0.02F);
        float k = 0.0F;
        int l = 0;
        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(TexturedRenderLayers.getEntityCutout());
        MatrixStack.Entry entry = matrices.peek();

        while (i > 0.0F) {
            Sprite sprite3 = l % 2 == 0 ? sprite : sprite2;
            float m = sprite3.getMinU();
            float n = sprite3.getMinV();
            float o = sprite3.getMaxU();
            float p = sprite3.getMaxV();
            if (l / 2 % 2 == 0) {
                float q = o;
                o = m;
                m = q;
            }

            drawFireVertex(entry, vertexConsumer, -g - 0.0F, 0.0F - j, k, o, p);
            drawFireVertex(entry, vertexConsumer, g - 0.0F, 0.0F - j, k, m, p);
            drawFireVertex(entry, vertexConsumer, g - 0.0F, 1.4F - j, k, m, n);
            drawFireVertex(entry, vertexConsumer, -g - 0.0F, 1.4F - j, k, o, n);
            i -= 0.45F;
            j -= 0.45F;
            g *= 0.9F;
            k -= 0.03F;
            l++;
        }

        matrices.pop();
    }

    private static void drawFireVertex(MatrixStack.Entry entry, VertexConsumer vertices, float x, float y, float z, float u, float v) {
        vertices.vertex(entry, x, y, z)
            .color(Colors.WHITE)
            .texture(u, v)
            .overlay(0, 10)
            .light(LightmapTextureManager.MAX_BLOCK_LIGHT_COORDINATE)
            .normal(entry, 0.0F, 1.0F, 0.0F);
    }

    private static void renderShadow(
        MatrixStack matrices, VertexConsumerProvider vertexConsumers, EntityRenderState renderState, float opacity, WorldView worldView, float f
    ) {
        float g = Math.min(opacity / 0.5F, f);
        int i = MathHelper.floor(renderState.x - f);
        int j = MathHelper.floor(renderState.x + f);
        int k = MathHelper.floor(renderState.y - g);
        int l = MathHelper.floor(renderState.y);
        int m = MathHelper.floor(renderState.z - f);
        int n = MathHelper.floor(renderState.z + f);
        MatrixStack.Entry entry = matrices.peek();
        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(SHADOW_LAYER);
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int o = m; o <= n; o++) {
            for (int p = i; p <= j; p++) {
                mutable.set(p, 0, o);
                Chunk chunk = worldView.getChunk(mutable);

                for (int q = k; q <= l; q++) {
                    mutable.setY(q);
                    float h = opacity - (float)(renderState.y - mutable.getY()) * 0.5F;
                    renderShadowPart(entry, vertexConsumer, chunk, worldView, mutable, renderState.x, renderState.y, renderState.z, f, h);
                }
            }
        }
    }

    private static void renderShadowPart(
        MatrixStack.Entry entry, VertexConsumer vertices, Chunk chunk, WorldView world, BlockPos pos, double x, double y, double z, float radius, float opacity
    ) {
        BlockPos blockPos = pos.down();
        BlockState blockState = chunk.getBlockState(blockPos);
        if (blockState.getRenderType() != BlockRenderType.INVISIBLE && world.getLightLevel(pos) > 3) {
            if (blockState.isFullCube(chunk, blockPos)) {
                VoxelShape voxelShape = blockState.getOutlineShape(chunk, blockPos);
                if (!voxelShape.isEmpty()) {
                    float f = LightmapTextureManager.getBrightness(world.getDimension(), world.getLightLevel(pos));
                    float g = opacity * 0.5F * f;
                    if (g >= 0.0F) {
                        if (g > 1.0F) {
                            g = 1.0F;
                        }

                        int i = ColorHelper.getArgb(MathHelper.floor(g * 255.0F), 255, 255, 255);
                        Box box = voxelShape.getBoundingBox();
                        double d = pos.getX() + box.minX;
                        double e = pos.getX() + box.maxX;
                        double h = pos.getY() + box.minY;
                        double j = pos.getZ() + box.minZ;
                        double k = pos.getZ() + box.maxZ;
                        float l = (float)(d - x);
                        float m = (float)(e - x);
                        float n = (float)(h - y);
                        float o = (float)(j - z);
                        float p = (float)(k - z);
                        float q = -l / 2.0F / radius + 0.5F;
                        float r = -m / 2.0F / radius + 0.5F;
                        float s = -o / 2.0F / radius + 0.5F;
                        float t = -p / 2.0F / radius + 0.5F;
                        drawShadowVertex(entry, vertices, i, l, n, o, q, s);
                        drawShadowVertex(entry, vertices, i, l, n, p, q, t);
                        drawShadowVertex(entry, vertices, i, m, n, p, r, t);
                        drawShadowVertex(entry, vertices, i, m, n, o, r, s);
                    }
                }
            }
        }
    }

    private static void drawShadowVertex(MatrixStack.Entry entry, VertexConsumer vertices, int color, float x, float y, float z, float u, float v) {
        Vector3f vector3f = entry.getPositionMatrix().transformPosition(x, y, z, new Vector3f());
        vertices.vertex(vector3f.x(), vector3f.y(), vector3f.z(), color, u, v, OverlayTexture.DEFAULT_UV, 15728880, 0.0F, 1.0F, 0.0F);
    }

    public void setWorld(@Nullable World world) {
        this.world = world;
        if (world == null) {
            this.camera = null;
        }
    }

    public double getSquaredDistanceToCamera(Entity entity) {
        return this.camera.getPos().squaredDistanceTo(entity.getPos());
    }

    public double getSquaredDistanceToCamera(double x, double y, double z) {
        return this.camera.getPos().squaredDistanceTo(x, y, z);
    }

    public Quaternionf getRotation() {
        return this.rotation;
    }

    public HeldItemRenderer getHeldItemRenderer() {
        return this.heldItemRenderer;
    }

    @Override
    public void reload(ResourceManager manager) {
        EntityRendererFactory.Context context = new EntityRendererFactory.Context(
            this,
            this.itemModelManager,
            this.mapRenderer,
            this.blockRenderManager,
            manager,
            this.entityModelsGetter.get(),
            this.equipmentModelLoader,
            this.textRenderer
        );
        this.renderers = EntityRenderers.reloadEntityRenderers(context);
        this.modelRenderers = EntityRenderers.reloadPlayerRenderers(context);
    }
}

