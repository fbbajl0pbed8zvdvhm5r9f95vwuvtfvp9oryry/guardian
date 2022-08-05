package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.SnowGolemModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class SnowGolemHeadLayer extends RenderLayer<SnowGolem, SnowGolemModel<SnowGolem>> {
    private final BlockRenderDispatcher blockRenderer;
    private final ItemRenderer itemRenderer;

    public SnowGolemHeadLayer(
        RenderLayerParent<SnowGolem, SnowGolemModel<SnowGolem>> renderLayerParent, BlockRenderDispatcher blockRenderDispatcher, ItemRenderer itemRenderer
    ) {
        super(renderLayerParent);
        this.blockRenderer = blockRenderDispatcher;
        this.itemRenderer = itemRenderer;
    }

    public void render(
        PoseStack matrixStack,
        MultiBufferSource buffer,
        int packedLight,
        SnowGolem livingEntity,
        float limbSwing,
        float limbSwingAmount,
        float partialTicks,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
    ) {
        if (livingEntity.hasPumpkin()) {
            boolean bl = Minecraft.getInstance().shouldEntityAppearGlowing(livingEntity) && livingEntity.isInvisible();
            if (!livingEntity.isInvisible() || bl) {
                matrixStack.pushPose();
                this.getParentModel().getHead().translateAndRotate(matrixStack);
                float f = 0.625F;
                matrixStack.translate(0.0, -0.34375, 0.0);
                matrixStack.mulPose(Vector3f.YP.rotationDegrees(180.0F));
                matrixStack.scale(0.625F, -0.625F, -0.625F);
                ItemStack itemStack = new ItemStack(Blocks.CARVED_PUMPKIN);
                if (bl) {
                    BlockState blockState = Blocks.CARVED_PUMPKIN.defaultBlockState();
                    BakedModel bakedModel = this.blockRenderer.getBlockModel(blockState);
                    int i = LivingEntityRenderer.getOverlayCoords(livingEntity, 0.0F);
                    matrixStack.translate(-0.5, -0.5, -0.5);
                    this.blockRenderer
                        .getModelRenderer()
                        .renderModel(
                            matrixStack.last(),
                            buffer.getBuffer(RenderType.outline(TextureAtlas.LOCATION_BLOCKS)),
                            blockState,
                            bakedModel,
                            0.0F,
                            0.0F,
                            0.0F,
                            packedLight,
                            i
                        );
                } else {
                    this.itemRenderer
                        .renderStatic(
                            livingEntity,
                            itemStack,
                            ItemTransforms.TransformType.HEAD,
                            false,
                            matrixStack,
                            buffer,
                            livingEntity.level,
                            packedLight,
                            LivingEntityRenderer.getOverlayCoords(livingEntity, 0.0F),
                            livingEntity.getId()
                        );
                }

                matrixStack.popPose();
            }
        }
    }
}

