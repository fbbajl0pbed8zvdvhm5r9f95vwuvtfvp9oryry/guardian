package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.model.entity.MagmaCubeModel;
import net.minecraft.entity.mob.monster.MagmaCubeEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class MagmaCubeRenderer extends MobRenderer<MagmaCubeEntity> {
    private int type = ((MagmaCubeModel)this.model).getVersion();

    public MagmaCubeRenderer() {
        super(new MagmaCubeModel(), 0.25F);
    }

    public void render(MagmaCubeEntity var1, double var2, double var4, double var6, float var8, float var9) {
        int var10 = ((MagmaCubeModel)this.model).getVersion();
        if (var10 != this.type) {
            this.type = var10;
            this.model = new MagmaCubeModel();
            Minecraft.getInstance().getLogger().info("Loaded new lava slime model");
        }

        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected void applyScale(MagmaCubeEntity var1, float var2) {
        int var3 = var1.getSize();
        float var4 = (var1.lastStretch + (var1.stretch - var1.lastStretch) * var2) / (var3 * 0.5F + 1.0F);
        float var5 = 1.0F / (var4 + 1.0F);
        float var6 = var3;
        GL11.glScalef(var5 * var6, 1.0F / var5 * var6, var5 * var6);
    }
}

