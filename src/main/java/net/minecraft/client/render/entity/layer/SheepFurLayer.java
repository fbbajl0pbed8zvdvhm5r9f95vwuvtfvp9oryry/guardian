package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.SheepRenderer;
import net.minecraft.client.render.model.entity.SheepFurModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SheepFurLayer implements EntityRenderLayer {
    private static final Identifier SHEEP_FUR_LOCATION = new Identifier("textures/entity/sheep/sheep_fur.png");
    private final SheepRenderer parent;
    private final SheepFurModel model = new SheepFurModel();

    public SheepFurLayer(SheepRenderer var1) {
        this.parent = var1;
    }

    public void render(SheepEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (!var1.isSheared() && !var1.isInvisible()) {
            this.parent.bindTexture(SHEEP_FUR_LOCATION);
            if (var1.hasCustomName() && "jeb_".equals(var1.getCustomName())) {
                byte var17 = 25;
                int var10 = var1.ticks / 25 + var1.getNetworkId();
                int var11 = DyeColor.values().length;
                int var12 = var10 % var11;
                int var13 = (var10 + 1) % var11;
                float var14 = (var1.ticks % 25 + var4) / 25.0F;
                float[] var15 = SheepEntity.getColorRgb(DyeColor.byId(var12));
                float[] var16 = SheepEntity.getColorRgb(DyeColor.byId(var13));
                GlStateManager.color3f(
                    var15[0] * (1.0F - var14) + var16[0] * var14, var15[1] * (1.0F - var14) + var16[1] * var14, var15[2] * (1.0F - var14) + var16[2] * var14
                );
            } else {
                float[] var9 = SheepEntity.getColorRgb(var1.getColor());
                GlStateManager.color3f(var9[0], var9[1], var9[2]);
            }

            this.model.copyPropertiesFrom(this.parent.getModel());
            this.model.prepare(var1, var2, var3, var4);
            this.model.render(var1, var2, var3, var5, var6, var7, var8);
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

