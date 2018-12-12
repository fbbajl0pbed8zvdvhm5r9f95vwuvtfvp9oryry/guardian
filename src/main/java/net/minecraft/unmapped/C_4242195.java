package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.MobRenderer;
import net.minecraft.client.render.model.entity.OcelotModel;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_4242195 extends MobRenderer<C_3981729, OcelotModel<C_3981729>> {
    private static final Identifier f_0507389 = new Identifier("textures/entity/cat/ocelot.png");

    public C_4242195(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new OcelotModel<>(0.0F), 0.4F);
    }

    protected Identifier getTextureLocation(C_3981729 c_3981729) {
        return f_0507389;
    }
}

