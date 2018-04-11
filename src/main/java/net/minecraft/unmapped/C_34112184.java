package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_34112184 extends Model {
    private final ModelPart f_20478869;
    private final ModelPart f_08430480;
    private final ModelPart f_88745584;
    private final ModelPart f_50483394;
    private final ModelPart f_29668777;
    private final ModelPart f_54198261;
    private final ModelPart f_42623015;

    public C_34112184() {
        this.textureWidth = 32;
        this.textureHeight = 32;
        int i = 22;
        this.f_20478869 = new ModelPart(this, 0, 0);
        this.f_20478869.addBox(-1.0F, -2.0F, 0.0F, 2, 4, 7);
        this.f_20478869.setPos(0.0F, 22.0F, 0.0F);
        this.f_88745584 = new ModelPart(this, 11, 0);
        this.f_88745584.addBox(-1.0F, -2.0F, -3.0F, 2, 4, 3);
        this.f_88745584.setPos(0.0F, 22.0F, 0.0F);
        this.f_50483394 = new ModelPart(this, 0, 0);
        this.f_50483394.addBox(-1.0F, -2.0F, -1.0F, 2, 3, 1);
        this.f_50483394.setPos(0.0F, 22.0F, -3.0F);
        this.f_29668777 = new ModelPart(this, 22, 1);
        this.f_29668777.addBox(-2.0F, 0.0F, -1.0F, 2, 0, 2);
        this.f_29668777.setPos(-1.0F, 23.0F, 0.0F);
        this.f_29668777.rotationZ = (float) (-Math.PI / 4);
        this.f_54198261 = new ModelPart(this, 22, 4);
        this.f_54198261.addBox(0.0F, 0.0F, -1.0F, 2, 0, 2);
        this.f_54198261.setPos(1.0F, 23.0F, 0.0F);
        this.f_54198261.rotationZ = (float) (Math.PI / 4);
        this.f_42623015 = new ModelPart(this, 22, 3);
        this.f_42623015.addBox(0.0F, -2.0F, 0.0F, 0, 4, 4);
        this.f_42623015.setPos(0.0F, 22.0F, 7.0F);
        this.f_08430480 = new ModelPart(this, 20, -6);
        this.f_08430480.addBox(0.0F, -1.0F, -1.0F, 0, 1, 6);
        this.f_08430480.setPos(0.0F, 20.0F, 0.0F);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        this.f_20478869.render(k);
        this.f_88745584.render(k);
        this.f_50483394.render(k);
        this.f_29668777.render(k);
        this.f_54198261.render(k);
        this.f_42623015.render(k);
        this.f_08430480.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        float l = 1.0F;
        if (!entity.isInWater()) {
            l = 1.5F;
        }

        this.f_42623015.rotationY = -l * 0.45F * MathHelper.sin(0.6F * h);
    }
}

