package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class SpiderEntityModel extends EntityModel {
    public ModelPart field_1535;
    public ModelPart field_1536;
    public ModelPart field_1537;
    public ModelPart field_1538;
    public ModelPart field_1539;
    public ModelPart field_1540;
    public ModelPart field_1541;
    public ModelPart field_1542;
    public ModelPart field_1543;
    public ModelPart field_1544;
    public ModelPart field_1545;

    public SpiderEntityModel() {
        float var1 = 0.0F;
        byte var2 = 15;
        this.field_1535 = new ModelPart(this, 32, 4);
        this.field_1535.addCuboid(-4.0F, -4.0F, -8.0F, 8, 8, 8, var1);
        this.field_1535.setPivot(0.0F, var2, -3.0F);
        this.field_1536 = new ModelPart(this, 0, 0);
        this.field_1536.addCuboid(-3.0F, -3.0F, -3.0F, 6, 6, 6, var1);
        this.field_1536.setPivot(0.0F, var2, 0.0F);
        this.field_1537 = new ModelPart(this, 0, 12);
        this.field_1537.addCuboid(-5.0F, -4.0F, -6.0F, 10, 8, 12, var1);
        this.field_1537.setPivot(0.0F, var2, 9.0F);
        this.field_1538 = new ModelPart(this, 18, 0);
        this.field_1538.addCuboid(-15.0F, -1.0F, -1.0F, 16, 2, 2, var1);
        this.field_1538.setPivot(-4.0F, var2, 2.0F);
        this.field_1539 = new ModelPart(this, 18, 0);
        this.field_1539.addCuboid(-1.0F, -1.0F, -1.0F, 16, 2, 2, var1);
        this.field_1539.setPivot(4.0F, var2, 2.0F);
        this.field_1540 = new ModelPart(this, 18, 0);
        this.field_1540.addCuboid(-15.0F, -1.0F, -1.0F, 16, 2, 2, var1);
        this.field_1540.setPivot(-4.0F, var2, 1.0F);
        this.field_1541 = new ModelPart(this, 18, 0);
        this.field_1541.addCuboid(-1.0F, -1.0F, -1.0F, 16, 2, 2, var1);
        this.field_1541.setPivot(4.0F, var2, 1.0F);
        this.field_1542 = new ModelPart(this, 18, 0);
        this.field_1542.addCuboid(-15.0F, -1.0F, -1.0F, 16, 2, 2, var1);
        this.field_1542.setPivot(-4.0F, var2, 0.0F);
        this.field_1543 = new ModelPart(this, 18, 0);
        this.field_1543.addCuboid(-1.0F, -1.0F, -1.0F, 16, 2, 2, var1);
        this.field_1543.setPivot(4.0F, var2, 0.0F);
        this.field_1544 = new ModelPart(this, 18, 0);
        this.field_1544.addCuboid(-15.0F, -1.0F, -1.0F, 16, 2, 2, var1);
        this.field_1544.setPivot(-4.0F, var2, -1.0F);
        this.field_1545 = new ModelPart(this, 18, 0);
        this.field_1545.addCuboid(-1.0F, -1.0F, -1.0F, 16, 2, 2, var1);
        this.field_1545.setPivot(4.0F, var2, -1.0F);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setAngles(var2, var3, var4, var5, var6, var7, var1);
        this.field_1535.render(var7);
        this.field_1536.render(var7);
        this.field_1537.render(var7);
        this.field_1538.render(var7);
        this.field_1539.render(var7);
        this.field_1540.render(var7);
        this.field_1541.render(var7);
        this.field_1542.render(var7);
        this.field_1543.render(var7);
        this.field_1544.render(var7);
        this.field_1545.render(var7);
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        this.field_1535.posY = var4 / (180.0F / (float)Math.PI);
        this.field_1535.posX = var5 / (180.0F / (float)Math.PI);
        float var8 = (float) (Math.PI / 4);
        this.field_1538.posZ = -var8;
        this.field_1539.posZ = var8;
        this.field_1540.posZ = -var8 * 0.74F;
        this.field_1541.posZ = var8 * 0.74F;
        this.field_1542.posZ = -var8 * 0.74F;
        this.field_1543.posZ = var8 * 0.74F;
        this.field_1544.posZ = -var8;
        this.field_1545.posZ = var8;
        float var9 = -0.0F;
        float var10 = (float) (Math.PI / 8);
        this.field_1538.posY = var10 * 2.0F + var9;
        this.field_1539.posY = -var10 * 2.0F - var9;
        this.field_1540.posY = var10 * 1.0F + var9;
        this.field_1541.posY = -var10 * 1.0F - var9;
        this.field_1542.posY = -var10 * 1.0F + var9;
        this.field_1543.posY = var10 * 1.0F - var9;
        this.field_1544.posY = -var10 * 2.0F + var9;
        this.field_1545.posY = var10 * 2.0F - var9;
        float var11 = -(MathHelper.cos(var1 * 0.6662F * 2.0F + 0.0F) * 0.4F) * var2;
        float var12 = -(MathHelper.cos(var1 * 0.6662F * 2.0F + (float) Math.PI) * 0.4F) * var2;
        float var13 = -(MathHelper.cos(var1 * 0.6662F * 2.0F + (float) (Math.PI / 2)) * 0.4F) * var2;
        float var14 = -(MathHelper.cos(var1 * 0.6662F * 2.0F + (float) (Math.PI * 3.0 / 2.0)) * 0.4F) * var2;
        float var15 = Math.abs(MathHelper.sin(var1 * 0.6662F + 0.0F) * 0.4F) * var2;
        float var16 = Math.abs(MathHelper.sin(var1 * 0.6662F + (float) Math.PI) * 0.4F) * var2;
        float var17 = Math.abs(MathHelper.sin(var1 * 0.6662F + (float) (Math.PI / 2)) * 0.4F) * var2;
        float var18 = Math.abs(MathHelper.sin(var1 * 0.6662F + (float) (Math.PI * 3.0 / 2.0)) * 0.4F) * var2;
        this.field_1538.posY += var11;
        this.field_1539.posY += -var11;
        this.field_1540.posY += var12;
        this.field_1541.posY += -var12;
        this.field_1542.posY += var13;
        this.field_1543.posY += -var13;
        this.field_1544.posY += var14;
        this.field_1545.posY += -var14;
        this.field_1538.posZ += var15;
        this.field_1539.posZ += -var15;
        this.field_1540.posZ += var16;
        this.field_1541.posZ += -var16;
        this.field_1542.posZ += var17;
        this.field_1543.posZ += -var17;
        this.field_1544.posZ += var18;
        this.field_1545.posZ += -var18;
    }
}

