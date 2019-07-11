package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.SharedConstants;
import net.minecraft.util.Utils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_8706962 implements C_8440064 {
    private static final Logger f_1735207 = LogManager.getLogger();
    private final Map<String, Long> f_7826224;
    private final Map<String, Long> f_8434054;
    private final long f_2056556;
    private final int f_4227689;
    private final long f_5822209;
    private final int f_2990978;
    private final int f_5372323;

    public C_8706962(Map<String, Long> map, Map<String, Long> map2, long l, int i, long m, int j) {
        this.f_7826224 = map;
        this.f_8434054 = map2;
        this.f_2056556 = l;
        this.f_4227689 = i;
        this.f_5822209 = m;
        this.f_2990978 = j;
        this.f_5372323 = j - i;
    }

    @Override
    public List<C_0774272> m_1690627(String string) {
        String string2 = string;
        long l = this.f_7826224.containsKey("root") ? this.f_7826224.get("root") : 0L;
        long m = this.f_7826224.getOrDefault(string, -1L);
        long n = this.f_8434054.getOrDefault(string, 0L);
        List<C_0774272> list = Lists.newArrayList();
        if (!string.isEmpty()) {
            string = string + '\u001e';
        }

        long o = 0L;

        for (String string3 : this.f_7826224.keySet()) {
            if (string3.length() > string.length() && string3.startsWith(string) && string3.indexOf(30, string.length() + 1) < 0) {
                o += this.f_7826224.get(string3);
            }
        }

        float f = (float)o;
        if (o < m) {
            o = m;
        }

        if (l < o) {
            l = o;
        }

        Set<String> set = Sets.newHashSet(this.f_7826224.keySet());
        set.addAll(this.f_8434054.keySet());

        for (String string4 : set) {
            if (string4.length() > string.length() && string4.startsWith(string) && string4.indexOf(30, string.length() + 1) < 0) {
                long p = this.f_7826224.getOrDefault(string4, 0L);
                double d = p * 100.0 / o;
                double e = p * 100.0 / l;
                String string5 = string4.substring(string.length());
                long q = this.f_8434054.getOrDefault(string4, 0L);
                list.add(new C_0774272(string5, d, e, q));
            }
        }

        for (String string6 : this.f_7826224.keySet()) {
            this.f_7826224.put(string6, this.f_7826224.get(string6) * 999L / 1000L);
        }

        if ((float)o > f) {
            list.add(new C_0774272("unspecified", ((float)o - f) * 100.0 / o, ((float)o - f) * 100.0 / l, n));
        }

        Collections.sort(list);
        list.add(0, new C_0774272(string2, 100.0, o * 100.0 / l, n));
        return list;
    }

    @Override
    public long m_5948010() {
        return this.f_2056556;
    }

    @Override
    public int m_9183098() {
        return this.f_4227689;
    }

    @Override
    public long m_1390475() {
        return this.f_5822209;
    }

    @Override
    public int m_4152086() {
        return this.f_2990978;
    }

    @Override
    public boolean m_7482084(File file) {
        file.getParentFile().mkdirs();
        Writer writer = null;

        try {
            writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
            writer.write(this.m_9542447(this.m_8573415(), this.m_5516881()));
            return true;
        } catch (Throwable throwable) {
            f_1735207.error("Could not save profiler results to {}", file, throwable);
            return false;
        } finally {
            IOUtils.closeQuietly(writer);
        }
    }

    protected String m_9542447(long l, int i) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("---- Minecraft Profiler Results ----\n");
        stringBuilder.append("// ");
        stringBuilder.append(m_4087094());
        stringBuilder.append("\n\n");
        stringBuilder.append("Version: ").append(SharedConstants.m_0171173().getId()).append('\n');
        stringBuilder.append("Time span: ").append(l / 1000000L).append(" ms\n");
        stringBuilder.append("Tick span: ").append(i).append(" ticks\n");
        stringBuilder.append("// This is approximately ")
            .append(String.format(Locale.ROOT, "%.2f", i / ((float)l / 1.0E9F)))
            .append(" ticks per second. It should be ")
            .append(20)
            .append(" ticks per second\n\n");
        stringBuilder.append("--- BEGIN PROFILE DUMP ---\n\n");
        this.m_3994933(0, "root", stringBuilder);
        stringBuilder.append("--- END PROFILE DUMP ---\n\n");
        return stringBuilder.toString();
    }

    @Override
    public String m_0734266() {
        StringBuilder stringBuilder = new StringBuilder();
        this.m_3994933(0, "root", stringBuilder);
        return stringBuilder.toString();
    }

    private void m_3994933(int i, String string, StringBuilder stringBuilder) {
        List<C_0774272> list = this.m_1690627(string);
        if (list.size() >= 3) {
            for (int j = 1; j < list.size(); j++) {
                C_0774272 c_0774272 = list.get(j);
                stringBuilder.append(String.format("[%02d] ", i));

                for (int k = 0; k < i; k++) {
                    stringBuilder.append("|   ");
                }

                stringBuilder.append(c_0774272.f_5852321)
                    .append('(')
                    .append(c_0774272.f_2628840)
                    .append('/')
                    .append(String.format(Locale.ROOT, "%.0f", (float)c_0774272.f_2628840 / this.f_5372323))
                    .append(')')
                    .append(" - ")
                    .append(String.format(Locale.ROOT, "%.2f", c_0774272.f_6759627))
                    .append("%/")
                    .append(String.format(Locale.ROOT, "%.2f", c_0774272.f_2705015))
                    .append("%\n");
                if (!"unspecified".equals(c_0774272.f_5852321)) {
                    try {
                        this.m_3994933(i + 1, string + '\u001e' + c_0774272.f_5852321, stringBuilder);
                    } catch (Exception exception) {
                        stringBuilder.append("[[ EXCEPTION ").append(exception).append(" ]]");
                    }
                }
            }
        }
    }

    private static String m_4087094() {
        String[] strings = new String[]{
            "Shiny numbers!",
            "Am I not running fast enough? :(",
            "I'm working as hard as I can!",
            "Will I ever be good enough for you? :(",
            "Speedy. Zoooooom!",
            "Hello world",
            "40% better than a crash report.",
            "Now with extra numbers",
            "Now with less numbers",
            "Now with the same numbers",
            "You should add flames to things, it makes them go faster!",
            "Do you feel the need for... optimization?",
            "*cracks redstone whip*",
            "Maybe if you treated it better then it'll have more motivation to work faster! Poor server."
        };

        try {
            return strings[(int)(Utils.getTimeNanos() % strings.length)];
        } catch (Throwable throwable) {
            return "Witty comment unavailable :(";
        }
    }

    @Override
    public int m_5516881() {
        return this.f_5372323;
    }
}

