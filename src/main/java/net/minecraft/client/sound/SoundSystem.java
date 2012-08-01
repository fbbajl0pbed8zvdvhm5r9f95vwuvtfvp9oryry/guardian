package net.minecraft.client.sound;

import java.io.File;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_619;
import net.minecraft.client.option.GameOptions;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;
import paulscode.sound.SoundSystemConfig;
import paulscode.sound.codecs.CodecJOrbis;
import paulscode.sound.codecs.CodecWav;
import paulscode.sound.libraries.LibraryLWJGLOpenAL;

@Environment(EnvType.CLIENT)
public class SoundSystem {
    private static paulscode.sound.SoundSystem soundSystem;
    private SoundLoader soundsLoader = new SoundLoader();
    private SoundLoader bgMusicLoader = new SoundLoader();
    private SoundLoader musicLoader = new SoundLoader();
    private int field_2263 = 0;
    private GameOptions options;
    private static boolean started = false;
    private Random rnd = new Random();
    private int field_2267 = this.rnd.nextInt(12000);

    public void reload(GameOptions var1) {
        this.bgMusicLoader.field_2269 = false;
        this.options = var1;
        if (!started && (var1 == null || var1.soundVolume != 0.0F || var1.musicVolume != 0.0F)) {
            this.startSoundSystem();
        }
    }

    private void startSoundSystem() {
        try {
            float var1 = this.options.soundVolume;
            float var2 = this.options.musicVolume;
            this.options.soundVolume = 0.0F;
            this.options.musicVolume = 0.0F;
            this.options.save();
            SoundSystemConfig.addLibrary(LibraryLWJGLOpenAL.class);
            SoundSystemConfig.setCodec("ogg", CodecJOrbis.class);
            SoundSystemConfig.setCodec("mus", class_619.class);
            SoundSystemConfig.setCodec("wav", CodecWav.class);
            soundSystem = new paulscode.sound.SoundSystem();
            this.options.soundVolume = var1;
            this.options.musicVolume = var2;
            this.options.save();
        } catch (Throwable var3) {
            var3.printStackTrace();
            System.err.println("error linking with the LibraryJavaSound plug-in");
        }

        started = true;
    }

    public void updateMusicVolume() {
        if (!started && (this.options.soundVolume != 0.0F || this.options.musicVolume != 0.0F)) {
            this.startSoundSystem();
        }

        if (started) {
            if (this.options.musicVolume == 0.0F) {
                soundSystem.stop("BgMusic");
            } else {
                soundSystem.setVolume("BgMusic", this.options.musicVolume);
            }
        }
    }

    public void stop() {
        if (started) {
            soundSystem.cleanup();
        }
    }

    public void getSound(String var1, File var2) {
        this.soundsLoader.getSound(var1, var2);
    }

    public void getBackgroundMusic(String var1, File var2) {
        this.bgMusicLoader.getSound(var1, var2);
    }

    public void getMusic(String var1, File var2) {
        this.musicLoader.getSound(var1, var2);
    }

    public void method_1717() {
        if (started && this.options.musicVolume != 0.0F) {
            if (!soundSystem.playing("BgMusic") && !soundSystem.playing("streaming")) {
                if (this.field_2267 > 0) {
                    this.field_2267--;
                    return;
                }

                Sound var1 = this.musicLoader.getSoundRandom();
                if (var1 != null) {
                    this.field_2267 = this.rnd.nextInt(12000) + 12000;
                    soundSystem.backgroundMusic("BgMusic", var1.field_2258, var1.field_2257, false);
                    soundSystem.setVolume("BgMusic", this.options.musicVolume);
                    soundSystem.play("BgMusic");
                }
            }
        }
    }

    public void updateListener(MobEntity var1, float var2) {
        if (started && this.options.soundVolume != 0.0F) {
            if (var1 != null) {
                float var3 = var1.prevYaw + (var1.yaw - var1.prevYaw) * var2;
                double var4 = var1.prevX + (var1.x - var1.prevX) * var2;
                double var6 = var1.prevY + (var1.y - var1.prevY) * var2;
                double var8 = var1.prevZ + (var1.z - var1.prevZ) * var2;
                float var10 = MathHelper.cos(-var3 * (float) (Math.PI / 180.0) - (float) Math.PI);
                float var11 = MathHelper.sin(-var3 * (float) (Math.PI / 180.0) - (float) Math.PI);
                float var12 = -var11;
                float var13 = 0.0F;
                float var14 = -var10;
                float var15 = 0.0F;
                float var16 = 1.0F;
                float var17 = 0.0F;
                soundSystem.setListenerPosition((float)var4, (float)var6, (float)var8);
                soundSystem.setListenerOrientation(var12, var13, var14, var15, var16, var17);
            }
        }
    }

    public void playBackgroundMusic(String var1, float var2, float var3, float var4, float var5, float var6) {
        if (started && (this.options.soundVolume != 0.0F || var1 == null)) {
            String var7 = "streaming";
            if (soundSystem.playing("streaming")) {
                soundSystem.stop("streaming");
            }

            if (var1 != null) {
                Sound var8 = this.bgMusicLoader.getSound(var1);
                if (var8 != null && var5 > 0.0F) {
                    if (soundSystem.playing("BgMusic")) {
                        soundSystem.stop("BgMusic");
                    }

                    float var9 = 16.0F;
                    soundSystem.newStreamingSource(true, var7, var8.field_2258, var8.field_2257, false, var2, var3, var4, 2, var9 * 4.0F);
                    soundSystem.setVolume(var7, 0.5F * this.options.soundVolume);
                    soundSystem.play(var7);
                }
            }
        }
    }

    public void playSound(String var1, float var2, float var3, float var4, float var5, float var6) {
        if (started && this.options.soundVolume != 0.0F) {
            Sound var7 = this.soundsLoader.getSound(var1);
            if (var7 != null && var5 > 0.0F) {
                this.field_2263 = (this.field_2263 + 1) % 256;
                String var8 = "sound_" + this.field_2263;
                float var9 = 16.0F;
                if (var5 > 1.0F) {
                    var9 *= var5;
                }

                soundSystem.newSource(var5 > 1.0F, var8, var7.field_2258, var7.field_2257, false, var2, var3, var4, 2, var9);
                soundSystem.setPitch(var8, var6);
                if (var5 > 1.0F) {
                    var5 = 1.0F;
                }

                soundSystem.setVolume(var8, var5 * this.options.soundVolume);
                soundSystem.play(var8);
            }
        }
    }

    public void playSound(String var1, float var2, float var3) {
        if (started && this.options.soundVolume != 0.0F) {
            Sound var4 = this.soundsLoader.getSound(var1);
            if (var4 != null) {
                this.field_2263 = (this.field_2263 + 1) % 256;
                String var5 = "sound_" + this.field_2263;
                soundSystem.newSource(false, var5, var4.field_2258, var4.field_2257, false, 0.0F, 0.0F, 0.0F, 0, 0.0F);
                if (var2 > 1.0F) {
                    var2 = 1.0F;
                }

                var2 *= 0.25F;
                soundSystem.setPitch(var5, var3);
                soundSystem.setVolume(var5, var2 * this.options.soundVolume);
                soundSystem.play(var5);
            }
        }
    }
}

