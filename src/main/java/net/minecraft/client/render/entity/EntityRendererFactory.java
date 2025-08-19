package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11786;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.MapRenderer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.entity.equipment.EquipmentModelLoader;
import net.minecraft.client.render.entity.equipment.EquipmentRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.texture.AtlasManager;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.texture.SpriteHolder;
import net.minecraft.client.texture.atlas.Atlases;
import net.minecraft.entity.Entity;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

@FunctionalInterface
@Environment(EnvType.CLIENT)
public interface EntityRendererFactory<T extends Entity> {
    EntityRenderer<T, ?> create(EntityRendererFactory.Context ctx);

    @Environment(EnvType.CLIENT)
    class Context {
        private final EntityRenderManager renderDispatcher;
        private final ItemModelManager itemModelManager;
        private final MapRenderer mapRenderer;
        private final BlockRenderManager blockRenderManager;
        private final ResourceManager resourceManager;
        private final LoadedEntityModels entityModels;
        private final EquipmentModelLoader equipmentModelLoader;
        private final TextRenderer textRenderer;
        private final EquipmentRenderer equipmentRenderer;
        private final AtlasManager field_61799;
        private final class_11786 field_62255;

        public Context(
            EntityRenderManager renderDispatcher,
            ItemModelManager itemRenderer,
            MapRenderer mapRenderer,
            BlockRenderManager blockRenderManager,
            ResourceManager resourceManager,
            LoadedEntityModels entityModels,
            EquipmentModelLoader equipmentModelLoader,
            AtlasManager atlasManager,
            TextRenderer textRenderer,
            class_11786 lvt10
        ) {
            this.renderDispatcher = renderDispatcher;
            this.itemModelManager = itemRenderer;
            this.mapRenderer = mapRenderer;
            this.blockRenderManager = blockRenderManager;
            this.resourceManager = resourceManager;
            this.entityModels = entityModels;
            this.equipmentModelLoader = equipmentModelLoader;
            this.textRenderer = textRenderer;
            this.field_61799 = atlasManager;
            this.field_62255 = lvt10;
            this.equipmentRenderer = new EquipmentRenderer(equipmentModelLoader, atlasManager.getAtlasTexture(Atlases.ARMOR_TRIMS));
        }

        public EntityRenderManager getRenderDispatcher() {
            return this.renderDispatcher;
        }

        public ItemModelManager getItemModelManager() {
            return this.itemModelManager;
        }

        public MapRenderer getMapRenderer() {
            return this.mapRenderer;
        }

        public BlockRenderManager getBlockRenderManager() {
            return this.blockRenderManager;
        }

        public ResourceManager getResourceManager() {
            return this.resourceManager;
        }

        public LoadedEntityModels getEntityModels() {
            return this.entityModels;
        }

        public EquipmentModelLoader getEquipmentModelLoader() {
            return this.equipmentModelLoader;
        }

        public EquipmentRenderer getEquipmentRenderer() {
            return this.equipmentRenderer;
        }

        public SpriteHolder method_72981() {
            return this.field_61799;
        }

        public SpriteAtlasTexture method_72980(Identifier identifier) {
            return this.field_61799.getAtlasTexture(identifier);
        }

        public ModelPart getPart(EntityModelLayer layer) {
            return this.entityModels.getModelPart(layer);
        }

        public TextRenderer getTextRenderer() {
            return this.textRenderer;
        }

        public class_11786 method_73540() {
            return this.field_62255;
        }
    }
}

