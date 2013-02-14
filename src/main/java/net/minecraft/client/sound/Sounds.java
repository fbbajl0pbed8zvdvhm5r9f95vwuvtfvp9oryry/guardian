package net.minecraft.client.sound;

import java.io.File;
import java.net.MalformedURLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Sounds {
    private Random random = new Random();
    private Map<String, List<Sound>> soundsByPath = new HashMap<>();
    private List<Sound> sounds = new ArrayList<>();
    public int soundCount = 0;
    public boolean trimTrailingDigits = true;

    public Sound load(String var1, File var2) {
        try {
            String var3 = var1;
            var1 = var1.substring(0, var1.indexOf("."));
            if (this.trimTrailingDigits) {
                while (Character.isDigit(var1.charAt(var1.length() - 1))) {
                    var1 = var1.substring(0, var1.length() - 1);
                }
            }

            var1 = var1.replaceAll("/", ".");
            if (!this.soundsByPath.containsKey(var1)) {
                this.soundsByPath.put(var1, new ArrayList<>());
            }

            Sound var4 = new Sound(var3, var2.toURI().toURL());
            this.soundsByPath.get(var1).add(var4);
            this.sounds.add(var4);
            this.soundCount++;
            return var4;
        } catch (MalformedURLException var5) {
            var5.printStackTrace();
            throw new RuntimeException(var5);
        }
    }

    public Sound getRandom(String var1) {
        List var2 = this.soundsByPath.get(var1);
        return var2 == null ? null : (Sound)var2.get(this.random.nextInt(var2.size()));
    }

    public Sound getRandom() {
        return this.sounds.isEmpty() ? null : this.sounds.get(this.random.nextInt(this.sounds.size()));
    }
}

