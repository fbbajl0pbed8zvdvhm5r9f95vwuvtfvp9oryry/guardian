package net.minecraft.client.render.entity;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.model.entity.HorseModel;
import net.minecraft.client.render.texture.LayeredTexture;
import net.minecraft.entity.living.mob.passive.animal.HorseEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_98032888;

@Environment(EnvType.CLIENT)
public final class HorseRenderer extends HorseBaseRenderer<HorseEntity, HorseModel<HorseEntity>> {
    private static final Map<String, Identifier> ARMORED_TEXTURES = Maps.newHashMap();

    public HorseRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new HorseModel<>(0.0F), 1.1F);
        this.addLayer(new C_98032888(this));
    }

    protected Identifier getTextureLocation(HorseEntity horseEntity) {
        String string = horseEntity.getTexture();
        Identifier identifier = ARMORED_TEXTURES.get(string);
        if (identifier == null) {
            identifier = new Identifier(string);
            Minecraft.getInstance().getTextureManager().register(identifier, new LayeredTexture(horseEntity.getVariantTextures()));
            ARMORED_TEXTURES.put(string, identifier);
        }

        return identifier;
    }
}

