package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.TextureUtil;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.Tickable;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.unmapped.C_13267755;
import net.minecraft.unmapped.C_74621486;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class TextureManager implements Tickable, ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Identifier EMPTY_LOCATION = new Identifier("");
    private final Map<Identifier, Texture> textures = Maps.newHashMap();
    private final List<Tickable> tickableTextures = Lists.newArrayList();
    private final Map<String, Integer> dynamicIdCounter = Maps.newHashMap();
    private final ResourceManager resourceManager;

    public TextureManager(ResourceManager resourceManager) {
        this.resourceManager = resourceManager;
    }

    public void bind(Identifier identifier) {
        Texture texture = this.textures.get(identifier);
        if (texture == null) {
            texture = new SimpleTexture(identifier);
            this.register(identifier, texture);
        }

        texture.bind();
    }

    public boolean register(Identifier identifier, TickableTexture tickableTexture) {
        if (this.register(identifier, (Texture)tickableTexture)) {
            this.tickableTextures.add(tickableTexture);
            return true;
        } else {
            return false;
        }
    }

    public boolean register(Identifier identifier, Texture texture) {
        boolean bl = true;

        try {
            texture.load(this.resourceManager);
        } catch (IOException iOException) {
            if (identifier != EMPTY_LOCATION) {
                LOGGER.warn("Failed to load texture: {}", identifier, iOException);
            }

            texture = MissingTextureAtlasSprite.getTexture();
            this.textures.put(identifier, texture);
            bl = false;
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Registering texture");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Resource location being registered");
            Texture texture2 = texture;
            crashReportCategory.add("Resource location", identifier);
            crashReportCategory.add("Texture object class", () -> texture2.getClass().getName());
            throw new CrashException(crashReport);
        }

        this.textures.put(identifier, texture);
        return bl;
    }

    public Texture get(Identifier identifier) {
        return this.textures.get(identifier);
    }

    public Identifier register(String string, DynamicTexture dynamicTexture) {
        Integer integer = this.dynamicIdCounter.get(string);
        if (integer == null) {
            integer = 1;
        } else {
            integer = integer + 1;
        }

        this.dynamicIdCounter.put(string, integer);
        Identifier identifier = new Identifier(String.format("dynamic/%s_%d", string, integer));
        this.register(identifier, dynamicTexture);
        return identifier;
    }

    public CompletableFuture<Void> m_22849642(Identifier identifier, Executor executor) {
        if (!this.textures.containsKey(identifier)) {
            C_13267755 c_13267755 = new C_13267755(this.resourceManager, identifier, executor);
            this.textures.put(identifier, c_13267755);
            return c_13267755.m_37215474().thenRunAsync(() -> this.register(identifier, c_13267755), Minecraft.getInstance());
        } else {
            return CompletableFuture.completedFuture(null);
        }
    }

    @Override
    public void tick() {
        for (Tickable tickable : this.tickableTextures) {
            tickable.tick();
        }
    }

    public void close(Identifier identifier) {
        Texture texture = this.get(identifier);
        if (texture != null) {
            TextureUtil.deleteTextures(texture.getGlId());
        }
    }

    @Override
    public CompletableFuture<Void> m_24588393(
        ResourceReloadListener.C_61012229 c_61012229,
        ResourceManager resourceManager,
        C_74621486 c_74621486,
        C_74621486 c_746214862,
        Executor executor,
        Executor executor2
    ) {
        return CompletableFuture.allOf(TitleScreen.m_78408958(this, executor), this.m_22849642(ButtonWidget.WIDGETS_LOCATION, executor))
            .thenCompose(c_61012229::m_66684198)
            .thenAcceptAsync(void_ -> {
                MissingTextureAtlasSprite.getTexture();
                Iterator<Entry<Identifier, Texture>> iterator = this.textures.entrySet().iterator();

                while (iterator.hasNext()) {
                    Entry<Identifier, Texture> entry = iterator.next();
                    Identifier identifier = entry.getKey();
                    Texture texture = entry.getValue();
                    if (texture == MissingTextureAtlasSprite.getTexture() && !identifier.equals(MissingTextureAtlasSprite.getLocation())) {
                        iterator.remove();
                    } else {
                        texture.m_88148470(this, resourceManager, identifier, executor2);
                    }
                }
            }, executor2);
    }
}

