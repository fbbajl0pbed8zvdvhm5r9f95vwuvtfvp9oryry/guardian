package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.mob.monster.PhantomEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_2384242;
import net.minecraft.unmapped.C_3470630;

@Environment(EnvType.CLIENT)
public class PhantomRenderer extends MobRenderer<PhantomEntity, C_3470630<PhantomEntity>> {
    private static final Identifier TEXTURE_LOCATION = new Identifier("textures/entity/phantom.png");

    public PhantomRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new C_3470630<>(), 0.75F);
        this.addLayer(new C_2384242<>(this));
    }

    protected Identifier getTextureLocation(PhantomEntity phantomEntity) {
        return TEXTURE_LOCATION;
    }

    protected void applyScale(PhantomEntity phantomEntity, float f) {
        int i = phantomEntity.getPhantomSize();
        float g = 1.0F + 0.15F * i;
        GlStateManager.scalef(g, g, g);
        GlStateManager.translatef(0.0F, 1.3125F, 0.1875F);
    }

    protected void applyRotation(PhantomEntity phantomEntity, float f, float g, float h) {
        super.applyRotation(phantomEntity, f, g, h);
        GlStateManager.rotatef(phantomEntity.pitch, 1.0F, 0.0F, 0.0F);
    }
}

