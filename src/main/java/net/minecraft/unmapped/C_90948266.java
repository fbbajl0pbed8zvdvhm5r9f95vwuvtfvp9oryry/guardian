package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.MobRenderer;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_90948266 extends MobRenderer<C_22685453, C_59460553> {
    private static final Identifier f_04195766 = new Identifier("textures/entity/illager/ravager.png");

    public C_90948266(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new C_59460553(), 0.7F);
    }

    protected Identifier m_39569498(C_22685453 c_22685453) {
        return f_04195766;
    }
}

