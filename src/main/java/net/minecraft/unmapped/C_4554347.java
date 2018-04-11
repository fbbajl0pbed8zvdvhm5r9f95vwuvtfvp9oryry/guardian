package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_4554347 extends Model {
    private final ModelPart f_8022568;
    private final ModelPart f_7507528;
    private final ModelPart f_2199688;
    private final ModelPart f_9868797;
    private final ModelPart f_4466897;
    private final ModelPart f_6250626;
    private final ModelPart f_9275376;

    public C_4554347() {
        this.textureWidth = 32;
        this.textureHeight = 32;
        int i = 22;
        this.f_8022568 = new ModelPart(this, 0, 0);
        this.f_8022568.addBox(-1.0F, -2.0F, 0.0F, 2, 4, 7);
        this.f_8022568.setPos(0.0F, 22.0F, 0.0F);
        this.f_2199688 = new ModelPart(this, 11, 0);
        this.f_2199688.addBox(-1.0F, -2.0F, -3.0F, 2, 4, 3);
        this.f_2199688.setPos(0.0F, 22.0F, 0.0F);
        this.f_9868797 = new ModelPart(this, 0, 0);
        this.f_9868797.addBox(-1.0F, -2.0F, -1.0F, 2, 3, 1);
        this.f_9868797.setPos(0.0F, 22.0F, -3.0F);
        this.f_4466897 = new ModelPart(this, 22, 1);
        this.f_4466897.addBox(-2.0F, 0.0F, -1.0F, 2, 0, 2);
        this.f_4466897.setPos(-1.0F, 23.0F, 0.0F);
        this.f_4466897.rotationZ = (float) (-Math.PI / 4);
        this.f_6250626 = new ModelPart(this, 22, 4);
        this.f_6250626.addBox(0.0F, 0.0F, -1.0F, 2, 0, 2);
        this.f_6250626.setPos(1.0F, 23.0F, 0.0F);
        this.f_6250626.rotationZ = (float) (Math.PI / 4);
        this.f_9275376 = new ModelPart(this, 22, 3);
        this.f_9275376.addBox(0.0F, -2.0F, 0.0F, 0, 4, 4);
        this.f_9275376.setPos(0.0F, 22.0F, 7.0F);
        this.f_7507528 = new ModelPart(this, 20, -6);
        this.f_7507528.addBox(0.0F, -1.0F, -1.0F, 0, 1, 6);
        this.f_7507528.setPos(0.0F, 20.0F, 0.0F);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        this.f_8022568.render(k);
        this.f_2199688.render(k);
        this.f_9868797.render(k);
        this.f_4466897.render(k);
        this.f_6250626.render(k);
        this.f_9275376.render(k);
        this.f_7507528.render(k);
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        float l = 1.0F;
        if (!entity.isInWater()) {
            l = 1.5F;
        }

        this.f_9275376.rotationY = -l * 0.45F * MathHelper.sin(0.6F * h);
    }
}

