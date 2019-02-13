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
import java.util.concurrent.Executor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;

@Environment(EnvType.CLIENT)
public class C_0948943 implements ResourceReloadListener {
    private static final Identifier f_7901802 = new Identifier("texts/splashes.txt");
    private static final Random f_1010192 = new Random();
    private final List<String> f_6521034 = Lists.newArrayList();

    @Override
    public CompletableFuture<Void> m_4229852(
        ResourceReloadListener.C_4125937 c_4125937,
        ResourceManager resourceManager,
        C_5142493 c_5142493,
        C_5142493 c_51424932,
        Executor executor,
        Executor executor2
    ) {
        return CompletableFuture.<List<String>>supplyAsync(() -> {
            List<String> list = Lists.newArrayList();

            try (Resource resource = Minecraft.getInstance().getResourceManager().getResource(f_7901802)) {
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
        }, executor).thenCompose(c_4125937::m_1060725).thenAcceptAsync(list -> {
            this.f_6521034.clear();
            this.f_6521034.addAll(list);
        }, executor2);
    }

    public String m_3683814() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        if (calendar.get(2) + 1 == 12 && calendar.get(5) == 24) {
            return "Merry X-mas!";
        } else if (calendar.get(2) + 1 == 1 && calendar.get(5) == 1) {
            return "Happy new year!";
        } else if (calendar.get(2) + 1 == 10 && calendar.get(5) == 31) {
            return "OOoooOOOoooo! Spooky!";
        } else {
            return this.f_6521034.isEmpty() ? "missingno" : this.f_6521034.get(f_1010192.nextInt(this.f_6521034.size()));
        }
    }
}

