package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.WolfRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.resource.Identifier;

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
            DyeColor var9 = DyeColor.byId(var1.getCollarColor().getId());
            float[] var10 = SheepEntity.getColorRgb(var9);
            GlStateManager.color3f(var10[0], var10[1], var10[2]);
            this.parent.getModel().render(var1, var2, var3, var5, var6, var7, var8);
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

