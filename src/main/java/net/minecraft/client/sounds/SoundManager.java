package net.minecraft.client.sounds;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.Camera;
import net.minecraft.client.Options;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundEventRegistration;
import net.minecraft.client.resources.sounds.SoundEventRegistrationSerializer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class SoundManager extends SimplePreparableReloadListener<SoundManager.Preparations> {
    public static final Sound EMPTY_SOUND = new Sound("meta:missing_sound", 1.0F, 1.0F, 1, Sound.Type.FILE, false, false, 16);
    static final Logger LOGGER = LogManager.getLogger();
    private static final String SOUNDS_PATH = "sounds.json";
    private static final Gson GSON = new GsonBuilder()
        .registerTypeHierarchyAdapter(Component.class, new Component.Serializer())
        .registerTypeAdapter(SoundEventRegistration.class, new SoundEventRegistrationSerializer())
        .create();
    private static final TypeToken<Map<String, SoundEventRegistration>> SOUND_EVENT_REGISTRATION_TYPE = new TypeToken<Map<String, SoundEventRegistration>>() {};
    private final Map<ResourceLocation, WeighedSoundEvents> registry = Maps.newHashMap();
    private final SoundEngine soundEngine;

    public SoundManager(ResourceManager resourceManager, Options options) {
        this.soundEngine = new SoundEngine(this, options, resourceManager);
    }

    /**
     * Performs any reloading that can be done off-thread, such as file IO
     */
    protected SoundManager.Preparations prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        SoundManager.Preparations preparations = new SoundManager.Preparations();
        profiler.startTick();

        for (String string : resourceManager.getNamespaces()) {
            profiler.push(string);

            try {
                for (Resource resource : resourceManager.getResources(new ResourceLocation(string, "sounds.json"))) {
                    profiler.push(resource.getSourceName());

                    try (
                        InputStream inputStream = resource.getInputStream();
                        Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
                    ) {
                        profiler.push("parse");
                        Map<String, SoundEventRegistration> map = GsonHelper.fromJson(GSON, reader, SOUND_EVENT_REGISTRATION_TYPE);
                        profiler.popPush("register");

                        for (Entry<String, SoundEventRegistration> entry : map.entrySet()) {
                            preparations.handleRegistration(new ResourceLocation(string, entry.getKey()), entry.getValue(), resourceManager);
                        }

                        profiler.pop();
                    } catch (RuntimeException runtimeException) {
                        LOGGER.warn("Invalid {} in resourcepack: '{}'", "sounds.json", resource.getSourceName(), runtimeException);
                    }

                    profiler.pop();
                }
            } catch (IOException var19) {
            }

            profiler.pop();
        }

        profiler.endTick();
        return preparations;
    }

    protected void apply(SoundManager.Preparations object, ResourceManager resourceManager, ProfilerFiller profiler) {
        object.apply(this.registry, this.soundEngine);
        if (SharedConstants.IS_RUNNING_IN_IDE) {
            for (ResourceLocation resourceLocation : this.registry.keySet()) {
                WeighedSoundEvents weighedSoundEvents = this.registry.get(resourceLocation);
                if (weighedSoundEvents.getSubtitle() instanceof TranslatableComponent) {
                    String string = ((TranslatableComponent)weighedSoundEvents.getSubtitle()).getKey();
                    if (!I18n.exists(string) && Registry.SOUND_EVENT.containsKey(resourceLocation)) {
                        LOGGER.error("Missing subtitle {} for sound event: {}", string, resourceLocation);
                    }
                }
            }
        }

        if (LOGGER.isDebugEnabled()) {
            for (ResourceLocation resourceLocation2 : this.registry.keySet()) {
                if (!Registry.SOUND_EVENT.containsKey(resourceLocation2)) {
                    LOGGER.debug("Not having sound event for: {}", resourceLocation2);
                }
            }
        }

        this.soundEngine.reload();
    }

    public List<String> getAvailableSoundDevices() {
        return this.soundEngine.getAvailableSoundDevices();
    }

    static boolean validateSoundResource(Sound sound, ResourceLocation soundLocation, ResourceManager resourceManager) {
        ResourceLocation resourceLocation = sound.getPath();
        if (!resourceManager.hasResource(resourceLocation)) {
            LOGGER.warn("File {} does not exist, cannot add it to event {}", resourceLocation, soundLocation);
            return false;
        } else {
            return true;
        }
    }

    @Nullable
    public WeighedSoundEvents getSoundEvent(ResourceLocation location) {
        return this.registry.get(location);
    }

    public Collection<ResourceLocation> getAvailableSounds() {
        return this.registry.keySet();
    }

    public void queueTickingSound(TickableSoundInstance tickableSound) {
        this.soundEngine.queueTickingSound(tickableSound);
    }

    /**
     * Play a sound
     */
    public void play(SoundInstance sound) {
        this.soundEngine.play(sound);
    }

    /**
     * Plays the sound in n ticks
     */
    public void playDelayed(SoundInstance sound, int delay) {
        this.soundEngine.playDelayed(sound, delay);
    }

    public void updateSource(Camera activeRenderInfo) {
        this.soundEngine.updateSource(activeRenderInfo);
    }

    public void pause() {
        this.soundEngine.pause();
    }

    public void stop() {
        this.soundEngine.stopAll();
    }

    public void destroy() {
        this.soundEngine.destroy();
    }

    public void tick(boolean isGamePaused) {
        this.soundEngine.tick(isGamePaused);
    }

    public void resume() {
        this.soundEngine.resume();
    }

    public void updateSourceVolume(SoundSource category, float volume) {
        if (category == SoundSource.MASTER && volume <= 0.0F) {
            this.stop();
        }

        this.soundEngine.updateCategoryVolume(category, volume);
    }

    public void stop(SoundInstance sound) {
        this.soundEngine.stop(sound);
    }

    public boolean isActive(SoundInstance sound) {
        return this.soundEngine.isActive(sound);
    }

    public void addListener(SoundEventListener listener) {
        this.soundEngine.addEventListener(listener);
    }

    public void removeListener(SoundEventListener listener) {
        this.soundEngine.removeEventListener(listener);
    }

    public void stop(@Nullable ResourceLocation id, @Nullable SoundSource category) {
        this.soundEngine.stop(id, category);
    }

    public String getDebugString() {
        return this.soundEngine.getDebugString();
    }

    public void reload() {
        this.soundEngine.reload();
    }

    @Environment(EnvType.CLIENT)
    protected static class Preparations {
        final Map<ResourceLocation, WeighedSoundEvents> registry = Maps.newHashMap();

        void handleRegistration(ResourceLocation soundLocation, SoundEventRegistration soundList, ResourceManager resourceManager) {
            WeighedSoundEvents weighedSoundEvents = this.registry.get(soundLocation);
            boolean bl = weighedSoundEvents == null;
            if (bl || soundList.isReplace()) {
                if (!bl) {
                    SoundManager.LOGGER.debug("Replaced sound event location {}", soundLocation);
                }

                weighedSoundEvents = new WeighedSoundEvents(soundLocation, soundList.getSubtitle());
                this.registry.put(soundLocation, weighedSoundEvents);
            }

            for (final Sound sound : soundList.getSounds()) {
                final ResourceLocation resourceLocation = sound.getLocation();
                Weighted<Sound> weighted2;
                switch (sound.getType()) {
                    case FILE:
                        if (!SoundManager.validateSoundResource(sound, soundLocation, resourceManager)) {
                            continue;
                        }

                        weighted2 = sound;
                        break;
                    case SOUND_EVENT:
                        weighted2 = new Weighted<Sound>() {
                            @Override
                            public int getWeight() {
                                WeighedSoundEvents weighedSoundEventsx = Preparations.this.registry.get(resourceLocation);
                                return weighedSoundEventsx == null ? 0 : weighedSoundEventsx.getWeight();
                            }

                            public Sound getSound() {
                                WeighedSoundEvents weighedSoundEventsx = Preparations.this.registry.get(resourceLocation);
                                if (weighedSoundEventsx == null) {
                                    return SoundManager.EMPTY_SOUND;
                                }

                                Sound soundx = weighedSoundEventsx.getSound();
                                return new Sound(
                                    soundx.getLocation().toString(),
                                    soundx.getVolume() * sound.getVolume(),
                                    soundx.getPitch() * sound.getPitch(),
                                    sound.getWeight(),
                                    Sound.Type.FILE,
                                    soundx.shouldStream() || sound.shouldStream(),
                                    soundx.shouldPreload(),
                                    soundx.getAttenuationDistance()
                                );
                            }

                            @Override
                            public void preloadIfRequired(SoundEngine engine) {
                                WeighedSoundEvents weighedSoundEventsx = Preparations.this.registry.get(resourceLocation);
                                if (weighedSoundEventsx != null) {
                                    weighedSoundEventsx.preloadIfRequired(engine);
                                }
                            }
                        };
                        break;
                    default:
                        throw new IllegalStateException("Unknown SoundEventRegistration type: " + sound.getType());
                }

                weighedSoundEvents.addSound(weighted2);
            }
        }

        public void apply(Map<ResourceLocation, WeighedSoundEvents> soundRegistry, SoundEngine soundManager) {
            soundRegistry.clear();

            for (Entry<ResourceLocation, WeighedSoundEvents> entry : this.registry.entrySet()) {
                soundRegistry.put(entry.getKey(), entry.getValue());
                entry.getValue().preloadIfRequired(soundManager);
            }
        }
    }
}

