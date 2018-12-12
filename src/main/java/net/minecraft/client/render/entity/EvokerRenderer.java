package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.EntityRenderLayerParent;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.model.entity.IllagerModel;
import net.minecraft.entity.living.mob.monster.illager.IllagerSpellcaster;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_39814277;

@Environment(EnvType.CLIENT)
public class EvokerRenderer<T extends IllagerSpellcaster> extends C_39814277<T> {
    private static final Identifier EVOKER_LOCATION = new Identifier("textures/entity/illager/evoker.png");

    public EvokerRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new IllagerModel<>(0.0F, 0.0F, 64, 64), 0.5F);
        this.addLayer(new ItemInHandLayer<T, IllagerModel<T>>(this) {
            public void render(T illagerSpellcaster, float f, float g, float h, float i, float j, float k, float l) {
                if (illagerSpellcaster.isCastingSpell()) {
                    super.render(illagerSpellcaster, f, g, h, i, j, k, l);
                }
            }
        });
    }

    protected Identifier getTextureLocation(T illagerSpellcaster) {
        return EVOKER_LOCATION;
    }
}

