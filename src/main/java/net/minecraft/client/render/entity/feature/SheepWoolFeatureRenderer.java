package net.minecraft.client.render.entity.feature;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.SheepEntityRenderer;
import net.minecraft.client.render.entity.model.SheepWoolEntityModel;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class SheepWoolFeatureRenderer implements FeatureRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/sheep/sheep_fur.png");
    private final SheepEntityRenderer sheepRenderer;
    private final SheepWoolEntityModel model = new SheepWoolEntityModel();

    public SheepWoolFeatureRenderer(SheepEntityRenderer var1) {
        this.sheepRenderer = var1;
    }

    public void render(SheepEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (!var1.isSheared() && !var1.isInvisible()) {
            this.sheepRenderer.bindTexture(TEXTURE);
            if (var1.hasCustomName() && "jeb_".equals(var1.getCustomName())) {
                byte var17 = 25;
                int var10 = var1.ticksAlive / 25 + var1.getEntityId();
                int var11 = DyeColor.values().length;
                int var12 = var10 % var11;
                int var13 = (var10 + 1) % var11;
                float var14 = (var1.ticksAlive % 25 + var4) / 25.0F;
                float[] var15 = SheepEntity.getDyedColor(DyeColor.byId(var12));
                float[] var16 = SheepEntity.getDyedColor(DyeColor.byId(var13));
                GlStateManager.color(
                    var15[0] * (1.0F - var14) + var16[0] * var14, var15[1] * (1.0F - var14) + var16[1] * var14, var15[2] * (1.0F - var14) + var16[2] * var14
                );
            } else {
                float[] var9 = SheepEntity.getDyedColor(var1.getColor());
                GlStateManager.color(var9[0], var9[1], var9[2]);
            }

            this.model.copy(this.sheepRenderer.getModel());
            this.model.animateModel(var1, var2, var3, var4);
            this.model.render(var1, var2, var3, var5, var6, var7, var8);
        }
    }

    @Override
    public boolean combineTextures() {
        return true;
    }
}

