package net.minecraft.client.render.item;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.ModelManager;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class ItemModelShaper {
    public final Int2ObjectMap<ModelIdentifier> models = new Int2ObjectOpenHashMap<>(256);
    private final Int2ObjectMap<BakedModel> modelCache = new Int2ObjectOpenHashMap<>(256);
    private final ModelManager manager;

    public ItemModelShaper(ModelManager modelManager) {
        this.manager = modelManager;
    }

    public TextureAtlasSprite getParticleIcon(ItemLike itemLike) {
        return this.getParticleIcon(new ItemStack(itemLike));
    }

    public TextureAtlasSprite getParticleIcon(ItemStack itemStack) {
        BakedModel bakedModel = this.getModel(itemStack);
        return (bakedModel == this.manager.getMissingModel() || bakedModel.isCustomRenderer()) && itemStack.getItem() instanceof BlockItem
            ? this.manager.getModelShaper().getParticleIcon(((BlockItem)itemStack.getItem()).getBlock().defaultState())
            : bakedModel.getParticleIcon();
    }

    public BakedModel getModel(ItemStack itemStack) {
        BakedModel bakedModel = this.getModel(itemStack.getItem());
        return bakedModel == null ? this.manager.getMissingModel() : bakedModel;
    }

    @Nullable
    public BakedModel getModel(Item item) {
        return this.modelCache.get(index(item));
    }

    private static int index(Item item) {
        return Item.getId(item);
    }

    public void register(Item item, ModelIdentifier modelIdentifier) {
        this.models.put(index(item), modelIdentifier);
        this.modelCache.put(index(item), this.manager.getModel(modelIdentifier));
    }

    public ModelManager getManager() {
        return this.manager;
    }

    public void rebuildCache() {
        this.modelCache.clear();

        for (Entry<Integer, ModelIdentifier> entry : this.models.entrySet()) {
            this.modelCache.put(entry.getKey(), this.manager.getModel(entry.getValue()));
        }
    }
}

