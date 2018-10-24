package net.minecraft.client.sound.system;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;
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
    private final ResourceManager resourceManager;

    public SoundManager(ResourceManager resourceManager, GameOptions gameOptions) {
        this.resourceManager = resourceManager;
        this.engine = new SoundEngine(this, gameOptions);
    }

    @Override
    public void reload(ResourceManager resourceManager) {
        this.registry.clear();

        for (String string : resourceManager.getNamespaces()) {
            try {
                for (Resource resource : resourceManager.getResources(new Identifier(string, "sounds.json"))) {
                    try {
                        Map<String, FileSoundContainer> map = this.loadContainers(resource.asStream());

                        for (Entry<String, FileSoundContainer> entry : map.entrySet()) {
                            this.load(new Identifier(string, entry.getKey()), entry.getValue());
                        }
                    } catch (RuntimeException runtimeException) {
                        LOGGER.warn("Invalid sounds.json in resourcepack: '{}'", resource.getSourceName(), runtimeException);
                    }
                }
            } catch (IOException var11) {
            }
        }

        for (Identifier identifier : this.registry.keySet()) {
            SoundPool soundPool = this.registry.get(identifier);
            if (soundPool.getSubtitle() instanceof TranslatableText) {
                String string2 = ((TranslatableText)soundPool.getSubtitle()).getKey();
                if (!I18n.hasTranslation(string2)) {
                    LOGGER.debug("Missing subtitle {} for event: {}", string2, identifier);
                }
            }
        }

        for (Identifier identifier2 : this.registry.keySet()) {
            if (Registry.SOUND_EVENT.getOrDefault(identifier2) == null) {
                LOGGER.debug("Not having sound event for: {}", identifier2);
            }
        }

        this.engine.reload();
    }

    @Nullable
    protected Map<String, FileSoundContainer> loadContainers(InputStream inputStream) {
        try {
            return JsonUtils.fromJson(GSON, new InputStreamReader(inputStream, StandardCharsets.UTF_8), TYPE);
        } finally {
            IOUtils.closeQuietly(inputStream);
        }
    }

    private void load(Identifier identifier, FileSoundContainer fileSoundContainer) {
        SoundPool soundPool = this.registry.get(identifier);
        boolean bl = soundPool == null;
        if (bl || fileSoundContainer.isReplacable()) {
            if (!bl) {
                LOGGER.debug("Replaced sound event location {}", identifier);
            }

            soundPool = new SoundPool(identifier, fileSoundContainer.getSubtitle());
            this.registry.put(identifier, soundPool);
        }

        for (final Sound sound : fileSoundContainer.getSounds()) {
            final Identifier identifier2 = sound.getLocation();
            SoundContainer<Sound> soundContainer2;
            switch (sound.getType()) {
                case FILE:
                    if (!this.load(sound, identifier)) {
                        continue;
                    }

                    soundContainer2 = sound;
                    break;
                case SOUND_EVENT:
                    soundContainer2 = new SoundContainer<Sound>() {
                        @Override
                        public int getWeight() {
                            SoundPool soundPoolx = SoundManager.this.registry.get(identifier2);
                            return soundPoolx == null ? 0 : soundPoolx.getWeight();
                        }

                        public Sound get() {
                            SoundPool soundPoolx = SoundManager.this.registry.get(identifier2);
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
                    };
                    break;
                default:
                    throw new IllegalStateException("Unknown SoundEventRegistration type: " + sound.getType());
            }

            if (soundContainer2.get().isPreload()) {
                this.engine.preloadSound(soundContainer2.get());
            }

            soundPool.add(soundContainer2);
        }
    }

    private boolean load(Sound sound, Identifier identifier) {
        Identifier identifier2 = sound.getPath();
        Resource resource = null;

        try {
            resource = this.resourceManager.getResource(identifier2);
            resource.asStream();
        } catch (FileNotFoundException fileNotFoundException) {
            LOGGER.warn("File {} does not exist, cannot add it to event {}", identifier2, identifier);
            return false;
        } catch (IOException iOException) {
            LOGGER.warn("Could not load sound file {}, cannot add it to event {}", identifier2, identifier, iOException);
            return false;
        } finally {
            IOUtils.closeQuietly(resource);
        }

        return true;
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
}

