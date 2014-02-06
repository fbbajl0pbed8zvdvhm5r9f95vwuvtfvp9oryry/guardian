package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.SheepRenderer;
import net.minecraft.client.render.model.entity.SheepFurModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import org.lwjgl.opengl.GL11;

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
                byte var14 = 25;
                int var10 = var1.ticks / 25 + var1.getNetworkId();
                int var11 = var10 % SheepEntity.DYE_COLORS.length;
                int var12 = (var10 + 1) % SheepEntity.DYE_COLORS.length;
                float var13 = (var1.ticks % 25 + var4) / 25.0F;
                GL11.glColor3f(
                    SheepEntity.DYE_COLORS[var11][0] * (1.0F - var13) + SheepEntity.DYE_COLORS[var12][0] * var13,
                    SheepEntity.DYE_COLORS[var11][1] * (1.0F - var13) + SheepEntity.DYE_COLORS[var12][1] * var13,
                    SheepEntity.DYE_COLORS[var11][2] * (1.0F - var13) + SheepEntity.DYE_COLORS[var12][2] * var13
                );
            } else {
                int var9 = var1.getColor();
                GL11.glColor3f(SheepEntity.DYE_COLORS[var9][0], SheepEntity.DYE_COLORS[var9][1], SheepEntity.DYE_COLORS[var9][2]);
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

