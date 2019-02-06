package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.util.Utils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_39154336 implements C_63290426 {
    private static final Logger f_28932394 = LogManager.getLogger();
    private final Map<String, Long> f_76652646;
    private final long f_17567422;
    private final int f_01271666;
    private final long f_86865331;
    private final int f_05638642;

    public C_39154336(Map<String, Long> map, long l, int i, long m, int j) {
        this.f_76652646 = map;
        this.f_17567422 = l;
        this.f_01271666 = i;
        this.f_86865331 = m;
        this.f_05638642 = j;
    }

    @Override
    public List<C_85689233> m_83593755(String string) {
        String string2 = string;
        long l = this.f_76652646.containsKey("root") ? this.f_76652646.get("root") : 0L;
        long m = this.f_76652646.containsKey(string) ? this.f_76652646.get(string) : -1L;
        List<C_85689233> list = Lists.newArrayList();
        if (!string.isEmpty()) {
            string = string + ".";
        }

        long n = 0L;

        for (String string3 : this.f_76652646.keySet()) {
            if (string3.length() > string.length() && string3.startsWith(string) && string3.indexOf(".", string.length() + 1) < 0) {
                n += this.f_76652646.get(string3);
            }
        }

        float f = (float)n;
        if (n < m) {
            n = m;
        }

        if (l < n) {
            l = n;
        }

        for (String string4 : this.f_76652646.keySet()) {
            if (string4.length() > string.length() && string4.startsWith(string) && string4.indexOf(".", string.length() + 1) < 0) {
                long o = this.f_76652646.get(string4);
                double d = o * 100.0 / n;
                double e = o * 100.0 / l;
                String string5 = string4.substring(string.length());
                list.add(new C_85689233(string5, d, e));
            }
        }

        for (String string6 : this.f_76652646.keySet()) {
            this.f_76652646.put(string6, this.f_76652646.get(string6) * 999L / 1000L);
        }

        if ((float)n > f) {
            list.add(new C_85689233("unspecified", ((float)n - f) * 100.0 / n, ((float)n - f) * 100.0 / l));
        }

        Collections.sort(list);
        list.add(0, new C_85689233(string2, 100.0, n * 100.0 / l));
        return list;
    }

    @Override
    public long m_35160572() {
        return this.f_17567422;
    }

    @Override
    public int m_34478304() {
        return this.f_01271666;
    }

    @Override
    public long m_42939321() {
        return this.f_86865331;
    }

    @Override
    public int m_44448188() {
        return this.f_05638642;
    }

    @Override
    public boolean m_78896463(File file) {
        file.getParentFile().mkdirs();
        Writer writer = null;

        try {
            writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
            writer.write(this.m_83035421(this.m_63357556(), this.m_99509726()));
            return true;
        } catch (Throwable throwable) {
            f_28932394.error("Could not save profiler results to {}", file, throwable);
            return false;
        } finally {
            IOUtils.closeQuietly(writer);
        }
    }

    protected String m_83035421(long l, int i) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("---- Minecraft Profiler Results ----\n");
        stringBuilder.append("// ");
        stringBuilder.append(m_20021401());
        stringBuilder.append("\n\n");
        stringBuilder.append("Time span: ").append(l / 1000000L).append(" ms\n");
        stringBuilder.append("Tick span: ").append(i).append(" ticks\n");
        stringBuilder.append("// This is approximately ")
            .append(String.format(Locale.ROOT, "%.2f", i / ((float)l / 1.0E9F)))
            .append(" ticks per second. It should be ")
            .append(20)
            .append(" ticks per second\n\n");
        stringBuilder.append("--- BEGIN PROFILE DUMP ---\n\n");
        this.m_50257404(0, "root", stringBuilder);
        stringBuilder.append("--- END PROFILE DUMP ---\n\n");
        return stringBuilder.toString();
    }

    @Override
    public String m_74989049() {
        StringBuilder stringBuilder = new StringBuilder();
        this.m_50257404(0, "root", stringBuilder);
        return stringBuilder.toString();
    }

    private void m_50257404(int i, String string, StringBuilder stringBuilder) {
        List<C_85689233> list = this.m_83593755(string);
        if (list.size() >= 3) {
            for (int j = 1; j < list.size(); j++) {
                C_85689233 c_85689233 = list.get(j);
                stringBuilder.append(String.format("[%02d] ", i));

                for (int k = 0; k < i; k++) {
                    stringBuilder.append("|   ");
                }

                stringBuilder.append(c_85689233.f_40174212)
                    .append(" - ")
                    .append(String.format(Locale.ROOT, "%.2f", c_85689233.f_72924365))
                    .append("%/")
                    .append(String.format(Locale.ROOT, "%.2f", c_85689233.f_35958236))
                    .append("%\n");
                if (!"unspecified".equals(c_85689233.f_40174212)) {
                    try {
                        this.m_50257404(i + 1, string + "." + c_85689233.f_40174212, stringBuilder);
                    } catch (Exception exception) {
                        stringBuilder.append("[[ EXCEPTION ").append(exception).append(" ]]");
                    }
                }
            }
        }
    }

    private static String m_20021401() {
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
}

