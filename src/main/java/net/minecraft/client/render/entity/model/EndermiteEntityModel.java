package net.minecraft.client.render.entity.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class EndermiteEntityModel extends EntityModel {
    private static final int[][] field_10547 = new int[][]{{4, 3, 2}, {6, 4, 5}, {3, 3, 1}, {1, 2, 1}};
    private static final int[][] field_10548 = new int[][]{{0, 0}, {0, 5}, {0, 14}, {0, 18}};
    private static final int field_10549 = field_10547.length;
    private final ModelPart[] field_10550 = new ModelPart[field_10549];

    public EndermiteEntityModel() {
        float var1 = -3.5F;

        for (int var2 = 0; var2 < this.field_10550.length; var2++) {
            this.field_10550[var2] = new ModelPart(this, field_10548[var2][0], field_10548[var2][1]);
            this.field_10550[var2]
                .addCuboid(field_10547[var2][0] * -0.5F, 0.0F, field_10547[var2][2] * -0.5F, field_10547[var2][0], field_10547[var2][1], field_10547[var2][2]);
            this.field_10550[var2].setPivot(0.0F, 24 - field_10547[var2][1], var1);
            if (var2 < this.field_10550.length - 1) {
                var1 += (field_10547[var2][2] + field_10547[var2 + 1][2]) * 0.5F;
            }
        }
    }

    @Override
    public void render(Entity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.setAngles(var2, var3, var4, var5, var6, var7, var1);

        for (int var8 = 0; var8 < this.field_10550.length; var8++) {
            this.field_10550[var8].render(var7);
        }
    }

    @Override
    public void setAngles(float var1, float var2, float var3, float var4, float var5, float var6, Entity var7) {
        for (int var8 = 0; var8 < this.field_10550.length; var8++) {
            this.field_10550[var8].posY = MathHelper.cos(var3 * 0.9F + var8 * 0.15F * (float) Math.PI) * (float) Math.PI * 0.01F * (1 + Math.abs(var8 - 2));
            this.field_10550[var8].pivotX = MathHelper.sin(var3 * 0.9F + var8 * 0.15F * (float) Math.PI) * (float) Math.PI * 0.1F * Math.abs(var8 - 2);
        }
    }
}

