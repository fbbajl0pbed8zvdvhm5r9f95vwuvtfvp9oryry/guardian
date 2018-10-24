package net.minecraft.client.search;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.RecipeCollection;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.unmapped.C_9202718;

@Environment(EnvType.CLIENT)
public class SearchRegistry implements ResourceReloadListener {
    public static final SearchRegistry.Key<ItemStack> CREATIVE_NAMES = new SearchRegistry.Key<>();
    public static final SearchRegistry.Key<ItemStack> f_0183296 = new SearchRegistry.Key<>();
    public static final SearchRegistry.Key<RecipeCollection> RECIPE_COLLECTIONS = new SearchRegistry.Key<>();
    private final Map<SearchRegistry.Key<?>, C_9202718<?>> searchTrees = Maps.newHashMap();

    @Override
    public void reload(ResourceManager resourceManager) {
        for (C_9202718<?> c_9202718 : this.searchTrees.values()) {
            c_9202718.reload();
        }
    }

    public <T> void register(SearchRegistry.Key<T> key, C_9202718<T> c_9202718) {
        this.searchTrees.put(key, c_9202718);
    }

    public <T> C_9202718<T> getTree(SearchRegistry.Key<T> key) {
        return (C_9202718<T>)this.searchTrees.get(key);
    }

    @Environment(EnvType.CLIENT)
    public static class Key<T> {
    }
}

