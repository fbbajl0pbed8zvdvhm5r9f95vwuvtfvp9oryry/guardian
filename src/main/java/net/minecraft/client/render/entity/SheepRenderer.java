package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.SheepFurLayer;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;

@Environment(EnvType.CLIENT)
public class SheepRenderer extends MobRenderer {
    private static final Identifier SHEEP_LOCATION = new Identifier("textures/entity/sheep/sheep.png");
    private SheepFurLayer f_00564511 = new SheepFurLayer(this);

    public SheepRenderer(EntityRenderDispatcher var1, Model var2, float var3) {
        super(var1, var2, var3);
    }

    protected void renderLayers(SheepEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        super.renderLayers(var1, var2, var3, var4, var5, var6, var7, var8);
        this.f_00564511.render(var1, var2, var3, var4, var5, var6, var7, var8);
    }

    protected Identifier getTextureLocation(SheepEntity var1) {
        return SHEEP_LOCATION;
    }
}

