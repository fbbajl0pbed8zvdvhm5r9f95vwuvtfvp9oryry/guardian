package net.minecraft.client.sound.system;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import io.netty.util.internal.ThreadLocalRandom;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.sound.Sound;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.client.sound.SoundPool;
import net.minecraft.client.sound.instance.SoundInstance;
import net.minecraft.client.sound.instance.TickableSoundInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import paulscode.sound.SoundSystemConfig;
import paulscode.sound.SoundSystemException;
import paulscode.sound.codecs.CodecJOrbis;
import paulscode.sound.libraries.LibraryLWJGLOpenAL;

@Environment(EnvType.CLIENT)
public class SoundEngine {
    private static final Marker MARKER = MarkerManager.getMarker("SOUNDS");
    private static final Logger LOGGER = LogManager.getLogger();
    private final SoundManager manager;
    private final GameOptions options;
    private SoundEngine__System system;
    private boolean started;
    private int ticks = 0;
    private final Map eventsByChannel = HashBiMap.create();
    private final Map channelsByEvent = ((BiMap)this.eventsByChannel).inverse();
    private Map sources = Maps.newHashMap();
    private final Multimap channelsByCategory = HashMultimap.create();
    private final List tickableEvents = Lists.newArrayList();
    private final Map delayedEvents = Maps.newHashMap();
    private final Map soundBuffer = Maps.newHashMap();

    public SoundEngine(SoundManager var1, GameOptions var2) {
        this.manager = var1;
        this.options = var2;

        try {
            SoundSystemConfig.addLibrary(LibraryLWJGLOpenAL.class);
            SoundSystemConfig.setCodec("ogg", CodecJOrbis.class);
        } catch (SoundSystemException var4) {
            LOGGER.error(MARKER, "Error linking with the LibraryJavaSound plug-in", var4);
        }
    }

    public void reload() {
        this.close();
        this.start();
    }

    private synchronized void start() {
        if (!this.started) {
            try {
                new Thread(new SoundEngine__68627886(this), "Sound Library Loader").start();
            } catch (RuntimeException var2) {
                LOGGER.error(MARKER, "Error starting SoundSystem. Turning off sounds & music", var2);
                this.options.setSoundCategoryVolume(SoundCategory.MASTER, 0.0F);
                this.options.save();
            }
        }
    }

    private float getVolume(SoundCategory var1) {
        return var1 != null && var1 != SoundCategory.MASTER ? this.options.getSoundCategoryVolume(var1) : 1.0F;
    }

    public void setVolume(SoundCategory var1, float var2) {
        if (this.started) {
            if (var1 == SoundCategory.MASTER) {
                this.system.setMasterVolume(var2);
            } else {
                for (String var4 : this.channelsByCategory.get(var1)) {
                    SoundInstance var5 = (SoundInstance)this.eventsByChannel.get(var4);
                    float var6 = this.getVolume(var5, (Sound)this.sources.get(var5), var1);
                    if (var6 <= 0.0F) {
                        this.stop(var5);
                    } else {
                        this.system.setVolume(var4, var6);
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
            for (String var2 : this.eventsByChannel.keySet()) {
                this.system.stop(var2);
            }

            this.eventsByChannel.clear();
            this.delayedEvents.clear();
            this.tickableEvents.clear();
            this.channelsByCategory.clear();
            this.sources.clear();
            this.soundBuffer.clear();
        }
    }

    public void tick() {
        this.ticks++;

        for (TickableSoundInstance var2 : this.tickableEvents) {
            var2.tick();
            if (var2.isStopped()) {
                this.stop(var2);
            } else {
                String var3 = (String)this.channelsByEvent.get(var2);
                this.system.setVolume(var3, this.getVolume(var2, (Sound)this.sources.get(var2), this.manager.get(var2.getLocation()).getCategory()));
                this.system.setPitch(var3, this.getPitch(var2, (Sound)this.sources.get(var2)));
                this.system.setPosition(var3, var2.getX(), var2.getY(), var2.getZ());
            }
        }

        Iterator var9 = this.eventsByChannel.entrySet().iterator();

        while (var9.hasNext()) {
            Entry var10 = (Entry)var9.next();
            String var12 = (String)var10.getKey();
            SoundInstance var4 = (SoundInstance)var10.getValue();
            if (!this.system.playing(var12)) {
                int var5 = (Integer)this.soundBuffer.get(var12);
                if (var5 <= this.ticks) {
                    int var6 = var4.getPeriod();
                    if (var4.isLooping() && var6 > 0) {
                        this.delayedEvents.put(var4, this.ticks + var6);
                    }

                    var9.remove();
                    LOGGER.debug(MARKER, "Removed channel {} because it's not playing anymore", var12);
                    this.system.removeSource(var12);
                    this.soundBuffer.remove(var12);
                    this.sources.remove(var4);

                    try {
                        this.channelsByCategory.remove(this.manager.get(var4.getLocation()).getCategory(), var12);
                    } catch (RuntimeException var8) {
                    }

                    if (var4 instanceof TickableSoundInstance) {
                        this.tickableEvents.remove(var4);
                    }
                }
            }
        }

        Iterator var11 = this.delayedEvents.entrySet().iterator();

        while (var11.hasNext()) {
            Entry var13 = (Entry)var11.next();
            if (this.ticks >= (Integer)var13.getValue()) {
                SoundInstance var14 = (SoundInstance)var13.getKey();
                if (var14 instanceof TickableSoundInstance) {
                    ((TickableSoundInstance)var14).tick();
                }

                this.play(var14);
                var11.remove();
            }
        }
    }

    public boolean isPlaying(SoundInstance var1) {
        if (!this.started) {
            return false;
        }

        String var2 = (String)this.channelsByEvent.get(var1);
        return var2 == null ? false : this.system.playing(var2) || this.soundBuffer.containsKey(var2) && (Integer)this.soundBuffer.get(var2) <= this.ticks;
    }

    public void stop(SoundInstance var1) {
        if (this.started) {
            String var2 = (String)this.channelsByEvent.get(var1);
            if (var2 != null) {
                this.system.stop(var2);
            }
        }
    }

    public void play(SoundInstance var1) {
        if (this.started) {
            if (this.system.getMasterVolume() <= 0.0F) {
                LOGGER.debug(MARKER, "Skipped playing soundEvent: {}, master volume was zero", var1.getLocation());
            } else {
                SoundPool var2 = this.manager.get(var1.getLocation());
                if (var2 == null) {
                    LOGGER.warn(MARKER, "Unable to play unknown soundEvent: {}", var1.getLocation());
                } else {
                    Sound var3 = var2.get();
                    if (var3 == SoundManager.MISSING_SOUND) {
                        LOGGER.warn(MARKER, "Unable to play empty soundEvent: {}", var2.getLocation());
                    } else {
                        float var4 = var1.getVolume();
                        float var5 = 16.0F;
                        if (var4 > 1.0F) {
                            var5 *= var4;
                        }

                        SoundCategory var6 = var2.getCategory();
                        float var7 = this.getVolume(var1, var3, var6);
                        double var8 = this.getPitch(var1, var3);
                        Identifier var10 = var3.getLocation();
                        if (var7 == 0.0F) {
                            LOGGER.debug(MARKER, "Skipped playing sound {}, volume was zero.", var10);
                        } else {
                            boolean var11 = var1.isLooping() && var1.getPeriod() == 0;
                            String var12 = MathHelper.nextUuid(ThreadLocalRandom.current()).toString();
                            if (var3.isStream()) {
                                this.system
                                    .newStreamingSource(
                                        false,
                                        var12,
                                        getSoundUrl(var10),
                                        var10.toString(),
                                        var11,
                                        var1.getX(),
                                        var1.getY(),
                                        var1.getZ(),
                                        var1.getAttenuationType().get(),
                                        var5
                                    );
                            } else {
                                this.system
                                    .newSource(
                                        false,
                                        var12,
                                        getSoundUrl(var10),
                                        var10.toString(),
                                        var11,
                                        var1.getX(),
                                        var1.getY(),
                                        var1.getZ(),
                                        var1.getAttenuationType().get(),
                                        var5
                                    );
                            }

                            LOGGER.debug(MARKER, "Playing sound {} for event {} as channel {}", var3.getLocation(), var2.getLocation(), var12);
                            this.system.setPitch(var12, (float)var8);
                            this.system.setVolume(var12, var7);
                            this.system.play(var12);
                            this.soundBuffer.put(var12, this.ticks + 20);
                            this.eventsByChannel.put(var12, var1);
                            this.sources.put(var1, var3);
                            if (var6 != SoundCategory.MASTER) {
                                this.channelsByCategory.put(var6, var12);
                            }

                            if (var1 instanceof TickableSoundInstance) {
                                this.tickableEvents.add((TickableSoundInstance)var1);
                            }
                        }
                    }
                }
            }
        }
    }

    private float getPitch(SoundInstance var1, Sound var2) {
        return (float)MathHelper.clamp(var1.getPitch() * var2.getVolume(), 0.5, 2.0);
    }

    private float getVolume(SoundInstance var1, Sound var2, SoundCategory var3) {
        return (float)MathHelper.clamp(var1.getVolume() * var2.getPitch(), 0.0, 1.0) * this.getVolume(var3);
    }

    public void pause() {
        for (String var2 : this.eventsByChannel.keySet()) {
            LOGGER.debug(MARKER, "Pausing channel {}", var2);
            this.system.pause(var2);
        }
    }

    public void resume() {
        for (String var2 : this.eventsByChannel.keySet()) {
            LOGGER.debug(MARKER, "Resuming channel {}", var2);
            this.system.play(var2);
        }
    }

    public void playLater(SoundInstance var1, int var2) {
        this.delayedEvents.put(var1, this.ticks + var2);
    }

    private static URL getSoundUrl(Identifier var0) {
        String var1 = String.format("%s:%s:%s", "mcsounddomain", var0.getNamespace(), var0.getPath());
        SoundEngine__29941098 var2 = new SoundEngine__29941098(var0);

        try {
            return new URL(null, var1, var2);
        } catch (MalformedURLException var4) {
            throw new Error("TODO: Sanely handle url exception! :D");
        }
    }

    public void update(PlayerEntity var1, float var2) {
        if (this.started && var1 != null) {
            float var3 = var1.lastPitch + (var1.pitch - var1.lastPitch) * var2;
            float var4 = var1.lastYaw + (var1.yaw - var1.lastYaw) * var2;
            double var5 = var1.lastX + (var1.x - var1.lastX) * var2;
            double var7 = var1.lastY + (var1.y - var1.lastY) * var2 + var1.getEyeHeight();
            double var9 = var1.lastZ + (var1.z - var1.lastZ) * var2;
            float var11 = MathHelper.cos((var4 + 90.0F) * (float) (Math.PI / 180.0));
            float var12 = MathHelper.sin((var4 + 90.0F) * (float) (Math.PI / 180.0));
            float var13 = MathHelper.cos(-var3 * (float) (Math.PI / 180.0));
            float var14 = MathHelper.sin(-var3 * (float) (Math.PI / 180.0));
            float var15 = MathHelper.cos((-var3 + 90.0F) * (float) (Math.PI / 180.0));
            float var16 = MathHelper.sin((-var3 + 90.0F) * (float) (Math.PI / 180.0));
            float var17 = var11 * var13;
            float var18 = var14;
            float var19 = var12 * var13;
            float var20 = var11 * var15;
            float var21 = var16;
            float var22 = var12 * var15;
            this.system.setListenerPosition((float)var5, (float)var7, (float)var9);
            this.system.setListenerOrientation(var17, var18, var19, var20, var21, var22);
        }
    }
}

