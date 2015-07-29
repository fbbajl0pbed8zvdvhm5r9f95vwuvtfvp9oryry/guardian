package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.entity.EquipmentSlot;

@Environment(EnvType.CLIENT)
public class ArmorLayer extends AbstractArmorLayer<HumanoidModel> {
    public ArmorLayer(LivingEntityRenderer<?> livingEntityRenderer) {
        super(livingEntityRenderer);
    }

    @Override
    protected void hideAll() {
        this.innerModel = new HumanoidModel(0.5F);
        this.outerModel = new HumanoidModel(1.0F);
    }

    protected void setVisible(HumanoidModel humanoidModel, EquipmentSlot equipmentSlot) {
        this.setInvisible(humanoidModel);
        switch (equipmentSlot) {
            case HEAD:
                humanoidModel.head.visible = true;
                humanoidModel.hat.visible = true;
                break;
            case CHEST:
                humanoidModel.body.visible = true;
                humanoidModel.rightArm.visible = true;
                humanoidModel.leftArm.visible = true;
                break;
            case LEGS:
                humanoidModel.body.visible = true;
                humanoidModel.rightLeg.visible = true;
                humanoidModel.leftLeg.visible = true;
                break;
            case FEET:
                humanoidModel.rightLeg.visible = true;
                humanoidModel.leftLeg.visible = true;
        }
    }

    protected void setInvisible(HumanoidModel humanoidModel) {
        humanoidModel.setVisible(false);
    }
}

