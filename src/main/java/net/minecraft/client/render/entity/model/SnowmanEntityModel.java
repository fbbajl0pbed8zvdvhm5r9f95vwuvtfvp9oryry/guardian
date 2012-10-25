package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class SnowmanEntityModel extends EntityModel {
    public ModelPart field_1530;
    public ModelPart field_1531;
    public ModelPart field_1532;
    public ModelPart field_1533;
    public ModelPart field_1534;

    public SnowmanEntityModel() {
        float var1 = 4.0F;
        float var2 = 0.0F;
        this.field_1532 = new ModelPart(this, 0, 0).setTextureSize(64, 64);
        this.field_1532.addCuboid(-4.0F, -8.0F, -4.0F, 8, 8, 8, var2 - 0.5F);
        this.field_1532.setPivot(0.0F, 0.0F + var1, 0.0F);
        this.field_1533 = new ModelPart(this, 32, 0).setTextureSize(64, 64);
        this.field_1533.addCuboid(-1.0F, 0.0F, -1.0F, 12, 2, 2, var2 - 0.5F);
        this.field_1533.setPivot(0.0F, 0.0F + var1 + 9.0F - 7.0F, 0.0F);
        this.field_1534 = new ModelPart(this, 32, 0).setTextureSize(64, 64);
        this.field_1534.addCuboid(-1.0F, 0.0F, -1.0F, 12, 2, 2, var2 - 0.5F);
        this.field_1534.setPivot(0.0F, 0.0F + var1 + 9.0F - 7.0F, 0.0F);
        this.field_1530 = new ModelPart(this, 0, 16).setTextureSize(64, 64);
        this.field_1530.addCuboid(-5.0F, -10.0F, -5.0F, 10, 10, 10, var2 - 0.5F);
        this.field_1530.setPivot(0.0F, 0.0F + var1 + 9.0F, 0.0F);
        this.field_1531 = new ModelPart(this, 0, 36).setTextureSize(64, 64);
        this.field_1531.addCuboid(-6.0F, -12.0F, -6.0F, 12, 12, 12, var2 - 0.5F);
        this.field_1531.setPivot(0.0F, 0.0F + var1 + 20.0F, 0.0F);
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        super.setAngles(var1, var2, var3, var4, var5, var6, var7);
        this.field_1532.posY = var4 / (180.0F / (float)Math.PI);
        this.field_1532.posX = var5 / (180.0F / (float)Math.PI);
        this.field_1530.posY = var4 / (180.0F / (float)Math.PI) * 0.25F;
        float var8 = MathHelper.sin(this.field_1530.posY);
        float var9 = MathHelper.cos(this.field_1530.posY);
        this.field_1533.posZ = 1.0F;
        this.field_1534.posZ = -1.0F;
        this.field_1533.posY = 0.0F + this.field_1530.posY;
        this.field_1534.posY = (float) Math.PI + this.field_1530.posY;
        this.field_1533.pivotX = var9 * 5.0F;
        this.field_1533.pivotZ = -var8 * 5.0F;
        this.field_1534.pivotX = -var9 * 5.0F;
        this.field_1534.pivotZ = var8 * 5.0F;
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setAngles(var2, var3, var4, var5, var6, var7, var1);
        this.field_1530.render(var7);
        this.field_1531.render(var7);
        this.field_1532.render(var7);
        this.field_1533.render(var7);
        this.field_1534.render(var7);
    }
}

