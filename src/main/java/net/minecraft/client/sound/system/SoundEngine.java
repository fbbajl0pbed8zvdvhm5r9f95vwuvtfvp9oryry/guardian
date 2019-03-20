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
import net.minecraft.unmapped.C_08606877;
import net.minecraft.unmapped.C_15920857;
import net.minecraft.unmapped.C_34362112;
import net.minecraft.unmapped.C_66061785;
import net.minecraft.unmapped.C_74689257;
import net.minecraft.unmapped.C_99760851;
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
    private final C_34362112 f_62053140 = new C_34362112();
    private final C_74689257 f_41516297 = this.f_62053140.m_15827869();
    private final C_99760851 f_53758635;
    private final C_08606877 f_85851990 = new C_08606877();
    private final C_66061785 f_69976874 = new C_66061785(this.f_62053140, this.f_85851990);
    private int ticks;
    private final Map<SoundInstance, C_66061785.C_72446098> f_85732013 = Maps.newHashMap();
    private final Multimap<SoundCategory, SoundInstance> f_82130940 = HashMultimap.create();
    private final List<TickableSoundInstance> tickableEvents = Lists.newArrayList();
    private final Map<SoundInstance, Integer> delayedEvents = Maps.newHashMap();
    private final Map<SoundInstance, Integer> f_51231489 = Maps.newHashMap();
    private final List<SoundEventListener> listeners = Lists.newArrayList();
    private final List<Sound> preloadQueue = Lists.newArrayList();

    public SoundEngine(SoundManager soundManager, GameOptions gameOptions, ResourceManager resourceManager) {
        this.manager = soundManager;
        this.options = gameOptions;
        this.f_53758635 = new C_99760851(resourceManager);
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
                    this.f_62053140.m_07816106();
                    this.f_41516297.m_64213465();
                    this.f_41516297.m_15687448(this.options.getSoundCategoryVolume(SoundCategory.MASTER));
                    this.f_53758635.m_20836564(this.preloadQueue).join();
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
                this.f_41516297.m_15687448(f);
            } else {
                this.f_85732013.forEach((soundInstance, c_72446098) -> {
                    float fx = this.getVolume(soundInstance);
                    c_72446098.m_26853575(c_15920857 -> {
                        if (fx <= 0.0F) {
                            c_15920857.m_70591291();
                        } else {
                            c_15920857.m_67172009(fx);
                        }
                    });
                });
            }
        }
    }

    public void close() {
        if (this.started) {
            this.stop();
            this.f_53758635.m_50573037();
            this.f_62053140.m_88721981();
            this.started = false;
        }
    }

    public void m_22701453(SoundInstance soundInstance) {
        if (this.started) {
            C_66061785.C_72446098 c_72446098 = this.f_85732013.remove(soundInstance);
            if (c_72446098 != null) {
                this.f_51231489.remove(soundInstance);
                c_72446098.m_26853575(C_15920857::m_70591291);
            }
        }
    }

    public void stop() {
        if (this.started) {
            this.f_85851990.m_00631699();
            this.f_85732013.values().forEach(c_72446098 -> c_72446098.m_26853575(C_15920857::m_70591291));
            this.f_85732013.clear();
            this.f_69976874.m_07266243();
            this.delayedEvents.clear();
            this.tickableEvents.clear();
            this.f_82130940.clear();
            this.f_51231489.clear();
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
            tickableSoundInstance.m_65302345();
            if (tickableSoundInstance.isStopped()) {
                this.m_22701453(tickableSoundInstance);
            } else {
                float f = this.getVolume(tickableSoundInstance);
                float g = this.getPitch(tickableSoundInstance);
                Vec3d vec3d = new Vec3d(tickableSoundInstance.getX(), tickableSoundInstance.getY(), tickableSoundInstance.getZ());
                C_66061785.C_72446098 c_72446098 = this.f_85732013.get(tickableSoundInstance);
                if (c_72446098 != null) {
                    c_72446098.m_26853575(c_15920857 -> {
                        c_15920857.m_67172009(f);
                        c_15920857.m_48772044(g);
                        c_15920857.m_61398017(vec3d);
                    });
                }
            }
        }

        Iterator<Entry<SoundInstance, C_66061785.C_72446098>> iterator = this.f_85732013.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry<SoundInstance, C_66061785.C_72446098> entry = iterator.next();
            C_66061785.C_72446098 c_724460982 = entry.getValue();
            SoundInstance soundInstance = entry.getKey();
            float h = this.options.getSoundCategoryVolume(soundInstance.getCategory());
            if (h <= 0.0F) {
                c_724460982.m_26853575(C_15920857::m_70591291);
                iterator.remove();
            } else if (c_724460982.m_07835889()) {
                int i = this.f_51231489.get(soundInstance);
                if (i <= this.ticks) {
                    int j = soundInstance.getPeriod();
                    if (soundInstance.isLooping() && j > 0) {
                        this.delayedEvents.put(soundInstance, this.ticks + j);
                    }

                    iterator.remove();
                    LOGGER.debug(MARKER, "Removed channel {} because it's not playing anymore", c_724460982);
                    this.f_51231489.remove(soundInstance);

                    try {
                        this.f_82130940.remove(soundInstance.getCategory(), c_724460982);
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
                    ((TickableSoundInstance)soundInstance2).m_65302345();
                }

                this.play(soundInstance2);
                iterator2.remove();
            }
        }

        this.f_69976874.m_80237575();
    }

    public boolean isPlaying(SoundInstance soundInstance) {
        if (!this.started) {
            return false;
        } else {
            return this.f_51231489.containsKey(soundInstance) && this.f_51231489.get(soundInstance) <= this.ticks
                ? true
                : this.f_85732013.containsKey(soundInstance);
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

                if (this.f_41516297.m_73041130() <= 0.0F) {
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
                            C_66061785.C_72446098 c_72446098 = this.f_69976874
                                .m_12414349(sound.isStream() ? C_34362112.C_38821694.STREAMING : C_34362112.C_38821694.STATIC);
                            LOGGER.debug(MARKER, "Playing sound {} for event {}", sound.getLocation(), identifier);
                            this.f_51231489.put(soundInstance, this.ticks + 20);
                            this.f_85732013.put(soundInstance, c_72446098);
                            this.f_82130940.put(soundCategory, soundInstance);
                            c_72446098.m_26853575(c_15920857 -> {
                                c_15920857.m_48772044(i);
                                c_15920857.m_67172009(h);
                                if (attenuation == SoundInstance.Attenuation.LINEAR) {
                                    c_15920857.m_76454103(g);
                                } else {
                                    c_15920857.m_07702550();
                                }

                                c_15920857.m_45252498(bl2);
                                c_15920857.m_61398017(vec3d);
                                c_15920857.m_86037618(bl);
                            });
                            if (!sound.isStream()) {
                                this.f_53758635.m_31918462(sound.getPath()).thenAccept(c_53519563 -> c_72446098.m_26853575(c_15920857 -> {
                                    c_15920857.m_32726592(c_53519563);
                                    c_15920857.m_42680874();
                                }));
                            } else {
                                this.f_53758635.m_42949576(sound.getPath()).thenAccept(c_80178284 -> c_72446098.m_26853575(c_15920857 -> {
                                    c_15920857.m_44737503(c_80178284);
                                    c_15920857.m_42680874();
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

    public void m_29899686() {
        this.f_69976874.m_36345955(stream -> stream.forEach(C_15920857::m_25952205));
    }

    public void m_85162542() {
        this.f_69976874.m_36345955(stream -> stream.forEach(C_15920857::m_25783204));
    }

    public void playLater(SoundInstance soundInstance, int i) {
        this.delayedEvents.put(soundInstance, this.ticks + i);
    }

    public void update(Camera camera) {
        if (this.started && camera.m_51558078()) {
            Vec3d vec3d = camera.m_10610650();
            Vec3d vec3d2 = camera.m_49958644();
            Vec3d vec3d3 = camera.m_04977857();
            this.f_85851990.execute(() -> {
                this.f_41516297.m_10630834(vec3d);
                this.f_41516297.m_85064321(vec3d2, vec3d3);
            });
        }
    }

    public void stop(@Nullable Identifier identifier, @Nullable SoundCategory soundCategory) {
        if (soundCategory != null) {
            for (SoundInstance soundInstance : this.f_82130940.get(soundCategory)) {
                if (identifier == null || soundInstance.getLocation().equals(identifier)) {
                    this.m_22701453(soundInstance);
                }
            }
        } else if (identifier == null) {
            this.stop();
        } else {
            for (SoundInstance soundInstance2 : this.f_85732013.keySet()) {
                if (soundInstance2.getLocation().equals(identifier)) {
                    this.m_22701453(soundInstance2);
                }
            }
        }
    }
}

