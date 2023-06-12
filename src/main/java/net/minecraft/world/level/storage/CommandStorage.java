package net.minecraft.world.level.storage;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.saveddata.SavedData;

public class CommandStorage {
    private static final String ID_PREFIX = "command_storage_";
    private final Map<String, CommandStorage.Container> namespaces = Maps.newHashMap();
    private final DimensionDataStorage storage;

    public CommandStorage(DimensionDataStorage storage) {
        this.storage = storage;
    }

    private CommandStorage.Container newStorage(String namespace) {
        CommandStorage.Container container = new CommandStorage.Container();
        this.namespaces.put(namespace, container);
        return container;
    }

    public CompoundTag get(ResourceLocation id) {
        String string = id.getNamespace();
        CommandStorage.Container container = this.storage.get(compoundTag -> this.newStorage(string).load(compoundTag), createId(string));
        return container != null ? container.get(id.getPath()) : new CompoundTag();
    }

    public void set(ResourceLocation id, CompoundTag nbt) {
        String string = id.getNamespace();
        this.storage
            .computeIfAbsent(compoundTag -> this.newStorage(string).load(compoundTag), () -> this.newStorage(string), createId(string))
            .put(id.getPath(), nbt);
    }

    public Stream<ResourceLocation> keys() {
        return this.namespaces.entrySet().stream().flatMap(namespaceEntry -> namespaceEntry.getValue().getKeys(namespaceEntry.getKey()));
    }

    private static String createId(String namespace) {
        return "command_storage_" + namespace;
    }

    static class Container extends SavedData {
        private static final String TAG_CONTENTS = "contents";
        private final Map<String, CompoundTag> storage = Maps.newHashMap();

        CommandStorage.Container load(CompoundTag compoundTag) {
            CompoundTag compoundTag2 = compoundTag.getCompound("contents");

            for (String string : compoundTag2.getAllKeys()) {
                this.storage.put(string, compoundTag2.getCompound(string));
            }

            return this;
        }

        /**
         * Used to save the {@code SavedData} to a {@code CompoundTag}
         * 
         * @param compound the {@code CompoundTag} to save the {@code SavedData} to
         */
        @Override
        public CompoundTag save(CompoundTag compound) {
            CompoundTag compoundTag = new CompoundTag();
            this.storage.forEach((key, storageCompoundTag) -> compoundTag.put(key, storageCompoundTag.copy()));
            compound.put("contents", compoundTag);
            return compound;
        }

        public CompoundTag get(String id) {
            CompoundTag compoundTag = this.storage.get(id);
            return compoundTag != null ? compoundTag : new CompoundTag();
        }

        public void put(String id, CompoundTag nbt) {
            if (nbt.isEmpty()) {
                this.storage.remove(id);
            } else {
                this.storage.put(id, nbt);
            }

            this.setDirty();
        }

        public Stream<ResourceLocation> getKeys(String namespace) {
            return this.storage.keySet().stream().map(key -> new ResourceLocation(namespace, key));
        }
    }
}

