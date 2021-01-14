package net.minecraft.data.models.model;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ModelLocationUtils {
    @Deprecated
    public static ResourceLocation decorateBlockModelLocation(String blockModelLocation) {
        return new ResourceLocation("minecraft", "block/" + blockModelLocation);
    }

    public static ResourceLocation decorateItemModelLocation(String itemModelLocation) {
        return new ResourceLocation("minecraft", "item/" + itemModelLocation);
    }

    public static ResourceLocation getModelLocation(Block block, String modelLocationSuffix) {
        ResourceLocation resourceLocation = Registry.BLOCK.getKey(block);
        return new ResourceLocation(resourceLocation.getNamespace(), "block/" + resourceLocation.getPath() + modelLocationSuffix);
    }

    public static ResourceLocation getModelLocation(Block block) {
        ResourceLocation resourceLocation = Registry.BLOCK.getKey(block);
        return new ResourceLocation(resourceLocation.getNamespace(), "block/" + resourceLocation.getPath());
    }

    public static ResourceLocation getModelLocation(Item item) {
        ResourceLocation resourceLocation = Registry.ITEM.getKey(item);
        return new ResourceLocation(resourceLocation.getNamespace(), "item/" + resourceLocation.getPath());
    }

    public static ResourceLocation getModelLocation(Item item, String modelLocationSuffix) {
        ResourceLocation resourceLocation = Registry.ITEM.getKey(item);
        return new ResourceLocation(resourceLocation.getNamespace(), "item/" + resourceLocation.getPath() + modelLocationSuffix);
    }
}

