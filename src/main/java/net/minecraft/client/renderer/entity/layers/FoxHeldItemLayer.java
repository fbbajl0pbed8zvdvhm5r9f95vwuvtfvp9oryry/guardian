package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.FoxModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public class FoxHeldItemLayer extends RenderLayer<Fox, FoxModel<Fox>> {
    public FoxHeldItemLayer(RenderLayerParent<Fox, FoxModel<Fox>> renderLayerParent) {
        super(renderLayerParent);
    }

    public void render(PoseStack poseStack, MultiBufferSource multiBufferSource, int i, Fox fox, float f, float g, float h, float j, float k, float l, float m) {
        boolean bl = fox.isSleeping();
        boolean bl2 = fox.isBaby();
        poseStack.pushPose();
        float o;
        if (bl2) {
            o = 0.75F;
            poseStack.scale(0.75F, 0.75F, 0.75F);
            poseStack.translate(0.0, (double)(8.0F * m), (double)(3.35F * m));
        }

        poseStack.translate((double)(((FoxModel)this.getParentModel()).head.x / 16.0F), (double)(((FoxModel)this.getParentModel()).head.y / 16.0F), (double)(((FoxModel)this.getParentModel()).head.z / 16.0F));
        o = fox.getHeadRollAngle(h);
        poseStack.mulPose(Vector3f.ZP.rotation(o, false));
        poseStack.mulPose(Vector3f.YP.rotation(k, true));
        poseStack.mulPose(Vector3f.XP.rotation(l, true));
        if (fox.isBaby()) {
            if (bl) {
                poseStack.translate(0.4000000059604645, 0.25999999046325684, 0.15000000596046448);
            } else {
                poseStack.translate(0.05999999865889549, 0.25999999046325684, -0.5);
            }
        } else if (bl) {
            poseStack.translate(0.46000000834465027, 0.25999999046325684, 0.2199999988079071);
        } else {
            poseStack.translate(0.05999999865889549, 0.27000001072883606, -0.5);
        }

        poseStack.mulPose(Vector3f.XP.rotation(90.0F, true));
        if (bl) {
            poseStack.mulPose(Vector3f.ZP.rotation(90.0F, true));
        }

        ItemStack itemStack = fox.getItemBySlot(EquipmentSlot.MAINHAND);
        Minecraft.getInstance().getItemInHandRenderer().renderItem(fox, itemStack, ItemTransforms.TransformType.GROUND, false, poseStack, multiBufferSource);
        poseStack.popPose();
    }
}

