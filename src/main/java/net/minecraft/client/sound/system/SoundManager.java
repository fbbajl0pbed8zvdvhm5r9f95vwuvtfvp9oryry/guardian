package net.minecraft.client.sound.system;

import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.manager.ResourceReloadListener;
import net.minecraft.client.sound.Sound;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.client.sound.SoundContainer;
import net.minecraft.client.sound.SoundList;
import net.minecraft.client.sound.SoundListDeserializer;
import net.minecraft.client.sound.SoundPool;
import net.minecraft.client.sound.instance.SoundInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Tickable;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class SoundManager implements ResourceReloadListener, Tickable {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder().registerTypeAdapter(SoundList.class, new SoundListDeserializer()).create();
    private static final ParameterizedType TYPE = new ParameterizedType() {
        @Override
        public Type[] getActualTypeArguments() {
            return new Type[]{String.class, SoundList.class};
        }

        @Override
        public Type getRawType() {
            return Map.class;
        }

        @Override
        public Type getOwnerType() {
            return null;
        }
    };
    public static final Sound MISSING_SOUND = new Sound(new Identifier("meta:missing_sound"), 0.0, 0.0, false);
    private final SoundRegistry registry = new SoundRegistry();
    private final SoundEngine engine;
    private final ResourceManager resourceManager;

    public SoundManager(ResourceManager resourceManager, GameOptions gameOptions) {
        this.resourceManager = resourceManager;
        this.engine = new SoundEngine(this, gameOptions);
    }

    @Override
    public void reload(ResourceManager resourceManager) {
        this.engine.reload();
        this.registry.clear();

        for (String string : resourceManager.getNamespaces()) {
            try {
                for (Resource resource : resourceManager.getResources(new Identifier(string, "sounds.json"))) {
                    try {
                        Map<String, SoundList> map = this.loadContainers(resource.asStream());

                        for (Entry<String, SoundList> entry : map.entrySet()) {
                            this.register(new Identifier(string, entry.getKey()), entry.getValue());
                        }
                    } catch (RuntimeException runtimeException) {
                        LOGGER.warn("Invalid sounds.json", runtimeException);
                    }
                }
            } catch (IOException var11) {
            }
        }
    }

    protected Map<String, SoundList> loadContainers(InputStream inputStream) {
        try {
            return GSON.fromJson(new InputStreamReader(inputStream), TYPE);
        } finally {
            IOUtils.closeQuietly(inputStream);
        }
    }

    private void register(Identifier identifier, SoundList soundList) {
        boolean bl = !this.registry.containsKey(identifier);
        SoundPool soundPool2;
        if (!bl && !soundList.isReplacable()) {
            soundPool2 = this.registry.get(identifier);
        } else {
            if (!bl) {
                LOGGER.debug("Replaced sound event location {}", new Object[]{identifier});
            }

            soundPool2 = new SoundPool(identifier, 1.0, 1.0, soundList.getCategory());
            this.registry.add(soundPool2);
        }

        for (final SoundList.Sound sound : soundList.getSounds()) {
            String string = sound.getName();
            Identifier identifier2 = new Identifier(string);
            final String string2 = string.contains(":") ? identifier2.getNamespace() : identifier.getNamespace();
            SoundContainer<Sound> soundContainer;
            switch (sound.getType()) {
                case FILE:
                    Identifier identifier3 = new Identifier(string2, "sounds/" + identifier2.getPath() + ".ogg");
                    InputStream inputStream = null;

                    try {
                        inputStream = this.resourceManager.getResource(identifier3).asStream();
                    } catch (FileNotFoundException fileNotFoundException) {
                        LOGGER.warn("File {} does not exist, cannot add it to event {}", identifier3, identifier);
                        continue;
                    } catch (IOException iOException) {
                        LOGGER.warn("Could not load sound file " + identifier3 + ", cannot add it to event " + identifier, iOException);
                        continue;
                    } finally {
                        IOUtils.closeQuietly(inputStream);
                    }

                    soundContainer = new FileSoundContainer(new Sound(identifier3, sound.getPitch(), sound.getVolume(), sound.isStream()), sound.getWeight());
                    break;
                case EVENT:
                    soundContainer = new SoundContainer<Sound>() {
                        final Identifier id = new Identifier(string2, sound.getName());

                        @Override
                        public int getWeight() {
                            SoundPool soundPool = SoundManager.this.registry.get(this.id);
                            return soundPool == null ? 0 : soundPool.getWeight();
                        }

                        public Sound get() {
                            SoundPool soundPool = SoundManager.this.registry.get(this.id);
                            return soundPool == null ? SoundManager.MISSING_SOUND : soundPool.get();
                        }
                    };
                    break;
                default:
                    throw new IllegalStateException("IN YOU FACE");
            }

            soundPool2.add(soundContainer);
        }
    }

    public SoundPool get(Identifier identifier) {
        return this.registry.get(identifier);
    }

    public void play(SoundInstance soundInstance) {
        this.engine.play(soundInstance);
    }

    public void play(SoundInstance soundInstance, int i) {
        this.engine.playLater(soundInstance, i);
    }

    public void updateListener(PlayerEntity playerEntity, float f) {
        this.engine.update(playerEntity, f);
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

    public void setVolume(SoundCategory soundCategory, float f) {
        if (soundCategory == SoundCategory.MASTER && f <= 0.0F) {
            this.stop();
        }

        this.engine.setVolume(soundCategory, f);
    }

    public void stop(SoundInstance soundInstance) {
        this.engine.stop(soundInstance);
    }

    public SoundPool getRandom(SoundCategory... soundCategorys) {
        List<SoundPool> list = Lists.newArrayList();

        for (Identifier identifier : this.registry.keySet()) {
            SoundPool soundPool = this.registry.get(identifier);
            if (ArrayUtils.contains(soundCategorys, soundPool.getCategory())) {
                list.add(soundPool);
            }
        }

        return list.isEmpty() ? null : list.get(new Random().nextInt(list.size()));
    }

    public boolean isPlaying(SoundInstance soundInstance) {
        return this.engine.isPlaying(soundInstance);
    }
}

