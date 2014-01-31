package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.WolfRenderer;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class WolfCollarLayer implements EntityRenderLayer {
    private static final Identifier WOLF_COLLAR_LOCATION = new Identifier("textures/entity/wolf/wolf_collar.png");
    private final WolfRenderer parent;

    public WolfCollarLayer(WolfRenderer var1) {
        this.parent = var1;
    }

    public void render(WolfEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (var1.isTamed() && !var1.isInvisible()) {
            this.parent.bindTexture(WOLF_COLLAR_LOCATION);
            int var9 = var1.getCollarColor();
            GL11.glColor3f(SheepEntity.DYE_COLORS[var9][0], SheepEntity.DYE_COLORS[var9][1], SheepEntity.DYE_COLORS[var9][2]);
            this.parent.getModel().render(var1, var2, var3, var5, var6, var7, var8);
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

