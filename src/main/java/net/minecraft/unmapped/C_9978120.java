package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_9978120 extends C_8380747<C_5466985> {
    private static final Identifier f_5952478 = new Identifier("textures/entity/illager/pillager.png");

    public C_9978120(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new C_9174773<>(0.0F, 0.0F, 64, 64), 0.5F);
        this.addLayer(new ItemInHandLayer<>(this));
    }

    protected Identifier getTextureLocation(C_5466985 c_5466985) {
        return f_5952478;
    }
}

