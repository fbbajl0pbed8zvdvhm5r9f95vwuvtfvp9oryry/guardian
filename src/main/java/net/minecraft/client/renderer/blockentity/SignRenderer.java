package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;

@Environment(EnvType.CLIENT)
public class SignRenderer extends BlockEntityRenderer<SignBlockEntity> {
    private final SignModel signModel = new SignModel();

    public SignRenderer(BlockEntityRenderDispatcher blockEntityRenderDispatcher) {
        super(blockEntityRenderDispatcher);
    }

    public void render(SignBlockEntity signBlockEntity, float f, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, int j) {
        BlockState blockState = signBlockEntity.getBlockState();
        poseStack.pushPose();
        float g = 0.6666667F;
        float h;
        if (blockState.getBlock() instanceof StandingSignBlock) {
            poseStack.translate(0.5, 0.5, 0.5);
            h = -((float)((Integer)blockState.getValue(StandingSignBlock.ROTATION) * 360) / 16.0F);
            poseStack.mulPose(Vector3f.YP.rotationDegrees(h));
            this.signModel.stick.visible = true;
        } else {
            poseStack.translate(0.5, 0.5, 0.5);
            h = -((Direction)blockState.getValue(WallSignBlock.FACING)).toYRot();
            poseStack.mulPose(Vector3f.YP.rotationDegrees(h));
            poseStack.translate(0.0, -0.3125, -0.4375);
            this.signModel.stick.visible = false;
        }

        poseStack.pushPose();
        poseStack.scale(0.6666667F, -0.6666667F, -0.6666667F);
        Material material = getMaterial(blockState.getBlock());
        SignModel var10002 = this.signModel;
        var10002.getClass();
        VertexConsumer vertexConsumer = material.buffer(multiBufferSource, var10002::renderType);
        this.signModel.sign.render(poseStack, vertexConsumer, i, j);
        this.signModel.stick.render(poseStack, vertexConsumer, i, j);
        poseStack.popPose();
        Font font = this.renderer.getFont();
        float l = 0.010416667F;
        poseStack.translate(0.0, 0.3333333432674408, 0.046666666865348816);
        poseStack.scale(0.010416667F, -0.010416667F, 0.010416667F);
        int m = signBlockEntity.getColor().getTextColor();
        double d = 0.4;
        int n = (int)((double)NativeImage.getR(m) * 0.4);
        int o = (int)((double)NativeImage.getG(m) * 0.4);
        int p = (int)((double)NativeImage.getB(m) * 0.4);
        int q = NativeImage.combine(0, p, o, n);
        int r = true;

        for(int s = 0; s < 4; ++s) {
            Component component = signBlockEntity.getRenderMessage(s, (componentx) -> {
                List<Component> list = font.getSplitter().splitLines((Component)componentx, 90, Style.EMPTY);
                return list.isEmpty() ? TextComponent.EMPTY : (Component)list.get(0);
            });
            if (component != null) {
                float t = (float)(-font.width(component) / 2);
                font.drawInBatch((Component)component, t, (float)(s * 10 - 20), q, false, poseStack.last().pose(), multiBufferSource, false, 0, i);
            }
        }

        poseStack.popPose();
    }

    public static Material getMaterial(Block block) {
        WoodType woodType2;
        if (block instanceof SignBlock) {
            woodType2 = ((SignBlock)block).type();
        } else {
            woodType2 = WoodType.OAK;
        }

        return Sheets.signTexture(woodType2);
    }

    @Environment(EnvType.CLIENT)
    public static final class SignModel extends Model {
        public final ModelPart sign = new ModelPart(64, 32, 0, 0);
        public final ModelPart stick;

        public SignModel() {
            super(RenderType::entityCutoutNoCull);
            this.sign.addBox(-12.0F, -14.0F, -1.0F, 24.0F, 12.0F, 2.0F, 0.0F);
            this.stick = new ModelPart(64, 32, 0, 14);
            this.stick.addBox(-1.0F, -2.0F, -1.0F, 2.0F, 14.0F, 2.0F, 0.0F);
        }

        public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int i, int j, float f, float g, float h, float k) {
            this.sign.render(poseStack, vertexConsumer, i, j, f, g, h, k);
            this.stick.render(poseStack, vertexConsumer, i, j, f, g, h, k);
        }
    }
}

