package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Tickable;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.manager.ResourceReloadListener;

@Environment(EnvType.CLIENT)
public class TextureManager implements Tickable, ResourceReloadListener {
    private final Map textures = Maps.newHashMap();
    private final List tickableTextures = Lists.newArrayList();
    private final Map dynamicIdCounter = Maps.newHashMap();
    private ResourceManager resourceManager;

    public TextureManager(ResourceManager var1) {
        this.resourceManager = var1;
    }

    public void bind(String var1) {
        Texture var2 = (Texture)this.textures.get(var1);
        if (var2 == null) {
            var2 = new SimpleTexture(var1);
            this.register(var1, var2);
        }

        TextureUtil.bind(var2.getGlId());
    }

    public void register(String var1, TickableTexture var2) {
        this.tickableTextures.add(var2);
        this.register(var1, (Texture)var2);
    }

    public void register(String var1, Texture var2) {
        try {
            var2.load(this.resourceManager);
        } catch (IOException var4) {
            Minecraft.getInstance().getLogger().warning("Failed to load texture: " + var1);
            var2 = TextureUtil.MISSING_TEXTURE;
        }

        this.textures.put(var1, var2);
    }

    public Texture get(String var1) {
        return (Texture)this.textures.get(var1);
    }

    public String register(DynamicTexture var1, String var2) {
        Integer var3 = (Integer)this.dynamicIdCounter.get(var2);
        if (var3 == null) {
            var3 = 1;
        } else {
            var3 = var3 + 1;
        }

        this.dynamicIdCounter.put(var2, var3);
        String var4 = String.format("dynamic/%s_%d", var2, var3);
        this.register(var4, var1);
        return var4;
    }

    @Override
    public void tick() {
        for (Tickable var2 : this.tickableTextures) {
            var2.tick();
        }
    }

    public void remove(String var1) {
        Texture var2 = this.get(var1);
        if (var2 != null) {
            TextureUtil.deleteTextures(var2.getGlId());
        }
    }

    @Override
    public void reload(ResourceManager var1) {
        for (Entry var3 : this.textures.entrySet()) {
            this.register((String)var3.getKey(), (Texture)var3.getValue());
        }
    }
}

