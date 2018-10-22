package net.minecraft.client.sound;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_2906;
import net.minecraft.client.class_2907;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceReloadListener;
import net.minecraft.sound.SoundEntry;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.Tickable;
import net.minecraft.util.registry.Registry;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class SoundManager implements Tickable, ResourceReloadListener {
    public static final class_2906 field_13702 = new class_2906("meta:missing_sound", 1.0F, 1.0F, 1, class_2906.class_1898.FILE, false, false, 16);
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new GsonBuilder()
        .registerTypeHierarchyAdapter(Text.class, new Text.Serializer())
        .registerTypeAdapter(SoundEntry.class, new SoundEntryDeserializer())
        .create();
    private static final ParameterizedType TYPE = new ParameterizedType() {
        @Override
        public Type[] getActualTypeArguments() {
            return new Type[]{String.class, SoundEntry.class};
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
    private final Map<Identifier, SoundContainerImpl> field_21133 = Maps.newHashMap();
    private final SoundSystem soundSystem;
    private final ResourceManager resourceManager;

    public SoundManager(ResourceManager resourceManager, GameOptions gameOptions) {
        this.resourceManager = resourceManager;
        this.soundSystem = new SoundSystem(this, gameOptions);
    }

    @Override
    public void reload(ResourceManager resourceManager) {
        this.field_21133.clear();

        for (String string : resourceManager.getAllNamespaces()) {
            try {
                for (Resource resource : resourceManager.getAllResources(new Identifier(string, "sounds.json"))) {
                    try {
                        Map<String, SoundEntry> map = this.readSounds(resource.getInputStream());

                        for (Entry<String, SoundEntry> entry : map.entrySet()) {
                            this.register(new Identifier(string, entry.getKey()), entry.getValue());
                        }
                    } catch (RuntimeException runtimeException) {
                        LOGGER.warn("Invalid sounds.json in resourcepack: '{}'", resource.getResourcePackName(), runtimeException);
                    }
                }
            } catch (IOException var11) {
            }
        }

        for (Identifier identifier : this.field_21133.keySet()) {
            SoundContainerImpl soundContainerImpl = this.field_21133.get(identifier);
            if (soundContainerImpl.method_12551() instanceof TranslatableText) {
                String string2 = ((TranslatableText)soundContainerImpl.method_12551()).getKey();
                if (!I18n.method_12500(string2)) {
                    LOGGER.debug("Missing subtitle {} for event: {}", string2, identifier);
                }
            }
        }

        for (Identifier identifier2 : this.field_21133.keySet()) {
            if (Registry.SOUND_EVENT.getByIdentifier(identifier2) == null) {
                LOGGER.debug("Not having sound event for: {}", identifier2);
            }
        }

        this.soundSystem.reloadSounds();
    }

    @Nullable
    protected Map<String, SoundEntry> readSounds(InputStream inputStream) {
        try {
            return JsonHelper.deserialize(GSON, new InputStreamReader(inputStream, StandardCharsets.UTF_8), TYPE);
        } finally {
            IOUtils.closeQuietly(inputStream);
        }
    }

    private void register(Identifier id, SoundEntry entry) {
        SoundContainerImpl soundContainerImpl = this.field_21133.get(id);
        boolean bl = soundContainerImpl == null;
        if (bl || entry.canReplace()) {
            if (!bl) {
                LOGGER.debug("Replaced sound event location {}", id);
            }

            soundContainerImpl = new SoundContainerImpl(id, entry.method_7058());
            this.field_21133.put(id, soundContainerImpl);
        }

        for (final class_2906 soundContainer : entry.getSounds()) {
            final Identifier identifier = soundContainer.method_12522();
            SoundContainer<class_2906> soundContainer3;
            switch (soundContainer.method_12527()) {
                case FILE:
                    if (!this.method_12542(soundContainer, id)) {
                        continue;
                    }

                    soundContainer3 = soundContainer;
                    break;
                case SOUND_EVENT:
                    soundContainer3 = new SoundContainer<class_2906>() {
                        @Override
                        public int getWeight() {
                            SoundContainerImpl soundContainerImplx = SoundManager.this.field_21133.get(identifier);
                            return soundContainerImplx == null ? 0 : soundContainerImplx.getWeight();
                        }

                        public class_2906 getSound() {
                            SoundContainerImpl soundContainerImplx = SoundManager.this.field_21133.get(identifier);
                            if (soundContainerImplx == null) {
                                return SoundManager.field_13702;
                            }

                            class_2906 soundContainerx = soundContainerImplx.getSound();
                            return new class_2906(
                                soundContainerx.method_12522().toString(),
                                soundContainerx.method_12524() * soundContainer.method_12524(),
                                soundContainerx.method_12525() * soundContainer.method_12525(),
                                soundContainer.getWeight(),
                                class_2906.class_1898.FILE,
                                soundContainerx.method_12528() || soundContainer.method_12528(),
                                soundContainerx.method_19602(),
                                soundContainerx.method_19603()
                            );
                        }
                    };
                    break;
                default:
                    throw new IllegalStateException("Unknown SoundEventRegistration type: " + soundContainer.method_12527());
            }

            if (soundContainer3.getSound().method_19602()) {
                this.soundSystem.method_19624(soundContainer3.getSound());
            }

            soundContainerImpl.method_12549(soundContainer3);
        }
    }

    private boolean method_12542(class_2906 soundContainer, Identifier identifier) {
        Identifier identifier2 = soundContainer.method_12523();
        Resource resource = null;

        try {
            resource = this.resourceManager.getResource(identifier2);
            resource.getInputStream();
        } catch (FileNotFoundException fileNotFoundException) {
            LOGGER.warn("File {} does not exist, cannot add it to event {}", identifier2, identifier);
            return false;
        } catch (IOException iOException) {
            LOGGER.warn("Could not load sound file {}, cannot add it to event {}", identifier2, identifier, iOException);
            return false;
        } finally {
            IOUtils.closeQuietly(resource);
        }

        return true;
    }

    @Nullable
    public SoundContainerImpl method_12545(Identifier identifier) {
        return this.field_21133.get(identifier);
    }

    public Collection<Identifier> method_19628() {
        return this.field_21133.keySet();
    }

    public void play(SoundInstance sound) {
        this.soundSystem.play(sound);
    }

    public void play(SoundInstance sound, int delay) {
        this.soundSystem.play(sound, delay);
    }

    public void updateListenerPosition(PlayerEntity player, float tickDelta) {
        this.soundSystem.updateListenerPosition(player, tickDelta);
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

    public void updateSoundVolume(SoundCategory category, float volume) {
        if (category == SoundCategory.MASTER && volume <= 0.0F) {
            this.stopAll();
        }

        this.soundSystem.updateSoundVolume(category, volume);
    }

    public void stop(SoundInstance instance) {
        this.soundSystem.stop(instance);
    }

    public boolean isPlaying(SoundInstance instance) {
        return this.soundSystem.isPlaying(instance);
    }

    public void method_12543(class_2907 lvt1) {
        this.soundSystem.method_12536(lvt1);
    }

    public void method_12546(class_2907 lvt1) {
        this.soundSystem.method_12538(lvt1);
    }

    public void method_19629(@Nullable Identifier identifier, @Nullable SoundCategory soundCategory) {
        this.soundSystem.method_19625(identifier, soundCategory);
    }
}

