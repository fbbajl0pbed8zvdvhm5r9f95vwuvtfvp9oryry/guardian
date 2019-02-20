package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.client.render.entity.layer.EntityRenderLayerParent;
import net.minecraft.client.render.model.entity.HorseModel;
import net.minecraft.entity.living.mob.passive.animal.HorseEntity;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class C_98032888 extends EntityRenderLayer<HorseEntity, HorseModel<HorseEntity>> {
    private final HorseModel<HorseEntity> f_87073944 = new HorseModel<>(0.1F);

    public C_98032888(EntityRenderLayerParent<HorseEntity, HorseModel<HorseEntity>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void m_40038646(HorseEntity horseEntity, float f, float g, float h, float i, float j, float k, float l) {
        ItemStack itemStack = horseEntity.getArmorTier();
        if (itemStack.getItem() instanceof C_47293892) {
            C_47293892 c_47293892 = (C_47293892)itemStack.getItem();
            this.getModel().m_95427286(this.f_87073944);
            this.f_87073944.prepare(horseEntity, f, g, h);
            this.bindTexture(c_47293892.m_06029808());
            if (c_47293892 instanceof C_63588017) {
                int m = ((C_63588017)c_47293892).getColor(itemStack);
                float n = (m >> 16 & 0xFF) / 255.0F;
                float o = (m >> 8 & 0xFF) / 255.0F;
                float p = (m & 0xFF) / 255.0F;
                GlStateManager.color(n, o, p, 1.0F);
                this.f_87073944.render(horseEntity, f, g, i, j, k, l);
                return;
            }

            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.f_87073944.render(horseEntity, f, g, i, j, k, l);
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

