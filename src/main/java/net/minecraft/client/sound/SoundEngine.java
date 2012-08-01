package net.minecraft.client.sound;

import java.io.File;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.options.GameOptions;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;
import paulscode.sound.SoundSystem;
import paulscode.sound.SoundSystemConfig;
import paulscode.sound.codecs.CodecJOrbis;
import paulscode.sound.codecs.CodecMus;
import paulscode.sound.codecs.CodecWav;
import paulscode.sound.libraries.LibraryLWJGLOpenAL;

@Environment(EnvType.CLIENT)
public class SoundEngine {
    private static SoundSystem system;
    private Sounds sounds = new Sounds();
    private Sounds records = new Sounds();
    private Sounds music = new Sounds();
    private int nextSoundEventIndex = 0;
    private GameOptions options;
    private static boolean started = false;
    private Random random = new Random();
    private int musicCooldown = this.random.nextInt(12000);

    public void load(GameOptions var1) {
        this.records.trimTrailingDigits = false;
        this.options = var1;
        if (!started && (var1 == null || var1.soundVolume != 0.0F || var1.musicVolume != 0.0F)) {
            this.start();
        }
    }

    private void start() {
        try {
            float var1 = this.options.soundVolume;
            float var2 = this.options.musicVolume;
            this.options.soundVolume = 0.0F;
            this.options.musicVolume = 0.0F;
            this.options.save();
            SoundSystemConfig.addLibrary(LibraryLWJGLOpenAL.class);
            SoundSystemConfig.setCodec("ogg", CodecJOrbis.class);
            SoundSystemConfig.setCodec("mus", CodecMus.class);
            SoundSystemConfig.setCodec("wav", CodecWav.class);
            system = new SoundSystem();
            this.options.soundVolume = var1;
            this.options.musicVolume = var2;
            this.options.save();
        } catch (Throwable var3) {
            var3.printStackTrace();
            System.err.println("error linking with the LibraryJavaSound plug-in");
        }

        started = true;
    }

    public void volumeChanged() {
        if (!started && (this.options.soundVolume != 0.0F || this.options.musicVolume != 0.0F)) {
            this.start();
        }

        if (started) {
            if (this.options.musicVolume == 0.0F) {
                system.stop("BgMusic");
            } else {
                system.setVolume("BgMusic", this.options.musicVolume);
            }
        }
    }

    public void close() {
        if (started) {
            system.cleanup();
        }
    }

    public void loadSound(String var1, File var2) {
        this.sounds.load(var1, var2);
    }

    public void loadRecord(String var1, File var2) {
        this.records.load(var1, var2);
    }

    public void loadMusic(String var1, File var2) {
        this.music.load(var1, var2);
    }

    public void tickMusic() {
        if (started && this.options.musicVolume != 0.0F) {
            if (!system.playing("BgMusic") && !system.playing("streaming")) {
                if (this.musicCooldown > 0) {
                    this.musicCooldown--;
                    return;
                }

                Sound var1 = this.music.getRandom();
                if (var1 != null) {
                    this.musicCooldown = this.random.nextInt(12000) + 12000;
                    system.backgroundMusic("BgMusic", var1.url, var1.path, false);
                    system.setVolume("BgMusic", this.options.musicVolume);
                    system.play("BgMusic");
                }
            }
        }
    }

    public void update(MobEntity var1, float var2) {
        if (started && this.options.soundVolume != 0.0F) {
            if (var1 != null) {
                float var3 = var1.lastYaw + (var1.yaw - var1.lastYaw) * var2;
                double var4 = var1.lastX + (var1.x - var1.lastX) * var2;
                double var6 = var1.lastY + (var1.y - var1.lastY) * var2;
                double var8 = var1.lastZ + (var1.z - var1.lastZ) * var2;
                float var10 = MathHelper.cos(-var3 * (float) (Math.PI / 180.0) - (float) Math.PI);
                float var11 = MathHelper.sin(-var3 * (float) (Math.PI / 180.0) - (float) Math.PI);
                float var12 = -var11;
                float var13 = 0.0F;
                float var14 = -var10;
                float var15 = 0.0F;
                float var16 = 1.0F;
                float var17 = 0.0F;
                system.setListenerPosition((float)var4, (float)var6, (float)var8);
                system.setListenerOrientation(var12, var13, var14, var15, var16, var17);
            }
        }
    }

    public void playRecord(String var1, float var2, float var3, float var4, float var5, float var6) {
        if (started && (this.options.soundVolume != 0.0F || var1 == null)) {
            String var7 = "streaming";
            if (system.playing("streaming")) {
                system.stop("streaming");
            }

            if (var1 != null) {
                Sound var8 = this.records.getRandom(var1);
                if (var8 != null && var5 > 0.0F) {
                    if (system.playing("BgMusic")) {
                        system.stop("BgMusic");
                    }

                    float var9 = 16.0F;
                    system.newStreamingSource(true, var7, var8.url, var8.path, false, var2, var3, var4, 2, var9 * 4.0F);
                    system.setVolume(var7, 0.5F * this.options.soundVolume);
                    system.play(var7);
                }
            }
        }
    }

    public void play(String var1, float var2, float var3, float var4, float var5, float var6) {
        if (started && this.options.soundVolume != 0.0F) {
            Sound var7 = this.sounds.getRandom(var1);
            if (var7 != null && var5 > 0.0F) {
                this.nextSoundEventIndex = (this.nextSoundEventIndex + 1) % 256;
                String var8 = "sound_" + this.nextSoundEventIndex;
                float var9 = 16.0F;
                if (var5 > 1.0F) {
                    var9 *= var5;
                }

                system.newSource(var5 > 1.0F, var8, var7.url, var7.path, false, var2, var3, var4, 2, var9);
                system.setPitch(var8, var6);
                if (var5 > 1.0F) {
                    var5 = 1.0F;
                }

                system.setVolume(var8, var5 * this.options.soundVolume);
                system.play(var8);
            }
        }
    }

    public void play(String var1, float var2, float var3) {
        if (started && this.options.soundVolume != 0.0F) {
            Sound var4 = this.sounds.getRandom(var1);
            if (var4 != null) {
                this.nextSoundEventIndex = (this.nextSoundEventIndex + 1) % 256;
                String var5 = "sound_" + this.nextSoundEventIndex;
                system.newSource(false, var5, var4.url, var4.path, false, 0.0F, 0.0F, 0.0F, 0, 0.0F);
                if (var2 > 1.0F) {
                    var2 = 1.0F;
                }

                var2 *= 0.25F;
                system.setPitch(var5, var3);
                system.setVolume(var5, var2 * this.options.soundVolume);
                system.play(var5);
            }
        }
    }
}

