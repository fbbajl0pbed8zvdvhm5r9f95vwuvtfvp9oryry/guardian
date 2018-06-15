package net.minecraft.client.sound.system;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import io.netty.util.internal.ThreadLocalRandom;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLStreamHandler;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.sound.Sound;
import net.minecraft.client.sound.SoundEventListener;
import net.minecraft.client.sound.SoundPool;
import net.minecraft.client.sound.instance.SoundInstance;
import net.minecraft.client.sound.instance.TickableSoundInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.logging.UncaughtExceptionLogger;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import paulscode.sound.SoundSystem;
import paulscode.sound.SoundSystemConfig;
import paulscode.sound.SoundSystemException;
import paulscode.sound.SoundSystemLogger;
import paulscode.sound.Source;
import paulscode.sound.codecs.CodecJOrbis;
import paulscode.sound.libraries.LibraryLWJGL3;

@Environment(EnvType.CLIENT)
public class SoundEngine {
    private static final Marker MARKER = MarkerManager.getMarker("SOUNDS");
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Set<Identifier> UNKNOWN_EVENTS = Sets.newHashSet();
    private final SoundManager manager;
    private final GameOptions options;
    private SoundEngine.System system;
    private boolean started;
    private int ticks;
    private final Map<String, SoundInstance> eventsByChannel = HashBiMap.create();
    private final Map<SoundInstance, String> channelsByEvent = ((BiMap)this.eventsByChannel).inverse();
    private final Multimap<SoundCategory, String> channelsByCategory = HashMultimap.create();
    private final List<TickableSoundInstance> tickableEvents = Lists.newArrayList();
    private final Map<SoundInstance, Integer> delayedEvents = Maps.newHashMap();
    private final Map<String, Integer> soundBuffer = Maps.newHashMap();
    private final List<SoundEventListener> listeners = Lists.newArrayList();
    private final List<String> channels = Lists.newArrayList();
    private final List<Sound> preloadQueue = Lists.newArrayList();

    public SoundEngine(SoundManager soundManager, GameOptions gameOptions) {
        this.manager = soundManager;
        this.options = gameOptions;

        try {
            SoundSystemConfig.addLibrary(LibraryLWJGL3.class);
            SoundSystemConfig.setCodec("ogg", CodecJOrbis.class);
        } catch (SoundSystemException soundSystemException) {
            LOGGER.error(MARKER, "Error linking with the LibraryJavaSound plug-in", soundSystemException);
        }
    }

    public void reload() {
        UNKNOWN_EVENTS.clear();

        for (SoundEvent soundEvent : SoundEvent.REGISTRY) {
            Identifier identifier = soundEvent.getLocation();
            if (this.manager.get(identifier) == null) {
                LOGGER.warn("Missing sound for event: {}", SoundEvent.REGISTRY.getKey(soundEvent));
                UNKNOWN_EVENTS.add(identifier);
            }
        }

        this.close();
        this.start();
    }

    private synchronized void start() {
        if (!this.started) {
            try {
                Thread thread = new Thread(new Runnable() {
                    @Override
                    public void run() {
                        SoundSystemConfig.setLogger(new SoundSystemLogger() {
                            @Override
                            public void message(String string, int i) {
                                if (!string.isEmpty()) {
                                    SoundEngine.LOGGER.info(string);
                                }
                            }

                            @Override
                            public void importantMessage(String string, int i) {
                                if (string.startsWith("Author:")) {
                                    SoundEngine.LOGGER.info("SoundSystem " + string);
                                } else if (!string.isEmpty()) {
                                    SoundEngine.LOGGER.warn(string);
                                }
                            }

                            @Override
                            public void errorMessage(String string, String string2, int i) {
                                if (!string2.isEmpty()) {
                                    SoundEngine.LOGGER.error("Error in class '{}'", string);
                                    SoundEngine.LOGGER.error(string2);
                                }
                            }
                        });
                        SoundEngine.this.system = SoundEngine.this.new System();
                        SoundEngine.this.started = true;
                        SoundEngine.this.system.setMasterVolume(SoundEngine.this.options.getSoundCategoryVolume(SoundCategory.MASTER));
                        Iterator<Sound> iterator = SoundEngine.this.preloadQueue.iterator();

                        while (iterator.hasNext()) {
                            Sound sound = iterator.next();
                            SoundEngine.this.doPreloadSound(sound);
                            iterator.remove();
                        }

                        SoundEngine.LOGGER.info(SoundEngine.MARKER, "Sound engine started");
                    }
                }, "Sound Library Loader");
                thread.setUncaughtExceptionHandler(new UncaughtExceptionLogger(LOGGER));
                thread.start();
            } catch (RuntimeException runtimeException) {
                LOGGER.error(MARKER, "Error starting SoundSystem. Turning off sounds & music", runtimeException);
                this.options.setSoundCategoryVolume(SoundCategory.MASTER, 0.0F);
                this.options.save();
            }
        }
    }

    private float getVolume(SoundCategory soundCategory) {
        return soundCategory != null && soundCategory != SoundCategory.MASTER ? this.options.getSoundCategoryVolume(soundCategory) : 1.0F;
    }

    public void setVolume(SoundCategory soundCategory, float f) {
        if (this.started) {
            if (soundCategory == SoundCategory.MASTER) {
                this.system.setMasterVolume(f);
            } else {
                for (String string : this.channelsByCategory.get(soundCategory)) {
                    SoundInstance soundInstance = this.eventsByChannel.get(string);
                    float g = this.getVolume(soundInstance);
                    if (g <= 0.0F) {
                        this.stop(soundInstance);
                    } else {
                        this.system.setVolume(string, g);
                    }
                }
            }
        }
    }

    public void close() {
        if (this.started) {
            this.stop();
            this.system.cleanup();
            this.started = false;
        }
    }

    public void stop() {
        if (this.started) {
            for (String string : this.eventsByChannel.keySet()) {
                this.system.stop(string);
            }

            this.eventsByChannel.clear();
            this.delayedEvents.clear();
            this.tickableEvents.clear();
            this.channels.clear();
            this.channelsByCategory.clear();
            this.soundBuffer.clear();
        }
    }

    public void addListener(SoundEventListener soundEventListener) {
        this.listeners.add(soundEventListener);
    }

    public void removeListener(SoundEventListener soundEventListener) {
        this.listeners.remove(soundEventListener);
    }

    public void tick() {
        this.ticks++;

        for (TickableSoundInstance tickableSoundInstance : this.tickableEvents) {
            tickableSoundInstance.tick();
            if (tickableSoundInstance.isStopped()) {
                this.stop(tickableSoundInstance);
            } else {
                String string = this.channelsByEvent.get(tickableSoundInstance);
                this.system.setVolume(string, this.getVolume(tickableSoundInstance));
                this.system.setPitch(string, this.getPitch(tickableSoundInstance));
                this.system.setPosition(string, tickableSoundInstance.getX(), tickableSoundInstance.getY(), tickableSoundInstance.getZ());
            }
        }

        Iterator<Entry<String, SoundInstance>> iterator = this.eventsByChannel.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry<String, SoundInstance> entry = iterator.next();
            String string2 = entry.getKey();
            SoundInstance soundInstance = entry.getValue();
            if (!this.system.playing(string2)) {
                int i = this.soundBuffer.get(string2);
                if (i <= this.ticks) {
                    int j = soundInstance.getPeriod();
                    if (soundInstance.isLooping() && j > 0) {
                        this.delayedEvents.put(soundInstance, this.ticks + j);
                    }

                    iterator.remove();
                    LOGGER.debug(MARKER, "Removed channel {} because it's not playing anymore", string2);
                    this.system.removeSource(string2);
                    this.soundBuffer.remove(string2);

                    try {
                        this.channelsByCategory.remove(soundInstance.getCategory(), string2);
                    } catch (RuntimeException var8) {
                    }

                    if (soundInstance instanceof TickableSoundInstance) {
                        this.tickableEvents.remove(soundInstance);
                    }
                }
            }
        }

        Iterator<Entry<SoundInstance, Integer>> iterator2 = this.delayedEvents.entrySet().iterator();

        while (iterator2.hasNext()) {
            Entry<SoundInstance, Integer> entry2 = iterator2.next();
            if (this.ticks >= entry2.getValue()) {
                SoundInstance soundInstance2 = entry2.getKey();
                if (soundInstance2 instanceof TickableSoundInstance) {
                    ((TickableSoundInstance)soundInstance2).tick();
                }

                this.play(soundInstance2);
                iterator2.remove();
            }
        }
    }

    public boolean isPlaying(SoundInstance soundInstance) {
        if (!this.started) {
            return false;
        }

        String string = this.channelsByEvent.get(soundInstance);
        return string == null ? false : this.system.playing(string) || this.soundBuffer.containsKey(string) && this.soundBuffer.get(string) <= this.ticks;
    }

    public void stop(SoundInstance soundInstance) {
        if (this.started) {
            String string = this.channelsByEvent.get(soundInstance);
            if (string != null) {
                this.system.stop(string);
            }
        }
    }

    public void play(SoundInstance soundInstance) {
        if (this.started) {
            SoundPool soundPool = soundInstance.resolve(this.manager);
            Identifier identifier = soundInstance.getLocation();
            if (soundPool == null) {
                if (UNKNOWN_EVENTS.add(identifier)) {
                    LOGGER.warn(MARKER, "Unable to play unknown soundEvent: {}", identifier);
                }
            } else {
                if (!this.listeners.isEmpty()) {
                    for (SoundEventListener soundEventListener : this.listeners) {
                        soundEventListener.onPlaySound(soundInstance, soundPool);
                    }
                }

                if (this.system.getMasterVolume() <= 0.0F) {
                    LOGGER.debug(MARKER, "Skipped playing soundEvent: {}, master volume was zero", identifier);
                } else {
                    Sound sound = soundInstance.getSound();
                    if (sound == SoundManager.MISSING_SOUND) {
                        if (UNKNOWN_EVENTS.add(identifier)) {
                            LOGGER.warn(MARKER, "Unable to play empty soundEvent: {}", identifier);
                        }
                    } else {
                        float f = soundInstance.getVolume();
                        float g = sound.getAttenuationDistance();
                        if (f > 1.0F) {
                            g *= f;
                        }

                        SoundCategory soundCategory = soundInstance.getCategory();
                        float h = this.getVolume(soundInstance);
                        float i = this.getPitch(soundInstance);
                        if (h == 0.0F) {
                            LOGGER.debug(MARKER, "Skipped playing sound {}, volume was zero.", sound.getLocation());
                        } else {
                            boolean bl = soundInstance.isLooping() && soundInstance.getPeriod() == 0;
                            String string = MathHelper.nextUuid(ThreadLocalRandom.current()).toString();
                            Identifier identifier2 = sound.getPath();
                            if (sound.isStream()) {
                                this.system
                                    .newStreamingSource(
                                        soundInstance.isRelative(),
                                        string,
                                        getSoundUrl(identifier2),
                                        identifier2.toString(),
                                        bl,
                                        soundInstance.getX(),
                                        soundInstance.getY(),
                                        soundInstance.getZ(),
                                        soundInstance.getAttenuationType().get(),
                                        g
                                    );
                            } else {
                                this.system
                                    .newSource(
                                        soundInstance.isRelative(),
                                        string,
                                        getSoundUrl(identifier2),
                                        identifier2.toString(),
                                        bl,
                                        soundInstance.getX(),
                                        soundInstance.getY(),
                                        soundInstance.getZ(),
                                        soundInstance.getAttenuationType().get(),
                                        g
                                    );
                            }

                            LOGGER.debug(MARKER, "Playing sound {} for event {} as channel {}", sound.getLocation(), identifier, string);
                            this.system.setPitch(string, i);
                            this.system.setVolume(string, h);
                            this.system.play(string);
                            this.soundBuffer.put(string, this.ticks + 20);
                            this.eventsByChannel.put(string, soundInstance);
                            this.channelsByCategory.put(soundCategory, string);
                            if (soundInstance instanceof TickableSoundInstance) {
                                this.tickableEvents.add((TickableSoundInstance)soundInstance);
                            }
                        }
                    }
                }
            }
        }
    }

    public void preloadSound(Sound sound) {
        this.preloadQueue.add(sound);
    }

    private void doPreloadSound(Sound sound) {
        Identifier identifier = sound.getPath();
        LOGGER.info(MARKER, "Preloading sound {}", identifier);
        this.system.loadSound(getSoundUrl(identifier), identifier.toString());
    }

    private float getPitch(SoundInstance soundInstance) {
        return MathHelper.clamp(soundInstance.getPitch(), 0.5F, 2.0F);
    }

    private float getVolume(SoundInstance soundInstance) {
        return MathHelper.clamp(soundInstance.getVolume() * this.getVolume(soundInstance.getCategory()), 0.0F, 1.0F);
    }

    public void pause() {
        for (Entry<String, SoundInstance> entry : this.eventsByChannel.entrySet()) {
            String string = entry.getKey();
            boolean bl = this.isPlaying(entry.getValue());
            if (bl) {
                LOGGER.debug(MARKER, "Pausing channel {}", string);
                this.system.pause(string);
                this.channels.add(string);
            }
        }
    }

    public void resume() {
        for (String string : this.channels) {
            LOGGER.debug(MARKER, "Resuming channel {}", string);
            this.system.play(string);
        }

        this.channels.clear();
    }

    public void playLater(SoundInstance soundInstance, int i) {
        this.delayedEvents.put(soundInstance, this.ticks + i);
    }

    private static URL getSoundUrl(final Identifier identifier) {
        String string = String.format("%s:%s:%s", "mcsounddomain", identifier.getNamespace(), identifier.getPath());
        URLStreamHandler uRLStreamHandler = new URLStreamHandler() {
            @Override
            protected URLConnection openConnection(URL uRL) {
                return new URLConnection(uRL) {
                    @Override
                    public void connect() {
                    }

                    @Override
                    public InputStream getInputStream() throws IOException {
                        return Minecraft.getInstance().getResourceManager().getResource(identifier).asStream();
                    }
                };
            }
        };

        try {
            return new URL(null, string, uRLStreamHandler);
        } catch (MalformedURLException malformedURLException) {
            throw new Error("TODO: Sanely handle url exception! :D");
        }
    }

    public void update(PlayerEntity playerEntity, float f) {
        if (this.started && playerEntity != null) {
            float g = playerEntity.lastPitch + (playerEntity.pitch - playerEntity.lastPitch) * f;
            float h = playerEntity.lastYaw + (playerEntity.yaw - playerEntity.lastYaw) * f;
            double d = playerEntity.lastX + (playerEntity.x - playerEntity.lastX) * f;
            double e = playerEntity.lastY + (playerEntity.y - playerEntity.lastY) * f + playerEntity.getEyeHeight();
            double i = playerEntity.lastZ + (playerEntity.z - playerEntity.lastZ) * f;
            float j = MathHelper.cos((h + 90.0F) * (float) (Math.PI / 180.0));
            float k = MathHelper.sin((h + 90.0F) * (float) (Math.PI / 180.0));
            float l = MathHelper.cos(-g * (float) (Math.PI / 180.0));
            float m = MathHelper.sin(-g * (float) (Math.PI / 180.0));
            float n = MathHelper.cos((-g + 90.0F) * (float) (Math.PI / 180.0));
            float o = MathHelper.sin((-g + 90.0F) * (float) (Math.PI / 180.0));
            float p = j * l;
            float q = m;
            float r = k * l;
            float s = j * n;
            float t = o;
            float u = k * n;
            this.system.setListenerPosition((float)d, (float)e, (float)i);
            this.system.setListenerOrientation(p, q, r, s, t, u);
        }
    }

    public void stop(@Nullable Identifier identifier, @Nullable SoundCategory soundCategory) {
        if (soundCategory != null) {
            for (String string : this.channelsByCategory.get(soundCategory)) {
                SoundInstance soundInstance = this.eventsByChannel.get(string);
                if (identifier == null) {
                    this.stop(soundInstance);
                } else if (soundInstance.getLocation().equals(identifier)) {
                    this.stop(soundInstance);
                }
            }
        } else if (identifier == null) {
            this.stop();
        } else {
            for (SoundInstance soundInstance2 : this.eventsByChannel.values()) {
                if (soundInstance2.getLocation().equals(identifier)) {
                    this.stop(soundInstance2);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class System extends SoundSystem {
        private System() {
        }

        @Override
        public boolean playing(String string) {
            synchronized (SoundSystemConfig.THREAD_SYNC) {
                if (this.soundLibrary == null) {
                    return false;
                }

                Map<String, Source> map = this.soundLibrary.getSources();
                if (map == null) {
                    return false;
                }

                Source source = map.get(string);
                return source == null ? false : source.playing() || source.paused() || source.preLoad;
            }
        }
    }
}

