package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class WitchEntityModel extends VillagerEntityModel {
    public boolean field_5133 = false;
    private ModelPart field_5134 = new ModelPart(this).setTextureSize(64, 128);
    private ModelPart field_5135;

    public WitchEntityModel(float var1) {
        super(var1, 0.0F, 64, 128);
        this.field_5134.setPivot(0.0F, -2.0F, 0.0F);
        this.field_5134.setTextureOffset(0, 0).addCuboid(0.0F, 3.0F, -6.75F, 1, 1, 1, -0.25F);
        this.field_5132.add(this.field_5134);
        this.field_5135 = new ModelPart(this).setTextureSize(64, 128);
        this.field_5135.setPivot(-5.0F, -10.03125F, -5.0F);
        this.field_5135.setTextureOffset(0, 64).addCuboid(0.0F, 0.0F, 0.0F, 10, 2, 10);
        this.field_1557.add(this.field_5135);
        ModelPart var2 = new ModelPart(this).setTextureSize(64, 128);
        var2.setPivot(1.75F, -4.0F, 2.0F);
        var2.setTextureOffset(0, 76).addCuboid(0.0F, 0.0F, 0.0F, 7, 4, 7);
        var2.posX = -0.05235988F;
        var2.posZ = 0.02617994F;
        this.field_5135.add(var2);
        ModelPart var3 = new ModelPart(this).setTextureSize(64, 128);
        var3.setPivot(1.75F, -4.0F, 2.0F);
        var3.setTextureOffset(0, 87).addCuboid(0.0F, 0.0F, 0.0F, 4, 4, 4);
        var3.posX = -0.10471976F;
        var3.posZ = 0.05235988F;
        var2.add(var3);
        ModelPart var4 = new ModelPart(this).setTextureSize(64, 128);
        var4.setPivot(1.75F, -2.0F, 2.0F);
        var4.setTextureOffset(0, 95).addCuboid(0.0F, 0.0F, 0.0F, 1, 2, 1, 0.25F);
        var4.posX = (float) (-Math.PI / 15);
        var4.posZ = 0.10471976F;
        var3.add(var4);
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        super.setAngles(var1, var2, var3, var4, var5, var6, var7);
        this.field_5132.offsetX = this.field_5132.offsetY = this.field_5132.offsetZ = 0.0F;
        float var8 = 0.01F * (var7.id % 10);
        this.field_5132.posX = MathHelper.sin(var7.ticksAlive * var8) * 4.5F * (float) Math.PI / 180.0F;
        this.field_5132.posY = 0.0F;
        this.field_5132.posZ = MathHelper.cos(var7.ticksAlive * var8) * 2.5F * (float) Math.PI / 180.0F;
        if (this.field_5133) {
            this.field_5132.posX = -0.9F;
            this.field_5132.offsetZ = -0.09375F;
            this.field_5132.offsetY = 0.1875F;
        }
    }

    public int method_4275() {
        return 0;
    }
}

