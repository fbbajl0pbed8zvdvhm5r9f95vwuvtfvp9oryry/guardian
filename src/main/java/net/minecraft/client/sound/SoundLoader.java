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
import net.minecraft.client.class_1685;
import net.minecraft.resource.ResourceManager;

@Environment(EnvType.CLIENT)
public class SoundLoader {
    private final Random rnd = new Random();
    private final Map soundMap = Maps.newHashMap();
    private final ResourceManager field_6679;
    private final String field_6680;
    private final boolean field_2269;

    public SoundLoader(ResourceManager var1, String var2, boolean var3) {
        this.field_6679 = var1;
        this.field_6680 = var2;
        this.field_2269 = var3;
    }

    public void method_5994(String var1) {
        try {
            String var2 = var1;
            var1 = var1.substring(0, var1.indexOf("."));
            if (this.field_2269) {
                while (Character.isDigit(var1.charAt(var1.length() - 1))) {
                    var1 = var1.substring(0, var1.length() - 1);
                }
            }

            var1 = var1.replaceAll("/", ".");
            List var3 = (List)this.soundMap.get(var1);
            if (var3 == null) {
                var3 = Lists.newArrayList();
                this.soundMap.put(var1, var3);
            }

            var3.add(new Sound(var2, this.method_5995(var2)));
        } catch (MalformedURLException var4) {
            var4.printStackTrace();
            throw new RuntimeException(var4);
        }
    }

    private URL method_5995(String var1) {
        return new URL(null, "minecraft:" + this.field_6680 + "/" + var1, new class_1685(this));
    }

    public Sound getSound(String var1) {
        List var2 = (List)this.soundMap.get(var1);
        return var2 == null ? null : (Sound)var2.get(this.rnd.nextInt(var2.size()));
    }

    public Sound getSoundRandom() {
        if (this.soundMap.isEmpty()) {
            return null;
        }

        ArrayList var1 = Lists.newArrayList(this.soundMap.keySet());
        return this.getSound((String)var1.get(this.rnd.nextInt(var1.size())));
    }
}

