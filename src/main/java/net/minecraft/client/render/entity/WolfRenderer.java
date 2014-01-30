package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.WolfCollarLayer;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class WolfRenderer extends MobRenderer {
    private static final Identifier WOLF_LOCATION = new Identifier("textures/entity/wolf/wolf.png");
    private static final Identifier TAME_WOLF_LOCATION = new Identifier("textures/entity/wolf/wolf_tame.png");
    private static final Identifier ANGRY_WOLF_LOCATION = new Identifier("textures/entity/wolf/wolf_angry.png");
    private final WolfCollarLayer f_94378831 = new WolfCollarLayer(this);

    public WolfRenderer(EntityRenderDispatcher var1, Model var2, float var3) {
        super(var1, var2, var3);
    }

    protected float getBob(WolfEntity var1, float var2) {
        return var1.getTailBob();
    }

    public void render(WolfEntity var1, double var2, double var4, double var6, float var8, float var9) {
        if (var1.isWet()) {
            float var10 = var1.getBrightness(var9) * var1.getShakeProgress(var9);
            GL11.glColor3f(var10, var10, var10);
        }

        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected void renderLayers(WolfEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        super.renderLayers(var1, var2, var3, var4, var5, var6, var7, var8);
        this.f_94378831.render(var1, var2, var3, var4, var5, var6, var7, var8);
    }

    protected Identifier getTextureLocation(WolfEntity var1) {
        if (var1.isTamed()) {
            return TAME_WOLF_LOCATION;
        } else {
            return var1.isAngry() ? ANGRY_WOLF_LOCATION : WOLF_LOCATION;
        }
    }
}

