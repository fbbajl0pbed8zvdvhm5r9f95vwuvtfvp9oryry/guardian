package net.minecraft.client.sound;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.registry.MutableRegistry;

@Environment(EnvType.CLIENT)
public class SoundRegistry extends MutableRegistry {
    private Map sounds;

    @Override
    protected Map createMap() {
        this.sounds = Maps.newHashMap();
        return this.sounds;
    }

    public void add(WeightedSoundSet var1) {
        this.put(var1.getIdentifier(), var1);
    }

    public void clearRegistry() {
        this.sounds.clear();
    }
}

