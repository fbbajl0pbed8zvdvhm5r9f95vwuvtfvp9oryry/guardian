package net.minecraft.client.sound.system;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.SoundPool;
import net.minecraft.util.registry.MappedRegistry;

@Environment(EnvType.CLIENT)
public class SoundRegistry extends MappedRegistry {
    private Map sounds;

    @Override
    protected Map createMap() {
        this.sounds = Maps.newHashMap();
        return this.sounds;
    }

    public void add(SoundPool var1) {
        this.put(var1.getLocation(), var1);
    }

    public void clear() {
        this.sounds.clear();
    }
}

