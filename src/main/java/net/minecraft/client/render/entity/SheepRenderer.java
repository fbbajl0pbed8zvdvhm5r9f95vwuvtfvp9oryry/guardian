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

    public SheepRenderer(EntityRenderDispatcher var1, Model var2, float var3) {
        super(var1, var2, var3);
        this.addLayer(new SheepFurLayer(this));
    }

    protected Identifier getTextureLocation(SheepEntity var1) {
        return SHEEP_LOCATION;
    }
}

