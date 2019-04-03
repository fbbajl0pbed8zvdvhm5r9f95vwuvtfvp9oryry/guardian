package net.minecraft.client.render.model.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.LivingEntity;

@Environment(EnvType.CLIENT)
public class PlayerModel<T extends LivingEntity> extends HumanoidModel<T> {
    public final ModelPart leftSleeve;
    public final ModelPart rightSleeve;
    public final ModelPart leftPants;
    public final ModelPart rightPants;
    public final ModelPart jacket;
    private final ModelPart cape;
    private final ModelPart ears;
    private final boolean thinArms;

    public PlayerModel(float f, boolean bl) {
        super(f, 0.0F, 64, 64);
        this.thinArms = bl;
        this.ears = new ModelPart(this, 24, 0);
        this.ears.addBox(-3.0F, -6.0F, -1.0F, 6, 6, 1, f);
        this.cape = new ModelPart(this, 0, 0);
        this.cape.setTextureSize(64, 32);
        this.cape.addBox(-5.0F, 0.0F, -1.0F, 10, 16, 1, f);
        if (bl) {
            this.leftArm = new ModelPart(this, 32, 48);
            this.leftArm.addBox(-1.0F, -2.0F, -2.0F, 3, 12, 4, f);
            this.leftArm.setPos(5.0F, 2.5F, 0.0F);
            this.rightArm = new ModelPart(this, 40, 16);
            this.rightArm.addBox(-2.0F, -2.0F, -2.0F, 3, 12, 4, f);
            this.rightArm.setPos(-5.0F, 2.5F, 0.0F);
            this.leftSleeve = new ModelPart(this, 48, 48);
            this.leftSleeve.addBox(-1.0F, -2.0F, -2.0F, 3, 12, 4, f + 0.25F);
            this.leftSleeve.setPos(5.0F, 2.5F, 0.0F);
            this.rightSleeve = new ModelPart(this, 40, 32);
            this.rightSleeve.addBox(-2.0F, -2.0F, -2.0F, 3, 12, 4, f + 0.25F);
            this.rightSleeve.setPos(-5.0F, 2.5F, 10.0F);
        } else {
            this.leftArm = new ModelPart(this, 32, 48);
            this.leftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, f);
            this.leftArm.setPos(5.0F, 2.0F, 0.0F);
            this.leftSleeve = new ModelPart(this, 48, 48);
            this.leftSleeve.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, f + 0.25F);
            this.leftSleeve.setPos(5.0F, 2.0F, 0.0F);
            this.rightSleeve = new ModelPart(this, 40, 32);
            this.rightSleeve.addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, f + 0.25F);
            this.rightSleeve.setPos(-5.0F, 2.0F, 10.0F);
        }

        this.leftLeg = new ModelPart(this, 16, 48);
        this.leftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, f);
        this.leftLeg.setPos(1.9F, 12.0F, 0.0F);
        this.leftPants = new ModelPart(this, 0, 48);
        this.leftPants.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, f + 0.25F);
        this.leftPants.setPos(1.9F, 12.0F, 0.0F);
        this.rightPants = new ModelPart(this, 0, 32);
        this.rightPants.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, f + 0.25F);
        this.rightPants.setPos(-1.9F, 12.0F, 0.0F);
        this.jacket = new ModelPart(this, 16, 32);
        this.jacket.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, f + 0.25F);
        this.jacket.setPos(0.0F, 0.0F, 0.0F);
    }

    @Override
    public void render(T livingEntity, float f, float g, float h, float i, float j, float k) {
        super.render(livingEntity, f, g, h, i, j, k);
        GlStateManager.pushMatrix();
        if (this.isBaby) {
            float l = 2.0F;
            GlStateManager.scale(0.5F, 0.5F, 0.5F);
            GlStateManager.translate(0.0F, 24.0F * k, 0.0F);
            this.leftPants.render(k);
            this.rightPants.render(k);
            this.leftSleeve.render(k);
            this.rightSleeve.render(k);
            this.jacket.render(k);
        } else {
            if (livingEntity.m_63723874()) {
                GlStateManager.translate(0.0F, 0.2F, 0.0F);
            }

            this.leftPants.render(k);
            this.rightPants.render(k);
            this.leftSleeve.render(k);
            this.rightSleeve.render(k);
            this.jacket.render(k);
        }

        GlStateManager.popMatrix();
    }

    public void renderEars(float f) {
        this.ears.m_77517850(this.head);
        this.ears.x = 0.0F;
        this.ears.y = 0.0F;
        this.ears.render(f);
    }

    public void renderCape(float f) {
        this.cape.render(f);
    }

    @Override
    public void setup(T livingEntity, float f, float g, float h, float i, float j, float k) {
        super.setup(livingEntity, f, g, h, i, j, k);
        this.leftPants.m_77517850(this.leftLeg);
        this.rightPants.m_77517850(this.rightLeg);
        this.leftSleeve.m_77517850(this.leftArm);
        this.rightSleeve.m_77517850(this.rightArm);
        this.jacket.m_77517850(this.body);
        if (livingEntity.m_63723874()) {
            this.cape.y = 2.0F;
        } else {
            this.cape.y = 0.0F;
        }
    }

    @Override
    public void setVisible(boolean bl) {
        super.setVisible(bl);
        this.leftSleeve.visible = bl;
        this.rightSleeve.visible = bl;
        this.leftPants.visible = bl;
        this.rightPants.visible = bl;
        this.jacket.visible = bl;
        this.cape.visible = bl;
        this.ears.visible = bl;
    }

    @Override
    public void translateArm(float f, Arm arm) {
        ModelPart modelPart = this.getArmModel(arm);
        if (this.thinArms) {
            float g = 0.5F * (arm == Arm.RIGHT ? 1 : -1);
            modelPart.x += g;
            modelPart.transform(f);
            modelPart.x -= g;
        } else {
            modelPart.transform(f);
        }
    }
}

