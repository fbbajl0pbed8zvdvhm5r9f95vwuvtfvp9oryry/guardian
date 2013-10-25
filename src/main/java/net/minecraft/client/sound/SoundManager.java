package net.minecraft.client.sound;

import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1910;
import net.minecraft.client.option.GameOptions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceReloadListener;
import net.minecraft.sound.SoundEntry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Tickable;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class SoundManager implements ResourceReloadListener, Tickable {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder().registerTypeAdapter(SoundEntry.class, new SoundEntryDeserializer()).create();
    private static final ParameterizedType TYPE = new class_1910();
    public static final Sound MISSING_SOUND = new Sound(new Identifier("meta:missing_sound"), 0.0, 0.0, false);
    private final SoundRegistry loadedSounds = new SoundRegistry();
    private final SoundSystem soundSystem;
    private final ResourceManager resourceManager;

    public SoundManager(ResourceManager var1, GameOptions var2) {
        this.resourceManager = var1;
        this.soundSystem = new SoundSystem(this, var2);
    }

    @Override
    public void reload(ResourceManager var1) {
        this.soundSystem.reloadSounds();
        this.loadedSounds.clearRegistry();

        for (String var3 : var1.getAllNamespaces()) {
            try {
                List var4 = var1.getAllResources(new Identifier(var3, "sounds.json"));

                for (int var5 = var4.size() - 1; var5 >= 0; var5--) {
                    Resource var6 = (Resource)var4.get(var5);

                    try {
                        Map var7 = GSON.fromJson(new InputStreamReader(var6.getInputStream()), TYPE);

                        for (Entry var9 : var7.entrySet()) {
                            this.register(new Identifier(var3, (String)var9.getKey()), (SoundEntry)var9.getValue());
                        }
                    } catch (RuntimeException var10) {
                        LOGGER.warn("Invalid sounds.json", var10);
                    }
                }
            } catch (IOException var11) {
            }
        }
    }

    private void register(Identifier var1, SoundEntry var2) {
        WeightedSoundSet var3;
        if (this.loadedSounds.containsKey(var1) && !var2.canReplace()) {
            var3 = (WeightedSoundSet)this.loadedSounds.get(var1);
        } else {
            var3 = new WeightedSoundSet(var1, 1.0, 1.0, var2.getCategory());
            this.loadedSounds.add(var3);
        }

        for (class_1897 var5 : var2.getSounds()) {
            String var6 = var5.method_7059();
            Identifier var7 = new Identifier(var6);
            String var8 = var6.contains(":") ? var7.getNamespace() : var1.getNamespace();
            SoundContainer var9;
            switch (var5.method_7069()) {
                case FILE:
                    Identifier var10 = new Identifier(var8, "sounds/" + var7.getPath() + ".ogg");

                    try {
                        this.resourceManager.getResource(var10);
                    } catch (FileNotFoundException var12) {
                        LOGGER.warn("File {} does not exist, cannot add it to event {}", var10, var1);
                        continue;
                    } catch (IOException var13) {
                        LOGGER.warn("Could not load sound file " + var10 + ", cannot add it to event " + var1, var13);
                        continue;
                    }

                    var9 = new SoundContainerImpl(new Sound(var10, var5.method_7067(), var5.method_7065(), var5.method_7070()), var5.method_7068());
                    break;
                case SOUND_EVENT:
                    var9 = new class_1911(this, var8, var5);
                    break;
                default:
                    throw new IllegalStateException("IN YOU FACE");
            }

            var3.add(var9);
        }
    }

    public WeightedSoundSet get(Identifier var1) {
        return (WeightedSoundSet)this.loadedSounds.get(var1);
    }

    public void play(SoundInstance var1) {
        this.soundSystem.play(var1);
    }

    public void play(SoundInstance var1, int var2) {
        this.soundSystem.play(var1, var2);
    }

    public void updateListenerPosition(PlayerEntity var1, float var2) {
        this.soundSystem.updateListenerPosition(var1, var2);
    }

    public void pauseAll() {
        this.soundSystem.pauseAll();
    }

    public void stopAll() {
        this.soundSystem.stopAll();
    }

    public void close() {
        this.soundSystem.stop();
    }

    @Override
    public void tick() {
        this.soundSystem.tick();
    }

    public void resumeAll() {
        this.soundSystem.resumeAll();
    }

    public void updateSoundVolume(SoundCategory var1, float var2) {
        if (var1 == SoundCategory.MASTER && var2 <= 0.0F) {
            this.stopAll();
        }

        this.soundSystem.updateSoundVolume(var1, var2);
    }

    public void stop(SoundInstance var1) {
        this.soundSystem.stop(var1);
    }

    public WeightedSoundSet getSoundSet(SoundCategory... var1) {
        ArrayList var2 = Lists.newArrayList();

        for (Identifier var4 : this.loadedSounds.keySet()) {
            WeightedSoundSet var5 = (WeightedSoundSet)this.loadedSounds.get(var4);
            if (ArrayUtils.contains(var1, var5.getSoundCategory())) {
                var2.add(var5);
            }
        }

        return var2.isEmpty() ? null : (WeightedSoundSet)var2.get(new Random().nextInt(var2.size()));
    }

    public boolean isPlaying(SoundInstance var1) {
        return this.soundSystem.isPlaying(var1);
    }
}

