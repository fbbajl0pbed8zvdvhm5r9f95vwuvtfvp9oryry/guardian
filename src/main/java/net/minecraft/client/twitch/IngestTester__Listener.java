package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface IngestTester__Listener {
    void ingestStateChanged(IngestTester ingestTester, IngestTester__State ingestTester__State);
}

