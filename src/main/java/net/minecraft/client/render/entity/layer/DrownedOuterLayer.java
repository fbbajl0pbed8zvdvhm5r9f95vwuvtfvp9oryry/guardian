package net.minecraft.client.render.entity.layer;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.DrownedModel;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class DrownedOuterLayer<T extends ZombieEntity> extends EntityRenderLayer<T, DrownedModel<T>> {
    private static final Identifier TEXTURE_LOCATION = new Identifier("textures/entity/zombie/drowned_outer_layer.png");
    private final DrownedModel<T> model = new DrownedModel<>(0.25F, 0.0F, 64, 64);

    public DrownedOuterLayer(EntityRenderLayerParent<T, DrownedModel<T>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void render(T zombieEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (!zombieEntity.isInvisible()) {
            this.getModel().m_4827963(this.model);
            this.model.prepare(zombieEntity, f, g, h);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.bindTexture(TEXTURE_LOCATION);
            this.model.render(zombieEntity, f, g, i, j, k, l);
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

