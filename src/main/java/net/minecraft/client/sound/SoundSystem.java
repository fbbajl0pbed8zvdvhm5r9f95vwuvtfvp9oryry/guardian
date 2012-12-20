package net.minecraft.client.sound;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1362;
import net.minecraft.client.class_619;
import net.minecraft.client.option.GameOptions;
import net.minecraft.entity.Entity;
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
    private Set field_5238 = new HashSet();
    private List field_5239 = new ArrayList();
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
                float var3 = var1.prevPitch + (var1.pitch - var1.prevPitch) * var2;
                float var4 = var1.prevYaw + (var1.yaw - var1.prevYaw) * var2;
                double var5 = var1.prevX + (var1.x - var1.prevX) * var2;
                double var7 = var1.prevY + (var1.y - var1.prevY) * var2;
                double var9 = var1.prevZ + (var1.z - var1.prevZ) * var2;
                float var11 = MathHelper.cos(-var4 * (float) (Math.PI / 180.0) - (float) Math.PI);
                float var12 = MathHelper.sin(-var4 * (float) (Math.PI / 180.0) - (float) Math.PI);
                float var13 = -var12;
                float var14 = -MathHelper.sin(-var3 * (float) (Math.PI / 180.0) - (float) Math.PI);
                float var15 = -var11;
                float var16 = 0.0F;
                float var17 = 1.0F;
                float var18 = 0.0F;
                soundSystem.setListenerPosition((float)var5, (float)var7, (float)var9);
                soundSystem.setListenerOrientation(var13, var14, var15, var16, var17, var18);
            }
        }
    }

    public void stopAll() {
        for (String var2 : this.field_5238) {
            soundSystem.stop(var2);
        }

        this.field_5238.clear();
    }

    public void method_1711(String var1, float var2, float var3, float var4) {
        if (started && (this.options.soundVolume != 0.0F || var1 == null)) {
            String var5 = "streaming";
            if (soundSystem.playing(var5)) {
                soundSystem.stop(var5);
            }

            if (var1 != null) {
                Sound var6 = this.bgMusicLoader.getSound(var1);
                if (var6 != null) {
                    if (soundSystem.playing("BgMusic")) {
                        soundSystem.stop("BgMusic");
                    }

                    float var7 = 16.0F;
                    soundSystem.newStreamingSource(true, var5, var6.field_2258, var6.field_2257, false, var2, var3, var4, 2, var7 * 4.0F);
                    soundSystem.setVolume(var5, 0.5F * this.options.soundVolume);
                    soundSystem.play(var5);
                }
            }
        }
    }

    public void method_4368(Entity var1) {
        this.method_4370(var1, var1);
    }

    public void method_4370(Entity var1, Entity var2) {
        String var3 = "entity_" + var1.id;
        if (this.field_5238.contains(var3)) {
            if (soundSystem.playing(var3)) {
                soundSystem.setPosition(var3, (float)var2.x, (float)var2.y, (float)var2.z);
                soundSystem.setVelocity(var3, (float)var2.velocityX, (float)var2.velocityY, (float)var2.velocityZ);
            } else {
                this.field_5238.remove(var3);
            }
        }
    }

    public boolean method_4371(Entity var1) {
        if (var1 != null && started) {
            String var2 = "entity_" + var1.id;
            return soundSystem.playing(var2);
        } else {
            return false;
        }
    }

    public void method_4373(Entity var1) {
        if (var1 != null && started) {
            String var2 = "entity_" + var1.id;
            if (this.field_5238.contains(var2)) {
                if (soundSystem.playing(var2)) {
                    soundSystem.stop(var2);
                }

                this.field_5238.remove(var2);
            }
        }
    }

    public void method_4369(Entity var1, float var2) {
        if (var1 != null && started) {
            if (started && this.options.soundVolume != 0.0F) {
                String var3 = "entity_" + var1.id;
                if (soundSystem.playing(var3)) {
                    soundSystem.setVolume(var3, var2 * this.options.soundVolume);
                }
            }
        }
    }

    public void method_4372(Entity var1, float var2) {
        if (var1 != null && started) {
            if (started && this.options.soundVolume != 0.0F) {
                String var3 = "entity_" + var1.id;
                if (soundSystem.playing(var3)) {
                    soundSystem.setPitch(var3, var2);
                }
            }
        }
    }

    public void method_4367(String var1, Entity var2, float var3, float var4, boolean var5) {
        if (var2 != null) {
            if (started && (this.options.soundVolume != 0.0F || var1 == null)) {
                String var6 = "entity_" + var2.id;
                if (this.field_5238.contains(var6)) {
                    this.method_4368(var2);
                } else {
                    if (soundSystem.playing(var6)) {
                        soundSystem.stop(var6);
                    }

                    if (var1 == null) {
                        return;
                    }

                    Sound var7 = this.soundsLoader.getSound(var1);
                    if (var7 != null && var3 > 0.0F) {
                        float var8 = 16.0F;
                        if (var3 > 1.0F) {
                            var8 *= var3;
                        }

                        soundSystem.newSource(var5, var6, var7.field_2258, var7.field_2257, false, (float)var2.x, (float)var2.y, (float)var2.z, 2, var8);
                        soundSystem.setLooping(var6, true);
                        soundSystem.setPitch(var6, var4);
                        if (var3 > 1.0F) {
                            var3 = 1.0F;
                        }

                        soundSystem.setVolume(var6, var3 * this.options.soundVolume);
                        soundSystem.setVelocity(var6, (float)var2.velocityX, (float)var2.velocityY, (float)var2.velocityZ);
                        soundSystem.play(var6);
                        this.field_5238.add(var6);
                    }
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

    public void method_4375() {
        for (String var2 : this.field_5238) {
            soundSystem.pause(var2);
        }
    }

    public void method_4376() {
        for (String var2 : this.field_5238) {
            soundSystem.play(var2);
        }
    }

    public void method_4377() {
        if (!this.field_5239.isEmpty()) {
            Iterator var1 = this.field_5239.iterator();

            while (var1.hasNext()) {
                class_1362 var2 = (class_1362)var1.next();
                var2.field_5246--;
                if (var2.field_5246 <= 0) {
                    this.playSound(var2.field_5240, var2.field_5241, var2.field_5242, var2.field_5243, var2.field_5244, var2.field_5245);
                    var1.remove();
                }
            }
        }
    }

    public void method_4366(String var1, float var2, float var3, float var4, float var5, float var6, int var7) {
        this.field_5239.add(new class_1362(var1, var2, var3, var4, var5, var6, var7));
    }
}

