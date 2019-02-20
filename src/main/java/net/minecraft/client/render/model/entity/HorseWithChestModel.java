package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.living.mob.passive.animal.ChestedHorseEntity;

@Environment(EnvType.CLIENT)
public class HorseWithChestModel<T extends ChestedHorseEntity> extends HorseModel<T> {
    private final ModelPart leftChest = new ModelPart(this, 26, 21);
    private final ModelPart rightChest;

    public HorseWithChestModel(float f) {
        super(f);
        this.leftChest.addBox(-4.0F, 0.0F, -2.0F, 8, 8, 3);
        this.rightChest = new ModelPart(this, 26, 21);
        this.rightChest.addBox(-4.0F, 0.0F, -2.0F, 8, 8, 3);
        this.leftChest.rotationY = (float) (-Math.PI / 2);
        this.rightChest.rotationY = (float) (Math.PI / 2);
        this.leftChest.setPos(6.0F, -8.0F, 0.0F);
        this.rightChest.setPos(-6.0F, -8.0F, 0.0F);
        this.mainBody.addChild(this.leftChest);
        this.mainBody.addChild(this.rightChest);
    }

    @Override
    protected void addEars(ModelPart modelPart) {
        ModelPart modelPart2 = new ModelPart(this, 0, 12);
        modelPart2.addBox(-1.0F, -7.0F, 0.0F, 2, 7, 1);
        modelPart2.setPos(1.25F, -10.0F, 4.0F);
        ModelPart modelPart3 = new ModelPart(this, 0, 12);
        modelPart3.addBox(-1.0F, -7.0F, 0.0F, 2, 7, 1);
        modelPart3.setPos(-1.25F, -10.0F, 4.0F);
        modelPart2.rotationX = (float) (Math.PI / 12);
        modelPart2.rotationZ = (float) (Math.PI / 12);
        modelPart3.rotationX = (float) (Math.PI / 12);
        modelPart3.rotationZ = (float) (-Math.PI / 12);
        modelPart.addChild(modelPart2);
        modelPart.addChild(modelPart3);
    }

    public void render(T chestedHorseEntity, float f, float g, float h, float i, float j, float k) {
        if (chestedHorseEntity.hasChest()) {
            this.leftChest.visible = true;
            this.rightChest.visible = true;
        } else {
            this.leftChest.visible = false;
            this.rightChest.visible = false;
        }

        super.render(chestedHorseEntity, f, g, h, i, j, k);
    }
}

