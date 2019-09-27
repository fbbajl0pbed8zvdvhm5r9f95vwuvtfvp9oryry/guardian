package net.minecraft.client.render.entity.feature;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.FoxEntityModel;
import net.minecraft.client.render.model.json.ModelTransformation;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.passive.FoxEntity;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class FoxHeldItemFeatureRenderer extends FeatureRenderer<FoxEntity, FoxEntityModel<FoxEntity>> {
    public FoxHeldItemFeatureRenderer(FeatureRendererContext<FoxEntity, FoxEntityModel<FoxEntity>> featureRendererContext) {
        super(featureRendererContext);
    }

    public void method_18335(class_4587 lvt1, class_4597 lvt2, int i, FoxEntity foxEntity, float f, float g, float h, float j, float k, float l, float m) {
        boolean bl = foxEntity.isSleeping();
        boolean bl2 = foxEntity.isBaby();
        lvt1.method_22903();
        if (bl2) {
            float n = 0.75F;
            lvt1.method_22905(0.75F, 0.75F, 0.75F);
            lvt1.method_22904(0.0, 8.0F * m, 3.35F * m);
        }

        lvt1.method_22904(this.getModel().head.rotationPointX / 16.0F, this.getModel().head.rotationPointY / 16.0F, this.getModel().head.rotationPointZ / 16.0F);
        float o = foxEntity.getHeadRoll(h);
        lvt1.method_22907(Vector3f.field_20707.method_23214(o, false));
        lvt1.method_22907(Vector3f.field_20705.method_23214(k, true));
        lvt1.method_22907(Vector3f.field_20703.method_23214(l, true));
        if (foxEntity.isBaby()) {
            if (bl) {
                lvt1.method_22904(0.4F, 0.26F, 0.15F);
            } else {
                lvt1.method_22904(0.06F, 0.26F, -0.5);
            }
        } else if (bl) {
            lvt1.method_22904(0.46F, 0.26F, 0.22F);
        } else {
            lvt1.method_22904(0.06F, 0.27F, -0.5);
        }

        lvt1.method_22907(Vector3f.field_20703.method_23214(90.0F, true));
        if (bl) {
            lvt1.method_22907(Vector3f.field_20707.method_23214(90.0F, true));
        }

        ItemStack itemStack = foxEntity.getEquippedStack(EquipmentSlot.MAINHAND);
        MinecraftClient.getInstance().getFirstPersonRenderer().renderItem(foxEntity, itemStack, ModelTransformation.Type.GROUND, false, lvt1, lvt2);
        lvt1.method_22909();
    }
}

