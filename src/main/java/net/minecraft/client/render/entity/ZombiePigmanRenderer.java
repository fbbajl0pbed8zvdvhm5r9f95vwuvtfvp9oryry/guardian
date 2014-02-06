package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.model.entity.ZombieModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.ZombiePigmanEntity;

@Environment(EnvType.CLIENT)
public class ZombiePigmanRenderer extends UndeadMobRenderer {
    private static final Identifier ZOMBIE_PIGMAN_LOCATION = new Identifier("textures/entity/zombie_pigman.png");

    public ZombiePigmanRenderer(EntityRenderDispatcher var1) {
        super(var1, new ZombieModel(), 0.5F, 1.0F);
        this.addLayer(new ItemInHandLayer(this));
        this.addLayer(new ZombiePigmanRenderer__03758965(this, this));
    }

    protected Identifier getTextureLocation(ZombiePigmanEntity var1) {
        return ZOMBIE_PIGMAN_LOCATION;
    }
}

