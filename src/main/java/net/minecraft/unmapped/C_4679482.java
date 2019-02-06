package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.MobRenderer;
import net.minecraft.client.render.entity.layer.WornSkullLayer;
import net.minecraft.client.render.model.entity.VillagerModel;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_4679482 extends MobRenderer<C_0124228, VillagerModel<C_0124228>> {
    private static final Identifier f_9814391 = new Identifier("textures/entity/wandering_trader.png");

    public C_4679482(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new VillagerModel<>(0.0F), 0.5F);
        this.addLayer(new WornSkullLayer<>(this));
        this.addLayer(new C_4701402<>(this));
    }

    protected Identifier getTextureLocation(C_0124228 c_0124228) {
        return f_9814391;
    }

    protected void applyScale(C_0124228 c_0124228, float f) {
        float g = 0.9375F;
        GlStateManager.scalef(0.9375F, 0.9375F, 0.9375F);
    }
}

