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
public class C_55117267 extends C_90464606<List<String>> {
    private static final Identifier f_72074278 = new Identifier("texts/splashes.txt");
    private static final Random f_06473354 = new Random();
    private final List<String> f_67459411 = Lists.newArrayList();
    private final Session f_26118589;

    public C_55117267(Session session) {
        this.f_26118589 = session;
    }

    protected List<String> m_59465967(ResourceManager resourceManager, C_74621486 c_74621486) {
        try (
            Resource resource = Minecraft.getInstance().getResourceManager().getResource(f_72074278);
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(resource.asStream(), StandardCharsets.UTF_8));
        ) {
            return bufferedReader.lines().map(String::trim).filter(string -> string.hashCode() != 125780783).collect(Collectors.toList());
        } catch (IOException iOException) {
            return Collections.emptyList();
        }
    }

    protected void m_63680499(List<String> list, ResourceManager resourceManager, C_74621486 c_74621486) {
        this.f_67459411.clear();
        this.f_67459411.addAll(list);
    }

    @Nullable
    public String m_86580999() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        if (calendar.get(2) + 1 == 12 && calendar.get(5) == 24) {
            return "Merry X-mas!";
        } else if (calendar.get(2) + 1 == 1 && calendar.get(5) == 1) {
            return "Happy new year!";
        } else if (calendar.get(2) + 1 == 10 && calendar.get(5) == 31) {
            return "OOoooOOOoooo! Spooky!";
        } else if (this.f_67459411.isEmpty()) {
            return null;
        } else {
            return this.f_26118589 != null && f_06473354.nextInt(this.f_67459411.size()) == 42
                ? this.f_26118589.getUsername().toUpperCase(Locale.ROOT) + " IS YOU"
                : this.f_67459411.get(f_06473354.nextInt(this.f_67459411.size()));
        }
    }
}

