package net.minecraft.client.render.entity;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.model.entity.HorseModel;
import net.minecraft.client.render.texture.LayeredTexture;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class HorseRenderer extends HorseBaseRenderer<HorseEntity> {
    private static final Map<String, Identifier> ARMORED_TEXTURES = Maps.newHashMap();

    public HorseRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new HorseModel(), 1.1F);
    }

    protected Identifier getTextureLocation(HorseBaseEntity horseBaseEntity) {
        HorseEntity horseEntity = (HorseEntity)horseBaseEntity;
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

