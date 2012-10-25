package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class AbstractZombieModel extends BiPedModel {
    public AbstractZombieModel() {
        this(0.0F, false);
    }

    protected AbstractZombieModel(float var1, float var2, int var3, int var4) {
        super(var1, var2, var3, var4);
    }

    public AbstractZombieModel(float var1, boolean var2) {
        super(var1, 0.0F, 64, var2 ? 32 : 64);
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        super.setAngles(var1, var2, var3, var4, var5, var6, var7);
        float var8 = MathHelper.sin(this.handSwingProgress * (float) Math.PI);
        float var9 = MathHelper.sin((1.0F - (1.0F - this.handSwingProgress) * (1.0F - this.handSwingProgress)) * (float) Math.PI);
        this.field_1476.posZ = 0.0F;
        this.field_1477.posZ = 0.0F;
        this.field_1476.posY = -(0.1F - var8 * 0.6F);
        this.field_1477.posY = 0.1F - var8 * 0.6F;
        this.field_1476.posX = (float) (-Math.PI / 2);
        this.field_1477.posX = (float) (-Math.PI / 2);
        this.field_1476.posX -= var8 * 1.2F - var9 * 0.4F;
        this.field_1477.posX -= var8 * 1.2F - var9 * 0.4F;
        this.field_1476.posZ = this.field_1476.posZ + (MathHelper.cos(var3 * 0.09F) * 0.05F + 0.05F);
        this.field_1477.posZ = this.field_1477.posZ - (MathHelper.cos(var3 * 0.09F) * 0.05F + 0.05F);
        this.field_1476.posX = this.field_1476.posX + MathHelper.sin(var3 * 0.067F) * 0.05F;
        this.field_1477.posX = this.field_1477.posX - MathHelper.sin(var3 * 0.067F) * 0.05F;
    }
}

