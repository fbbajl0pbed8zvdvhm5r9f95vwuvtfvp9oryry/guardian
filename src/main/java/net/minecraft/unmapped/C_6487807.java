package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.MobRenderer;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_6487807 extends MobRenderer<C_9609197, C_1698288> {
    private static final Identifier f_9503837 = new Identifier("textures/entity/illager/ravager.png");

    public C_6487807(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new C_1698288(), 1.1F);
    }

    protected Identifier getTextureLocation(C_9609197 c_9609197) {
        return f_9503837;
    }
}

