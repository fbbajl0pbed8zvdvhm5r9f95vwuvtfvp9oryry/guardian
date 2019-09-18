package net.minecraft.client.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

@Environment(EnvType.CLIENT)
public class EndermiteModel<T extends Entity> extends EntityModel<T> {
    private static final int[][] BODY_SIZES = new int[][]{{4, 3, 2}, {6, 4, 5}, {3, 3, 1}, {1, 2, 1}};
    private static final int[][] BODY_TEXS = new int[][]{{0, 0}, {0, 5}, {0, 14}, {0, 18}};
    private static final int BODY_COUNT;
    private final ModelPart[] bodyParts;

    public EndermiteModel() {
        this.bodyParts = new ModelPart[BODY_COUNT];
        float f = -3.5F;

        for(int i = 0; i < this.bodyParts.length; ++i) {
            this.bodyParts[i] = new ModelPart(this, BODY_TEXS[i][0], BODY_TEXS[i][1]);
            this.bodyParts[i].addBox((float)BODY_SIZES[i][0] * -0.5F, 0.0F, (float)BODY_SIZES[i][2] * -0.5F, (float)BODY_SIZES[i][0], (float)BODY_SIZES[i][1], (float)BODY_SIZES[i][2]);
            this.bodyParts[i].setPos(0.0F, (float)(24 - BODY_SIZES[i][1]), f);
            if (i < this.bodyParts.length - 1) {
                f += (float)(BODY_SIZES[i][2] + BODY_SIZES[i + 1][2]) * 0.5F;
            }
        }

    }

    public void render(T entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnim(entity, f, g, h, i, j, k);
        ModelPart[] var8 = this.bodyParts;
        int var9 = var8.length;

        for(int var10 = 0; var10 < var9; ++var10) {
            ModelPart modelPart = var8[var10];
            modelPart.render(k);
        }

    }

    public void setupAnim(T entity, float f, float g, float h, float i, float j, float k) {
        for(int l = 0; l < this.bodyParts.length; ++l) {
            this.bodyParts[l].yRot = Mth.cos(h * 0.9F + (float)l * 0.15F * 3.1415927F) * 3.1415927F * 0.01F * (float)(1 + Math.abs(l - 2));
            this.bodyParts[l].x = Mth.sin(h * 0.9F + (float)l * 0.15F * 3.1415927F) * 3.1415927F * 0.1F * (float)Math.abs(l - 2);
        }

    }

    static {
        BODY_COUNT = BODY_SIZES.length;
    }
}

