package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class VillagerEntityModel extends EntityModel {
    public ModelPart field_1557;
    public ModelPart field_1558;
    public ModelPart field_1559;
    public ModelPart field_1560;
    public ModelPart field_1561;
    public ModelPart field_5132;

    public VillagerEntityModel(float var1) {
        this(var1, 0.0F, 64, 64);
    }

    public VillagerEntityModel(float var1, float var2, int var3, int var4) {
        this.field_1557 = new ModelPart(this).setTextureSize(var3, var4);
        this.field_1557.setPivot(0.0F, 0.0F + var2, 0.0F);
        this.field_1557.setTextureOffset(0, 0).addCuboid(-4.0F, -10.0F, -4.0F, 8, 10, 8, var1);
        this.field_5132 = new ModelPart(this).setTextureSize(var3, var4);
        this.field_5132.setPivot(0.0F, var2 - 2.0F, 0.0F);
        this.field_5132.setTextureOffset(24, 0).addCuboid(-1.0F, -1.0F, -6.0F, 2, 4, 2, var1);
        this.field_1557.add(this.field_5132);
        this.field_1558 = new ModelPart(this).setTextureSize(var3, var4);
        this.field_1558.setPivot(0.0F, 0.0F + var2, 0.0F);
        this.field_1558.setTextureOffset(16, 20).addCuboid(-4.0F, 0.0F, -3.0F, 8, 12, 6, var1);
        this.field_1558.setTextureOffset(0, 38).addCuboid(-4.0F, 0.0F, -3.0F, 8, 18, 6, var1 + 0.5F);
        this.field_1559 = new ModelPart(this).setTextureSize(var3, var4);
        this.field_1559.setPivot(0.0F, 0.0F + var2 + 2.0F, 0.0F);
        this.field_1559.setTextureOffset(44, 22).addCuboid(-8.0F, -2.0F, -2.0F, 4, 8, 4, var1);
        this.field_1559.setTextureOffset(44, 22).addCuboid(4.0F, -2.0F, -2.0F, 4, 8, 4, var1);
        this.field_1559.setTextureOffset(40, 38).addCuboid(-4.0F, 2.0F, -2.0F, 8, 4, 4, var1);
        this.field_1560 = new ModelPart(this, 0, 22).setTextureSize(var3, var4);
        this.field_1560.setPivot(-2.0F, 12.0F + var2, 0.0F);
        this.field_1560.addCuboid(-2.0F, 0.0F, -2.0F, 4, 12, 4, var1);
        this.field_1561 = new ModelPart(this, 0, 22).setTextureSize(var3, var4);
        this.field_1561.mirror = true;
        this.field_1561.setPivot(2.0F, 12.0F + var2, 0.0F);
        this.field_1561.addCuboid(-2.0F, 0.0F, -2.0F, 4, 12, 4, var1);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setAngles(var2, var3, var4, var5, var6, var7, var1);
        this.field_1557.render(var7);
        this.field_1558.render(var7);
        this.field_1560.render(var7);
        this.field_1561.render(var7);
        this.field_1559.render(var7);
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        this.field_1557.posY = var4 / (180.0F / (float)Math.PI);
        this.field_1557.posX = var5 / (180.0F / (float)Math.PI);
        this.field_1559.pivotY = 3.0F;
        this.field_1559.pivotZ = -1.0F;
        this.field_1559.posX = -0.75F;
        this.field_1560.posX = MathHelper.cos(var1 * 0.6662F) * 1.4F * var2 * 0.5F;
        this.field_1561.posX = MathHelper.cos(var1 * 0.6662F + (float) Math.PI) * 1.4F * var2 * 0.5F;
        this.field_1560.posY = 0.0F;
        this.field_1561.posY = 0.0F;
    }
}

