package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SheepRenderer extends MobRenderer {
    private static final Identifier SHEEP_FUR_LOCATION = new Identifier("textures/entity/sheep/sheep_fur.png");
    private static final Identifier SHEEP_LOCATION = new Identifier("textures/entity/sheep/sheep.png");

    public SheepRenderer(Model var1, Model var2, float var3) {
        super(var1, var3);
        this.setDecorationModel(var2);
    }

    protected int bindTexture(SheepEntity var1, int var2, float var3) {
        if (var2 == 0 && !var1.isSheared()) {
            this.bindTexture(SHEEP_FUR_LOCATION);
            if (var1.hasCustomName() && "jeb_".equals(var1.getCustomName())) {
                byte var9 = 25;
                int var5 = var1.ticks / 25 + var1.getNetworkId();
                int var6 = var5 % SheepEntity.DYE_COLORS.length;
                int var7 = (var5 + 1) % SheepEntity.DYE_COLORS.length;
                float var8 = (var1.ticks % 25 + var3) / 25.0F;
                GL11.glColor3f(
                    SheepEntity.DYE_COLORS[var6][0] * (1.0F - var8) + SheepEntity.DYE_COLORS[var7][0] * var8,
                    SheepEntity.DYE_COLORS[var6][1] * (1.0F - var8) + SheepEntity.DYE_COLORS[var7][1] * var8,
                    SheepEntity.DYE_COLORS[var6][2] * (1.0F - var8) + SheepEntity.DYE_COLORS[var7][2] * var8
                );
            } else {
                int var4 = var1.getColor();
                GL11.glColor3f(SheepEntity.DYE_COLORS[var4][0], SheepEntity.DYE_COLORS[var4][1], SheepEntity.DYE_COLORS[var4][2]);
            }

            return 1;
        } else {
            return -1;
        }
    }

    protected Identifier getTextureLocation(SheepEntity var1) {
        return SHEEP_LOCATION;
    }
}

