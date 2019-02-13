package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.MobRenderer;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class C_44503632 extends MobRenderer<C_39394311, C_84763372<C_39394311>> {
    private static final Identifier f_33437868 = new Identifier("textures/entity/fox/fox.png");
    private static final Identifier f_22487766 = new Identifier("textures/entity/fox/fox_sleep.png");
    private static final Identifier f_10447009 = new Identifier("textures/entity/fox/snow_fox.png");
    private static final Identifier f_77303088 = new Identifier("textures/entity/fox/snow_fox_sleep.png");

    public C_44503632(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new C_84763372<>(), 0.4F);
        this.addLayer(new C_99373579(this));
    }

    protected void m_57016562(C_39394311 c_39394311, float f, float g, float h) {
        super.applyRotation(c_39394311, f, g, h);
        if (c_39394311.m_18684396() || c_39394311.m_38387856()) {
            GlStateManager.rotate(-MathHelper.m_59757993(h, c_39394311.lastPitch, c_39394311.pitch), 1.0F, 0.0F, 0.0F);
        }
    }

    @Nullable
    protected Identifier m_61383862(C_39394311 c_39394311) {
        if (c_39394311.m_47712991() == C_39394311.C_42028780.RED) {
            return c_39394311.isSleeping() ? f_22487766 : f_33437868;
        } else {
            return c_39394311.isSleeping() ? f_77303088 : f_10447009;
        }
    }
}

