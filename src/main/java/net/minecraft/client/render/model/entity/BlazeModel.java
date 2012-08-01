package net.minecraft.client.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BlazeModel extends Model {
    private ModelPart[] rods = new ModelPart[12];
    private ModelPart head;

    public BlazeModel() {
        for (int var1 = 0; var1 < this.rods.length; var1++) {
            this.rods[var1] = new ModelPart(this, 0, 16);
            this.rods[var1].addBox(0.0F, 0.0F, 0.0F, 2, 8, 2);
        }

        this.head = new ModelPart(this, 0, 0);
        this.head.addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8);
    }

    public int getNumberOfTopRods() {
        return 8;
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setupAnimation(var2, var3, var4, var5, var6, var7);
        this.head.render(var7);

        for (ModelPart var11 : this.rods) {
            var11.render(var7);
        }
    }

    @Override
    public void setupAnimation(float var1, float var2, float var3, float var4, float var5, float var6) {
        float var7 = var3 * (float) Math.PI * -0.1F;

        for (int var8 = 0; var8 < 4; var8++) {
            this.rods[var8].y = -2.0F + MathHelper.cos((var8 * 2 + var3) * 0.25F);
            this.rods[var8].x = MathHelper.cos(var7) * 9.0F;
            this.rods[var8].z = MathHelper.sin(var7) * 9.0F;
            var7 += (float) (Math.PI / 2);
        }

        var7 = (float) (Math.PI / 4) + var3 * (float) Math.PI * 0.03F;

        for (int var11 = 4; var11 < 8; var11++) {
            this.rods[var11].y = 2.0F + MathHelper.cos((var11 * 2 + var3) * 0.25F);
            this.rods[var11].x = MathHelper.cos(var7) * 7.0F;
            this.rods[var11].z = MathHelper.sin(var7) * 7.0F;
            var7 += (float) (Math.PI / 2);
        }

        var7 = 0.47123894F + var3 * (float) Math.PI * -0.05F;

        for (int var12 = 8; var12 < 12; var12++) {
            this.rods[var12].y = 11.0F + MathHelper.cos((var12 * 1.5F + var3) * 0.5F);
            this.rods[var12].x = MathHelper.cos(var7) * 5.0F;
            this.rods[var12].z = MathHelper.sin(var7) * 5.0F;
            var7 += (float) (Math.PI / 2);
        }

        this.head.rotationY = var4 / (180.0F / (float)Math.PI);
        this.head.rotationX = var5 / (180.0F / (float)Math.PI);
    }
}

