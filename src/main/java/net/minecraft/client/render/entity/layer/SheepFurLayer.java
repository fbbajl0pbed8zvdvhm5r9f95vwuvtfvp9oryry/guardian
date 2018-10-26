package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.SheepRenderer;
import net.minecraft.client.render.model.entity.SheepFurModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SheepFurLayer implements EntityRenderLayer<SheepEntity> {
    private static final Identifier SHEEP_FUR_LOCATION = new Identifier("textures/entity/sheep/sheep_fur.png");
    private final SheepRenderer parent;
    private final SheepFurModel model = new SheepFurModel();

    public SheepFurLayer(SheepRenderer sheepRenderer) {
        this.parent = sheepRenderer;
    }

    public void render(SheepEntity sheepEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (!sheepEntity.isSheared() && !sheepEntity.isInvisible()) {
            this.parent.bindTexture(SHEEP_FUR_LOCATION);
            if (sheepEntity.hasCustomName() && "jeb_".equals(sheepEntity.getName().getContent())) {
                int m = 25;
                int n = sheepEntity.ticks / 25 + sheepEntity.getNetworkId();
                int o = DyeColor.values().length;
                int p = n % o;
                int q = (n + 1) % o;
                float r = (sheepEntity.ticks % 25 + h) / 25.0F;
                float[] fs = SheepEntity.getColorRgb(DyeColor.byId(p));
                float[] gs = SheepEntity.getColorRgb(DyeColor.byId(q));
                GlStateManager.m_38257475(fs[0] * (1.0F - r) + gs[0] * r, fs[1] * (1.0F - r) + gs[1] * r, fs[2] * (1.0F - r) + gs[2] * r);
            } else {
                float[] hs = SheepEntity.getColorRgb(sheepEntity.getColor());
                GlStateManager.m_38257475(hs[0], hs[1], hs[2]);
            }

            this.model.copyPropertiesFrom(this.parent.getModel());
            this.model.prepare(sheepEntity, f, g, h);
            this.model.render(sheepEntity, f, g, i, j, k, l);
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

