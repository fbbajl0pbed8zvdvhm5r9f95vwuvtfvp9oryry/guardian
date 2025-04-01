package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.math.Axis;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.MobTrophyInfo;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.MobTrophyBlock;
import net.minecraft.world.level.block.entity.MobTrophyBlockEntity;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class MobTrophyRenderer implements BlockEntityRenderer<MobTrophyBlockEntity> {
    public static final float EXTRA_SCALE_BECAUSE_MOBS_LIE_ABOUT_SIZE = 0.5F;
    public static final float BOX_WIDTH = 0.875F;
    public static final float BOX_HEIGHT = 0.6875F;
    private final EntityRenderDispatcher entityRenderer;

    public MobTrophyRenderer(BlockEntityRendererProvider.Context context) {
        this.entityRenderer = context.getEntityRenderer();
    }

    public void render(MobTrophyBlockEntity mobTrophyBlockEntity, float f, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, int j, Vec3 vec3) {
        MobTrophyInfo mobTrophyInfo = mobTrophyBlockEntity.getEntityType();
        if (mobTrophyInfo != null) {
            render(
                poseStack,
                multiBufferSource,
                i,
                mobTrophyInfo,
                this.entityRenderer,
                mobTrophyBlockEntity.getBlockState().getValue(MobTrophyBlock.FACING),
                mobTrophyBlockEntity.getLevel()
            );
        }
    }

    public static void render(
        PoseStack poseStack,
        MultiBufferSource multiBufferSource,
        int i,
        MobTrophyInfo mobTrophyInfo,
        EntityRenderDispatcher entityRenderDispatcher,
        Direction direction,
        @Nullable Level level
    ) {
        EntityType<?> entityType = mobTrophyInfo.type().value();
        EntityRenderer<?, ?> entityRenderer = entityRenderDispatcher.getRenderer(entityType);
        if (entityRenderer != null) {
            poseStack.pushPose();
            EntityDimensions entityDimensions = entityType.getDimensions();
            float f = 0.875F / entityDimensions.height();
            float g = 0.6875F / entityDimensions.width();
            float h = Math.max(0.1F, Math.min(f, g) * 0.5F);
            if (!Float.isFinite(h)) {
                h = 1.0F;
            }

            float j = 0.0625F;
            float k = 0.0F;
            float l = -direction.toYRot();
            poseStack.translate(0.5F, 0.0625F, 0.5F);
            poseStack.mulPose(Axis.YP.rotationDegrees(l));
            poseStack.scale(h, h, h);
            renderEntity(entityRenderer, poseStack, multiBufferSource, i, mobTrophyInfo.shiny(), level);
            poseStack.popPose();
        }
    }

    private static <T extends Entity, S extends EntityRenderState> void renderEntity(
        EntityRenderer<T, S> entityRenderer, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, boolean bl, @Nullable Level level
    ) {
        MultiBufferSource multiBufferSource2;
        if (bl) {
            multiBufferSource2 = renderType -> renderType.format().contains(VertexFormatElement.UV0)
                ? ItemRenderer.getFoilBuffer(multiBufferSource, renderType, false, ItemStackRenderState.FoilType.STANDARD)
                : multiBufferSource.getBuffer(renderType);
        } else {
            multiBufferSource2 = multiBufferSource;
        }

        S entityRenderState = entityRenderer.createSpecialRenderStateBecauseImLazyMojangDevAndItsTimeToHack(level);
        entityRenderer.render(entityRenderState, poseStack, multiBufferSource2, i);
    }
}

