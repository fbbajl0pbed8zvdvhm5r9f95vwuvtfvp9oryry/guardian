package net.minecraft.client.render.entity;

import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.model.entity.HorseModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.LayeredTexture;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseType;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class HorseRenderer extends MobRenderer<HorseBaseEntity> {
    private static final Map<String, Identifier> ARMORED_TEXTURE_LOCATIONS = Maps.newHashMap();

    public HorseRenderer(EntityRenderDispatcher entityRenderDispatcher, HorseModel horseModel, float f) {
        super(entityRenderDispatcher, horseModel, f);
    }

    protected void applyScale(HorseBaseEntity horseBaseEntity, float f) {
        float g = 1.0F;
        HorseType horseType = horseBaseEntity.getType();
        if (horseType == HorseType.DONKEY) {
            g *= 0.87F;
        } else if (horseType == HorseType.MULE) {
            g *= 0.92F;
        }

        GlStateManager.scalef(g, g, g);
        super.applyScale(horseBaseEntity, f);
    }

    protected Identifier getTextureLocation(HorseBaseEntity horseBaseEntity) {
        return !horseBaseEntity.hasArmor() ? horseBaseEntity.getType().getTexture() : this.getArmoredTextureLocation(horseBaseEntity);
    }

    @Nullable
    private Identifier getArmoredTextureLocation(HorseBaseEntity horseBaseEntity) {
        String string = horseBaseEntity.getBaseTexturePath();
        if (!horseBaseEntity.hasArmoredTexture()) {
            return null;
        }

        Identifier identifier = ARMORED_TEXTURE_LOCATIONS.get(string);
        if (identifier == null) {
            identifier = new Identifier(string);
            Minecraft.getInstance().getTextureManager().register(identifier, new LayeredTexture(horseBaseEntity.getArmoredTexturePaths()));
            ARMORED_TEXTURE_LOCATIONS.put(string, identifier);
        }

        return identifier;
    }
}

