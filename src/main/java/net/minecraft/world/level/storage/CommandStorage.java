package net.minecraft.world.level.storage;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.saveddata.SavedData;

public class CommandStorage {
    private final Map<String, CommandStorage.Container> namespaces = Maps.newHashMap();
    private final DimensionDataStorage storage;

    public CommandStorage(DimensionDataStorage dimensionDataStorage) {
        this.storage = dimensionDataStorage;
    }

    private CommandStorage.Container newStorage(String string, String string2) {
        CommandStorage.Container container = new CommandStorage.Container(string2);
        this.namespaces.put(string, container);
        return container;
    }

    public CompoundTag get(ResourceLocation id) {
        String string = id.getNamespace();
        String string2 = createId(string);
        CommandStorage.Container container = this.storage.get(() -> this.newStorage(string, string2), string2);
        return container != null ? container.get(id.getPath()) : new CompoundTag();
    }

    public void set(ResourceLocation id, CompoundTag nbt) {
        String string = id.getNamespace();
        String string2 = createId(string);
        this.storage.computeIfAbsent(() -> this.newStorage(string, string2), string2).put(id.getPath(), nbt);
    }

    public Stream<ResourceLocation> keys() {
        return this.namespaces.entrySet().stream().flatMap(entry -> entry.getValue().getKeys(entry.getKey()));
    }

    private static String createId(String namespace) {
        return "command_storage_" + namespace;
    }

    static class Container extends SavedData {
        private final Map<String, CompoundTag> storage = Maps.newHashMap();

        public Container(String string) {
            super(string);
        }

        @Override
        public void load(CompoundTag compoundTag) {
            CompoundTag compoundTag2 = compoundTag.getCompound("contents");

            for (String string : compoundTag2.getAllKeys()) {
                this.storage.put(string, compoundTag2.getCompound(string));
            }
        }

        /**
         * Used to save the {@code SavedData} to a {@code CompoundTag}
         * 
         * @param compound the {@code CompoundTag} to save the {@code SavedData} to
         */
        @Override
        public CompoundTag save(CompoundTag compound) {
            CompoundTag compoundTag = new CompoundTag();
            this.storage.forEach((string, compoundTag2) -> compoundTag.put(string, compoundTag2.copy()));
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
            return this.storage.keySet().stream().map(string2 -> new ResourceLocation(namespace, string2));
        }
    }
}

