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
import net.minecraft.client.class_1684;
import net.minecraft.client.option.GameOptions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceReloadListener;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.io.FileUtils;
import paulscode.sound.SoundSystemConfig;
import paulscode.sound.SoundSystemException;
import paulscode.sound.codecs.CodecJOrbis;
import paulscode.sound.codecs.CodecWav;
import paulscode.sound.libraries.LibraryLWJGLOpenAL;

@Environment(EnvType.CLIENT)
public class SoundSystem implements ResourceReloadListener {
    private static final String[] field_6676 = new String[]{"ogg"};
    private paulscode.sound.SoundSystem soundSystem;
    private boolean started;
    private final SoundLoader soundsLoader;
    private final SoundLoader bgMusicLoader;
    private final SoundLoader musicLoader;
    private int field_2263;
    private final GameOptions options;
    private final File field_6677;
    private final Set field_5238 = new HashSet();
    private final List field_5239 = new ArrayList();
    private Random rnd = new Random();
    private int field_2267 = this.rnd.nextInt(12000);

    public SoundSystem(ResourceManager var1, GameOptions var2, File var3) {
        this.options = var2;
        this.field_6677 = var3;
        this.soundsLoader = new SoundLoader(var1, "sound", true);
        this.bgMusicLoader = new SoundLoader(var1, "records", false);
        this.musicLoader = new SoundLoader(var1, "music", true);

        try {
            SoundSystemConfig.addLibrary(LibraryLWJGLOpenAL.class);
            SoundSystemConfig.setCodec("ogg", CodecJOrbis.class);
            SoundSystemConfig.setCodec("wav", CodecWav.class);
        } catch (SoundSystemException var5) {
            var5.printStackTrace();
            System.err.println("error linking with the LibraryJavaSound plug-in");
        }

        this.method_5992();
    }

    @Override
    public void reload(ResourceManager var1) {
        this.stopAll();
        this.stop();
        this.startSoundSystem();
    }

    private void method_5992() {
        if (this.field_6677.isDirectory()) {
            for (File var3 : FileUtils.listFiles(this.field_6677, field_6676, true)) {
                this.method_5987(var3);
            }
        }
    }

    private void method_5987(File var1) {
        String var2 = this.field_6677.toURI().relativize(var1.toURI()).getPath();
        int var3 = var2.indexOf("/");
        if (var3 != -1) {
            String var4 = var2.substring(0, var3);
            var2 = var2.substring(var3 + 1);
            if ("sound".equalsIgnoreCase(var4)) {
                this.method_5988(var2);
            } else if ("records".equalsIgnoreCase(var4)) {
                this.method_5990(var2);
            } else if ("music".equalsIgnoreCase(var4)) {
                this.method_5991(var2);
            }
        }
    }

    private synchronized void startSoundSystem() {
        if (!this.started) {
            float var1 = this.options.soundVolume;
            float var2 = this.options.musicVolume;
            this.options.soundVolume = 0.0F;
            this.options.musicVolume = 0.0F;
            this.options.save();

            try {
                new Thread(new class_1684(this)).start();
                this.options.soundVolume = var1;
                this.options.musicVolume = var2;
            } catch (RuntimeException var4) {
                var4.printStackTrace();
                System.err.println("error starting SoundSystem turning off sounds & music");
                this.options.soundVolume = 0.0F;
                this.options.musicVolume = 0.0F;
            }

            this.options.save();
        }
    }

    public void updateMusicVolume() {
        if (this.started) {
            if (this.options.musicVolume == 0.0F) {
                this.soundSystem.stop("BgMusic");
                this.soundSystem.stop("streaming");
            } else {
                this.soundSystem.setVolume("BgMusic", this.options.musicVolume);
                this.soundSystem.setVolume("streaming", this.options.musicVolume);
            }
        }
    }

    public void stop() {
        if (this.started) {
            this.soundSystem.cleanup();
            this.started = false;
        }
    }

    public void method_5988(String var1) {
        this.soundsLoader.method_5994(var1);
    }

    public void method_5990(String var1) {
        this.bgMusicLoader.method_5994(var1);
    }

    public void method_5991(String var1) {
        this.musicLoader.method_5994(var1);
    }

    public void method_1717() {
        if (this.started && this.options.musicVolume != 0.0F) {
            if (!this.soundSystem.playing("BgMusic") && !this.soundSystem.playing("streaming")) {
                if (this.field_2267 > 0) {
                    this.field_2267--;
                } else {
                    Sound var1 = this.musicLoader.getSoundRandom();
                    if (var1 != null) {
                        this.field_2267 = this.rnd.nextInt(12000) + 12000;
                        this.soundSystem.backgroundMusic("BgMusic", var1.method_5984(), var1.method_5983(), false);
                        this.soundSystem.setVolume("BgMusic", this.options.musicVolume);
                        this.soundSystem.play("BgMusic");
                    }
                }
            }
        }
    }

    public void method_5989(LivingEntity var1, float var2) {
        if (this.started && this.options.soundVolume != 0.0F && var1 != null) {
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
            this.soundSystem.setListenerPosition((float)var5, (float)var7, (float)var9);
            this.soundSystem.setListenerOrientation(var13, var14, var15, var16, var17, var18);
        }
    }

    public void stopAll() {
        if (this.started) {
            for (String var2 : this.field_5238) {
                this.soundSystem.stop(var2);
            }

            this.field_5238.clear();
        }
    }

    public void method_1711(String var1, float var2, float var3, float var4) {
        if (this.started && (this.options.soundVolume != 0.0F || var1 == null)) {
            String var5 = "streaming";
            if (this.soundSystem.playing(var5)) {
                this.soundSystem.stop(var5);
            }

            if (var1 != null) {
                Sound var6 = this.bgMusicLoader.getSound(var1);
                if (var6 != null) {
                    if (this.soundSystem.playing("BgMusic")) {
                        this.soundSystem.stop("BgMusic");
                    }

                    this.soundSystem.newStreamingSource(true, var5, var6.method_5984(), var6.method_5983(), false, var2, var3, var4, 2, 64.0F);
                    this.soundSystem.setVolume(var5, 0.5F * this.options.soundVolume);
                    this.soundSystem.play(var5);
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
            if (this.soundSystem.playing(var3)) {
                this.soundSystem.setPosition(var3, (float)var2.x, (float)var2.y, (float)var2.z);
                this.soundSystem.setVelocity(var3, (float)var2.velocityX, (float)var2.velocityY, (float)var2.velocityZ);
            } else {
                this.field_5238.remove(var3);
            }
        }
    }

    public boolean method_4371(Entity var1) {
        if (var1 != null && this.started) {
            String var2 = "entity_" + var1.id;
            return this.soundSystem.playing(var2);
        } else {
            return false;
        }
    }

    public void method_4373(Entity var1) {
        if (var1 != null && this.started) {
            String var2 = "entity_" + var1.id;
            if (this.field_5238.contains(var2)) {
                if (this.soundSystem.playing(var2)) {
                    this.soundSystem.stop(var2);
                }

                this.field_5238.remove(var2);
            }
        }
    }

    public void method_4369(Entity var1, float var2) {
        if (var1 != null && this.started && this.options.soundVolume != 0.0F) {
            String var3 = "entity_" + var1.id;
            if (this.soundSystem.playing(var3)) {
                this.soundSystem.setVolume(var3, var2 * this.options.soundVolume);
            }
        }
    }

    public void method_4372(Entity var1, float var2) {
        if (var1 != null && this.started && this.options.soundVolume != 0.0F) {
            String var3 = "entity_" + var1.id;
            if (this.soundSystem.playing(var3)) {
                this.soundSystem.setPitch(var3, var2);
            }
        }
    }

    public void method_4367(String var1, Entity var2, float var3, float var4, boolean var5) {
        if (this.started && (this.options.soundVolume != 0.0F || var1 == null) && var2 != null) {
            String var6 = "entity_" + var2.id;
            if (this.field_5238.contains(var6)) {
                this.method_4368(var2);
            } else {
                if (this.soundSystem.playing(var6)) {
                    this.soundSystem.stop(var6);
                }

                if (var1 != null) {
                    Sound var7 = this.soundsLoader.getSound(var1);
                    if (var7 != null && var3 > 0.0F) {
                        float var8 = 16.0F;
                        if (var3 > 1.0F) {
                            var8 *= var3;
                        }

                        this.soundSystem
                            .newSource(var5, var6, var7.method_5984(), var7.method_5983(), false, (float)var2.x, (float)var2.y, (float)var2.z, 2, var8);
                        this.soundSystem.setLooping(var6, true);
                        this.soundSystem.setPitch(var6, var4);
                        if (var3 > 1.0F) {
                            var3 = 1.0F;
                        }

                        this.soundSystem.setVolume(var6, var3 * this.options.soundVolume);
                        this.soundSystem.setVelocity(var6, (float)var2.velocityX, (float)var2.velocityY, (float)var2.velocityZ);
                        this.soundSystem.play(var6);
                        this.field_5238.add(var6);
                    }
                }
            }
        }
    }

    public void playSound(String var1, float var2, float var3, float var4, float var5, float var6) {
        if (this.started && this.options.soundVolume != 0.0F) {
            Sound var7 = this.soundsLoader.getSound(var1);
            if (var7 != null && var5 > 0.0F) {
                this.field_2263 = (this.field_2263 + 1) % 256;
                String var8 = "sound_" + this.field_2263;
                float var9 = 16.0F;
                if (var5 > 1.0F) {
                    var9 *= var5;
                }

                this.soundSystem.newSource(var5 > 1.0F, var8, var7.method_5984(), var7.method_5983(), false, var2, var3, var4, 2, var9);
                if (var5 > 1.0F) {
                    var5 = 1.0F;
                }

                this.soundSystem.setPitch(var8, var6);
                this.soundSystem.setVolume(var8, var5 * this.options.soundVolume);
                this.soundSystem.play(var8);
            }
        }
    }

    public void playSound(String var1, float var2, float var3) {
        if (this.started && this.options.soundVolume != 0.0F) {
            Sound var4 = this.soundsLoader.getSound(var1);
            if (var4 != null && var2 > 0.0F) {
                this.field_2263 = (this.field_2263 + 1) % 256;
                String var5 = "sound_" + this.field_2263;
                this.soundSystem.newSource(false, var5, var4.method_5984(), var4.method_5983(), false, 0.0F, 0.0F, 0.0F, 0, 0.0F);
                if (var2 > 1.0F) {
                    var2 = 1.0F;
                }

                var2 *= 0.25F;
                this.soundSystem.setPitch(var5, var3);
                this.soundSystem.setVolume(var5, var2 * this.options.soundVolume);
                this.soundSystem.play(var5);
            }
        }
    }

    public void method_4375() {
        for (String var2 : this.field_5238) {
            this.soundSystem.pause(var2);
        }
    }

    public void method_4376() {
        for (String var2 : this.field_5238) {
            this.soundSystem.play(var2);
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

