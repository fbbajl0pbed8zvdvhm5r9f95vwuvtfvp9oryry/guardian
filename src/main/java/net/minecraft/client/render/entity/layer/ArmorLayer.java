package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;

@Environment(EnvType.CLIENT)
public class ArmorLayer<T extends LivingEntity, M extends HumanoidModel<T>, A extends HumanoidModel<T>> extends AbstractArmorLayer<T, M, A> {
    public ArmorLayer(EntityRenderLayerParent<T, M> entityRenderLayerParent, A humanoidModel, A humanoidModel2) {
        super(entityRenderLayerParent, humanoidModel, humanoidModel2);
    }

    @Override
    protected void setVisible(A humanoidModel, EquipmentSlot equipmentSlot) {
        this.m_29846657(humanoidModel);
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

    @Override
    protected void m_29846657(A humanoidModel) {
        humanoidModel.setVisible(false);
    }
}

