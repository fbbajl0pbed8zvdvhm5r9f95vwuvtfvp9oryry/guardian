package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_9943$class_11649;
import net.minecraft.block.entity.BellBlockEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.block.entity.model.BellBlockModel;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.texture.SpriteHolder;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class BellBlockEntityRenderer implements BlockEntityRenderer<BellBlockEntity> {
    public static final SpriteIdentifier BELL_BODY_TEXTURE = TexturedRenderLayers.ENTITY_SPRITE_MAPPER.mapVanilla("bell/bell_body");
    private final SpriteHolder field_61781;
    private final BellBlockModel bellBody;
    private final class_9943$class_11649 field_61782 = new class_9943$class_11649();

    public BellBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.field_61781 = context.materials();
        this.bellBody = new BellBlockModel(context.getLayerModelPart(EntityModelLayers.BELL));
    }

    public void render(
        BellBlockEntity bellBlockEntity,
        float f,
        MatrixStack matrixStack,
        int i,
        int j,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand,
        OrderedRenderCommandQueue orderedRenderCommandQueue
    ) {
        this.field_61782.field_61662 = bellBlockEntity.ringTicks + f;
        this.field_61782.field_61663 = bellBlockEntity.ringing ? bellBlockEntity.lastSideHit : null;
        this.bellBody.setAngles(this.field_61782);
        RenderLayer renderLayer = BELL_BODY_TEXTURE.getRenderLayer(RenderLayer::getEntitySolid);
        orderedRenderCommandQueue.submitModel(
            this.bellBody, this.field_61782, matrixStack, renderLayer, i, j, -1, this.field_61781.getSprite(BELL_BODY_TEXTURE), 0, crumblingOverlayCommand
        );
    }
}

