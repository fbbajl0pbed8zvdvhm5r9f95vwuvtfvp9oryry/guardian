package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.DolphinModel;
import net.minecraft.entity.living.mob.water.DolphinEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_53254330;

@Environment(EnvType.CLIENT)
public class DolphinRenderer extends MobRenderer<DolphinEntity, DolphinModel<DolphinEntity>> {
    private static final Identifier TEXTURE_LOCATION = new Identifier("textures/entity/dolphin.png");

    public DolphinRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new DolphinModel<>(), 0.7F);
        this.addLayer(new C_53254330(this));
    }

    protected Identifier getTextureLocation(DolphinEntity dolphinEntity) {
        return TEXTURE_LOCATION;
    }

    protected void applyScale(DolphinEntity dolphinEntity, float f) {
        float g = 1.0F;
        GlStateManager.scale(1.0F, 1.0F, 1.0F);
    }

    protected void applyRotation(DolphinEntity dolphinEntity, float f, float g, float h) {
        super.applyRotation(dolphinEntity, f, g, h);
    }
}

