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
import java.util.Iterator;
import java.util.List;
import java.util.Map;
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
public class SoundManager extends SimplePreparableReloadListener<Preparations> {
    public static final Sound EMPTY_SOUND;
    private static final Logger LOGGER;
    private static final String SOUNDS_PATH = "sounds.json";
    private static final Gson GSON;
    private static final TypeToken<Map<String, SoundEventRegistration>> SOUND_EVENT_REGISTRATION_TYPE;
    private final Map<ResourceLocation, WeighedSoundEvents> registry = Maps.newHashMap();
    private final SoundEngine soundEngine;

    public SoundManager(ResourceManager resourceManager, Options options) {
        this.soundEngine = new SoundEngine(this, options, resourceManager);
    }

    protected Preparations prepare(ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        Preparations preparations = new Preparations();
        profilerFiller.startTick();

        for(Iterator var4 = resourceManager.getNamespaces().iterator(); var4.hasNext(); profilerFiller.pop()) {
            String string = (String)var4.next();
            profilerFiller.push(string);

            try {
                List<Resource> list = resourceManager.getResources(new ResourceLocation(string, "sounds.json"));

                for(Iterator var7 = list.iterator(); var7.hasNext(); profilerFiller.pop()) {
                    Resource resource = (Resource)var7.next();
                    profilerFiller.push(resource.getSourceName());

                    try {
                        InputStream inputStream = resource.getInputStream();
                        Throwable var10 = null;

                        try {
                            Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
                            Throwable var12 = null;

                            try {
                                profilerFiller.push("parse");
                                Map<String, SoundEventRegistration> map = (Map)GsonHelper.fromJson(GSON, (Reader)reader, (TypeToken)SOUND_EVENT_REGISTRATION_TYPE);
                                profilerFiller.popPush("register");
                                Iterator var14 = map.entrySet().iterator();

                                while(var14.hasNext()) {
                                    Map.Entry<String, SoundEventRegistration> entry = (Map.Entry)var14.next();
                                    preparations.handleRegistration(new ResourceLocation(string, (String)entry.getKey()), (SoundEventRegistration)entry.getValue(), resourceManager);
                                }

                                profilerFiller.pop();
                            } catch (Throwable var41) {
                                var12 = var41;
                                throw var41;
                            } finally {
                                if (reader != null) {
                                    if (var12 != null) {
                                        try {
                                            reader.close();
                                        } catch (Throwable var40) {
                                            var12.addSuppressed(var40);
                                        }
                                    } else {
                                        reader.close();
                                    }
                                }

                            }
                        } catch (Throwable var43) {
                            var10 = var43;
                            throw var43;
                        } finally {
                            if (inputStream != null) {
                                if (var10 != null) {
                                    try {
                                        inputStream.close();
                                    } catch (Throwable var39) {
                                        var10.addSuppressed(var39);
                                    }
                                } else {
                                    inputStream.close();
                                }
                            }

                        }
                    } catch (RuntimeException var45) {
                        LOGGER.warn((String)"Invalid {} in resourcepack: '{}'", (Object)"sounds.json", resource.getSourceName(), var45);
                    }
                }
            } catch (IOException var46) {
            }
        }

        profilerFiller.endTick();
        return preparations;
    }

    protected void apply(Preparations preparations, ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        preparations.apply(this.registry, this.soundEngine);
        Iterator var4;
        ResourceLocation resourceLocation2;
        if (SharedConstants.IS_RUNNING_IN_IDE) {
            var4 = this.registry.keySet().iterator();

            while(var4.hasNext()) {
                resourceLocation2 = (ResourceLocation)var4.next();
                WeighedSoundEvents weighedSoundEvents = (WeighedSoundEvents)this.registry.get(resourceLocation2);
                if (weighedSoundEvents.getSubtitle() instanceof TranslatableComponent) {
                    String string = ((TranslatableComponent)weighedSoundEvents.getSubtitle()).getKey();
                    if (!I18n.exists(string) && Registry.SOUND_EVENT.containsKey(resourceLocation2)) {
                        throw new IllegalArgumentException(String.format("Missing translation %s for sound event: %s", string, resourceLocation2));
                    }
                }
            }
        }

        if (LOGGER.isDebugEnabled()) {
            var4 = this.registry.keySet().iterator();

            while(var4.hasNext()) {
                resourceLocation2 = (ResourceLocation)var4.next();
                if (!Registry.SOUND_EVENT.containsKey(resourceLocation2)) {
                    LOGGER.debug((String)"Not having sound event for: {}", (Object)resourceLocation2);
                }
            }
        }

        this.soundEngine.reload();
    }

    private static boolean validateSoundResource(Sound sound, ResourceLocation resourceLocation, ResourceManager resourceManager) {
        ResourceLocation resourceLocation2 = sound.getPath();
        if (!resourceManager.hasResource(resourceLocation2)) {
            LOGGER.warn((String)"File {} does not exist, cannot add it to event {}", (Object)resourceLocation2, (Object)resourceLocation);
            return false;
        } else {
            return true;
        }
    }

    @Nullable
    public WeighedSoundEvents getSoundEvent(ResourceLocation resourceLocation) {
        return (WeighedSoundEvents)this.registry.get(resourceLocation);
    }

    public Collection<ResourceLocation> getAvailableSounds() {
        return this.registry.keySet();
    }

    public void queueTickingSound(TickableSoundInstance tickableSoundInstance) {
        this.soundEngine.queueTickingSound(tickableSoundInstance);
    }

    public void play(SoundInstance soundInstance) {
        this.soundEngine.play(soundInstance);
    }

    public void playDelayed(SoundInstance soundInstance, int i) {
        this.soundEngine.playDelayed(soundInstance, i);
    }

    public void updateSource(Camera camera) {
        this.soundEngine.updateSource(camera);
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

    public void tick(boolean bl) {
        this.soundEngine.tick(bl);
    }

    public void resume() {
        this.soundEngine.resume();
    }

    public void updateSourceVolume(SoundSource soundSource, float f) {
        if (soundSource == SoundSource.MASTER && f <= 0.0F) {
            this.stop();
        }

        this.soundEngine.updateCategoryVolume(soundSource, f);
    }

    public void stop(SoundInstance soundInstance) {
        this.soundEngine.stop(soundInstance);
    }

    public boolean isActive(SoundInstance soundInstance) {
        return this.soundEngine.isActive(soundInstance);
    }

    public void addListener(SoundEventListener soundEventListener) {
        this.soundEngine.addEventListener(soundEventListener);
    }

    public void removeListener(SoundEventListener soundEventListener) {
        this.soundEngine.removeEventListener(soundEventListener);
    }

    public void stop(@Nullable ResourceLocation resourceLocation, @Nullable SoundSource soundSource) {
        this.soundEngine.stop(resourceLocation, soundSource);
    }

    public String getDebugString() {
        return this.soundEngine.getDebugString();
    }

    static {
        EMPTY_SOUND = new Sound("meta:missing_sound", 1.0F, 1.0F, 1, Sound.Type.FILE, false, false, 16);
        LOGGER = LogManager.getLogger();
        GSON = (new GsonBuilder()).registerTypeHierarchyAdapter(Component.class, new Component.Serializer()).registerTypeAdapter(SoundEventRegistration.class, new SoundEventRegistrationSerializer()).create();
        SOUND_EVENT_REGISTRATION_TYPE = new TypeToken<Map<String, SoundEventRegistration>>() {
        };
    }

    @Environment(EnvType.CLIENT)
    public static class Preparations {
        private final Map<ResourceLocation, WeighedSoundEvents> registry = Maps.newHashMap();

        protected Preparations() {
        }

        private void handleRegistration(ResourceLocation resourceLocation, SoundEventRegistration soundEventRegistration, ResourceManager resourceManager) {
            WeighedSoundEvents weighedSoundEvents = (WeighedSoundEvents)this.registry.get(resourceLocation);
            boolean bl = weighedSoundEvents == null;
            if (bl || soundEventRegistration.isReplace()) {
                if (!bl) {
                    SoundManager.LOGGER.debug((String)"Replaced sound event location {}", (Object)resourceLocation);
                }

                weighedSoundEvents = new WeighedSoundEvents(resourceLocation, soundEventRegistration.getSubtitle());
                this.registry.put(resourceLocation, weighedSoundEvents);
            }

            Iterator var6 = soundEventRegistration.getSounds().iterator();

            while(var6.hasNext()) {
                final Sound sound = (Sound)var6.next();
                final ResourceLocation resourceLocation2 = sound.getLocation();
                Object weighted3;
                switch (sound.getType()) {
                    case FILE:
                        if (!SoundManager.validateSoundResource(sound, resourceLocation, resourceManager)) {
                            continue;
                        }

                        weighted3 = sound;
                        break;
                    case SOUND_EVENT:
                        weighted3 = new Weighted<Sound>() {
                            public int getWeight() {
                                WeighedSoundEvents weighedSoundEvents = (WeighedSoundEvents)Preparations.this.registry.get(resourceLocation2);
                                return weighedSoundEvents == null ? 0 : weighedSoundEvents.getWeight();
                            }

                            public Sound getSound() {
                                WeighedSoundEvents weighedSoundEvents = (WeighedSoundEvents)Preparations.this.registry.get(resourceLocation2);
                                if (weighedSoundEvents == null) {
                                    return SoundManager.EMPTY_SOUND;
                                } else {
                                    Sound soundx = weighedSoundEvents.getSound();
                                    return new Sound(soundx.getLocation().toString(), soundx.getVolume() * sound.getVolume(), soundx.getPitch() * sound.getPitch(), sound.getWeight(), Sound.Type.FILE, soundx.shouldStream() || sound.shouldStream(), soundx.shouldPreload(), soundx.getAttenuationDistance());
                                }
                            }

                            public void preloadIfRequired(SoundEngine soundEngine) {
                                WeighedSoundEvents weighedSoundEvents = (WeighedSoundEvents)Preparations.this.registry.get(resourceLocation2);
                                if (weighedSoundEvents != null) {
                                    weighedSoundEvents.preloadIfRequired(soundEngine);
                                }
                            }
                        };
                        break;
                    default:
                        throw new IllegalStateException("Unknown SoundEventRegistration type: " + sound.getType());
                }

                weighedSoundEvents.addSound((Weighted)weighted3);
            }

        }

        public void apply(Map<ResourceLocation, WeighedSoundEvents> map, SoundEngine soundEngine) {
            map.clear();
            Iterator var3 = this.registry.entrySet().iterator();

            while(var3.hasNext()) {
                Map.Entry<ResourceLocation, WeighedSoundEvents> entry = (Map.Entry)var3.next();
                map.put(entry.getKey(), entry.getValue());
                ((WeighedSoundEvents)entry.getValue()).preloadIfRequired(soundEngine);
            }

        }
    }
}

