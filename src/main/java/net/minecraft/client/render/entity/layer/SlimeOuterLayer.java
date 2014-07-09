package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.SlimeRenderer;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.entity.SlimeModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.SlimeEntity;

@Environment(EnvType.CLIENT)
public class SlimeOuterLayer implements EntityRenderLayer {
    private final SlimeRenderer parent;
    private final Model model = new SlimeModel(0);

    public SlimeOuterLayer(SlimeRenderer var1) {
        this.parent = var1;
    }

    public void render(SlimeEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        if (!var1.isInvisible()) {
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableNormalize();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            this.model.copyPropertiesFrom(this.parent.getModel());
            this.model.render(var1, var2, var3, var5, var6, var7, var8);
            GlStateManager.disableBlend();
            GlStateManager.disableNormalize();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

