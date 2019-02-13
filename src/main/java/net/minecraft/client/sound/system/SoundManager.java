package net.minecraft.client.sound.system;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.Sound;
import net.minecraft.client.sound.SoundContainer;
import net.minecraft.client.sound.SoundEventListener;
import net.minecraft.client.sound.SoundListDeserializer;
import net.minecraft.client.sound.SoundPool;
import net.minecraft.client.sound.instance.SoundInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_74621486;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.Tickable;
import net.minecraft.util.registry.Registry;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class SoundManager implements Tickable, ResourceReloadListener {
    public static final Sound MISSING_SOUND = new Sound("meta:missing_sound", 1.0F, 1.0F, 1, Sound.Type.FILE, false, false, 16);
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder()
        .registerTypeHierarchyAdapter(Text.class, new Text.Serializer())
        .registerTypeAdapter(FileSoundContainer.class, new SoundListDeserializer())
        .create();
    private static final ParameterizedType TYPE = new ParameterizedType() {
        @Override
        public Type[] getActualTypeArguments() {
            return new Type[]{String.class, FileSoundContainer.class};
        }

        @Override
        public Type getRawType() {
            return Map.class;
        }

        @Override
        public Type getOwnerType() {
            return null;
        }
    };
    private final Map<Identifier, SoundPool> registry = Maps.newHashMap();
    private final SoundEngine engine;

    public SoundManager(GameOptions gameOptions) {
        this.engine = new SoundEngine(this, gameOptions);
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
        return CompletableFuture.<SoundManager.C_03531641>supplyAsync(() -> {
            SoundManager.C_03531641 c_03531641 = new SoundManager.C_03531641();
            c_74621486.start();

            for (String string : resourceManager.getNamespaces()) {
                c_74621486.push(string);

                try {
                    for (Resource resource : resourceManager.getResources(new Identifier(string, "sounds.json"))) {
                        c_74621486.push(resource.getSourceName());

                        try {
                            c_74621486.push("parse");
                            Map<String, FileSoundContainer> map = loadContainers(resource.asStream());
                            c_74621486.swap("register");

                            for (Entry<String, FileSoundContainer> entry : map.entrySet()) {
                                c_03531641.m_39824902(new Identifier(string, entry.getKey()), entry.getValue(), resourceManager);
                            }

                            c_74621486.pop();
                        } catch (RuntimeException runtimeException) {
                            LOGGER.warn("Invalid sounds.json in resourcepack: '{}'", resource.getSourceName(), runtimeException);
                        }

                        c_74621486.pop();
                    }
                } catch (IOException var12) {
                }

                c_74621486.pop();
            }

            c_74621486.stop();
            return c_03531641;
        }, executor).thenCompose(c_61012229::m_66684198).thenAcceptAsync(c_03531641 -> {
            c_03531641.m_49915606(this.registry, this.engine);

            for (Identifier identifier : this.registry.keySet()) {
                SoundPool soundPool = this.registry.get(identifier);
                if (soundPool.getSubtitle() instanceof TranslatableText) {
                    String string = ((TranslatableText)soundPool.getSubtitle()).getKey();
                    if (!I18n.hasTranslation(string)) {
                        LOGGER.debug("Missing subtitle {} for event: {}", string, identifier);
                    }
                }
            }

            if (LOGGER.isDebugEnabled()) {
                for (Identifier identifier2 : this.registry.keySet()) {
                    if (!Registry.SOUND_EVENT.containsKey(identifier2)) {
                        LOGGER.debug("Not having sound event for: {}", identifier2);
                    }
                }
            }

            this.engine.reload();
        }, executor2);
    }

    @Nullable
    protected static Map<String, FileSoundContainer> loadContainers(InputStream inputStream) {
        try {
            return JsonUtils.fromJson(GSON, new InputStreamReader(inputStream, StandardCharsets.UTF_8), TYPE);
        } finally {
            IOUtils.closeQuietly(inputStream);
        }
    }

    private static boolean load(Sound sound, Identifier identifier, ResourceManager resourceManager) {
        Identifier identifier2 = sound.getPath();
        if (!resourceManager.m_12351820(identifier2)) {
            LOGGER.warn("File {} does not exist, cannot add it to event {}", identifier2, identifier);
            return false;
        } else {
            return true;
        }
    }

    @Nullable
    public SoundPool get(Identifier identifier) {
        return this.registry.get(identifier);
    }

    public Collection<Identifier> getLocations() {
        return this.registry.keySet();
    }

    public void play(SoundInstance soundInstance) {
        this.engine.play(soundInstance);
    }

    public void play(SoundInstance soundInstance, int i) {
        this.engine.playLater(soundInstance, i);
    }

    public void updateListener(PlayerEntity playerEntity, float f) {
        this.engine.update(playerEntity, f);
    }

    public void pause() {
        this.engine.pause();
    }

    public void stop() {
        this.engine.stop();
    }

    public void close() {
        this.engine.close();
    }

    @Override
    public void tick() {
        this.engine.tick();
    }

    public void resume() {
        this.engine.resume();
    }

    public void setVolume(SoundCategory soundCategory, float f) {
        if (soundCategory == SoundCategory.MASTER && f <= 0.0F) {
            this.stop();
        }

        this.engine.setVolume(soundCategory, f);
    }

    public void stop(SoundInstance soundInstance) {
        this.engine.stop(soundInstance);
    }

    public boolean isPlaying(SoundInstance soundInstance) {
        return this.engine.isPlaying(soundInstance);
    }

    public void addListener(SoundEventListener soundEventListener) {
        this.engine.addListener(soundEventListener);
    }

    public void removeListener(SoundEventListener soundEventListener) {
        this.engine.removeListener(soundEventListener);
    }

    public void stop(@Nullable Identifier identifier, @Nullable SoundCategory soundCategory) {
        this.engine.stop(identifier, soundCategory);
    }

    @Environment(EnvType.CLIENT)
    public static class C_03531641 {
        private final Map<Identifier, SoundPool> f_76816211 = Maps.newHashMap();

        protected C_03531641() {
        }

        private void m_39824902(Identifier identifier, FileSoundContainer fileSoundContainer, ResourceManager resourceManager) {
            SoundPool soundPool = this.f_76816211.get(identifier);
            boolean bl = soundPool == null;
            if (bl || fileSoundContainer.isReplacable()) {
                if (!bl) {
                    SoundManager.LOGGER.debug("Replaced sound event location {}", identifier);
                }

                soundPool = new SoundPool(identifier, fileSoundContainer.getSubtitle());
                this.f_76816211.put(identifier, soundPool);
            }

            for (final Sound sound : fileSoundContainer.getSounds()) {
                final Identifier identifier2 = sound.getLocation();
                SoundContainer<Sound> soundContainer2;
                switch (sound.getType()) {
                    case FILE:
                        if (!SoundManager.load(sound, identifier, resourceManager)) {
                            continue;
                        }

                        soundContainer2 = sound;
                        break;
                    case SOUND_EVENT:
                        soundContainer2 = new SoundContainer<Sound>() {
                            @Override
                            public int getWeight() {
                                SoundPool soundPoolx = C_03531641.this.f_76816211.get(identifier2);
                                return soundPoolx == null ? 0 : soundPoolx.getWeight();
                            }

                            public Sound get() {
                                SoundPool soundPoolx = C_03531641.this.f_76816211.get(identifier2);
                                if (soundPoolx == null) {
                                    return SoundManager.MISSING_SOUND;
                                }

                                Sound soundx = soundPoolx.get();
                                return new Sound(
                                    soundx.getLocation().toString(),
                                    soundx.getVolume() * sound.getVolume(),
                                    soundx.getPitch() * sound.getPitch(),
                                    sound.getWeight(),
                                    Sound.Type.FILE,
                                    soundx.isStream() || sound.isStream(),
                                    soundx.isPreload(),
                                    soundx.getAttenuationDistance()
                                );
                            }

                            @Override
                            public void m_01898177(SoundEngine soundEngine) {
                                SoundPool soundPoolx = C_03531641.this.f_76816211.get(identifier2);
                                if (soundPoolx != null) {
                                    soundPoolx.m_01898177(soundEngine);
                                }
                            }
                        };
                        break;
                    default:
                        throw new IllegalStateException("Unknown SoundEventRegistration type: " + sound.getType());
                }

                soundPool.add(soundContainer2);
            }
        }

        public void m_49915606(Map<Identifier, SoundPool> map, SoundEngine soundEngine) {
            map.clear();

            for (Entry<Identifier, SoundPool> entry : this.f_76816211.entrySet()) {
                map.put(entry.getKey(), entry.getValue());
                entry.getValue().m_01898177(soundEngine);
            }
        }
    }
}

