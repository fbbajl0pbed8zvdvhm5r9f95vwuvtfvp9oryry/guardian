package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ArmorLayer;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.entity.living.mob.monster.GiantEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_15285452;

@Environment(EnvType.CLIENT)
public class GiantRenderer extends MobRenderer<GiantEntity, HumanoidModel<GiantEntity>> {
    private static final Identifier ZOMBIE_LOCATION = new Identifier("textures/entity/zombie/zombie.png");
    private final float scale;

    public GiantRenderer(EntityRenderDispatcher entityRenderDispatcher, float f) {
        super(entityRenderDispatcher, new C_15285452(), 0.5F * f);
        this.scale = f;
        this.addLayer(new ItemInHandLayer<>(this));
        this.addLayer(new ArmorLayer<>(this, new C_15285452(0.5F, true), new C_15285452(1.0F, true)));
    }

    protected void applyScale(GiantEntity giantEntity, float f) {
        GlStateManager.scale(this.scale, this.scale, this.scale);
    }

    protected Identifier getTextureLocation(GiantEntity giantEntity) {
        return ZOMBIE_LOCATION;
    }
}

