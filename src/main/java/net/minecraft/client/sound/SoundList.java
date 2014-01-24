package net.minecraft.client.sound;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SoundList {
    private final List sounds = Lists.newArrayList();
    private boolean replacable;
    private SoundCategory category;

    public List getSounds() {
        return this.sounds;
    }

    public boolean isReplacable() {
        return this.replacable;
    }

    public void setReplacable(boolean var1) {
        this.replacable = var1;
    }

    public SoundCategory getCategory() {
        return this.category;
    }

    public void setCategory(SoundCategory var1) {
        this.category = var1;
    }
}

