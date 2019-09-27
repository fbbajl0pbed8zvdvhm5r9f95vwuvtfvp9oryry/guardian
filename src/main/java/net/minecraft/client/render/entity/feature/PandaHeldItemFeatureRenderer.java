package net.minecraft.client.render.entity.feature;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.PandaEntityModel;
import net.minecraft.client.render.model.json.ModelTransformation;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.passive.PandaEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class PandaHeldItemFeatureRenderer extends FeatureRenderer<PandaEntity, PandaEntityModel<PandaEntity>> {
    public PandaHeldItemFeatureRenderer(FeatureRendererContext<PandaEntity, PandaEntityModel<PandaEntity>> featureRendererContext) {
        super(featureRendererContext);
    }

    public void method_4194(class_4587 lvt1, class_4597 lvt2, int i, PandaEntity pandaEntity, float f, float g, float h, float j, float k, float l, float m) {
        ItemStack itemStack = pandaEntity.getEquippedStack(EquipmentSlot.MAINHAND);
        if (pandaEntity.isScared() && !pandaEntity.method_6524()) {
            float n = -0.6F;
            float o = 1.4F;
            if (pandaEntity.isEating()) {
                n -= 0.2F * MathHelper.sin(j * 0.6F) + 0.2F;
                o -= 0.09F * MathHelper.sin(j * 0.6F);
            }

            lvt1.method_22903();
            lvt1.method_22904(0.1F, o, n);
            MinecraftClient.getInstance().getFirstPersonRenderer().renderItem(pandaEntity, itemStack, ModelTransformation.Type.GROUND, false, lvt1, lvt2);
            lvt1.method_22909();
        }
    }
}

