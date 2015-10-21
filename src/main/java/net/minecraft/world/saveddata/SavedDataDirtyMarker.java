package net.minecraft.world.saveddata;

public class SavedDataDirtyMarker implements Runnable {
    private final SavedData savedData;

    public SavedDataDirtyMarker(SavedData savedData) {
        this.savedData = savedData;
    }

    @Override
    public void run() {
        this.savedData.markDirty();
    }
}

