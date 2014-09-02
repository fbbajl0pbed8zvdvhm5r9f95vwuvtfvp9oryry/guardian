package net.minecraft.client.render.entity.feature;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.WolfEntityRenderer;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class WolfCollarFeatureRenderer implements FeatureRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/wolf/wolf_collar.png");
    private final WolfEntityRenderer wolfRenderer;

    public WolfCollarFeatureRenderer(WolfEntityRenderer var1) {
        this.wolfRenderer = var1;
    }

    public void render(WolfEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (var1.isTamed() && !var1.isInvisible()) {
            this.wolfRenderer.bindTexture(TEXTURE);
            DyeColor var9 = DyeColor.byId(var1.getCollarColor().getId());
            float[] var10 = SheepEntity.getDyedColor(var9);
            GlStateManager.color(var10[0], var10[1], var10[2]);
            this.wolfRenderer.getModel().render(var1, var2, var3, var5, var6, var7, var8);
        }
    }

    @Override
    public boolean combineTextures() {
        return true;
    }
}

