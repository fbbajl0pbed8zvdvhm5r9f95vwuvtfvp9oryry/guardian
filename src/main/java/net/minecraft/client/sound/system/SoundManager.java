package net.minecraft.client.sound.system;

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
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.manager.ResourceReloadListener;
import net.minecraft.client.sound.Sound;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.client.sound.SoundContainer;
import net.minecraft.client.sound.SoundList;
import net.minecraft.client.sound.SoundListDeserializer;
import net.minecraft.client.sound.SoundList__Sound;
import net.minecraft.client.sound.SoundPool;
import net.minecraft.client.sound.instance.SoundInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.Tickable;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class SoundManager implements ResourceReloadListener, Tickable {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder().registerTypeAdapter(SoundList.class, new SoundListDeserializer()).create();
    private static final ParameterizedType TYPE = new SoundManager__51719857();
    public static final Sound MISSING_SOUND = new Sound(new Identifier("meta:missing_sound"), 0.0, 0.0, false);
    private final SoundRegistry registry = new SoundRegistry();
    private final SoundEngine engine;
    private final ResourceManager resourceManager;

    public SoundManager(ResourceManager var1, GameOptions var2) {
        this.resourceManager = var1;
        this.engine = new SoundEngine(this, var2);
    }

    @Override
    public void reload(ResourceManager var1) {
        this.engine.reload();
        this.registry.clear();

        for (String var3 : var1.getNamespaces()) {
            try {
                List var4 = var1.getResources(new Identifier(var3, "sounds.json"));

                for (int var5 = var4.size() - 1; var5 >= 0; var5--) {
                    Resource var6 = (Resource)var4.get(var5);

                    try {
                        Map var7 = GSON.fromJson(new InputStreamReader(var6.asStream()), TYPE);

                        for (Entry var9 : var7.entrySet()) {
                            this.register(new Identifier(var3, (String)var9.getKey()), (SoundList)var9.getValue());
                        }
                    } catch (RuntimeException var10) {
                        LOGGER.warn("Invalid sounds.json", var10);
                    }
                }
            } catch (IOException var11) {
            }
        }
    }

    private void register(Identifier var1, SoundList var2) {
        SoundPool var3;
        if (this.registry.containsKey(var1) && !var2.isReplacable()) {
            var3 = (SoundPool)this.registry.get(var1);
        } else {
            var3 = new SoundPool(var1, 1.0, 1.0, var2.getCategory());
            this.registry.add(var3);
        }

        for (SoundList__Sound var5 : var2.getSounds()) {
            String var6 = var5.getName();
            Identifier var7 = new Identifier(var6);
            String var8 = var6.contains(":") ? var7.getNamespace() : var1.getNamespace();
            SoundContainer var9;
            switch (var5.getType()) {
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

                    var9 = new FileSoundContainer(new Sound(var10, var5.getPitch(), var5.getVolume(), var5.isStream()), var5.getWeight());
                    break;
                case EVENT:
                    var9 = new SoundManager__38726288(this, var8, var5);
                    break;
                default:
                    throw new IllegalStateException("IN YOU FACE");
            }

            var3.add(var9);
        }
    }

    public SoundPool get(Identifier var1) {
        return (SoundPool)this.registry.get(var1);
    }

    public void play(SoundInstance var1) {
        this.engine.play(var1);
    }

    public void play(SoundInstance var1, int var2) {
        this.engine.playLater(var1, var2);
    }

    public void updateListener(PlayerEntity var1, float var2) {
        this.engine.update(var1, var2);
    }

    public void pause() {
        this.engine.pause();
    }

    public void stop() {
        this.engine.stop();
    }

    public void close() {
        this.engine.close();
    }

    @Override
    public void tick() {
        this.engine.tick();
    }

    public void resume() {
        this.engine.resume();
    }

    public void setVolume(SoundCategory var1, float var2) {
        if (var1 == SoundCategory.MASTER && var2 <= 0.0F) {
            this.stop();
        }

        this.engine.setVolume(var1, var2);
    }

    public void stop(SoundInstance var1) {
        this.engine.stop(var1);
    }

    public SoundPool getRandom(SoundCategory... var1) {
        ArrayList var2 = Lists.newArrayList();

        for (Identifier var4 : this.registry.keySet()) {
            SoundPool var5 = (SoundPool)this.registry.get(var4);
            if (ArrayUtils.contains(var1, var5.getCategory())) {
                var2.add(var5);
            }
        }

        return var2.isEmpty() ? null : (SoundPool)var2.get(new Random().nextInt(var2.size()));
    }

    public boolean isPlaying(SoundInstance var1) {
        return this.engine.isPlaying(var1);
    }
}

