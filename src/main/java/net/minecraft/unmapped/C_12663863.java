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
public class C_12663863 extends MobRenderer<C_19852238, VillagerModel<C_19852238>> {
    private static final Identifier f_44210575 = new Identifier("textures/entity/wandering_trader.png");

    public C_12663863(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new VillagerModel<>(0.0F), 0.5F);
        this.addLayer(new WornSkullLayer<>(this));
        this.addLayer(new C_05101906<>(this));
    }

    protected Identifier m_52184474(C_19852238 c_19852238) {
        return f_44210575;
    }

    protected void m_77888314(C_19852238 c_19852238, float f) {
        float g = 0.9375F;
        GlStateManager.scale(0.9375F, 0.9375F, 0.9375F);
    }
}

