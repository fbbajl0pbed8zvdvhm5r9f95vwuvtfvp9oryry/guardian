package net.minecraft.client.render.block.entity;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.texture.PlayerSkinCache;
import net.minecraft.client.texture.SpriteHolder;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.SynchronousResourceReloader;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BlockEntityRenderManager implements SynchronousResourceReloader {
    private Map<BlockEntityType<?>, BlockEntityRenderer<?, ?>> renderers = ImmutableMap.of();
    private final TextRenderer textRenderer;
    private final Supplier<LoadedEntityModels> entityModelsGetter;
    public World world;
    public Camera camera;
    public HitResult crosshairTarget;
    private final BlockRenderManager blockRenderManager;
    private final ItemModelManager itemModelManager;
    private final ItemRenderer itemRenderer;
    private final EntityRenderManager entityRenderDispatcher;
    private final SpriteHolder spriteHolder;
    private final PlayerSkinCache playerSkinCache;

    public BlockEntityRenderManager(
        TextRenderer textRenderer,
        Supplier<LoadedEntityModels> entityModelsGetter,
        BlockRenderManager blockRenderManager,
        ItemModelManager itemModelManager,
        ItemRenderer itemRenderer,
        EntityRenderManager entityRenderDispatcher,
        SpriteHolder spriteHolder,
        PlayerSkinCache playerSkinCache
    ) {
        this.itemRenderer = itemRenderer;
        this.itemModelManager = itemModelManager;
        this.entityRenderDispatcher = entityRenderDispatcher;
        this.textRenderer = textRenderer;
        this.entityModelsGetter = entityModelsGetter;
        this.blockRenderManager = blockRenderManager;
        this.spriteHolder = spriteHolder;
        this.playerSkinCache = playerSkinCache;
    }

    @Nullable
    public <E extends BlockEntity, S extends BlockEntityRenderState> BlockEntityRenderer<E, S> get(E blockEntity) {
        return (BlockEntityRenderer<E, S>)this.renderers.get(blockEntity.getType());
    }

    @Nullable
    public <E extends BlockEntity, S extends BlockEntityRenderState> BlockEntityRenderer<E, S> getByRenderState(S renderState) {
        return (BlockEntityRenderer<E, S>)this.renderers.get(renderState.type);
    }

    public void configure(World world, Camera camera, HitResult crosshairTarget) {
        if (this.world != world) {
            this.setWorld(world);
        }

        this.camera = camera;
        this.crosshairTarget = crosshairTarget;
    }

    @Nullable
    public <E extends BlockEntity, S extends BlockEntityRenderState> S getRenderState(
        E blockEntity, float tickProgress, @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlay
    ) {
        BlockEntityRenderer<E, S> blockEntityRenderer = this.get(blockEntity);
        if (blockEntityRenderer == null) {
            return null;
        }

        if (!blockEntity.hasWorld() || !blockEntity.getType().supports(blockEntity.getCachedState())) {
            return null;
        }

        if (!blockEntityRenderer.isInRenderDistance(blockEntity, this.camera.getPos())) {
            return null;
        }

        Vec3d vec3d = this.camera.getPos();
        S blockEntityRenderState = blockEntityRenderer.createRenderState();
        blockEntityRenderer.updateRenderState(blockEntity, blockEntityRenderState, tickProgress, vec3d, crumblingOverlay);
        return blockEntityRenderState;
    }

    public <S extends BlockEntityRenderState> void render(S renderState, MatrixStack matrices, OrderedRenderCommandQueue queue) {
        BlockEntityRenderer<?, S> blockEntityRenderer = this.getByRenderState(renderState);
        if (blockEntityRenderer != null) {
            try {
                blockEntityRenderer.render(renderState, matrices, queue);
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.create(throwable, "Rendering Block Entity");
                CrashReportSection crashReportSection = crashReport.addElement("Block Entity Details");
                renderState.populateCrashReport(crashReportSection);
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

    @Override
    public void reload(ResourceManager manager) {
        BlockEntityRendererFactory.Context context = new BlockEntityRendererFactory.Context(
            this,
            this.blockRenderManager,
            this.itemModelManager,
            this.itemRenderer,
            this.entityRenderDispatcher,
            this.entityModelsGetter.get(),
            this.textRenderer,
            this.spriteHolder,
            this.playerSkinCache
        );
        this.renderers = BlockEntityRendererFactories.reload(context);
    }
}

