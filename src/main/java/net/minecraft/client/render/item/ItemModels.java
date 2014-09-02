package net.minecraft.client.render.item;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedModelManager;
import net.minecraft.client.render.model.MeshDefinition;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class ItemModels {
    private final Map modelIds = Maps.newHashMap();
    private final Map models = Maps.newHashMap();
    private final Map meshes = Maps.newHashMap();
    private final BakedModelManager modelManager;

    public ItemModels(BakedModelManager var1) {
        this.modelManager = var1;
    }

    public Sprite getSprite(Item var1) {
        return this.getSprite(var1, 0);
    }

    public Sprite getSprite(Item var1, int var2) {
        return this.getModel(new ItemStack(var1, 1, var2)).getParticleSprite();
    }

    public BakedModel getModel(ItemStack var1) {
        Item var2 = var1.getItem();
        BakedModel var3 = this.getModel(var2, this.getMetadata(var1));
        if (var3 == null) {
            MeshDefinition var4 = (MeshDefinition)this.meshes.get(var2);
            if (var4 != null) {
                var3 = this.modelManager.getByIdentifier(var4.getIdentifier(var1));
            }
        }

        if (var3 == null) {
            var3 = this.modelManager.getBakedModel();
        }

        return var3;
    }

    protected int getMetadata(ItemStack var1) {
        return var1.isDamageable() ? 0 : var1.getData();
    }

    protected BakedModel getModel(Item var1, int var2) {
        return (BakedModel)this.models.get(this.pack(var1, var2));
    }

    private int pack(Item var1, int var2) {
        return Item.getRawId(var1) << 16 | var2;
    }

    public void putModel(Item var1, int var2, ModelIdentifier var3) {
        this.modelIds.put(this.pack(var1, var2), var3);
        this.models.put(this.pack(var1, var2), this.modelManager.getByIdentifier(var3));
    }

    public void putMesh(Item var1, MeshDefinition var2) {
        this.meshes.put(var1, var2);
    }

    public BakedModelManager getModelManager() {
        return this.modelManager;
    }

    public void reloadModels() {
        this.models.clear();

        for (Entry var2 : this.modelIds.entrySet()) {
            this.models.put(var2.getKey(), this.modelManager.getByIdentifier((ModelIdentifier)var2.getValue()));
        }
    }
}

