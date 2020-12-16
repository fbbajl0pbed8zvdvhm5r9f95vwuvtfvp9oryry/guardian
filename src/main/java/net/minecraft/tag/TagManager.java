package net.minecraft.tag;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5414$class_5748;
import net.minecraft.class_5415$class_5749;
import net.minecraft.class_5415$class_5750;
import net.minecraft.block.Blocks;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.DynamicRegistryManager;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.registry.RegistryKey;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TagManager {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final TagManager EMPTY = new TagManager(ImmutableMap.of());
    private final Map<RegistryKey<? extends Registry<?>>, TagGroup<?>> tagGroups;

    private TagManager(Map<RegistryKey<? extends Registry<?>>, TagGroup<?>> tagGroups) {
        this.tagGroups = tagGroups;
    }

    @Nullable
    private <T> TagGroup<T> getTagGroup(RegistryKey<? extends Registry<T>> registryKey) {
        return (TagGroup<T>)this.tagGroups.get(registryKey);
    }

    public <T> TagGroup<T> getOrCreateTagGroup(RegistryKey<? extends Registry<T>> registryKey) {
        return (TagGroup<T>)this.tagGroups.getOrDefault(registryKey, TagGroup.createEmpty());
    }

    public <T, E extends Exception> Tag<T> getTag(RegistryKey<? extends Registry<T>> registryKey, Identifier id, Function<Identifier, E> function) throws E {
        TagGroup<T> tagGroup = this.getTagGroup(registryKey);
        if (tagGroup == null) {
            throw function.apply(id);
        } else {
            Tag<T> tag = tagGroup.getTag(id);
            if (tag == null) {
                throw function.apply(id);
            } else {
                return tag;
            }
        }
    }

    public <T, E extends Exception> Identifier getTagId(RegistryKey<? extends Registry<T>> registryKey, Tag<T> tag, Supplier<E> supplier) throws E {
        TagGroup<T> tagGroup = this.getTagGroup(registryKey);
        if (tagGroup == null) {
            throw supplier.get();
        } else {
            Identifier identifier = tagGroup.getUncheckedTagId(tag);
            if (identifier == null) {
                throw supplier.get();
            } else {
                return identifier;
            }
        }
    }

    public void method_33161(class_5415$class_5750 lvt1) {
        this.tagGroups.forEach((registryKey, tagGroup) -> method_33162(lvt1, (RegistryKey<? extends Registry<?>>)registryKey, (TagGroup<?>)tagGroup));
    }

    private static <T> void method_33162(class_5415$class_5750 lvt0, RegistryKey<? extends Registry<?>> registryKey, TagGroup<?> tagGroup) {
        lvt0.method_33173(registryKey, tagGroup);
    }

    public void apply() {
        RequiredTagListRegistry.updateTagManager(this);
        Blocks.refreshShapeCache();
    }

    public Map<RegistryKey<? extends Registry<?>>, class_5414$class_5748> toPacket(final DynamicRegistryManager dynamicRegistryManager) {
        final Map<RegistryKey<? extends Registry<?>>, class_5414$class_5748> map = Maps.newHashMap();
        this.method_33161(new class_5415$class_5750() {
            @Override
            public <T> void method_33173(RegistryKey<? extends Registry<T>> registryKey, TagGroup<T> tagGroup) {
                Optional<? extends Registry<T>> optional = dynamicRegistryManager.getOptional(registryKey);
                if (optional.isPresent()) {
                    map.put(registryKey, tagGroup.toPacket((Registry<T>)optional.get()));
                } else {
                    TagManager.LOGGER.error("Unknown registry {}", registryKey);
                }
            }
        });
        return map;
    }

    @Environment(EnvType.CLIENT)
    public static TagManager fromPacket(DynamicRegistryManager dynamicRegistryManager, Map<RegistryKey<? extends Registry<?>>, class_5414$class_5748> map) {
        class_5415$class_5749 lvt2 = new class_5415$class_5749();
        map.forEach((registryKey, lvt3) -> method_33163(dynamicRegistryManager, lvt2, (RegistryKey<? extends Registry<?>>)registryKey, lvt3));
        return lvt2.method_33171();
    }

    @Environment(EnvType.CLIENT)
    private static <T> void method_33163(
        DynamicRegistryManager dynamicRegistryManager,
        class_5415$class_5749 lvt1,
        RegistryKey<? extends Registry<? extends T>> registryKey,
        class_5414$class_5748 lvt3
    ) {
        Optional<? extends Registry<? extends T>> optional = dynamicRegistryManager.getOptional(registryKey);
        if (optional.isPresent()) {
            lvt1.method_33172(registryKey, TagGroup.method_33155(lvt3, (Registry<? extends T>)optional.get()));
        } else {
            LOGGER.error("Unknown registry {}", registryKey);
        }
    }
}

