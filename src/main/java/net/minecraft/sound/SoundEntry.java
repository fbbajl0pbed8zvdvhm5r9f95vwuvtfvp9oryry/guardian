package net.minecraft.sound;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.SoundCategory;

@Environment(EnvType.CLIENT)
public class SoundEntry {
    private final List sounds = Lists.newArrayList();
    private boolean replace;
    private SoundCategory category;

    public List getSounds() {
        return this.sounds;
    }

    public boolean canReplace() {
        return this.replace;
    }

    public void setReplace(boolean var1) {
        this.replace = var1;
    }

    public SoundCategory getCategory() {
        return this.category;
    }

    public void setCategory(SoundCategory var1) {
        this.category = var1;
    }
}

