package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class SilverfishEntityModel extends EntityModel {
    private ModelPart[] field_1521;
    private ModelPart[] field_1522;
    private float[] field_1523 = new float[7];
    private static final int[][] field_1524 = new int[][]{{3, 2, 2}, {4, 3, 2}, {6, 4, 3}, {3, 3, 3}, {2, 2, 3}, {2, 1, 2}, {1, 1, 2}};
    private static final int[][] field_1525 = new int[][]{{0, 0}, {0, 4}, {0, 9}, {0, 16}, {0, 22}, {11, 0}, {13, 4}};

    public SilverfishEntityModel() {
        this.field_1521 = new ModelPart[7];
        float var1 = -3.5F;

        for (int var2 = 0; var2 < this.field_1521.length; var2++) {
            this.field_1521[var2] = new ModelPart(this, field_1525[var2][0], field_1525[var2][1]);
            this.field_1521[var2]
                .addCuboid(field_1524[var2][0] * -0.5F, 0.0F, field_1524[var2][2] * -0.5F, field_1524[var2][0], field_1524[var2][1], field_1524[var2][2]);
            this.field_1521[var2].setPivot(0.0F, 24 - field_1524[var2][1], var1);
            this.field_1523[var2] = var1;
            if (var2 < this.field_1521.length - 1) {
                var1 += (field_1524[var2][2] + field_1524[var2 + 1][2]) * 0.5F;
            }
        }

        this.field_1522 = new ModelPart[3];
        this.field_1522[0] = new ModelPart(this, 20, 0);
        this.field_1522[0].addCuboid(-5.0F, 0.0F, field_1524[2][2] * -0.5F, 10, 8, field_1524[2][2]);
        this.field_1522[0].setPivot(0.0F, 16.0F, this.field_1523[2]);
        this.field_1522[1] = new ModelPart(this, 20, 11);
        this.field_1522[1].addCuboid(-3.0F, 0.0F, field_1524[4][2] * -0.5F, 6, 4, field_1524[4][2]);
        this.field_1522[1].setPivot(0.0F, 20.0F, this.field_1523[4]);
        this.field_1522[2] = new ModelPart(this, 20, 18);
        this.field_1522[2].addCuboid(-3.0F, 0.0F, field_1524[4][2] * -0.5F, 6, 5, field_1524[1][2]);
        this.field_1522[2].setPivot(0.0F, 19.0F, this.field_1523[1]);
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setAngles(var2, var3, var4, var5, var6, var7, var1);

        for (int var8 = 0; var8 < this.field_1521.length; var8++) {
            this.field_1521[var8].render(var7);
        }

        for (int var9 = 0; var9 < this.field_1522.length; var9++) {
            this.field_1522[var9].render(var7);
        }
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        for (int var8 = 0; var8 < this.field_1521.length; var8++) {
            this.field_1521[var8].posY = MathHelper.cos(var3 * 0.9F + var8 * 0.15F * (float) Math.PI) * (float) Math.PI * 0.05F * (1 + Math.abs(var8 - 2));
            this.field_1521[var8].pivotX = MathHelper.sin(var3 * 0.9F + var8 * 0.15F * (float) Math.PI) * (float) Math.PI * 0.2F * Math.abs(var8 - 2);
        }

        this.field_1522[0].posY = this.field_1521[2].posY;
        this.field_1522[1].posY = this.field_1521[4].posY;
        this.field_1522[1].pivotX = this.field_1521[4].pivotX;
        this.field_1522[2].posY = this.field_1521[1].posY;
        this.field_1522[2].pivotX = this.field_1521[1].pivotX;
    }
}

