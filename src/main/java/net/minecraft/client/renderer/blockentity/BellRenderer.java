package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BellBlockEntity;

@Environment(EnvType.CLIENT)
public class BellRenderer extends BlockEntityRenderer<BellBlockEntity> {
    public static final Material BELL_RESOURCE_LOCATION = new Material(TextureAtlas.LOCATION_BLOCKS, new ResourceLocation("entity/bell/bell_body"));
    private final ModelPart bellBody = new ModelPart(32, 32, 0, 0);

    public BellRenderer(BlockEntityRenderDispatcher blockEntityRenderDispatcher) {
        super(blockEntityRenderDispatcher);
        this.bellBody.addBox(-3.0F, -6.0F, -3.0F, 6.0F, 7.0F, 6.0F);
        this.bellBody.setPos(8.0F, 12.0F, 8.0F);
        ModelPart modelPart = new ModelPart(32, 32, 0, 13);
        modelPart.addBox(4.0F, 4.0F, 4.0F, 8.0F, 2.0F, 8.0F);
        modelPart.setPos(-8.0F, -12.0F, -8.0F);
        this.bellBody.addChild(modelPart);
    }

    public void render(BellBlockEntity blockEntity, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay) {
        float f = blockEntity.ticks + partialTicks;
        float g = 0.0F;
        float h = 0.0F;
        if (blockEntity.shaking) {
            float i = Mth.sin(f / (float) Math.PI) / (4.0F + f / 3.0F);
            if (blockEntity.clickDirection == Direction.NORTH) {
                g = -i;
            } else if (blockEntity.clickDirection == Direction.SOUTH) {
                g = i;
            } else if (blockEntity.clickDirection == Direction.EAST) {
                h = -i;
            } else if (blockEntity.clickDirection == Direction.WEST) {
                h = i;
            }
        }

        this.bellBody.xRot = g;
        this.bellBody.zRot = h;
        VertexConsumer vertexConsumer = BELL_RESOURCE_LOCATION.buffer(buffer, RenderType::entitySolid);
        this.bellBody.render(matrixStack, vertexConsumer, combinedLight, combinedOverlay);
    }
}

