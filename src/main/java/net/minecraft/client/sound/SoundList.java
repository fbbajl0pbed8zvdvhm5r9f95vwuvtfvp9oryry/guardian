package net.minecraft.client.sound;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SoundList {
    private final List<SoundList.Sound> sounds = Lists.newArrayList();
    private boolean replacable;
    private SoundCategory category;
    private String f_60125145;

    public List<SoundList.Sound> getSounds() {
        return this.sounds;
    }

    public boolean isReplacable() {
        return this.replacable;
    }

    public void setReplacable(boolean bl) {
        this.replacable = bl;
    }

    public SoundCategory getCategory() {
        return this.category;
    }

    public void setCategory(SoundCategory soundCategory) {
        this.category = soundCategory;
    }

    public String m_57088141() {
        return this.f_60125145;
    }

    public void m_46355096(String string) {
        this.f_60125145 = string;
    }

    @Environment(EnvType.CLIENT)
    public static class Sound {
        private String name;
        private float volume = 1.0F;
        private float pitch = 1.0F;
        private int weight = 1;
        private SoundList.Sound.Type type = SoundList.Sound.Type.FILE;
        private boolean stream = false;

        public String getName() {
            return this.name;
        }

        public void setName(String string) {
            this.name = string;
        }

        public void setVolume(float f) {
            this.volume = f;
        }

        public void setPitch(float f) {
            this.pitch = f;
        }

        public int getWeight() {
            return this.weight;
        }

        public void setWeight(int i) {
            this.weight = i;
        }

        public SoundList.Sound.Type getType() {
            return this.type;
        }

        public void setType(SoundList.Sound.Type type) {
            this.type = type;
        }

        public boolean isStream() {
            return this.stream;
        }

        public void setStream(boolean bl) {
            this.stream = bl;
        }

        @Environment(EnvType.CLIENT)
        public enum Type {
            FILE("file"),
            EVENT("event");

            private final String name;

            Type(String string) {
                this.name = string;
            }

            public static SoundList.Sound.Type byName(String string) {
                for (SoundList.Sound.Type type : values()) {
                    if (type.name.equals(string)) {
                        return type;
                    }
                }

                return null;
            }
        }
    }
}

