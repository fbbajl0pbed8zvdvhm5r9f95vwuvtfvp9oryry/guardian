package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.model.entity.HumanoidModel;

@Environment(EnvType.CLIENT)
public class ArmorLayer extends AbstractArmorLayer {
    public ArmorLayer(LivingEntityRenderer var1) {
        super(var1);
    }

    @Override
    protected void hideAll() {
        this.innerModel = new HumanoidModel(0.5F);
        this.outerModel = new HumanoidModel(1.0F);
    }

    protected void setVisible(HumanoidModel var1, int var2) {
        this.setInvisible(var1);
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

    protected void setInvisible(HumanoidModel var1) {
        var1.setVisible(false);
    }
}

