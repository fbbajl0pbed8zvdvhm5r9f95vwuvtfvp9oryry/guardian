package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;

@Environment(EnvType.CLIENT)
public class C_55117267 implements ResourceReloadListener<List<String>> {
    private static final Identifier f_72074278 = new Identifier("texts/splashes.txt");
    private static final Random f_06473354 = new Random();
    private final List<String> f_67459411 = Lists.newArrayList();

    @Override
    public CompletableFuture<List<String>> m_24588393(ResourceManager resourceManager, C_74621486 c_74621486) {
        return CompletableFuture.supplyAsync(() -> {
            List<String> list = Lists.newArrayList();

            try (Resource resource = Minecraft.getInstance().getResourceManager().getResource(f_72074278)) {
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(resource.asStream(), StandardCharsets.UTF_8));

                String string;
                while ((string = bufferedReader.readLine()) != null) {
                    string = string.trim();
                    if (!string.isEmpty() && string.hashCode() != 125780783) {
                        list.add(string);
                    }
                }
            } catch (IOException var15) {
            }

            return list;
        });
    }

    public void m_63680499(ResourceManager resourceManager, List<String> list, C_74621486 c_74621486) {
        this.f_67459411.clear();
        this.f_67459411.addAll(list);
    }

    public String m_86580999() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        if (calendar.get(2) + 1 == 12 && calendar.get(5) == 24) {
            return "Merry X-mas!";
        } else if (calendar.get(2) + 1 == 1 && calendar.get(5) == 1) {
            return "Happy new year!";
        } else if (calendar.get(2) + 1 == 10 && calendar.get(5) == 31) {
            return "OOoooOOOoooo! Spooky!";
        } else {
            return this.f_67459411.isEmpty() ? "missingno" : this.f_67459411.get(f_06473354.nextInt(this.f_67459411.size()));
        }
    }
}

