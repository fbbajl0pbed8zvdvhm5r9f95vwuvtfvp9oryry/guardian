package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BlazeModel extends Model {
    private final ModelPart[] rods = new ModelPart[12];
    private final ModelPart head;

    public BlazeModel() {
        for (int i = 0; i < this.rods.length; i++) {
            this.rods[i] = new ModelPart(this, 0, 16);
            this.rods[i].addBox(0.0F, 0.0F, 0.0F, 2, 8, 2);
        }

        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        this.head.render(k);

        for (ModelPart modelPart : this.rods) {
            modelPart.render(k);
        }
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        float l = h * (float) Math.PI * -0.1F;

        for (int m = 0; m < 4; m++) {
            this.rods[m].y = -2.0F + MathHelper.cos((m * 2 + h) * 0.25F);
            this.rods[m].x = MathHelper.cos(l) * 9.0F;
            this.rods[m].z = MathHelper.sin(l) * 9.0F;
            l += (float) (Math.PI / 2);
        }

        l = (float) (Math.PI / 4) + h * (float) Math.PI * 0.03F;

        for (int n = 4; n < 8; n++) {
            this.rods[n].y = 2.0F + MathHelper.cos((n * 2 + h) * 0.25F);
            this.rods[n].x = MathHelper.cos(l) * 7.0F;
            this.rods[n].z = MathHelper.sin(l) * 7.0F;
            l += (float) (Math.PI / 2);
        }

        l = 0.47123894F + h * (float) Math.PI * -0.05F;

        for (int o = 8; o < 12; o++) {
            this.rods[o].y = 11.0F + MathHelper.cos((o * 1.5F + h) * 0.5F);
            this.rods[o].x = MathHelper.cos(l) * 5.0F;
            this.rods[o].z = MathHelper.sin(l) * 5.0F;
            l += (float) (Math.PI / 2);
        }

        this.head.rotationY = i * (float) (Math.PI / 180.0);
        this.head.rotationX = j * (float) (Math.PI / 180.0);
    }
}

