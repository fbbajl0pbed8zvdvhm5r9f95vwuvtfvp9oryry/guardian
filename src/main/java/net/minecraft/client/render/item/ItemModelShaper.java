package net.minecraft.client.render.item;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.resource.ModelIdentifier;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.ItemModelProvider;
import net.minecraft.client.resource.model.ModelManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class ItemModelShaper {
    private final Map<Integer, ModelIdentifier> models = Maps.newHashMap();
    private final Map<Integer, BakedModel> modelCache = Maps.newHashMap();
    private final Map<Item, ItemModelProvider> modelProviders = Maps.newHashMap();
    private final ModelManager manager;

    public ItemModelShaper(ModelManager modelManager) {
        this.manager = modelManager;
    }

    public TextureAtlasSprite getParticleIcon(Item item) {
        return this.getParticleIcon(item, 0);
    }

    public TextureAtlasSprite getParticleIcon(Item item, int i) {
        return this.getModel(new ItemStack(item, 1, i)).getParticleIcon();
    }

    public BakedModel getModel(ItemStack itemStack) {
        Item item = itemStack.getItem();
        BakedModel bakedModel = this.getModel(item, this.getModelMetadata(itemStack));
        if (bakedModel == null) {
            ItemModelProvider itemModelProvider = this.modelProviders.get(item);
            if (itemModelProvider != null) {
                bakedModel = this.manager.getModel(itemModelProvider.provide(itemStack));
            }
        }

        if (bakedModel == null) {
            bakedModel = this.manager.getMissingModel();
        }

        return bakedModel;
    }

    protected int getModelMetadata(ItemStack itemStack) {
        return itemStack.getMaxDamage() > 0 ? 0 : itemStack.getMetadata();
    }

    @Nullable
    protected BakedModel getModel(Item item, int i) {
        return this.modelCache.get(this.index(item, i));
    }

    private int index(Item item, int i) {
        return Item.getId(item) << 16 | i;
    }

    public void register(Item item, int i, ModelIdentifier modelIdentifier) {
        this.models.put(this.index(item, i), modelIdentifier);
        this.modelCache.put(this.index(item, i), this.manager.getModel(modelIdentifier));
    }

    public void register(Item item, ItemModelProvider itemModelProvider) {
        this.modelProviders.put(item, itemModelProvider);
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

