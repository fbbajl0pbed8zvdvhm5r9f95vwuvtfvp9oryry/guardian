package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.SlimeOuterLayer;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.SlimeEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SlimeRenderer extends MobRenderer {
    private static final Identifier SLIME_LOCATION = new Identifier("textures/entity/slime/slime.png");
    private SlimeOuterLayer f_42241107 = new SlimeOuterLayer(this);

    public SlimeRenderer(EntityRenderDispatcher var1, Model var2, Model var3, float var4) {
        super(var1, var2, var4);
    }

    protected void renderLayers(SlimeEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        super.renderLayers(var1, var2, var3, var4, var5, var6, var7, var8);
        this.f_42241107.render(var1, var2, var3, var4, var5, var6, var7, var8);
    }

    protected void applyScale(SlimeEntity var1, float var2) {
        float var3 = var1.getSize();
        float var4 = (var1.lastStretch + (var1.stretch - var1.lastStretch) * var2) / (var3 * 0.5F + 1.0F);
        float var5 = 1.0F / (var4 + 1.0F);
        GL11.glScalef(var5 * var3, 1.0F / var5 * var3, var5 * var3);
    }

    protected Identifier getTextureLocation(SlimeEntity var1) {
        return SLIME_LOCATION;
    }
}

