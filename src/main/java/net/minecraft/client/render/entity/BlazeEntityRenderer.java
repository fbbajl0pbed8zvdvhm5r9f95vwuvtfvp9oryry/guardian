package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.BlazeEntityModel;
import net.minecraft.entity.mob.BlazeEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class BlazeEntityRenderer extends MobEntityRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/blaze.png");
    private int field_2084 = ((BlazeEntityModel)this.model).method_1168();

    public BlazeEntityRenderer() {
        super(new BlazeEntityModel(), 0.5F);
    }

    public void render(BlazeEntity var1, double var2, double var4, double var6, float var8, float var9) {
        int var10 = ((BlazeEntityModel)this.model).method_1168();
        if (var10 != this.field_2084) {
            this.field_2084 = var10;
            this.model = new BlazeEntityModel();
        }

        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(BlazeEntity var1) {
        return TEXTURE;
    }
}

