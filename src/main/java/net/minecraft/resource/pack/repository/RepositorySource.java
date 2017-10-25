package net.minecraft.resource.pack.repository;

import java.util.Map;

public interface RepositorySource {
    <T extends UnopenedPack> void loadPacks(Map<String, T> map, UnopenedPack.Factory<T> factory);
}

