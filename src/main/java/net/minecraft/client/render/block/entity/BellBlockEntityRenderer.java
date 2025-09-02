package net.minecraft.client.render.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11953;
import net.minecraft.block.entity.BellBlockEntity;
import net.minecraft.client.render.OverlayTexture;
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
public class BellBlockEntityRenderer implements BlockEntityRenderer<BellBlockEntity, class_11953> {
    public static final SpriteIdentifier BELL_BODY_TEXTURE = TexturedRenderLayers.ENTITY_SPRITE_MAPPER.mapVanilla("bell/bell_body");
    private final SpriteHolder field_61781;
    private final BellBlockModel bellBody;

    public BellBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.field_61781 = context.materials();
        this.bellBody = new BellBlockModel(context.getLayerModelPart(EntityModelLayers.BELL));
    }

    public class_11953 method_74335() {
        return new class_11953();
    }

    public void method_74331(
        BellBlockEntity bellBlockEntity, class_11953 lvt2, float f, Vec3d vec3d, @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.method_74331(bellBlockEntity, lvt2, f, vec3d, crumblingOverlayCommand);
        lvt2.field_62672 = bellBlockEntity.ringTicks + f;
        lvt2.field_62671 = bellBlockEntity.ringing ? bellBlockEntity.lastSideHit : null;
    }

    public void render(class_11953 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        BellBlockModel.class_11649 record = new BellBlockModel.class_11649(lvt1.field_62672, lvt1.field_62671);
        this.bellBody.setAngles(record);
        RenderLayer renderLayer = BELL_BODY_TEXTURE.getRenderLayer(RenderLayer::getEntitySolid);
        orderedRenderCommandQueue.submitModel(
            this.bellBody,
            record,
            matrixStack,
            renderLayer,
            lvt1.field_62676,
            OverlayTexture.DEFAULT_UV,
            -1,
            this.field_61781.getSprite(BELL_BODY_TEXTURE),
            0,
            lvt1.field_62677
        );
    }
}

