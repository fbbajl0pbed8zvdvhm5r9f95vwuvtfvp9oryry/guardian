package net.minecraft.client.render.entity;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.HorseWithChestModel;
import net.minecraft.entity.living.mob.passive.animal.ChestedHorseEntity;
import net.minecraft.entity.living.mob.passive.animal.DonkeyEntity;
import net.minecraft.entity.living.mob.passive.animal.MuleEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class HorseWithChestRenderer<T extends ChestedHorseEntity> extends HorseBaseRenderer<T, HorseWithChestModel<T>> {
    private static final Map<Class<?>, Identifier> TEXTURE_LOCATIONS = Maps.newHashMap(
        ImmutableMap.of(
            DonkeyEntity.class, new Identifier("textures/entity/horse/donkey.png"), MuleEntity.class, new Identifier("textures/entity/horse/mule.png")
        )
    );

    public HorseWithChestRenderer(EntityRenderDispatcher entityRenderDispatcher, float f) {
        super(entityRenderDispatcher, new HorseWithChestModel<>(0.0F), f);
    }

    protected Identifier getTextureLocation(T chestedHorseEntity) {
        return TEXTURE_LOCATIONS.get(chestedHorseEntity.getClass());
    }
}

