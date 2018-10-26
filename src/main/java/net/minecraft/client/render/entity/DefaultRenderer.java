package net.minecraft.client.render.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class DefaultRenderer extends EntityRenderer<Entity> {
    public DefaultRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    @Override
    public void render(Entity entity, double d, double e, double f, float g, float h) {
        GlStateManager.m_55305366();
        renderShape(entity.getShape(), d - entity.prevX, e - entity.prevY, f - entity.prevZ);
        GlStateManager.m_23590488();
        super.render(entity, d, e, f, g, h);
    }

    @Nullable
    @Override
    protected Identifier getTextureLocation(Entity entity) {
        return null;
    }
}

