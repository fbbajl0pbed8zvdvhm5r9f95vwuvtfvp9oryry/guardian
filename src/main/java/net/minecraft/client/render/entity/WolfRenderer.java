package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class WolfRenderer extends MobRenderer {
    private static final Identifier WOLF_LOCATION = new Identifier("textures/entity/wolf/wolf.png");
    private static final Identifier TAME_WOLF_LOCATION = new Identifier("textures/entity/wolf/wolf_tame.png");
    private static final Identifier ANGRY_WOLF_LOCATION = new Identifier("textures/entity/wolf/wolf_angry.png");
    private static final Identifier WOLF_COLLAR_LOCATION = new Identifier("textures/entity/wolf/wolf_collar.png");

    public WolfRenderer(Model var1, Model var2, float var3) {
        super(var1, var3);
        this.setDecorationModel(var2);
    }

    protected float getBob(WolfEntity var1, float var2) {
        return var1.getTailBob();
    }

    protected int bindTexture(WolfEntity var1, int var2, float var3) {
        if (var2 == 0 && var1.isWet()) {
            float var6 = var1.getBrightness(var3) * var1.getShakeProgress(var3);
            this.bindTexture(WOLF_LOCATION);
            GL11.glColor3f(var6, var6, var6);
            return 1;
        } else if (var2 == 1 && var1.isTamed()) {
            this.bindTexture(WOLF_COLLAR_LOCATION);
            float var4 = 1.0F;
            int var5 = var1.getCollarColor();
            GL11.glColor3f(var4 * SheepEntity.DYE_COLORS[var5][0], var4 * SheepEntity.DYE_COLORS[var5][1], var4 * SheepEntity.DYE_COLORS[var5][2]);
            return 1;
        } else {
            return -1;
        }
    }

    protected Identifier getTextureLocation(WolfEntity var1) {
        if (var1.isTamed()) {
            return TAME_WOLF_LOCATION;
        } else {
            return var1.isAngry() ? ANGRY_WOLF_LOCATION : WOLF_LOCATION;
        }
    }
}

