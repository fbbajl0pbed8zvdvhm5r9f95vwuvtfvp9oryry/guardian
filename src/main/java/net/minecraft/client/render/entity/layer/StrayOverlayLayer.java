package net.minecraft.client.render.entity.layer;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.entity.SkeletonModel;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.RangedAttackMob;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class StrayOverlayLayer<T extends LivingEntity & RangedAttackMob, M extends Model<T>> extends EntityRenderLayer<T, M> {
    private static final Identifier OVERLAY_LOCATION = new Identifier("textures/entity/skeleton/stray_overlay.png");
    private final SkeletonModel<T> model = new SkeletonModel<>(0.25F, true);

    public StrayOverlayLayer(EntityRenderLayerParent<T, M> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void render(T livingEntity, float f, float g, float h, float i, float j, float k, float l) {
        this.getModel().m_4059110(this.model);
        this.model.prepare(livingEntity, f, g, h);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.bindTexture(OVERLAY_LOCATION);
        this.model.render(livingEntity, f, g, i, j, k, l);
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

