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
public class SoundLoader {
    private Random rnd = new Random();
    private Map soundMap = new HashMap();
    private List soundList = new ArrayList();
    public int soundCount = 0;
    public boolean field_2269 = true;

    public Sound getSound(String var1, File var2) {
        try {
            String var3 = var1;
            var1 = var1.substring(0, var1.indexOf("."));
            if (this.field_2269) {
                while (Character.isDigit(var1.charAt(var1.length() - 1))) {
                    var1 = var1.substring(0, var1.length() - 1);
                }
            }

            var1 = var1.replaceAll("/", ".");
            if (!this.soundMap.containsKey(var1)) {
                this.soundMap.put(var1, new ArrayList());
            }

            Sound var4 = new Sound(var3, var2.toURI().toURL());
            ((List)this.soundMap.get(var1)).add(var4);
            this.soundList.add(var4);
            this.soundCount++;
            return var4;
        } catch (MalformedURLException var5) {
            var5.printStackTrace();
            throw new RuntimeException(var5);
        }
    }

    public Sound getSound(String var1) {
        List var2 = (List)this.soundMap.get(var1);
        return var2 == null ? null : (Sound)var2.get(this.rnd.nextInt(var2.size()));
    }

    public Sound getSoundRandom() {
        return this.soundList.isEmpty() ? null : (Sound)this.soundList.get(this.rnd.nextInt(this.soundList.size()));
    }
}

