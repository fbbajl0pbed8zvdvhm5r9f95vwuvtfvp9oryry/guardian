package net.minecraft.client.render.entity.feature;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.block.BlockRenderLayer;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.ShulkerEntityRenderer;
import net.minecraft.client.render.entity.model.ShulkerEntityModel;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.entity.mob.ShulkerEntity;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class ShulkerSomethingFeatureRenderer extends FeatureRenderer<ShulkerEntity, ShulkerEntityModel<ShulkerEntity>> {
    public ShulkerSomethingFeatureRenderer(FeatureRendererContext<ShulkerEntity, ShulkerEntityModel<ShulkerEntity>> featureRendererContext) {
        super(featureRendererContext);
    }

    public void method_4115(class_4587 lvt1, class_4597 lvt2, int i, ShulkerEntity shulkerEntity, float f, float g, float h, float j, float k, float l, float m) {
        lvt1.method_22903();
        switch (shulkerEntity.getAttachedFace()) {
            case DOWN:
            default:
                break;
            case EAST:
                lvt1.method_22907(Vector3f.field_20707.method_23214(90.0F, true));
                lvt1.method_22907(Vector3f.field_20703.method_23214(90.0F, true));
                lvt1.method_22904(1.0, -1.0, 0.0);
                lvt1.method_22907(Vector3f.field_20705.method_23214(180.0F, true));
                break;
            case WEST:
                lvt1.method_22907(Vector3f.field_20707.method_23214(-90.0F, true));
                lvt1.method_22907(Vector3f.field_20703.method_23214(90.0F, true));
                lvt1.method_22904(-1.0, -1.0, 0.0);
                lvt1.method_22907(Vector3f.field_20705.method_23214(180.0F, true));
                break;
            case NORTH:
                lvt1.method_22907(Vector3f.field_20703.method_23214(90.0F, true));
                lvt1.method_22904(0.0, -1.0, -1.0);
                break;
            case SOUTH:
                lvt1.method_22907(Vector3f.field_20707.method_23214(180.0F, true));
                lvt1.method_22907(Vector3f.field_20703.method_23214(90.0F, true));
                lvt1.method_22904(0.0, -1.0, 1.0);
                break;
            case UP:
                lvt1.method_22907(Vector3f.field_20703.method_23214(180.0F, true));
                lvt1.method_22904(0.0, -2.0, 0.0);
        }

        ModelPart modelPart = this.getModel().method_2830();
        modelPart.yaw = k * (float) (Math.PI / 180.0);
        modelPart.pitch = l * (float) (Math.PI / 180.0);
        DyeColor dyeColor = shulkerEntity.getColor();
        Identifier identifier;
        if (dyeColor == null) {
            identifier = ShulkerEntityRenderer.SKIN;
        } else {
            identifier = ShulkerEntityRenderer.SKIN_COLOR[dyeColor.getId()];
        }

        class_4588 lvt15 = lvt2.getBuffer(BlockRenderLayer.method_23017(identifier));
        LivingEntityRenderer.method_23184(shulkerEntity, lvt15, 0.0F);
        modelPart.method_22698(lvt1, lvt15, m, i, null);
        lvt15.method_22923();
        lvt1.method_22909();
    }
}

