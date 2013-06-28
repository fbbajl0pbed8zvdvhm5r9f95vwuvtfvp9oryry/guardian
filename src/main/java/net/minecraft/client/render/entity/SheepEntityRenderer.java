package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SheepEntityRenderer extends MobEntityRenderer {
    private static final Identifier field_6515 = new Identifier("textures/entity/sheep/sheep_fur.png");
    private static final Identifier SHEEP_TEX = new Identifier("textures/entity/sheep/sheep.png");

    public SheepEntityRenderer(EntityModel var1, EntityModel var2, float var3) {
        super(var1, var3);
        this.method_5770(var2);
    }

    protected int method_1589(SheepEntity var1, int var2, float var3) {
        if (var2 == 0 && !var1.isSheared()) {
            this.bindTexture(field_6515);
            float var4 = 1.0F;
            int var5 = var1.method_2866();
            GL11.glColor3f(var4 * SheepEntity.field_3706[var5][0], var4 * SheepEntity.field_3706[var5][1], var4 * SheepEntity.field_3706[var5][2]);
            return 1;
        } else {
            return -1;
        }
    }

    protected Identifier getTexture(SheepEntity var1) {
        return SHEEP_TEX;
    }
}

