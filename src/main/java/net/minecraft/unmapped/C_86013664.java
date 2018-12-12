package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_86013664 extends C_39814277<C_91679108> {
    private static final Identifier f_97727819 = new Identifier("textures/entity/illager/pillager.png");

    public C_86013664(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new C_93874797<>(0.0F, 0.0F, 64, 64), 0.5F);
        this.addLayer(new ItemInHandLayer<>(this));
    }

    protected Identifier m_64690365(C_91679108 c_91679108) {
        return f_97727819;
    }
}

