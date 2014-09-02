package net.minecraft.client.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4834;
import net.minecraft.client.ClientTickable;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceReloadListener;
import net.minecraft.util.Identifier;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class TextureManager implements ClientTickable, ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map textures = Maps.newHashMap();
    private final List tickables = Lists.newArrayList();
    private final Map dynamicIdCounter = Maps.newHashMap();
    private ResourceManager resourceManager;

    public TextureManager(ResourceManager var1) {
        this.resourceManager = var1;
    }

    public void bindTexture(Identifier var1) {
        Texture var2 = (Texture)this.textures.get(var1);
        if (var2 == null) {
            var2 = new ResourceTexture(var1);
            this.loadTexture(var1, var2);
        }

        TextureUtil.bindTexture(var2.getGlId());
    }

    public boolean loadTickableTexture(Identifier var1, TickableTexture var2) {
        if (this.loadTexture(var1, var2)) {
            this.tickables.add(var2);
            return true;
        } else {
            return false;
        }
    }

    public boolean loadTexture(Identifier var1, Texture var2) {
        boolean var3 = true;

        try {
            var2.load(this.resourceManager);
        } catch (IOException var8) {
            LOGGER.warn("Failed to load texture: " + var1, var8);
            var2 = TextureUtil.MISSING_TEXTURE;
            this.textures.put(var1, var2);
            var3 = false;
        } catch (Throwable var9) {
            CrashReport var5 = CrashReport.create(var9, "Registering texture");
            CrashReportSection var6 = var5.addElement("Resource location being registered");
            Texture var7 = var2;
            var6.add("Resource location", var1);
            var6.add("Texture object class", new class_4834(this, var7));
            throw new CrashException(var5);
        }

        this.textures.put(var1, var2);
        return var3;
    }

    public Texture getTexture(Identifier var1) {
        return (Texture)this.textures.get(var1);
    }

    public Identifier registerDynamicTexture(String var1, NativeImageBackedTexture var2) {
        Integer var3 = (Integer)this.dynamicIdCounter.get(var1);
        if (var3 == null) {
            var3 = 1;
        } else {
            var3 = var3 + 1;
        }

        this.dynamicIdCounter.put(var1, var3);
        Identifier var4 = new Identifier(String.format("dynamic/%s_%d", var1, var3));
        this.loadTexture(var4, var2);
        return var4;
    }

    @Override
    public void tick() {
        for (ClientTickable var2 : this.tickables) {
            var2.tick();
        }
    }

    public void close(Identifier var1) {
        Texture var2 = this.getTexture(var1);
        if (var2 != null) {
            TextureUtil.deleteTexture(var2.getGlId());
        }
    }

    @Override
    public void reload(ResourceManager var1) {
        for (Entry var3 : this.textures.entrySet()) {
            this.loadTexture((Identifier)var3.getKey(), (Texture)var3.getValue());
        }
    }
}

