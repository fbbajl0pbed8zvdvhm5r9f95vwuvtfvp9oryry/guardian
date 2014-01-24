package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.passive.animal.CowEntity;

@Environment(EnvType.CLIENT)
public class CowRenderer extends MobRenderer {
    private static final Identifier COW_LOCATION = new Identifier("textures/entity/cow/cow.png");

    public CowRenderer(Model var1, float var2) {
        super(var1, var2);
    }

    protected Identifier getTextureLocation(CowEntity var1) {
        return COW_LOCATION;
    }
}

