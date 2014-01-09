package net.minecraft.client.world.storage;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.saveddata.SavedData;
import net.minecraft.world.storage.SavedDataStorage;

@Environment(EnvType.CLIENT)
public class ClientSavedDataStorage extends SavedDataStorage {
    public ClientSavedDataStorage() {
        super(null);
    }

    @Override
    public SavedData load(Class var1, String var2) {
        return (SavedData)this.savedDataById.get(var2);
    }

    @Override
    public void set(String var1, SavedData var2) {
        this.savedDataById.put(var1, var2);
    }

    @Override
    public void save() {
    }

    @Override
    public int getNextCount(String var1) {
        return 0;
    }
}

