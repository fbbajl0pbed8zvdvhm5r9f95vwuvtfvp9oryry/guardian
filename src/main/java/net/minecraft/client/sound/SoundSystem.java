package net.minecraft.client.sound;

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
import net.minecraft.class_4850;
import net.minecraft.class_4852;
import net.minecraft.client.option.GameOptions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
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
public class SoundSystem {
    private static final Marker MARKER = MarkerManager.getMarker("SOUNDS");
    private static final Logger LOGGER = LogManager.getLogger();
    private final SoundManager manager;
    private final GameOptions options;
    private class_1907 field_8193;
    private boolean started;
    private int ticks = 0;
    private final Map field_8195 = HashBiMap.create();
    private final Map field_8196 = ((BiMap)this.field_8195).inverse();
    private Map sources = Maps.newHashMap();
    private final Multimap field_8198 = HashMultimap.create();
    private final List field_8199 = Lists.newArrayList();
    private final Map startTicks = Maps.newHashMap();
    private final Map field_8201 = Maps.newHashMap();

    public SoundSystem(SoundManager var1, GameOptions var2) {
        this.manager = var1;
        this.options = var2;

        try {
            SoundSystemConfig.addLibrary(LibraryLWJGLOpenAL.class);
            SoundSystemConfig.setCodec("ogg", CodecJOrbis.class);
        } catch (SoundSystemException var4) {
            LOGGER.error(MARKER, "Error linking with the LibraryJavaSound plug-in", var4);
        }
    }

    public void reloadSounds() {
        this.stop();
        this.start();
    }

    private synchronized void start() {
        if (!this.started) {
            try {
                new Thread(new class_4850(this), "Sound Library Loader").start();
            } catch (RuntimeException var2) {
                LOGGER.error(MARKER, "Error starting SoundSystem. Turning off sounds & music", var2);
                this.options.setSoundVolume(SoundCategory.MASTER, 0.0F);
                this.options.save();
            }
        }
    }

    private float getSoundVolume(SoundCategory var1) {
        return var1 != null && var1 != SoundCategory.MASTER ? this.options.getSoundVolume(var1) : 1.0F;
    }

    public void updateSoundVolume(SoundCategory var1, float var2) {
        if (this.started) {
            if (var1 == SoundCategory.MASTER) {
                this.field_8193.setMasterVolume(var2);
            } else {
                for (String var4 : this.field_8198.get(var1)) {
                    SoundInstance var5 = (SoundInstance)this.field_8195.get(var4);
                    float var6 = this.method_7100(var5, (Sound)this.sources.get(var5), var1);
                    if (var6 <= 0.0F) {
                        this.stop(var5);
                    } else {
                        this.field_8193.setVolume(var4, var6);
                    }
                }
            }
        }
    }

    public void stop() {
        if (this.started) {
            this.stopAll();
            this.field_8193.cleanup();
            this.started = false;
        }
    }

    public void stopAll() {
        if (this.started) {
            for (String var2 : this.field_8195.keySet()) {
                this.field_8193.stop(var2);
            }

            this.field_8195.clear();
            this.startTicks.clear();
            this.field_8199.clear();
            this.field_8198.clear();
            this.sources.clear();
            this.field_8201.clear();
        }
    }

    public void tick() {
        this.ticks++;

        for (TickableSoundInstance var2 : this.field_8199) {
            var2.tick();
            if (var2.isDone()) {
                this.stop(var2);
            } else {
                String var3 = (String)this.field_8196.get(var2);
                this.field_8193
                    .setVolume(var3, this.method_7100(var2, (Sound)this.sources.get(var2), this.manager.get(var2.getIdentifier()).getSoundCategory()));
                this.field_8193.setPitch(var3, this.method_7099(var2, (Sound)this.sources.get(var2)));
                this.field_8193.setPosition(var3, var2.getX(), var2.getY(), var2.getZ());
            }
        }

        Iterator var9 = this.field_8195.entrySet().iterator();

        while (var9.hasNext()) {
            Entry var10 = (Entry)var9.next();
            String var12 = (String)var10.getKey();
            SoundInstance var4 = (SoundInstance)var10.getValue();
            if (!this.field_8193.playing(var12)) {
                int var5 = (Integer)this.field_8201.get(var12);
                if (var5 <= this.ticks) {
                    int var6 = var4.getRepeatDelay();
                    if (var4.isRepeatable() && var6 > 0) {
                        this.startTicks.put(var4, this.ticks + var6);
                    }

                    var9.remove();
                    LOGGER.debug(MARKER, "Removed channel {} because it's not playing anymore", var12);
                    this.field_8193.removeSource(var12);
                    this.field_8201.remove(var12);
                    this.sources.remove(var4);

                    try {
                        this.field_8198.remove(this.manager.get(var4.getIdentifier()).getSoundCategory(), var12);
                    } catch (RuntimeException var8) {
                    }

                    if (var4 instanceof TickableSoundInstance) {
                        this.field_8199.remove(var4);
                    }
                }
            }
        }

        Iterator var11 = this.startTicks.entrySet().iterator();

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

        String var2 = (String)this.field_8196.get(var1);
        return var2 == null ? false : this.field_8193.playing(var2) || this.field_8201.containsKey(var2) && (Integer)this.field_8201.get(var2) <= this.ticks;
    }

    public void stop(SoundInstance var1) {
        if (this.started) {
            String var2 = (String)this.field_8196.get(var1);
            if (var2 != null) {
                this.field_8193.stop(var2);
            }
        }
    }

    public void play(SoundInstance var1) {
        if (this.started) {
            if (this.field_8193.getMasterVolume() <= 0.0F) {
                LOGGER.debug(MARKER, "Skipped playing soundEvent: {}, master volume was zero", var1.getIdentifier());
            } else {
                WeightedSoundSet var2 = this.manager.get(var1.getIdentifier());
                if (var2 == null) {
                    LOGGER.warn(MARKER, "Unable to play unknown soundEvent: {}", var1.getIdentifier());
                } else {
                    Sound var3 = var2.getSound();
                    if (var3 == SoundManager.MISSING_SOUND) {
                        LOGGER.warn(MARKER, "Unable to play empty soundEvent: {}", var2.getIdentifier());
                    } else {
                        float var4 = var1.getVolume();
                        float var5 = 16.0F;
                        if (var4 > 1.0F) {
                            var5 *= var4;
                        }

                        SoundCategory var6 = var2.getSoundCategory();
                        float var7 = this.method_7100(var1, var3, var6);
                        double var8 = this.method_7099(var1, var3);
                        Identifier var10 = var3.getIdentifier();
                        if (var7 == 0.0F) {
                            LOGGER.debug(MARKER, "Skipped playing sound {}, volume was zero.", var10);
                        } else {
                            boolean var11 = var1.isRepeatable() && var1.getRepeatDelay() == 0;
                            String var12 = MathHelper.randomUuid(ThreadLocalRandom.current()).toString();
                            if (var3.method_7094()) {
                                this.field_8193
                                    .newStreamingSource(
                                        false,
                                        var12,
                                        method_7096(var10),
                                        var10.toString(),
                                        var11,
                                        var1.getX(),
                                        var1.getY(),
                                        var1.getZ(),
                                        var1.method_7081().method_7082(),
                                        var5
                                    );
                            } else {
                                this.field_8193
                                    .newSource(
                                        false,
                                        var12,
                                        method_7096(var10),
                                        var10.toString(),
                                        var11,
                                        var1.getX(),
                                        var1.getY(),
                                        var1.getZ(),
                                        var1.method_7081().method_7082(),
                                        var5
                                    );
                            }

                            LOGGER.debug(MARKER, "Playing sound {} for event {} as channel {}", var3.getIdentifier(), var2.getIdentifier(), var12);
                            this.field_8193.setPitch(var12, (float)var8);
                            this.field_8193.setVolume(var12, var7);
                            this.field_8193.play(var12);
                            this.field_8201.put(var12, this.ticks + 20);
                            this.field_8195.put(var12, var1);
                            this.sources.put(var1, var3);
                            if (var6 != SoundCategory.MASTER) {
                                this.field_8198.put(var6, var12);
                            }

                            if (var1 instanceof TickableSoundInstance) {
                                this.field_8199.add((TickableSoundInstance)var1);
                            }
                        }
                    }
                }
            }
        }
    }

    private float method_7099(SoundInstance var1, Sound var2) {
        return (float)MathHelper.clamp(var1.getPitch() * var2.getVolume(), 0.5, 2.0);
    }

    private float method_7100(SoundInstance var1, Sound var2, SoundCategory var3) {
        return (float)MathHelper.clamp(var1.getVolume() * var2.getPitch(), 0.0, 1.0) * this.getSoundVolume(var3);
    }

    public void pauseAll() {
        for (String var2 : this.field_8195.keySet()) {
            LOGGER.debug(MARKER, "Pausing channel {}", var2);
            this.field_8193.pause(var2);
        }
    }

    public void resumeAll() {
        for (String var2 : this.field_8195.keySet()) {
            LOGGER.debug(MARKER, "Resuming channel {}", var2);
            this.field_8193.play(var2);
        }
    }

    public void play(SoundInstance var1, int var2) {
        this.startTicks.put(var1, this.ticks + var2);
    }

    private static URL method_7096(Identifier var0) {
        String var1 = String.format("%s:%s:%s", "mcsounddomain", var0.getNamespace(), var0.getPath());
        class_4852 var2 = new class_4852(var0);

        try {
            return new URL(null, var1, var2);
        } catch (MalformedURLException var4) {
            throw new Error("TODO: Sanely handle url exception! :D");
        }
    }

    public void updateListenerPosition(PlayerEntity var1, float var2) {
        if (this.started && var1 != null) {
            float var3 = var1.prevPitch + (var1.pitch - var1.prevPitch) * var2;
            float var4 = var1.prevYaw + (var1.yaw - var1.prevYaw) * var2;
            double var5 = var1.prevX + (var1.x - var1.prevX) * var2;
            double var7 = var1.prevY + (var1.y - var1.prevY) * var2 + var1.getEyeHeight();
            double var9 = var1.prevZ + (var1.z - var1.prevZ) * var2;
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
            this.field_8193.setListenerPosition((float)var5, (float)var7, (float)var9);
            this.field_8193.setListenerOrientation(var17, var18, var19, var20, var21, var22);
        }
    }
}

