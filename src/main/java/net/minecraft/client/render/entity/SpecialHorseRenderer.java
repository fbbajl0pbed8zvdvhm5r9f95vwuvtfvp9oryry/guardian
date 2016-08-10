package net.minecraft.client.render.entity;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.HorseModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.passive.animal.DonkeyEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.mob.passive.animal.MuleEntity;
import net.minecraft.entity.living.mob.passive.animal.SkeletonHorseEntity;
import net.minecraft.entity.living.mob.passive.animal.ZombieHorseEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class SpecialHorseRenderer extends MobRenderer<HorseBaseEntity> {
    private static final Map<Class<?>, Identifier> TEXTURE_LOCATIONS = Maps.newHashMap();
    private final float scale;

    public SpecialHorseRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        this(entityRenderDispatcher, 1.0F);
    }

    public SpecialHorseRenderer(EntityRenderDispatcher entityRenderDispatcher, float f) {
        super(entityRenderDispatcher, new HorseModel(), 0.75F);
        this.scale = f;
    }

    protected void applyScale(HorseBaseEntity horseBaseEntity, float f) {
        GlStateManager.scalef(this.scale, this.scale, this.scale);
        super.applyScale(horseBaseEntity, f);
    }

    protected Identifier getTextureLocation(HorseBaseEntity horseBaseEntity) {
        return TEXTURE_LOCATIONS.get(horseBaseEntity.getClass());
    }

    static {
        TEXTURE_LOCATIONS.put(DonkeyEntity.class, new Identifier("textures/entity/horse/donkey.png"));
        TEXTURE_LOCATIONS.put(MuleEntity.class, new Identifier("textures/entity/horse/mule.png"));
        TEXTURE_LOCATIONS.put(ZombieHorseEntity.class, new Identifier("textures/entity/horse/horse_zombie.png"));
        TEXTURE_LOCATIONS.put(SkeletonHorseEntity.class, new Identifier("textures/entity/horse/horse_skeleton.png"));
    }
}

