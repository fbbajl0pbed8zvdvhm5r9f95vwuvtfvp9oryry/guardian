package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.unmapped.C_35862624;
import net.minecraft.unmapped.C_72915612;
import net.minecraft.unmapped.C_90332747;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class VillagerModel<T extends Entity> extends Model<T> implements C_72915612, C_90332747 {
    protected final ModelPart head;
    protected ModelPart f_93718910;
    protected final ModelPart f_58477864;
    protected final ModelPart body;
    protected final ModelPart f_77020258;
    protected final ModelPart arms;
    protected final ModelPart rightLeg;
    protected final ModelPart leftLeg;
    protected final ModelPart nose;

    public VillagerModel(float f) {
        this(f, 64, 64);
    }

    public VillagerModel(float f, int i, int j) {
        float g = 0.5F;
        this.head = new ModelPart(this).setTextureSize(i, j);
        this.head.setPos(0.0F, 0.0F, 0.0F);
        this.head.setTextureCoords(0, 0).addBox(-4.0F, -10.0F, -4.0F, 8, 10, 8, f);
        this.f_93718910 = new ModelPart(this).setTextureSize(i, j);
        this.f_93718910.setPos(0.0F, 0.0F, 0.0F);
        this.f_93718910.setTextureCoords(32, 0).addBox(-4.0F, -10.0F, -4.0F, 8, 10, 8, f + 0.5F);
        this.head.addChild(this.f_93718910);
        this.f_58477864 = new ModelPart(this).setTextureSize(i, j);
        this.f_58477864.setPos(0.0F, 0.0F, 0.0F);
        this.f_58477864.setTextureCoords(30, 47).addBox(-8.0F, -8.0F, -6.0F, 16, 16, 1, f);
        this.f_58477864.rotationX = (float) (-Math.PI / 2);
        this.f_93718910.addChild(this.f_58477864);
        this.nose = new ModelPart(this).setTextureSize(i, j);
        this.nose.setPos(0.0F, -2.0F, 0.0F);
        this.nose.setTextureCoords(24, 0).addBox(-1.0F, -1.0F, -6.0F, 2, 4, 2, f);
        this.head.addChild(this.nose);
        this.body = new ModelPart(this).setTextureSize(i, j);
        this.body.setPos(0.0F, 0.0F, 0.0F);
        this.body.setTextureCoords(16, 20).addBox(-4.0F, 0.0F, -3.0F, 8, 12, 6, f);
        this.f_77020258 = new ModelPart(this).setTextureSize(i, j);
        this.f_77020258.setPos(0.0F, 0.0F, 0.0F);
        this.f_77020258.setTextureCoords(0, 38).addBox(-4.0F, 0.0F, -3.0F, 8, 18, 6, f + 0.5F);
        this.body.addChild(this.f_77020258);
        this.arms = new ModelPart(this).setTextureSize(i, j);
        this.arms.setPos(0.0F, 2.0F, 0.0F);
        this.arms.setTextureCoords(44, 22).addBox(-8.0F, -2.0F, -2.0F, 4, 8, 4, f);
        this.arms.setTextureCoords(44, 22).addBox(4.0F, -2.0F, -2.0F, 4, 8, 4, f, true);
        this.arms.setTextureCoords(40, 38).addBox(-4.0F, 2.0F, -2.0F, 8, 4, 4, f);
        this.rightLeg = new ModelPart(this, 0, 22).setTextureSize(i, j);
        this.rightLeg.setPos(-2.0F, 12.0F, 0.0F);
        this.rightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, f);
        this.leftLeg = new ModelPart(this, 0, 22).setTextureSize(i, j);
        this.leftLeg.flipped = true;
        this.leftLeg.setPos(2.0F, 12.0F, 0.0F);
        this.leftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, f);
    }

    @Override
    public void render(T entity, float f, float g, float h, float i, float j, float k) {
        this.setup(entity, f, g, h, i, j, k);
        this.head.render(k);
        this.body.render(k);
        this.rightLeg.render(k);
        this.leftLeg.render(k);
        this.arms.render(k);
    }

    @Override
    public void setup(T entity, float f, float g, float h, float i, float j, float k) {
        boolean bl = false;
        if (entity instanceof C_35862624) {
            bl = ((C_35862624)entity).m_14931057() > 0;
        }

        this.head.rotationY = i * (float) (Math.PI / 180.0);
        this.head.rotationX = j * (float) (Math.PI / 180.0);
        if (bl) {
            this.head.rotationZ = 0.3F * MathHelper.sin(0.45F * h);
            this.head.rotationX = 0.4F;
        } else {
            this.head.rotationZ = 0.0F;
        }

        this.arms.y = 3.0F;
        this.arms.z = -1.0F;
        this.arms.rotationX = -0.75F;
        this.rightLeg.rotationX = MathHelper.cos(f * 0.6662F) * 1.4F * g * 0.5F;
        this.leftLeg.rotationX = MathHelper.cos(f * 0.6662F + (float) Math.PI) * 1.4F * g * 0.5F;
        this.rightLeg.rotationY = 0.0F;
        this.leftLeg.rotationY = 0.0F;
    }

    @Override
    public ModelPart m_31005909() {
        return this.head;
    }

    @Override
    public void m_11393557(boolean bl) {
        this.head.visible = bl;
        this.f_93718910.visible = bl;
        this.f_58477864.visible = bl;
    }
}

