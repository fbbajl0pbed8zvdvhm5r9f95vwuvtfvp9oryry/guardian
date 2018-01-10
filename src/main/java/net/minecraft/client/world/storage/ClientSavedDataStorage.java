package net.minecraft.client.world.storage;

import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.saveddata.SavedData;
import net.minecraft.world.storage.SavedDataStorage;

@Environment(EnvType.CLIENT)
public class ClientSavedDataStorage extends SavedDataStorage {
    public ClientSavedDataStorage() {
        super(null);
    }

    @Nullable
    @Override
    public <T extends SavedData> T load(Function<String, T> function, String string) {
        return (T)this.savedDataById.get(string);
    }

    @Override
    public void set(String string, SavedData savedData) {
        this.savedDataById.put(string, savedData);
    }

    @Override
    public void save() {
    }

    @Override
    public int getNextCount(String string) {
        return 0;
    }
}

