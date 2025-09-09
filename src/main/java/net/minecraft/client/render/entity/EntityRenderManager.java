package net.minecraft.client.render.entity;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientMannequinEntity;
import net.minecraft.client.network.ClientPlayerLikeEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.MapRenderer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.equipment.EquipmentModelLoader;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.texture.AtlasManager;
import net.minecraft.client.texture.PlayerSkinCache;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.SynchronousResourceReloader;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

@Environment(EnvType.CLIENT)
public class EntityRenderManager implements SynchronousResourceReloader {
    private Map<EntityType<?>, EntityRenderer<?, ?>> renderers = ImmutableMap.of();
    private Map<PlayerSkinType, PlayerEntityRenderer<AbstractClientPlayerEntity>> playerRenderers = Map.of();
    private Map<PlayerSkinType, PlayerEntityRenderer<ClientMannequinEntity>> mannequinRenderers = Map.of();
    public final TextureManager textureManager;
    @Nullable
    public Camera camera;
    private Quaternionf rotation;
    public Entity targetedEntity;
    private final ItemModelManager itemModelManager;
    private final MapRenderer mapRenderer;
    private final BlockRenderManager blockRenderManager;
    private final HeldItemRenderer heldItemRenderer;
    private final AtlasManager atlasManager;
    private final TextRenderer textRenderer;
    public final GameOptions gameOptions;
    private final Supplier<LoadedEntityModels> entityModelsGetter;
    private final EquipmentModelLoader equipmentModelLoader;
    private final PlayerSkinCache skinCache;

    public <E extends Entity> int getLight(E entity, float tickProgress) {
        return this.getRenderer(entity).getLight(entity, tickProgress);
    }

    public EntityRenderManager(
        MinecraftClient client,
        TextureManager textureManager,
        ItemModelManager itemModelManager,
        ItemRenderer itemRenderer,
        MapRenderer mapRenderer,
        BlockRenderManager blockRenderManager,
        AtlasManager atlasManager,
        TextRenderer textRenderer,
        GameOptions gameOptions,
        Supplier<LoadedEntityModels> entityModelsGetter,
        EquipmentModelLoader equipmentModelLoader,
        PlayerSkinCache skinCache
    ) {
        this.textureManager = textureManager;
        this.itemModelManager = itemModelManager;
        this.mapRenderer = mapRenderer;
        this.atlasManager = atlasManager;
        this.skinCache = skinCache;
        this.heldItemRenderer = new HeldItemRenderer(client, this, itemRenderer, itemModelManager);
        this.blockRenderManager = blockRenderManager;
        this.textRenderer = textRenderer;
        this.gameOptions = gameOptions;
        this.entityModelsGetter = entityModelsGetter;
        this.equipmentModelLoader = equipmentModelLoader;
    }

    public <T extends Entity> EntityRenderer<? super T, ?> getRenderer(T entity) {
        return switch (entity) {
            case AbstractClientPlayerEntity abstractClientPlayerEntity -> this.getPlayerRenderer(
                (Map<PlayerSkinType, PlayerEntityRenderer<T>>)this.playerRenderers, (T)abstractClientPlayerEntity
            );
            case ClientMannequinEntity clientMannequinEntity -> this.getPlayerRenderer(
                (Map<PlayerSkinType, PlayerEntityRenderer<T>>)this.mannequinRenderers, (T)clientMannequinEntity
            );
            default -> (EntityRenderer)this.renderers.get(entity.getType());
        };
    }

    public PlayerEntityRenderer<AbstractClientPlayerEntity> getPlayerRenderer(AbstractClientPlayerEntity player) {
        return this.getPlayerRenderer(this.playerRenderers, player);
    }

    private <T extends PlayerLikeEntity & ClientPlayerLikeEntity> PlayerEntityRenderer<T> getPlayerRenderer(
        Map<PlayerSkinType, PlayerEntityRenderer<T>> skinTypeToRenderer, T player
    ) {
        PlayerSkinType playerSkinType = player.getSkinTextures().model();
        PlayerEntityRenderer<T> playerEntityRenderer = skinTypeToRenderer.get(playerSkinType);
        return playerEntityRenderer != null ? playerEntityRenderer : skinTypeToRenderer.get(PlayerSkinType.WIDE);
    }

    public <S extends EntityRenderState> EntityRenderer<?, ? super S> getRenderer(S state) {
        if (state instanceof PlayerEntityRenderState playerEntityRenderState) {
            PlayerSkinType playerSkinType = playerEntityRenderState.skinTextures.model();
            EntityRenderer<? extends PlayerLikeEntity, ?> entityRenderer = (EntityRenderer<? extends PlayerLikeEntity, ?>)this.playerRenderers
                .get(playerSkinType);
            return (EntityRenderer<?, ? super S>)(entityRenderer != null ? entityRenderer : (EntityRenderer)this.playerRenderers.get(PlayerSkinType.WIDE));
        } else {
            return (EntityRenderer<?, ? super S>)this.renderers.get(state.entityType);
        }
    }

    public void configure(Camera camera, Entity targetedEntity) {
        this.camera = camera;
        this.rotation = camera.getRotation();
        this.targetedEntity = targetedEntity;
    }

    public void setRotation(Quaternionf rotation) {
        this.rotation = rotation;
    }

    public <E extends Entity> boolean shouldRender(E entity, Frustum frustum, double x, double y, double z) {
        EntityRenderer<? super E, ?> entityRenderer = this.getRenderer(entity);
        return entityRenderer.shouldRender(entity, frustum, x, y, z);
    }

    public <E extends Entity> EntityRenderState getAndUpdateRenderState(E entity, float tickProgress) {
        EntityRenderer<? super E, ?> entityRenderer = this.getRenderer(entity);

        try {
            return entityRenderer.getAndUpdateRenderState(entity, tickProgress);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.create(throwable, "Extracting render state for an entity in world");
            CrashReportSection crashReportSection = crashReport.addElement("Entity being extracted");
            entity.populateCrashReport(crashReportSection);
            CrashReportSection crashReportSection2 = this.addRendererDetails(entityRenderer, crashReport);
            crashReportSection2.add("Delta", tickProgress);
            throw new CrashException(crashReport);
        }
    }

    public <S extends EntityRenderState> void render(S renderState, double x, double y, double z, MatrixStack matrices, OrderedRenderCommandQueue queue) {
        EntityRenderer<?, ? super S> entityRenderer = this.getRenderer(renderState);

        try {
            Vec3d vec3d = entityRenderer.getPositionOffset(renderState);
            double d = x + vec3d.getX();
            double e = y + vec3d.getY();
            double f = z + vec3d.getZ();
            matrices.push();
            matrices.translate(d, e, f);
            entityRenderer.render(renderState, matrices, queue);
            if (renderState.onFire) {
                queue.submitFire(matrices, renderState, MathHelper.rotateAround(MathHelper.Y_AXIS, this.rotation, new Quaternionf()));
            }

            if (renderState instanceof PlayerEntityRenderState) {
                matrices.translate(-vec3d.getX(), -vec3d.getY(), -vec3d.getZ());
            }

            if (this.gameOptions.getEntityShadows().getValue() && !renderState.invisible && !renderState.shadowPieces.isEmpty()) {
                queue.submitShadowPieces(matrices, renderState.shadowRadius, renderState.shadowPieces);
            }

            if (!(renderState instanceof PlayerEntityRenderState)) {
                matrices.translate(-vec3d.getX(), -vec3d.getY(), -vec3d.getZ());
            }

            if (renderState.hitbox != null) {
                queue.submitDebugHitbox(matrices, renderState, renderState.hitbox);
            }

            matrices.pop();
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.create(throwable, "Rendering entity in world");
            CrashReportSection crashReportSection = crashReport.addElement("EntityRenderState being rendered");
            renderState.addCrashReportDetails(crashReportSection);
            this.addRendererDetails(entityRenderer, crashReport);
            throw new CrashException(crashReport);
        }
    }

    private <S extends EntityRenderState> CrashReportSection addRendererDetails(EntityRenderer<?, S> renderer, CrashReport crashReport) {
        CrashReportSection crashReportSection = crashReport.addElement("Renderer details");
        crashReportSection.add("Assigned renderer", renderer);
        return crashReportSection;
    }

    public void clearCamera() {
        this.camera = null;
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
            this.atlasManager,
            this.textRenderer,
            this.skinCache
        );
        this.renderers = EntityRendererFactories.reloadEntityRenderers(context);
        this.playerRenderers = EntityRendererFactories.reloadPlayerRenderers(context);
        this.mannequinRenderers = EntityRendererFactories.reloadPlayerRenderers(context);
    }
}

