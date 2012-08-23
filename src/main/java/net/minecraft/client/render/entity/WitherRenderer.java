package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.WitherModel;
import net.minecraft.entity.mob.monster.boss.WitherEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class WitherRenderer extends MobRenderer {
    private int handModel = ((WitherModel)this.model).maxHands();

    public WitherRenderer() {
        super(new WitherModel(), 1.0F);
    }

    public void render(WitherEntity var1, double var2, double var4, double var6, float var8, float var9) {
        EnderDragonRenderer.dragon = var1;
        int var10 = ((WitherModel)this.model).maxHands();
        if (var10 != this.handModel) {
            this.handModel = var10;
            this.model = new WitherModel();
        }

        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected void applyScale(WitherEntity var1, float var2) {
        GL11.glScalef(2.0F, 2.0F, 2.0F);
    }
}

