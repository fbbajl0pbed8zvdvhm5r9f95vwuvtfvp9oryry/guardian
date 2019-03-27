package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;

@Environment(EnvType.CLIENT)
public class C_0948943 extends C_0318732<List<String>> {
    private static final Identifier f_7901802 = new Identifier("texts/splashes.txt");
    private static final Random f_1010192 = new Random();
    private final List<String> f_6521034 = Lists.newArrayList();
    private final Session f_9561888;

    public C_0948943(Session session) {
        this.f_9561888 = session;
    }

    protected List<String> m_5568442(ResourceManager resourceManager, C_5142493 c_5142493) {
        try (
            Resource resource = Minecraft.getInstance().getResourceManager().getResource(f_7901802);
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(resource.asStream(), StandardCharsets.UTF_8));
        ) {
            return bufferedReader.lines().map(String::trim).filter(string -> string.hashCode() != 125780783).collect(Collectors.toList());
        } catch (IOException iOException) {
            return Collections.emptyList();
        }
    }

    protected void m_0692734(List<String> list, ResourceManager resourceManager, C_5142493 c_5142493) {
        this.f_6521034.clear();
        this.f_6521034.addAll(list);
    }

    @Nullable
    public String m_3683814() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        if (calendar.get(2) + 1 == 12 && calendar.get(5) == 24) {
            return "Merry X-mas!";
        } else if (calendar.get(2) + 1 == 1 && calendar.get(5) == 1) {
            return "Happy new year!";
        } else if (calendar.get(2) + 1 == 10 && calendar.get(5) == 31) {
            return "OOoooOOOoooo! Spooky!";
        } else if (this.f_6521034.isEmpty()) {
            return null;
        } else {
            return this.f_9561888 != null && f_1010192.nextInt(this.f_6521034.size()) == 42
                ? this.f_9561888.getUsername().toUpperCase(Locale.ROOT) + " IS YOU"
                : this.f_6521034.get(f_1010192.nextInt(this.f_6521034.size()));
        }
    }
}

