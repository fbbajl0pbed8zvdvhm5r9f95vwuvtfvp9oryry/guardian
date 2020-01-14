package net.minecraft.util.profiler;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongMaps;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.SharedConstants;
import net.minecraft.class_3692$class_4747;
import net.minecraft.class_4748;
import net.minecraft.util.Util;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ProfileResultImpl implements ProfileResult {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final class_4748 field_21823 = new class_4748() {
        @Override
        public long method_24272() {
            return 0L;
        }

        @Override
        public long method_24273() {
            return 0L;
        }

        @Override
        public Object2LongMap<String> method_24274() {
            return Object2LongMaps.emptyMap();
        }
    };
    private static final Splitter field_21824 = Splitter.on('\u001e');
    private static final Comparator<Entry<String, class_3692$class_4747>> field_21825 = Entry.<String, class_3692$class_4747>comparingByValue(
            Comparator.comparingLong(lvt0 -> class_3692$class_4747.method_24265(lvt0))
        )
        .reversed();
    private final Map<String, ? extends class_4748> field_21826;
    private final long startTime;
    private final int startTick;
    private final long endTime;
    private final int endTick;
    private final int field_19383;

    public ProfileResultImpl(Map<String, ? extends class_4748> timings, long l, int i, long m, int j) {
        this.field_21826 = timings;
        this.startTime = l;
        this.startTick = i;
        this.endTime = m;
        this.endTick = j;
        this.field_19383 = j - i;
    }

    private class_4748 method_24262(String string) {
        class_4748 lvt2 = this.field_21826.get(string);
        return lvt2 != null ? lvt2 : field_21823;
    }

    @Override
    public List<ProfilerTiming> getTimings(String parentTiming) {
        String string = parentTiming;
        class_4748 lvt3 = this.method_24262("root");
        long l = lvt3.method_24272();
        class_4748 lvt6 = this.method_24262(parentTiming);
        long m = lvt6.method_24272();
        long n = lvt6.method_24273();
        List<ProfilerTiming> list = Lists.newArrayList();
        if (!parentTiming.isEmpty()) {
            parentTiming = parentTiming + '\u001e';
        }

        long o = 0L;

        for (String string2 : this.field_21826.keySet()) {
            if (method_24255(parentTiming, string2)) {
                o += this.method_24262(string2).method_24272();
            }
        }

        float f = (float)o;
        if (o < m) {
            o = m;
        }

        if (l < o) {
            l = o;
        }

        for (String string3 : this.field_21826.keySet()) {
            if (method_24255(parentTiming, string3)) {
                class_4748 lvt17 = this.method_24262(string3);
                long p = lvt17.method_24272();
                double d = p * 100.0 / o;
                double e = p * 100.0 / l;
                String string4 = string3.substring(parentTiming.length());
                list.add(new ProfilerTiming(string4, d, e, lvt17.method_24273()));
            }
        }

        if ((float)o > f) {
            list.add(new ProfilerTiming("unspecified", ((float)o - f) * 100.0 / o, ((float)o - f) * 100.0 / l, n));
        }

        Collections.sort(list);
        list.add(0, new ProfilerTiming(string, 100.0, o * 100.0 / l, n));
        return list;
    }

    private static boolean method_24255(String string, String string2) {
        return string2.length() > string.length() && string2.startsWith(string) && string2.indexOf(30, string.length() + 1) < 0;
    }

    private Map<String, class_3692$class_4747> method_24264() {
        Map<String, class_3692$class_4747> map = Maps.newTreeMap();
        this.field_21826
            .forEach(
                (string, lvt2) -> {
                    Object2LongMap<String> object2LongMap = lvt2.method_24274();
                    if (!object2LongMap.isEmpty()) {
                        List<String> list = field_21824.splitToList(string);
                        object2LongMap.forEach(
                            (stringx, long_) -> map.computeIfAbsent(stringx, stringxx -> new class_3692$class_4747()).method_24267(list.iterator(), long_)
                        );
                    }
                }
            );
        return map;
    }

    @Override
    public long getStartTime() {
        return this.startTime;
    }

    @Override
    public int getStartTick() {
        return this.startTick;
    }

    @Override
    public long getEndTime() {
        return this.endTime;
    }

    @Override
    public int getEndTick() {
        return this.endTick;
    }

    @Override
    public boolean saveToFile(File file) {
        file.getParentFile().mkdirs();
        Writer writer = null;

        try {
            writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
            writer.write(this.asString(this.getTimeSpan(), this.getTickSpan()));
            return true;
        } catch (Throwable throwable) {
            LOGGER.error("Could not save profiler results to {}", file, throwable);
            return false;
        } finally {
            IOUtils.closeQuietly(writer);
        }
    }

    protected String asString(long timeSpan, int tickSpan) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("---- Minecraft Profiler Results ----\n");
        stringBuilder.append("// ");
        stringBuilder.append(generateWittyComment());
        stringBuilder.append("\n\n");
        stringBuilder.append("Version: ").append(SharedConstants.getGameVersion().getId()).append('\n');
        stringBuilder.append("Time span: ").append(timeSpan / 1000000L).append(" ms\n");
        stringBuilder.append("Tick span: ").append(tickSpan).append(" ticks\n");
        stringBuilder.append("// This is approximately ")
            .append(String.format(Locale.ROOT, "%.2f", tickSpan / ((float)timeSpan / 1.0E9F)))
            .append(" ticks per second. It should be ")
            .append(20)
            .append(" ticks per second\n\n");
        stringBuilder.append("--- BEGIN PROFILE DUMP ---\n\n");
        this.appendTiming(0, "root", stringBuilder);
        stringBuilder.append("--- END PROFILE DUMP ---\n\n");
        Map<String, class_3692$class_4747> map = this.method_24264();
        if (!map.isEmpty()) {
            stringBuilder.append("--- BEGIN COUNTER DUMP ---\n\n");
            this.method_24260(map, stringBuilder, tickSpan);
            stringBuilder.append("--- END COUNTER DUMP ---\n\n");
        }

        return stringBuilder.toString();
    }

    private static StringBuilder method_24256(StringBuilder stringBuilder, int i) {
        stringBuilder.append(String.format("[%02d] ", i));

        for (int j = 0; j < i; j++) {
            stringBuilder.append("|   ");
        }

        return stringBuilder;
    }

    private void appendTiming(int level, String name, StringBuilder sb) {
        List<ProfilerTiming> list = this.getTimings(name);
        Object2LongMap<String> object2LongMap = this.field_21826.get(name).method_24274();
        object2LongMap.forEach(
            (string, long_) -> method_24256(sb, level)
                .append('#')
                .append(string)
                .append(' ')
                .append(long_)
                .append('/')
                .append(long_ / this.field_19383)
                .append('\n')
        );
        if (list.size() >= 3) {
            for (int i = 1; i < list.size(); i++) {
                ProfilerTiming profilerTiming = list.get(i);
                method_24256(sb, level)
                    .append(profilerTiming.name)
                    .append('(')
                    .append(profilerTiming.field_19384)
                    .append('/')
                    .append(String.format(Locale.ROOT, "%.0f", (float)profilerTiming.field_19384 / this.field_19383))
                    .append(')')
                    .append(" - ")
                    .append(String.format(Locale.ROOT, "%.2f", profilerTiming.parentSectionUsagePercentage))
                    .append("%/")
                    .append(String.format(Locale.ROOT, "%.2f", profilerTiming.totalUsagePercentage))
                    .append("%\n");
                if (!"unspecified".equals(profilerTiming.name)) {
                    try {
                        this.appendTiming(level + 1, name + '\u001e' + profilerTiming.name, sb);
                    } catch (Exception exception) {
                        sb.append("[[ EXCEPTION ").append(exception).append(" ]]");
                    }
                }
            }
        }
    }

    private void method_24253(int i, String string, class_3692$class_4747 lvt3, int j, StringBuilder stringBuilder) {
        method_24256(stringBuilder, i)
            .append(string)
            .append(" total:")
            .append(class_3692$class_4747.method_24268(lvt3))
            .append('/')
            .append(class_3692$class_4747.method_24265(lvt3))
            .append(" average: ")
            .append(class_3692$class_4747.method_24268(lvt3) / j)
            .append('/')
            .append(class_3692$class_4747.method_24265(lvt3) / j)
            .append('\n');
        class_3692$class_4747.method_24269(lvt3)
            .entrySet()
            .stream()
            .sorted(field_21825)
            .forEach(entry -> this.method_24253(i + 1, entry.getKey(), entry.getValue(), j, stringBuilder));
    }

    private void method_24260(Map<String, class_3692$class_4747> map, StringBuilder stringBuilder, int i) {
        map.forEach((string, lvt4) -> {
            stringBuilder.append("-- Counter: ").append(string).append(" --\n");
            this.method_24253(0, "root", (class_3692$class_4747)class_3692$class_4747.method_24269(lvt4).get("root"), i, stringBuilder);
            stringBuilder.append("\n\n");
        });
    }

    private static String generateWittyComment() {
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
            return strings[(int)(Util.getMeasuringTimeNano() % strings.length)];
        } catch (Throwable throwable) {
            return "Witty comment unavailable :(";
        }
    }

    @Override
    public int getTickSpan() {
        return this.field_19383;
    }
}

