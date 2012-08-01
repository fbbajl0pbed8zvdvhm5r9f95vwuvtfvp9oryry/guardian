package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.VillagerModel;
import net.minecraft.entity.mob.passive.VillagerEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class VillagerRenderer extends MobRenderer {
    protected VillagerModel model = (VillagerModel)this.model;

    public VillagerRenderer() {
        super(new VillagerModel(0.0F), 0.5F);
    }

    protected int bindTexture(VillagerEntity var1, int var2, float var3) {
        return -1;
    }

    public void render(VillagerEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected void renderNameTag(VillagerEntity var1, double var2, double var4, double var6) {
    }

    protected void renderMore(VillagerEntity var1, float var2) {
        super.renderMore(var1, var2);
    }

    protected void applyScale(VillagerEntity var1, float var2) {
        float var3 = 0.9375F;
        if (var1.getBreedingAge() < 0) {
            var3 = (float)(var3 * 0.5);
            this.shadowSize = 0.25F;
        } else {
            this.shadowSize = 0.5F;
        }

        GL11.glScalef(var3, var3, var3);
    }
}

