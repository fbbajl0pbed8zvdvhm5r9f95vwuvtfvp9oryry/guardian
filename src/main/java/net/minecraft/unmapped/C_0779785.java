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
public class C_0779785 extends EntityRenderLayer<HorseEntity, HorseModel<HorseEntity>> {
    private final HorseModel<HorseEntity> f_8361653 = new HorseModel<>(0.1F);

    public C_0779785(EntityRenderLayerParent<HorseEntity, HorseModel<HorseEntity>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void render(HorseEntity horseEntity, float f, float g, float h, float i, float j, float k, float l) {
        ItemStack itemStack = horseEntity.getArmorTier();
        if (itemStack.getItem() instanceof C_1872419) {
            C_1872419 c_1872419 = (C_1872419)itemStack.getItem();
            this.getModel().m_4059110(this.f_8361653);
            this.f_8361653.prepare(horseEntity, f, g, h);
            this.bindTexture(c_1872419.m_2775234());
            if (c_1872419 instanceof C_7117037) {
                int m = ((C_7117037)c_1872419).getColor(itemStack);
                float n = (m >> 16 & 0xFF) / 255.0F;
                float o = (m >> 8 & 0xFF) / 255.0F;
                float p = (m & 0xFF) / 255.0F;
                GlStateManager.color4f(n, o, p, 1.0F);
                this.f_8361653.render(horseEntity, f, g, i, j, k, l);
                return;
            }

            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.f_8361653.render(horseEntity, f, g, i, j, k, l);
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

