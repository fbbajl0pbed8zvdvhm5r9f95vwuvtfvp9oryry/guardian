package net.minecraft.client.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.entity.animal.horse.AbstractHorse;

@Environment(EnvType.CLIENT)
public class ChestedHorseModel<T extends AbstractChestedHorse> extends HorseModel<T> {
    private final ModelPart boxL = new ModelPart(this, 26, 21);
    private final ModelPart boxR;

    public ChestedHorseModel(float f) {
        super(RenderType::entitySolid, f);
        this.boxL.addBox(-4.0F, 0.0F, -2.0F, 8.0F, 8.0F, 3.0F);
        this.boxR = new ModelPart(this, 26, 21);
        this.boxR.addBox(-4.0F, 0.0F, -2.0F, 8.0F, 8.0F, 3.0F);
        this.boxL.yRot = -1.5707964F;
        this.boxR.yRot = 1.5707964F;
        this.boxL.setPos(6.0F, -8.0F, 0.0F);
        this.boxR.setPos(-6.0F, -8.0F, 0.0F);
        this.body.addChild(this.boxL);
        this.body.addChild(this.boxR);
    }

    protected void addEarModels(ModelPart modelPart) {
        ModelPart modelPart2 = new ModelPart(this, 0, 12);
        modelPart2.addBox(-1.0F, -7.0F, 0.0F, 2.0F, 7.0F, 1.0F);
        modelPart2.setPos(1.25F, -10.0F, 4.0F);
        ModelPart modelPart3 = new ModelPart(this, 0, 12);
        modelPart3.addBox(-1.0F, -7.0F, 0.0F, 2.0F, 7.0F, 1.0F);
        modelPart3.setPos(-1.25F, -10.0F, 4.0F);
        modelPart2.xRot = 0.2617994F;
        modelPart2.zRot = 0.2617994F;
        modelPart3.xRot = 0.2617994F;
        modelPart3.zRot = -0.2617994F;
        modelPart.addChild(modelPart2);
        modelPart.addChild(modelPart3);
    }

    public void setupAnim(T abstractChestedHorse, float f, float g, float h, float i, float j, float k) {
        super.setupAnim((AbstractHorse)abstractChestedHorse, f, g, h, i, j, k);
        if (abstractChestedHorse.hasChest()) {
            this.boxL.visible = true;
            this.boxR.visible = true;
        } else {
            this.boxL.visible = false;
            this.boxR.visible = false;
        }

    }
}

