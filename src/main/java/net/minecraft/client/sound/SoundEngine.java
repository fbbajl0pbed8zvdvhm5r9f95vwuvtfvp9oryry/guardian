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
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.manager.ResourceReloadListener;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.MathHelper;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import paulscode.sound.SoundSystem;
import paulscode.sound.SoundSystemConfig;
import paulscode.sound.SoundSystemException;
import paulscode.sound.codecs.CodecJOrbis;
import paulscode.sound.codecs.CodecWav;
import paulscode.sound.libraries.LibraryLWJGLOpenAL;

@Environment(EnvType.CLIENT)
public class SoundEngine implements ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final String[] SOUND_FILE_EXTENSIONS = new String[]{"ogg"};
    private SoundSystem system;
    private boolean started;
    private final Sounds sounds;
    private final Sounds records;
    private final Sounds music;
    private int nextSoundEventIndex;
    private final GameOptions options;
    private final File assetsDir;
    private final Set movingEvents = new HashSet();
    private final List delayedEvents = new ArrayList();
    private Random random = new Random();
    private int musicCooldown = this.random.nextInt(12000);

    public SoundEngine(ResourceManager var1, GameOptions var2, File var3) {
        this.options = var2;
        this.assetsDir = var3;
        this.sounds = new Sounds(var1, "sound", true);
        this.records = new Sounds(var1, "records", false);
        this.music = new Sounds(var1, "music", true);

        try {
            SoundSystemConfig.addLibrary(LibraryLWJGLOpenAL.class);
            SoundSystemConfig.setCodec("ogg", CodecJOrbis.class);
            SoundSystemConfig.setCodec("wav", CodecWav.class);
        } catch (SoundSystemException var5) {
            LOGGER.error("Error linking with the LibraryJavaSound plug-in", var5);
        }

        this.load();
    }

    @Override
    public void reload(ResourceManager var1) {
        this.stop();
        this.close();
        this.start();
    }

    private void load() {
        if (this.assetsDir.isDirectory()) {
            for (File var3 : FileUtils.listFiles(this.assetsDir, SOUND_FILE_EXTENSIONS, true)) {
                this.load(var3);
            }
        }
    }

    private void load(File var1) {
        String var2 = this.assetsDir.toURI().relativize(var1.toURI()).getPath();
        int var3 = var2.indexOf("/");
        if (var3 != -1) {
            String var4 = var2.substring(0, var3);
            var2 = var2.substring(var3 + 1);
            if ("sound".equalsIgnoreCase(var4)) {
                this.loadSound(var2);
            } else if ("records".equalsIgnoreCase(var4)) {
                this.loadRecord(var2);
            } else if ("music".equalsIgnoreCase(var4)) {
                this.loadMusic(var2);
            }
        }
    }

    private synchronized void start() {
        if (!this.started) {
            float var1 = this.options.getSoundCategoryVolume(SoundCategory.MASTER);
            this.options.setSoundCategoryVolume(SoundCategory.MASTER, 0.0F);
            this.options.save();

            try {
                new Thread(new SoundEngine__68627886(this), "Sound Library Loader").start();
                this.options.setSoundCategoryVolume(SoundCategory.MASTER, var1);
            } catch (RuntimeException var3) {
                LOGGER.error("Error starting SoundSystem. Turning off sounds & music", var3);
                this.options.setSoundCategoryVolume(SoundCategory.MASTER, 0.0F);
            }

            this.options.save();
        }
    }

    public float getVolume(SoundCategory var1) {
        float var2 = this.options.getSoundCategoryVolume(SoundCategory.MASTER);
        return var1 != null && var1 != SoundCategory.MASTER ? this.options.getSoundCategoryVolume(var1) * var2 : var2;
    }

    public void volumeChanged() {
        if (this.started) {
            float var1 = this.getVolume(SoundCategory.MUSIC);
            float var2 = this.getVolume(SoundCategory.RECORDS);
            if (var1 == 0.0F) {
                this.system.stop("BgMusic");
            } else {
                this.system.setVolume("BgMusic", var1);
            }

            if (var2 == 0.0F) {
                this.system.stop("streaming");
            } else {
                this.system.setVolume("streaming", var2);
            }
        }
    }

    public void close() {
        if (this.started) {
            this.system.cleanup();
            this.started = false;
        }
    }

    public void loadSound(String var1) {
        this.sounds.load(var1);
    }

    public void loadRecord(String var1) {
        this.records.load(var1);
    }

    public void loadMusic(String var1) {
        this.music.load(var1);
    }

    public void tickMusic() {
        float var1 = this.getVolume(SoundCategory.MUSIC);
        if (this.started && var1 != 0.0F) {
            if (!this.system.playing("BgMusic") && !this.system.playing("streaming")) {
                if (this.musicCooldown > 0) {
                    this.musicCooldown--;
                } else {
                    Sound var2 = this.music.getRandom();
                    if (var2 != null) {
                        this.musicCooldown = this.random.nextInt(12000) + 12000;
                        this.system.backgroundMusic("BgMusic", var2.getUrl(), var2.getPath(), false);
                        this.system.setVolume("BgMusic", var1);
                        this.system.play("BgMusic");
                    }
                }
            }
        }
    }

    public void update(LivingEntity var1, float var2) {
        if (this.started && this.getVolume(SoundCategory.MASTER) != 0.0F && var1 != null) {
            float var3 = var1.lastPitch + (var1.pitch - var1.lastPitch) * var2;
            float var4 = var1.lastYaw + (var1.yaw - var1.lastYaw) * var2;
            double var5 = var1.lastX + (var1.x - var1.lastX) * var2;
            double var7 = var1.lastY + (var1.y - var1.lastY) * var2;
            double var9 = var1.lastZ + (var1.z - var1.lastZ) * var2;
            float var11 = MathHelper.cos(-var4 * (float) (Math.PI / 180.0) - (float) Math.PI);
            float var12 = MathHelper.sin(-var4 * (float) (Math.PI / 180.0) - (float) Math.PI);
            float var13 = -var12;
            float var14 = -MathHelper.sin(-var3 * (float) (Math.PI / 180.0) - (float) Math.PI);
            float var15 = -var11;
            float var16 = 0.0F;
            float var17 = 1.0F;
            float var18 = 0.0F;
            this.system.setListenerPosition((float)var5, (float)var7, (float)var9);
            this.system.setListenerOrientation(var13, var14, var15, var16, var17, var18);
        }
    }

    public void stop() {
        if (this.started) {
            for (String var2 : this.movingEvents) {
                this.system.stop(var2);
            }

            this.movingEvents.clear();
        }
    }

    public void playRecord(String var1, float var2, float var3, float var4) {
        float var5 = this.getVolume(SoundCategory.RECORDS);
        if (this.started && (var5 != 0.0F || var1 == null)) {
            String var6 = "streaming";
            if (this.system.playing(var6)) {
                this.system.stop(var6);
            }

            if (var1 != null) {
                Sound var7 = this.records.getRandom(var1);
                if (var7 != null) {
                    if (this.system.playing("BgMusic")) {
                        this.system.stop("BgMusic");
                    }

                    this.system.newStreamingSource(true, var6, var7.getUrl(), var7.getPath(), false, var2, var3, var4, 2, 64.0F);
                    this.system.setVolume(var6, var5);
                    this.system.play(var6);
                }
            }
        }
    }

    public void updatePositionAndVelocity(Entity var1) {
        this.updatePositionAndVelocity(var1, var1);
    }

    public void updatePositionAndVelocity(Entity var1, Entity var2) {
        String var3 = "entity_" + var1.getNetworkId();
        if (this.movingEvents.contains(var3)) {
            if (this.system.playing(var3)) {
                this.system.setPosition(var3, (float)var2.x, (float)var2.y, (float)var2.z);
                this.system.setVelocity(var3, (float)var2.velocityX, (float)var2.velocityY, (float)var2.velocityZ);
            } else {
                this.movingEvents.remove(var3);
            }
        }
    }

    public boolean isPlaying(Entity var1) {
        if (var1 != null && this.started) {
            String var2 = "entity_" + var1.getNetworkId();
            return this.system.playing(var2);
        } else {
            return false;
        }
    }

    public void stop(Entity var1) {
        if (var1 != null && this.started) {
            String var2 = "entity_" + var1.getNetworkId();
            if (this.movingEvents.contains(var2)) {
                if (this.system.playing(var2)) {
                    this.system.stop(var2);
                }

                this.movingEvents.remove(var2);
            }
        }
    }

    public void setVolume(Entity var1, float var2) {
        float var3 = this.getVolume(SoundCategory.MOBS);
        if (var1 != null && this.started && var3 != 0.0F) {
            String var4 = "entity_" + var1.getNetworkId();
            if (this.system.playing(var4)) {
                this.system.setVolume(var4, var2 * var3);
            }
        }
    }

    public void setPitch(Entity var1, float var2) {
        float var3 = this.getVolume(SoundCategory.MOBS);
        if (var1 != null && this.started && var3 != 0.0F) {
            String var4 = "entity_" + var1.getNetworkId();
            if (this.system.playing(var4)) {
                this.system.setPitch(var4, var2);
            }
        }
    }

    public void play(String var1, Entity var2, float var3, float var4, boolean var5) {
        float var6 = this.getVolume(SoundCategory.MOBS);
        if (this.started && (var6 != 0.0F || var1 == null) && var2 != null) {
            String var7 = "entity_" + var2.getNetworkId();
            if (this.movingEvents.contains(var7)) {
                this.updatePositionAndVelocity(var2);
            } else {
                if (this.system.playing(var7)) {
                    this.system.stop(var7);
                }

                if (var1 != null) {
                    Sound var8 = this.sounds.getRandom(var1);
                    if (var8 != null && var3 > 0.0F) {
                        float var9 = 16.0F;
                        if (var3 > 1.0F) {
                            var9 *= var3;
                        }

                        this.system.newSource(var5, var7, var8.getUrl(), var8.getPath(), false, (float)var2.x, (float)var2.y, (float)var2.z, 2, var9);
                        this.system.setLooping(var7, true);
                        this.system.setPitch(var7, var4);
                        if (var3 > 1.0F) {
                            var3 = 1.0F;
                        }

                        this.system.setVolume(var7, var3 * var6);
                        this.system.setVelocity(var7, (float)var2.velocityX, (float)var2.velocityY, (float)var2.velocityZ);
                        this.system.play(var7);
                        this.movingEvents.add(var7);
                    }
                }
            }
        }
    }

    public void play(String var1, float var2, float var3, float var4, float var5, float var6, SoundCategory var7) {
        float var8 = this.getVolume(var7);
        if (this.started && var8 != 0.0F) {
            Sound var9 = this.sounds.getRandom(var1);
            if (var9 != null && var5 > 0.0F) {
                this.nextSoundEventIndex = (this.nextSoundEventIndex + 1) % 256;
                String var10 = "sound_" + this.nextSoundEventIndex;
                float var11 = 16.0F;
                if (var5 > 1.0F) {
                    var11 *= var5;
                }

                this.system.newSource(var5 > 1.0F, var10, var9.getUrl(), var9.getPath(), false, var2, var3, var4, 2, var11);
                if (var5 > 1.0F) {
                    var5 = 1.0F;
                }

                this.system.setPitch(var10, var6);
                this.system.setVolume(var10, var5 * var8);
                this.system.play(var10);
            }
        }
    }

    public void play(String var1, float var2, float var3) {
        float var4 = this.getVolume(SoundCategory.MASTER);
        if (this.started && var4 != 0.0F) {
            Sound var5 = this.sounds.getRandom(var1);
            if (var5 != null && var2 > 0.0F) {
                this.nextSoundEventIndex = (this.nextSoundEventIndex + 1) % 256;
                String var6 = "sound_" + this.nextSoundEventIndex;
                this.system.newSource(false, var6, var5.getUrl(), var5.getPath(), false, 0.0F, 0.0F, 0.0F, 0, 0.0F);
                if (var2 > 1.0F) {
                    var2 = 1.0F;
                }

                var2 *= 0.25F;
                this.system.setPitch(var6, var3);
                this.system.setVolume(var6, var2 * var4);
                this.system.play(var6);
            }
        }
    }

    public void playRandom() {
        Sound var1 = this.sounds.getRandom();
        if (var1 != null) {
            this.play(var1.getId(), 1.0F, 0.5F);
        }
    }

    public void pause() {
        for (String var2 : this.movingEvents) {
            this.system.pause(var2);
        }
    }

    public void resume() {
        for (String var2 : this.movingEvents) {
            this.system.play(var2);
        }
    }

    public void tickDelayedEvents() {
        if (!this.delayedEvents.isEmpty()) {
            Iterator var1 = this.delayedEvents.iterator();

            while (var1.hasNext()) {
                SoundEngine__DelayedEvent var2 = (SoundEngine__DelayedEvent)var1.next();
                var2.delay--;
                if (var2.delay <= 0) {
                    this.play(var2.id, var2.x, var2.y, var2.z, var2.volume, var2.pitch, var2.category);
                    var1.remove();
                }
            }
        }
    }

    public void playLater(String var1, float var2, float var3, float var4, float var5, float var6, int var7, SoundCategory var8) {
        this.delayedEvents.add(new SoundEngine__DelayedEvent(var1, var2, var3, var4, var5, var6, var7, var8));
    }
}

