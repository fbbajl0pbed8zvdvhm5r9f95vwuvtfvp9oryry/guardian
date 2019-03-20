package net.minecraft.client.sound.system;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.Camera;
import net.minecraft.client.sound.Sound;
import net.minecraft.client.sound.SoundEventListener;
import net.minecraft.client.sound.SoundPool;
import net.minecraft.client.sound.instance.SoundInstance;
import net.minecraft.client.sound.instance.TickableSoundInstance;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.unmapped.C_0273156;
import net.minecraft.unmapped.C_2195997;
import net.minecraft.unmapped.C_3574257;
import net.minecraft.unmapped.C_5661289;
import net.minecraft.unmapped.C_7017829;
import net.minecraft.unmapped.C_8913799;
import net.minecraft.util.logging.UncaughtExceptionLogger;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

@Environment(EnvType.CLIENT)
public class SoundEngine {
    private static final Marker MARKER = MarkerManager.getMarker("SOUNDS");
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Set<Identifier> UNKNOWN_EVENTS = Sets.newHashSet();
    private final SoundManager manager;
    private final GameOptions options;
    private boolean started;
    private final C_3574257 f_1373231 = new C_3574257();
    private final C_7017829 f_2346901 = this.f_1373231.m_0156796();
    private final C_5661289 f_1935556;
    private final C_0273156 f_2845224 = new C_0273156();
    private final C_2195997 f_2564557 = new C_2195997(this.f_1373231, this.f_2845224);
    private int ticks;
    private final Map<SoundInstance, C_2195997.C_9411054> f_3804964 = Maps.newHashMap();
    private final Multimap<SoundCategory, SoundInstance> f_6713792 = HashMultimap.create();
    private final List<TickableSoundInstance> tickableEvents = Lists.newArrayList();
    private final Map<SoundInstance, Integer> delayedEvents = Maps.newHashMap();
    private final Map<SoundInstance, Integer> f_9894451 = Maps.newHashMap();
    private final List<SoundEventListener> listeners = Lists.newArrayList();
    private final List<Sound> preloadQueue = Lists.newArrayList();

    public SoundEngine(SoundManager soundManager, GameOptions gameOptions, ResourceManager resourceManager) {
        this.manager = soundManager;
        this.options = gameOptions;
        this.f_1935556 = new C_5661289(resourceManager);
    }

    public void reload() {
        UNKNOWN_EVENTS.clear();

        for (SoundEvent soundEvent : Registry.SOUND_EVENT) {
            Identifier identifier = soundEvent.getLocation();
            if (this.manager.get(identifier) == null) {
                LOGGER.warn("Missing sound for event: {}", Registry.SOUND_EVENT.getKey(soundEvent));
                UNKNOWN_EVENTS.add(identifier);
            }
        }

        this.close();
        this.start();
    }

    private synchronized void start() {
        if (!this.started) {
            try {
                Thread thread = new Thread(() -> {
                    this.started = true;
                    this.f_1373231.m_7794083();
                    this.f_2346901.m_3748797();
                    this.f_2346901.m_1980130(this.options.getSoundCategoryVolume(SoundCategory.MASTER));
                    this.f_1935556.m_7476714(this.preloadQueue).join();
                    this.preloadQueue.clear();
                    LOGGER.info(MARKER, "Sound engine started");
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
                this.f_2346901.m_1980130(f);
            } else {
                this.f_3804964.forEach((soundInstance, c_9411054) -> {
                    float fx = this.getVolume(soundInstance);
                    c_9411054.m_1331993(c_8913799 -> {
                        if (fx <= 0.0F) {
                            c_8913799.m_0973982();
                        } else {
                            c_8913799.m_4917846(fx);
                        }
                    });
                });
            }
        }
    }

    public void close() {
        if (this.started) {
            this.stop();
            this.f_1935556.m_1286729();
            this.f_1373231.m_1439506();
            this.started = false;
        }
    }

    public void m_1234093(SoundInstance soundInstance) {
        if (this.started) {
            C_2195997.C_9411054 c_9411054 = this.f_3804964.remove(soundInstance);
            if (c_9411054 != null) {
                this.f_9894451.remove(soundInstance);
                c_9411054.m_1331993(C_8913799::m_0973982);
            }
        }
    }

    public void stop() {
        if (this.started) {
            this.f_2845224.m_5640930();
            this.f_3804964.values().forEach(c_9411054 -> c_9411054.m_1331993(C_8913799::m_0973982));
            this.f_3804964.clear();
            this.f_2564557.m_6907796();
            this.delayedEvents.clear();
            this.tickableEvents.clear();
            this.f_6713792.clear();
            this.f_9894451.clear();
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
            tickableSoundInstance.m_1976244();
            if (tickableSoundInstance.isStopped()) {
                this.m_1234093(tickableSoundInstance);
            } else {
                float f = this.getVolume(tickableSoundInstance);
                float g = this.getPitch(tickableSoundInstance);
                Vec3d vec3d = new Vec3d(tickableSoundInstance.getX(), tickableSoundInstance.getY(), tickableSoundInstance.getZ());
                C_2195997.C_9411054 c_9411054 = this.f_3804964.get(tickableSoundInstance);
                if (c_9411054 != null) {
                    c_9411054.m_1331993(c_8913799 -> {
                        c_8913799.m_4917846(f);
                        c_8913799.m_3487287(g);
                        c_8913799.m_4815806(vec3d);
                    });
                }
            }
        }

        Iterator<Entry<SoundInstance, C_2195997.C_9411054>> iterator = this.f_3804964.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry<SoundInstance, C_2195997.C_9411054> entry = iterator.next();
            C_2195997.C_9411054 c_94110542 = entry.getValue();
            SoundInstance soundInstance = entry.getKey();
            float h = this.options.getSoundCategoryVolume(soundInstance.getCategory());
            if (h <= 0.0F) {
                c_94110542.m_1331993(C_8913799::m_0973982);
                iterator.remove();
            } else if (c_94110542.m_6222322()) {
                int i = this.f_9894451.get(soundInstance);
                if (i <= this.ticks) {
                    int j = soundInstance.getPeriod();
                    if (soundInstance.isLooping() && j > 0) {
                        this.delayedEvents.put(soundInstance, this.ticks + j);
                    }

                    iterator.remove();
                    LOGGER.debug(MARKER, "Removed channel {} because it's not playing anymore", c_94110542);
                    this.f_9894451.remove(soundInstance);

                    try {
                        this.f_6713792.remove(soundInstance.getCategory(), c_94110542);
                    } catch (RuntimeException var9) {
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
                    ((TickableSoundInstance)soundInstance2).m_1976244();
                }

                this.play(soundInstance2);
                iterator2.remove();
            }
        }

        this.f_2564557.m_2840645();
    }

    public boolean isPlaying(SoundInstance soundInstance) {
        if (!this.started) {
            return false;
        } else {
            return this.f_9894451.containsKey(soundInstance) && this.f_9894451.get(soundInstance) <= this.ticks
                ? true
                : this.f_3804964.containsKey(soundInstance);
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

                if (this.f_2346901.m_6448667() <= 0.0F) {
                    LOGGER.debug(MARKER, "Skipped playing soundEvent: {}, master volume was zero", identifier);
                } else {
                    Sound sound = soundInstance.getSound();
                    if (sound == SoundManager.MISSING_SOUND) {
                        if (UNKNOWN_EVENTS.add(identifier)) {
                            LOGGER.warn(MARKER, "Unable to play empty soundEvent: {}", identifier);
                        }
                    } else {
                        float f = soundInstance.getVolume();
                        float g = Math.max(f, 1.0F) * sound.getAttenuationDistance();
                        SoundCategory soundCategory = soundInstance.getCategory();
                        float h = this.getVolume(soundInstance);
                        float i = this.getPitch(soundInstance);
                        SoundInstance.Attenuation attenuation = soundInstance.getAttenuationType();
                        boolean bl = soundInstance.isRelative();
                        if (h == 0.0F && !soundInstance.canStartSilent()) {
                            LOGGER.debug(MARKER, "Skipped playing sound {}, volume was zero.", sound.getLocation());
                        } else {
                            boolean bl2 = soundInstance.isLooping() && soundInstance.getPeriod() == 0;
                            Vec3d vec3d = new Vec3d(soundInstance.getX(), soundInstance.getY(), soundInstance.getZ());
                            C_2195997.C_9411054 c_9411054 = this.f_2564557
                                .m_5497557(sound.isStream() ? C_3574257.C_5005995.f_6162173 : C_3574257.C_5005995.f_7839174);
                            LOGGER.debug(MARKER, "Playing sound {} for event {}", sound.getLocation(), identifier);
                            this.f_9894451.put(soundInstance, this.ticks + 20);
                            this.f_3804964.put(soundInstance, c_9411054);
                            this.f_6713792.put(soundCategory, soundInstance);
                            c_9411054.m_1331993(c_8913799 -> {
                                c_8913799.m_3487287(i);
                                c_8913799.m_4917846(h);
                                if (attenuation == SoundInstance.Attenuation.LINEAR) {
                                    c_8913799.m_3839447(g);
                                } else {
                                    c_8913799.m_6858725();
                                }

                                c_8913799.m_0227959(bl2);
                                c_8913799.m_4815806(vec3d);
                                c_8913799.m_7431402(bl);
                            });
                            if (!sound.isStream()) {
                                this.f_1935556.m_4192628(sound.getPath()).thenAccept(c_0056035 -> c_9411054.m_1331993(c_8913799 -> {
                                    c_8913799.m_4694838(c_0056035);
                                    c_8913799.m_9545335();
                                }));
                            } else {
                                this.f_1935556.m_1796686(sound.getPath()).thenAccept(c_0909121 -> c_9411054.m_1331993(c_8913799 -> {
                                    c_8913799.m_0325500(c_0909121);
                                    c_8913799.m_9545335();
                                }));
                            }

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

    private float getPitch(SoundInstance soundInstance) {
        return MathHelper.clamp(soundInstance.getPitch(), 0.5F, 2.0F);
    }

    private float getVolume(SoundInstance soundInstance) {
        return MathHelper.clamp(soundInstance.getVolume() * this.getVolume(soundInstance.getCategory()), 0.0F, 1.0F);
    }

    public void m_4551103() {
        this.f_2564557.m_5003928(stream -> stream.forEach(C_8913799::m_6231607));
    }

    public void m_0593139() {
        this.f_2564557.m_5003928(stream -> stream.forEach(C_8913799::m_5981672));
    }

    public void playLater(SoundInstance soundInstance, int i) {
        this.delayedEvents.put(soundInstance, this.ticks + i);
    }

    public void update(Camera camera) {
        if (this.started && camera.m_6099129()) {
            Vec3d vec3d = camera.m_0477329();
            Vec3d vec3d2 = camera.m_3585668();
            Vec3d vec3d3 = camera.m_8602946();
            this.f_2845224.execute(() -> {
                this.f_2346901.m_7841381(vec3d);
                this.f_2346901.m_3778958(vec3d2, vec3d3);
            });
        }
    }

    public void stop(@Nullable Identifier identifier, @Nullable SoundCategory soundCategory) {
        if (soundCategory != null) {
            for (SoundInstance soundInstance : this.f_6713792.get(soundCategory)) {
                if (identifier == null || soundInstance.getLocation().equals(identifier)) {
                    this.m_1234093(soundInstance);
                }
            }
        } else if (identifier == null) {
            this.stop();
        } else {
            for (SoundInstance soundInstance2 : this.f_3804964.keySet()) {
                if (soundInstance2.getLocation().equals(identifier)) {
                    this.m_1234093(soundInstance2);
                }
            }
        }
    }
}

