package net.minecraft.server.resource.pack;

import java.util.Map;
import net.minecraft.resource.pack.BuiltInPack;
import net.minecraft.resource.pack.repository.RepositorySource;
import net.minecraft.resource.pack.repository.UnopenedPack;

public class DataPacks implements RepositorySource {
    private final BuiltInPack defaultPack = new BuiltInPack("minecraft");

    @Override
    public <T extends UnopenedPack> void loadPacks(Map<String, T> map, UnopenedPack.Factory<T> factory) {
        T unopenedPack = UnopenedPack.create("vanilla", false, () -> this.defaultPack, factory, UnopenedPack.Position.BOTTOM);
        if (unopenedPack != null) {
            map.put("vanilla", unopenedPack);
        }
    }
}

