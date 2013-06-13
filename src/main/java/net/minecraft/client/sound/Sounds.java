package net.minecraft.client.sound;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.manager.ResourceManager;

@Environment(EnvType.CLIENT)
public class Sounds {
    private final Random random = new Random();
    private final Map sounds = Maps.newHashMap();
    private final ResourceManager resourceManager;
    private final String name;
    private final boolean trimTrailingDigits;

    public Sounds(ResourceManager var1, String var2, boolean var3) {
        this.resourceManager = var1;
        this.name = var2;
        this.trimTrailingDigits = var3;
    }

    public Sound load(String var1) {
        try {
            String var2 = var1;
            var1 = var1.substring(0, var1.indexOf("."));
            if (this.trimTrailingDigits) {
                while (Character.isDigit(var1.charAt(var1.length() - 1))) {
                    var1 = var1.substring(0, var1.length() - 1);
                }
            }

            var1 = var1.replaceAll("/", ".");
            List var3 = (List)this.sounds.get(var1);
            if (var3 == null) {
                var3 = Lists.newArrayList();
                this.sounds.put(var1, var3);
            }

            URL var4 = this.getSoundUrl(var2);
            var3.add(new Sound(var2, var4));
            return new Sound(var2, var4);
        } catch (MalformedURLException var5) {
            var5.printStackTrace();
            throw new RuntimeException(var5);
        }
    }

    private URL getSoundUrl(String var1) {
        return new URL(null, "minecraft:" + this.name + "/" + var1, new Sounds__29941098(this));
    }

    public Sound getRandom(String var1) {
        List var2 = (List)this.sounds.get(var1);
        return var2 == null ? null : (Sound)var2.get(this.random.nextInt(var2.size()));
    }

    public Sound getRandom() {
        if (this.sounds.isEmpty()) {
            return null;
        }

        ArrayList var1 = Lists.newArrayList(this.sounds.keySet());
        return this.getRandom((String)var1.get(this.random.nextInt(var1.size())));
    }
}

