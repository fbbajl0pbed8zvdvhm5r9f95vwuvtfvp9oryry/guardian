package net.minecraft.client.sound.system;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.Sound;

@Environment(EnvType.CLIENT)
public class FileSoundContainer {
    private final List<Sound> sounds;
    private final boolean replacable;
    private final String subtitle;

    public FileSoundContainer(List<Sound> list, boolean bl, String string) {
        this.sounds = list;
        this.replacable = bl;
        this.subtitle = string;
    }

    public List<Sound> getSounds() {
        return this.sounds;
    }

    public boolean isReplacable() {
        return this.replacable;
    }

    @Nullable
    public String getSubtitle() {
        return this.subtitle;
    }
}

