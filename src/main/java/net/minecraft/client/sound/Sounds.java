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
import net.minecraft.client.resource.Identifier;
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

    public void load(String var1) {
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

            var3.add(new Sound(var2, this.getSoundUrl(var2), var1));
        } catch (MalformedURLException var4) {
            var4.printStackTrace();
            throw new RuntimeException(var4);
        }
    }

    private URL getSoundUrl(String var1) {
        Identifier var2 = new Identifier(var1);
        String var3 = String.format("%s:%s:%s/%s", "mcsounddomain", var2.getNamespace(), this.name, var2.getPath());
        Sounds__29941098 var4 = new Sounds__29941098(this);
        return new URL(null, var3, var4);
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

