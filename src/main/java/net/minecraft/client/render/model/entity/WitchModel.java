package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class WitchModel<T extends Entity> extends VillagerModel<T> {
    private boolean itemInHand;
    private final ModelPart mole = new ModelPart(this).setTextureSize(64, 128);

    public WitchModel(float f) {
        super(f, 64, 128);
        this.mole.setPos(0.0F, -2.0F, 0.0F);
        this.mole.setTextureCoords(0, 0).addBox(0.0F, 3.0F, -6.75F, 1, 1, 1, -0.25F);
        this.nose.addChild(this.mole);
        this.head.m_67659449(this.f_93718910);
        this.f_93718910 = new ModelPart(this).setTextureSize(64, 128);
        this.f_93718910.setPos(-5.0F, -10.03125F, -5.0F);
        this.f_93718910.setTextureCoords(0, 64).addBox(0.0F, 0.0F, 0.0F, 10, 2, 10);
        this.head.addChild(this.f_93718910);
        ModelPart modelPart = new ModelPart(this).setTextureSize(64, 128);
        modelPart.setPos(1.75F, -4.0F, 2.0F);
        modelPart.setTextureCoords(0, 76).addBox(0.0F, 0.0F, 0.0F, 7, 4, 7);
        modelPart.rotationX = -0.05235988F;
        modelPart.rotationZ = 0.02617994F;
        this.f_93718910.addChild(modelPart);
        ModelPart modelPart2 = new ModelPart(this).setTextureSize(64, 128);
        modelPart2.setPos(1.75F, -4.0F, 2.0F);
        modelPart2.setTextureCoords(0, 87).addBox(0.0F, 0.0F, 0.0F, 4, 4, 4);
        modelPart2.rotationX = -0.10471976F;
        modelPart2.rotationZ = 0.05235988F;
        modelPart.addChild(modelPart2);
        ModelPart modelPart3 = new ModelPart(this).setTextureSize(64, 128);
        modelPart3.setPos(1.75F, -2.0F, 2.0F);
        modelPart3.setTextureCoords(0, 95).addBox(0.0F, 0.0F, 0.0F, 1, 2, 1, 0.25F);
        modelPart3.rotationX = (float) (-Math.PI / 15);
        modelPart3.rotationZ = 0.10471976F;
        modelPart2.addChild(modelPart3);
    }

    @Override
    public void setup(T entity, float f, float g, float h, float i, float j, float k) {
        super.setup(entity, f, g, h, i, j, k);
        this.nose.translateX = 0.0F;
        this.nose.translateY = 0.0F;
        this.nose.translateZ = 0.0F;
        float l = 0.01F * (entity.getNetworkId() % 10);
        this.nose.rotationX = MathHelper.sin(entity.ticks * l) * 4.5F * (float) (Math.PI / 180.0);
        this.nose.rotationY = 0.0F;
        this.nose.rotationZ = MathHelper.cos(entity.ticks * l) * 2.5F * (float) (Math.PI / 180.0);
        if (this.itemInHand) {
            this.nose.rotationX = -0.9F;
            this.nose.translateZ = -0.09375F;
            this.nose.translateY = 0.1875F;
        }
    }

    public ModelPart getNose() {
        return this.nose;
    }

    public void setItemInHand(boolean bl) {
        this.itemInHand = bl;
    }
}

