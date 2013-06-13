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
            float var4 = 1.0F;
            int var5 = var1.getColor();
            GL11.glColor3f(var4 * SheepEntity.DYE_COLORS[var5][0], var4 * SheepEntity.DYE_COLORS[var5][1], var4 * SheepEntity.DYE_COLORS[var5][2]);
            return 1;
        } else {
            return -1;
        }
    }

    protected Identifier getTextureLocation(SheepEntity var1) {
        return SHEEP_LOCATION;
    }
}

