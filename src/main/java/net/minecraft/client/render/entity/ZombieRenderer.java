package net.minecraft.client.render.entity;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ArmorLayer;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.entity.layer.WornSkullLayer;
import net.minecraft.client.render.entity.layer.ZombieVillagerArmorLayer;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.client.render.model.entity.ZombieModel;
import net.minecraft.client.render.model.entity.ZombieVillagerModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.mob.monster.ZombieType;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class ZombieRenderer extends UndeadMobRenderer<ZombieEntity> {
    private static final Identifier ZOMBIE_VILLAGER_LOCATION = new Identifier("textures/entity/zombie_villager/zombie_villager.png");
    private static final Identifier f_51668636 = new Identifier("textures/entity/zombie_villager/zombie_farmer.png");
    private static final Identifier f_44629518 = new Identifier("textures/entity/zombie_villager/zombie_librarian.png");
    private static final Identifier f_57628757 = new Identifier("textures/entity/zombie_villager/zombie_priest.png");
    private static final Identifier f_95438910 = new Identifier("textures/entity/zombie_villager/zombie_smith.png");
    private static final Identifier f_15065988 = new Identifier("textures/entity/zombie_villager/zombie_butcher.png");
    private static final Identifier ZOMBIE_LOCATION = new Identifier("textures/entity/zombie/zombie.png");
    private static final Identifier f_79531722 = new Identifier("textures/entity/zombie/husk.png");
    private final HumanoidModel zombieModel;
    private final ZombieVillagerModel zombieVillagerModel;
    private final List<EntityRenderLayer<ZombieEntity>> zombieVillagerModel2;
    private final List<EntityRenderLayer<ZombieEntity>> zombieVillagerModel3;

    public ZombieRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new ZombieModel(), 0.5F, 1.0F);
        EntityRenderLayer<?> entityRenderLayer = this.layers.get(0);
        this.zombieModel = this.model;
        this.zombieVillagerModel = new ZombieVillagerModel();
        this.addLayer(new ItemInHandLayer(this));
        ArmorLayer armorLayer = new ArmorLayer(this) {
            @Override
            protected void hideAll() {
                this.innerModel = new ZombieModel(0.5F, true);
                this.outerModel = new ZombieModel(1.0F, true);
            }
        };
        this.addLayer(armorLayer);
        this.zombieVillagerModel3 = Lists.newArrayList(this.layers);
        if (entityRenderLayer instanceof WornSkullLayer) {
            this.removeLayer(entityRenderLayer);
            this.addLayer(new WornSkullLayer(this.zombieVillagerModel.head));
        }

        this.removeLayer(armorLayer);
        this.addLayer(new ZombieVillagerArmorLayer(this));
        this.zombieVillagerModel2 = Lists.newArrayList(this.layers);
    }

    protected void applyScale(ZombieEntity zombieEntity, float f) {
        if (zombieEntity.getType() == ZombieType.HUSK) {
            float g = 1.0625F;
            GlStateManager.scalef(1.0625F, 1.0625F, 1.0625F);
        }

        super.applyScale(zombieEntity, f);
    }

    public void render(ZombieEntity zombieEntity, double d, double e, double f, float g, float h) {
        this.updateModels(zombieEntity);
        super.render(zombieEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(ZombieEntity zombieEntity) {
        if (zombieEntity.isVillager()) {
            switch (zombieEntity.getProfession()) {
                case 0:
                    return f_51668636;
                case 1:
                    return f_44629518;
                case 2:
                    return f_57628757;
                case 3:
                    return f_95438910;
                case 4:
                    return f_15065988;
                default:
                    return ZOMBIE_VILLAGER_LOCATION;
            }
        } else {
            return zombieEntity.getType() == ZombieType.HUSK ? f_79531722 : ZOMBIE_LOCATION;
        }
    }

    private void updateModels(ZombieEntity zombieEntity) {
        if (zombieEntity.isVillager()) {
            this.model = this.zombieVillagerModel;
            this.layers = this.zombieVillagerModel2;
        } else {
            this.model = this.zombieModel;
            this.layers = this.zombieVillagerModel3;
        }

        this.model = (HumanoidModel)this.model;
    }

    protected void applyRotation(ZombieEntity zombieEntity, float f, float g, float h) {
        if (zombieEntity.isConverting()) {
            g += (float)(Math.cos(zombieEntity.ticks * 3.25) * Math.PI * 0.25);
        }

        super.applyRotation(zombieEntity, f, g, h);
    }
}

