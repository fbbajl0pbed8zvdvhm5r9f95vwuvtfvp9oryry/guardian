package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;

@Environment(EnvType.CLIENT)
class class_834$class_9984 extends Model {
    private final ModelPart field_53168;
    private final ModelPart field_53169;

    public class_834$class_9984(ModelPart modelPart) {
        super(RenderLayer::getEntityCutoutNoCull);
        this.field_53168 = modelPart;
        this.field_53169 = modelPart.getChild("lid");
    }

    public void method_62341(ShulkerBoxBlockEntity shulkerBoxBlockEntity, float f) {
        this.field_53169.setPivot(0.0F, 24.0F - shulkerBoxBlockEntity.getAnimationProgress(f) * 0.5F * 16.0F, 0.0F);
        this.field_53169.yaw = 270.0F * shulkerBoxBlockEntity.getAnimationProgress(f) * (float) (Math.PI / 180.0);
    }

    @Override
    public ModelPart getPart() {
        return this.field_53168;
    }
}

