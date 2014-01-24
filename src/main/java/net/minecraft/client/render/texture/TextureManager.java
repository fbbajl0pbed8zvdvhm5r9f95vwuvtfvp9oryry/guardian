package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Tickable;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.manager.ResourceReloadListener;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class TextureManager implements Tickable, ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map textures = Maps.newHashMap();
    private final Map textureAtlases = Maps.newHashMap();
    private final List tickableTextures = Lists.newArrayList();
    private final Map dynamicIdCounter = Maps.newHashMap();
    private ResourceManager resourceManager;

    public TextureManager(ResourceManager var1) {
        this.resourceManager = var1;
    }

    public void bind(Identifier var1) {
        Texture var2 = (Texture)this.textures.get(var1);
        if (var2 == null) {
            var2 = new SimpleTexture(var1);
            this.register(var1, var2);
        }

        TextureUtil.bind(var2.getGlId());
    }

    public Identifier getAtlas(int var1) {
        return (Identifier)this.textureAtlases.get(var1);
    }

    public boolean registerAtlas(Identifier var1, TextureAtlas var2) {
        if (this.register(var1, var2)) {
            this.textureAtlases.put(var2.getType(), var1);
            return true;
        } else {
            return false;
        }
    }

    public boolean register(Identifier var1, TickableTexture var2) {
        if (this.register(var1, (Texture)var2)) {
            this.tickableTextures.add(var2);
            return true;
        } else {
            return false;
        }
    }

    public boolean register(Identifier var1, Texture var2) {
        boolean var3 = true;

        try {
            var2.load(this.resourceManager);
        } catch (IOException var8) {
            LOGGER.warn("Failed to load texture: " + var1, var8);
            var2 = TextureUtil.MISSING_TEXTURE;
            this.textures.put(var1, var2);
            var3 = false;
        } catch (Throwable var9) {
            CrashReport var5 = CrashReport.of(var9, "Registering texture");
            CrashReportCategory var6 = var5.addCategory("Resource location being registered");
            Texture var7 = var2;
            var6.add("Resource location", var1);
            var6.add("Texture object class", new TextureManager__99496992(this, var7));
            throw new CrashException(var5);
        }

        this.textures.put(var1, var2);
        return var3;
    }

    public Texture get(Identifier var1) {
        return (Texture)this.textures.get(var1);
    }

    public Identifier register(String var1, DynamicTexture var2) {
        Integer var3 = (Integer)this.dynamicIdCounter.get(var1);
        if (var3 == null) {
            var3 = 1;
        } else {
            var3 = var3 + 1;
        }

        this.dynamicIdCounter.put(var1, var3);
        Identifier var4 = new Identifier(String.format("dynamic/%s_%d", var1, var3));
        this.register(var4, var2);
        return var4;
    }

    @Override
    public void tick() {
        for (Tickable var2 : this.tickableTextures) {
            var2.tick();
        }
    }

    public void close(Identifier var1) {
        Texture var2 = this.get(var1);
        if (var2 != null) {
            TextureUtil.deleteTextures(var2.getGlId());
        }
    }

    @Override
    public void reload(ResourceManager var1) {
        for (Entry var3 : this.textures.entrySet()) {
            this.register((Identifier)var3.getKey(), (Texture)var3.getValue());
        }
    }
}

