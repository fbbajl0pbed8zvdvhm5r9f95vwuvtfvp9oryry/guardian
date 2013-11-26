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

    protected int method_6925(SheepEntity var1, int var2, float var3) {
        if (var2 == 0 && !var1.isSheared()) {
            this.bindTexture(field_6515);
            if (var1.method_5392() && "jeb_".equals(var1.method_5391())) {
                byte var9 = 25;
                int var5 = var1.ticksAlive / 25 + var1.getEntityId();
                int var6 = var5 % SheepEntity.field_3706.length;
                int var7 = (var5 + 1) % SheepEntity.field_3706.length;
                float var8 = (var1.ticksAlive % 25 + var3) / 25.0F;
                GL11.glColor3f(
                    SheepEntity.field_3706[var6][0] * (1.0F - var8) + SheepEntity.field_3706[var7][0] * var8,
                    SheepEntity.field_3706[var6][1] * (1.0F - var8) + SheepEntity.field_3706[var7][1] * var8,
                    SheepEntity.field_3706[var6][2] * (1.0F - var8) + SheepEntity.field_3706[var7][2] * var8
                );
            } else {
                int var4 = var1.method_2866();
                GL11.glColor3f(SheepEntity.field_3706[var4][0], SheepEntity.field_3706[var4][1], SheepEntity.field_3706[var4][2]);
            }

            return 1;
        } else {
            return -1;
        }
    }

    protected Identifier getTexture(SheepEntity var1) {
        return SHEEP_TEX;
    }
}

