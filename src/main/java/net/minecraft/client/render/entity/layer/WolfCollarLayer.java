package net.minecraft.client.render.entity.layer;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.WolfModel;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class WolfCollarLayer extends EntityRenderLayer<WolfEntity, WolfModel<WolfEntity>> {
    private static final Identifier WOLF_COLLAR_LOCATION = new Identifier("textures/entity/wolf/wolf_collar.png");

    public WolfCollarLayer(EntityRenderLayerParent<WolfEntity, WolfModel<WolfEntity>> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void render(WolfEntity wolfEntity, float f, float g, float h, float i, float j, float k, float l) {
        if (wolfEntity.isTamed() && !wolfEntity.isInvisible()) {
            this.bindTexture(WOLF_COLLAR_LOCATION);
            float[] fs = wolfEntity.getCollarColor().getTextureDiffuseColors();
            GlStateManager.color3f(fs[0], fs[1], fs[2]);
            this.getModel().render(wolfEntity, f, g, i, j, k, l);
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

