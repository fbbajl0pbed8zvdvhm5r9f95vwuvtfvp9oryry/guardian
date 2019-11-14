package net.minecraft.client.font;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceReloadListener;
import net.minecraft.resource.SinglePreparationResourceReloadListener;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.profiler.DummyProfiler;
import net.minecraft.util.profiler.Profiler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class FontManager implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Map<Identifier, TextRenderer> textRenderers = Maps.newHashMap();
    private final Set<Font> fonts = Sets.newHashSet();
    private final TextureManager textureManager;
    private boolean forceUnicodeFont;
    private final ResourceReloadListener resourceReloadListener = new SinglePreparationResourceReloadListener<Map<Identifier, List<Font>>>() {
        protected Map<Identifier, List<Font>> method_18638(ResourceManager resourceManager, Profiler profiler) {
            profiler.startTick();
            Gson gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
            Map<Identifier, List<Font>> map = Maps.newHashMap();

            for (Identifier identifier : resourceManager.findResources("font", stringx -> stringx.endsWith(".json"))) {
                String string = identifier.getPath();
                Identifier identifier2 = new Identifier(identifier.getNamespace(), string.substring("font/".length(), string.length() - ".json".length()));
                List<Font> list = map.computeIfAbsent(identifier2, identifierx -> Lists.newArrayList(new BlankFont()));
                profiler.push(identifier2::toString);

                try {
                    for (Resource resource : resourceManager.getAllResources(identifier)) {
                        profiler.push(resource::getResourcePackName);

                        try (
                            InputStream inputStream = resource.getInputStream();
                            Reader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
                        ) {
                            profiler.push("reading");
                            JsonArray jsonArray = JsonHelper.getArray(JsonHelper.deserialize(gson, reader, JsonObject.class), "providers");
                            profiler.swap("parsing");

                            for (int i = jsonArray.size() - 1; i >= 0; i--) {
                                JsonObject jsonObject = JsonHelper.asObject(jsonArray.get(i), "providers[" + i + "]");

                                try {
                                    String string2 = JsonHelper.getString(jsonObject, "type");
                                    FontType fontType = FontType.byId(string2);
                                    if (!FontManager.this.forceUnicodeFont
                                        || fontType == FontType.LEGACY_UNICODE
                                        || !identifier2.equals(MinecraftClient.DEFAULT_TEXT_RENDERER_ID)) {
                                        profiler.push(string2);
                                        list.add(fontType.createLoader(jsonObject).load(resourceManager));
                                        profiler.pop();
                                    }
                                } catch (RuntimeException runtimeException) {
                                    FontManager.LOGGER
                                        .warn(
                                            "Unable to read definition '{}' in fonts.json in resourcepack: '{}': {}",
                                            identifier2,
                                            resource.getResourcePackName(),
                                            runtimeException.getMessage()
                                        );
                                }
                            }

                            profiler.pop();
                        } catch (RuntimeException runtimeException2) {
                            FontManager.LOGGER
                                .warn(
                                    "Unable to load font '{}' in fonts.json in resourcepack: '{}': {}",
                                    identifier2,
                                    resource.getResourcePackName(),
                                    runtimeException2.getMessage()
                                );
                        }

                        profiler.pop();
                    }
                } catch (IOException iOException) {
                    FontManager.LOGGER.warn("Unable to load font '{}' in fonts.json: {}", identifier2, iOException.getMessage());
                }

                profiler.push("caching");

                for (char c = 0; c < '\uffff'; c++) {
                    if (c != ' ') {
                        for (Font font : Lists.reverse(list)) {
                            if (font.getGlyph(c) != null) {
                                break;
                            }
                        }
                    }
                }

                profiler.pop();
                profiler.pop();
            }

            profiler.endTick();
            return map;
        }

        protected void method_18635(Map<Identifier, List<Font>> map, ResourceManager resourceManager, Profiler profiler) {
            profiler.startTick();
            profiler.push("reloading");
            Stream.concat(FontManager.this.textRenderers.keySet().stream(), map.keySet().stream())
                .distinct()
                .forEach(
                    identifier -> {
                        List<Font> list = map.getOrDefault(identifier, Collections.emptyList());
                        Collections.reverse(list);
                        FontManager.this.textRenderers
                            .computeIfAbsent(
                                identifier,
                                identifierx -> new TextRenderer(FontManager.this.textureManager, new FontStorage(FontManager.this.textureManager, identifierx))
                            )
                            .setFonts(list);
                    }
                );
            map.values().forEach(FontManager.this.fonts::addAll);
            profiler.pop();
            profiler.endTick();
        }

        @Override
        public String getName() {
            return "FontManager";
        }
    };

    public FontManager(TextureManager manager, boolean bl) {
        this.textureManager = manager;
        this.forceUnicodeFont = bl;
    }

    @Nullable
    public TextRenderer getTextRenderer(Identifier identifier) {
        return this.textRenderers.computeIfAbsent(identifier, identifierx -> {
            TextRenderer textRenderer = new TextRenderer(this.textureManager, new FontStorage(this.textureManager, identifierx));
            textRenderer.setFonts(Lists.newArrayList(new BlankFont()));
            return textRenderer;
        });
    }

    public void setForceUnicodeFont(boolean forceUnicodeFont, Executor prepareExecutor, Executor applyExecutor) {
        if (forceUnicodeFont != this.forceUnicodeFont) {
            this.forceUnicodeFont = forceUnicodeFont;
            ResourceManager resourceManager = MinecraftClient.getInstance().getResourceManager();
            ResourceReloadListener.Synchronizer synchronizer = new ResourceReloadListener.Synchronizer() {
                @Override
                public <T> CompletableFuture<T> whenPrepared(T preparedObject) {
                    return CompletableFuture.completedFuture(preparedObject);
                }
            };
            this.resourceReloadListener.reload(synchronizer, resourceManager, DummyProfiler.INSTANCE, DummyProfiler.INSTANCE, prepareExecutor, applyExecutor);
        }
    }

    public ResourceReloadListener getResourceReloadListener() {
        return this.resourceReloadListener;
    }

    @Override
    public void close() {
        this.textRenderers.values().forEach(TextRenderer::close);
        this.fonts.forEach(Font::close);
    }
}

