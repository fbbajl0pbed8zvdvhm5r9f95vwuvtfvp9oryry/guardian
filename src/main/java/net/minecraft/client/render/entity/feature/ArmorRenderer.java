package net.minecraft.client.render.entity.feature;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.BiPedModel;

@Environment(EnvType.CLIENT)
public class ArmorRenderer extends ArmorFeatureRenderer {
    public ArmorRenderer(LivingEntityRenderer var1) {
        super(var1);
    }

    @Override
    protected void init() {
        this.secondLayer = new BiPedModel(0.5F);
        this.firstLayer = new BiPedModel(1.0F);
    }

    protected void setVisible(BiPedModel var1, int var2) {
        this.setVisible(var1);
        switch (var2) {
            case 1:
                var1.rightLeg.visible = true;
                var1.leftLeg.visible = true;
                break;
            case 2:
                var1.body.visible = true;
                var1.rightLeg.visible = true;
                var1.leftLeg.visible = true;
                break;
            case 3:
                var1.body.visible = true;
                var1.rightArm.visible = true;
                var1.leftArm.visible = true;
                break;
            case 4:
                var1.head.visible = true;
                var1.hat.visible = true;
        }
    }

    protected void setVisible(BiPedModel var1) {
        var1.setVisible(false);
    }
}

