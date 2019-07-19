package net.minecraft.client.searchtree;

import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public class SearchRegistry implements ResourceManagerReloadListener {
    public static final Key<ItemStack> CREATIVE_NAMES = new Key();
    public static final Key<ItemStack> CREATIVE_TAGS = new Key();
    public static final Key<RecipeCollection> RECIPE_COLLECTIONS = new Key();
    private final Map<Key<?>, MutableSearchTree<?>> searchTrees = Maps.newHashMap();

    public void onResourceManagerReload(ResourceManager resourceManager) {
        Iterator var2 = this.searchTrees.values().iterator();

        while(var2.hasNext()) {
            MutableSearchTree<?> mutableSearchTree = (MutableSearchTree)var2.next();
            mutableSearchTree.refresh();
        }

    }

    public <T> void register(Key<T> key, MutableSearchTree<T> mutableSearchTree) {
        this.searchTrees.put(key, mutableSearchTree);
    }

    public <T> MutableSearchTree<T> getTree(Key<T> key) {
        return (MutableSearchTree)this.searchTrees.get(key);
    }

    @Environment(EnvType.CLIENT)
    public static class Key<T> {
    }
}

