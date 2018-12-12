package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.MobRenderer;
import net.minecraft.client.render.model.entity.OcelotModel;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_09852625 extends MobRenderer<C_45492595, OcelotModel<C_45492595>> {
    private static final Identifier f_90770612 = new Identifier("textures/entity/cat/ocelot.png");

    public C_09852625(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new OcelotModel<>(0.0F), 0.4F);
    }

    protected Identifier m_07089346(C_45492595 c_45492595) {
        return f_90770612;
    }
}

