package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4825;
import net.minecraft.client.render.entity.feature.HeldItemRenderer;
import net.minecraft.client.render.entity.model.AbstractZombieModel;
import net.minecraft.entity.mob.ZombiePigmanEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class ZombiePigmanEntityRenderer extends BipedEntityRenderer {
    private static final Identifier ZOMBIE_PIGMAN = new Identifier("textures/entity/zombie_pigman.png");

    public ZombiePigmanEntityRenderer(EntityRenderDispatcher var1) {
        super(var1, new AbstractZombieModel(), 0.5F, 1.0F);
        this.addFeature(new HeldItemRenderer(this));
        this.addFeature(new class_4825(this, this));
    }

    protected Identifier getTexture(ZombiePigmanEntity var1) {
        return ZOMBIE_PIGMAN;
    }
}

