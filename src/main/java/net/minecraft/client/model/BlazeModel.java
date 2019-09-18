package net.minecraft.client.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

@Environment(EnvType.CLIENT)
public class BlazeModel<T extends Entity> extends EntityModel<T> {
    private final ModelPart[] upperBodyParts = new ModelPart[12];
    private final ModelPart head;

    public BlazeModel() {
        for(int i = 0; i < this.upperBodyParts.length; ++i) {
            this.upperBodyParts[i] = new ModelPart(this, 0, 16);
            this.upperBodyParts[i].addBox(0.0F, 0.0F, 0.0F, 2.0F, 8.0F, 2.0F);
        }

        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F);
    }

    public void render(T entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnim(entity, f, g, h, i, j, k);
        this.head.render(k);
        ModelPart[] var8 = this.upperBodyParts;
        int var9 = var8.length;

        for(int var10 = 0; var10 < var9; ++var10) {
            ModelPart modelPart = var8[var10];
            modelPart.render(k);
        }

    }

    public void setupAnim(T entity, float f, float g, float h, float i, float j, float k) {
        float l = h * 3.1415927F * -0.1F;

        int o;
        for(o = 0; o < 4; ++o) {
            this.upperBodyParts[o].y = -2.0F + Mth.cos(((float)(o * 2) + h) * 0.25F);
            this.upperBodyParts[o].x = Mth.cos(l) * 9.0F;
            this.upperBodyParts[o].z = Mth.sin(l) * 9.0F;
            ++l;
        }

        l = 0.7853982F + h * 3.1415927F * 0.03F;

        for(o = 4; o < 8; ++o) {
            this.upperBodyParts[o].y = 2.0F + Mth.cos(((float)(o * 2) + h) * 0.25F);
            this.upperBodyParts[o].x = Mth.cos(l) * 7.0F;
            this.upperBodyParts[o].z = Mth.sin(l) * 7.0F;
            ++l;
        }

        l = 0.47123894F + h * 3.1415927F * -0.05F;

        for(o = 8; o < 12; ++o) {
            this.upperBodyParts[o].y = 11.0F + Mth.cos(((float)o * 1.5F + h) * 0.5F);
            this.upperBodyParts[o].x = Mth.cos(l) * 5.0F;
            this.upperBodyParts[o].z = Mth.sin(l) * 5.0F;
            ++l;
        }

        this.head.yRot = i * 0.017453292F;
        this.head.xRot = j * 0.017453292F;
    }
}

