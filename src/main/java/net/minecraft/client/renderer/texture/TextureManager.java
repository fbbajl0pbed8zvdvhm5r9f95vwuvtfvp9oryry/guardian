package net.minecraft.client.renderer.texture;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.realmsclient.RealmsMainScreen;
import java.io.IOException;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class TextureManager implements PreparableReloadListener, Tickable, AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final ResourceLocation INTENTIONAL_MISSING_TEXTURE = new ResourceLocation("");
    private final Map<ResourceLocation, AbstractTexture> byPath = Maps.newHashMap();
    private final Set<Tickable> tickableTextures = Sets.newHashSet();
    private final Map<String, Integer> prefixRegister = Maps.newHashMap();
    private final ResourceManager resourceManager;

    public TextureManager(ResourceManager resourceManager) {
        this.resourceManager = resourceManager;
    }

    public void bindForSetup(ResourceLocation resourceLocation) {
        if (!RenderSystem.isOnRenderThread()) {
            RenderSystem.recordRenderCall(() -> this._bind(resourceLocation));
        } else {
            this._bind(resourceLocation);
        }
    }

    private void _bind(ResourceLocation resource) {
        AbstractTexture abstractTexture = this.byPath.get(resource);
        if (abstractTexture == null) {
            abstractTexture = new SimpleTexture(resource);
            this.register(resource, abstractTexture);
        }

        abstractTexture.bind();
    }

    public void register(ResourceLocation textureLocation, AbstractTexture textureObj) {
        textureObj = this.loadTexture(textureLocation, textureObj);
        AbstractTexture abstractTexture = this.byPath.put(textureLocation, textureObj);
        if (abstractTexture != textureObj) {
            if (abstractTexture != null && abstractTexture != MissingTextureAtlasSprite.getTexture()) {
                this.tickableTextures.remove(abstractTexture);
                this.safeClose(textureLocation, abstractTexture);
            }

            if (textureObj instanceof Tickable) {
                this.tickableTextures.add((Tickable)textureObj);
            }
        }
    }

    private void safeClose(ResourceLocation resourceLocation, AbstractTexture abstractTexture) {
        if (abstractTexture != MissingTextureAtlasSprite.getTexture()) {
            try {
                abstractTexture.close();
            } catch (Exception exception) {
                LOGGER.warn("Failed to close texture {}", resourceLocation, exception);
            }
        }

        abstractTexture.releaseId();
    }

    private AbstractTexture loadTexture(ResourceLocation resourceLocation, AbstractTexture abstractTexture) {
        try {
            abstractTexture.load(this.resourceManager);
            return abstractTexture;
        } catch (IOException iOException) {
            if (resourceLocation != INTENTIONAL_MISSING_TEXTURE) {
                LOGGER.warn("Failed to load texture: {}", resourceLocation, iOException);
            }

            return MissingTextureAtlasSprite.getTexture();
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable(throwable, "Registering texture");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Resource location being registered");
            crashReportCategory.setDetail("Resource location", resourceLocation);
            crashReportCategory.setDetail("Texture object class", () -> abstractTexture.getClass().getName());
            throw new ReportedException(crashReport);
        }
    }

    public AbstractTexture getTexture(ResourceLocation textureLocation) {
        AbstractTexture abstractTexture = this.byPath.get(textureLocation);
        if (abstractTexture == null) {
            abstractTexture = new SimpleTexture(textureLocation);
            this.register(textureLocation, abstractTexture);
        }

        return abstractTexture;
    }

    public AbstractTexture getTexture(ResourceLocation resourceLocation, AbstractTexture abstractTexture) {
        return this.byPath.getOrDefault(resourceLocation, abstractTexture);
    }

    public ResourceLocation register(String name, DynamicTexture texture) {
        Integer integer = this.prefixRegister.get(name);
        if (integer == null) {
            integer = 1;
        } else {
            integer = integer + 1;
        }

        this.prefixRegister.put(name, integer);
        ResourceLocation resourceLocation = new ResourceLocation(String.format(Locale.ROOT, "dynamic/%s_%d", name, integer));
        this.register(resourceLocation, texture);
        return resourceLocation;
    }

    public CompletableFuture<Void> preload(ResourceLocation textureLocation, Executor executor) {
        if (!this.byPath.containsKey(textureLocation)) {
            PreloadedTexture preloadedTexture = new PreloadedTexture(this.resourceManager, textureLocation, executor);
            this.byPath.put(textureLocation, preloadedTexture);
            return preloadedTexture.getFuture().thenRunAsync(() -> this.register(textureLocation, preloadedTexture), TextureManager::execute);
        } else {
            return CompletableFuture.completedFuture(null);
        }
    }

    private static void execute(Runnable runnable) {
        Minecraft.getInstance().execute(() -> RenderSystem.recordRenderCall(runnable::run));
    }

    @Override
    public void tick() {
        for (Tickable tickable : this.tickableTextures) {
            tickable.tick();
        }
    }

    public void release(ResourceLocation textureLocation) {
        AbstractTexture abstractTexture = this.getTexture(textureLocation, MissingTextureAtlasSprite.getTexture());
        if (abstractTexture != MissingTextureAtlasSprite.getTexture()) {
            TextureUtil.releaseTextureId(abstractTexture.getId());
        }
    }

    @Override
    public void close() {
        this.byPath.forEach(this::safeClose);
        this.byPath.clear();
        this.tickableTextures.clear();
        this.prefixRegister.clear();
    }

    @Override
    public CompletableFuture<Void> reload(
        PreparableReloadListener.PreparationBarrier stage,
        ResourceManager resourceManager,
        ProfilerFiller preparationsProfiler,
        ProfilerFiller reloadProfiler,
        Executor backgroundExecutor,
        Executor gameExecutor
    ) {
        return CompletableFuture.allOf(
                TitleScreen.preloadResources(this, backgroundExecutor), this.preload(AbstractWidget.WIDGETS_LOCATION, backgroundExecutor)
            )
            .thenCompose(stage::wait)
            .thenAcceptAsync(void_ -> {
                MissingTextureAtlasSprite.getTexture();
                RealmsMainScreen.updateTeaserImages(this.resourceManager);
                Iterator<Entry<ResourceLocation, AbstractTexture>> iterator = this.byPath.entrySet().iterator();

                while (iterator.hasNext()) {
                    Entry<ResourceLocation, AbstractTexture> entry = iterator.next();
                    ResourceLocation resourceLocation = entry.getKey();
                    AbstractTexture abstractTexture = entry.getValue();
                    if (abstractTexture == MissingTextureAtlasSprite.getTexture() && !resourceLocation.equals(MissingTextureAtlasSprite.getLocation())) {
                        iterator.remove();
                    } else {
                        abstractTexture.reset(this, resourceManager, resourceLocation, gameExecutor);
                    }
                }
            }, runnable -> RenderSystem.recordRenderCall(runnable::run));
    }
}

