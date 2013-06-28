package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class PigEntityRenderer extends MobEntityRenderer {
    private static final Identifier field_6512 = new Identifier("textures/entity/pig/pig_saddle.png");
    private static final Identifier PIG_TEX = new Identifier("textures/entity/pig/pig.png");

    public PigEntityRenderer(EntityModel var1, EntityModel var2, float var3) {
        super(var1, var3);
        this.method_5770(var2);
    }

    protected int method_1579(PigEntity var1, int var2, float var3) {
        if (var2 == 0 && var1.isSaddled()) {
            this.bindTexture(field_6512);
            return 1;
        } else {
            return -1;
        }
    }

    protected Identifier getTexture(PigEntity var1) {
        return PIG_TEX;
    }
}

