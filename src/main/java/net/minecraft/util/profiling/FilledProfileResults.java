package net.minecraft.util.profiling;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongMaps;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;

public class FilledProfileResults implements ProfileResults {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ProfilerPathEntry EMPTY = new ProfilerPathEntry() {
        @Override
        public long getDuration() {
            return 0L;
        }

        @Override
        public long getMaxDuration() {
            return 0L;
        }

        @Override
        public long getCount() {
            return 0L;
        }

        @Override
        public Object2LongMap<String> getCounters() {
            return Object2LongMaps.emptyMap();
        }
    };
    private static final Splitter SPLITTER = Splitter.on('\u001e');
    private static final Comparator<Entry<String, FilledProfileResults.CounterCollector>> COUNTER_ENTRY_COMPARATOR = Entry.<String, FilledProfileResults.CounterCollector>comparingByValue(
            Comparator.comparingLong(counterCollector -> counterCollector.totalValue)
        )
        .reversed();
    private final Map<String, ? extends ProfilerPathEntry> entries;
    private final long startTimeNano;
    private final int startTimeTicks;
    private final long endTimeNano;
    private final int endTimeTicks;
    private final int tickDuration;

    public FilledProfileResults(Map<String, ? extends ProfilerPathEntry> entries, long startTimeNano, int startTimeTicks, long endTimeNano, int endTimeTicks) {
        this.entries = entries;
        this.startTimeNano = startTimeNano;
        this.startTimeTicks = startTimeTicks;
        this.endTimeNano = endTimeNano;
        this.endTimeTicks = endTimeTicks;
        this.tickDuration = endTimeTicks - startTimeTicks;
    }

    private ProfilerPathEntry getEntry(String key) {
        ProfilerPathEntry profilerPathEntry = this.entries.get(key);
        return profilerPathEntry != null ? profilerPathEntry : EMPTY;
    }

    @Override
    public List<ResultField> getTimes(String sectionPath) {
        String string = sectionPath;
        ProfilerPathEntry profilerPathEntry = this.getEntry("root");
        long l = profilerPathEntry.getDuration();
        ProfilerPathEntry profilerPathEntry2 = this.getEntry(sectionPath);
        long m = profilerPathEntry2.getDuration();
        long n = profilerPathEntry2.getCount();
        List<ResultField> list = Lists.newArrayList();
        if (!sectionPath.isEmpty()) {
            sectionPath = sectionPath + "\u001e";
        }

        long o = 0L;

        for (String string2 : this.entries.keySet()) {
            if (isDirectChild(sectionPath, string2)) {
                o += this.getEntry(string2).getDuration();
            }
        }

        float f = (float)o;
        if (o < m) {
            o = m;
        }

        if (l < o) {
            l = o;
        }

        for (String string3 : this.entries.keySet()) {
            if (isDirectChild(sectionPath, string3)) {
                ProfilerPathEntry profilerPathEntry3 = this.getEntry(string3);
                long p = profilerPathEntry3.getDuration();
                double d = p * 100.0 / o;
                double e = p * 100.0 / l;
                String string4 = string3.substring(sectionPath.length());
                list.add(new ResultField(string4, d, e, profilerPathEntry3.getCount()));
            }
        }

        if ((float)o > f) {
            list.add(new ResultField("unspecified", ((float)o - f) * 100.0 / o, ((float)o - f) * 100.0 / l, n));
        }

        Collections.sort(list);
        list.add(0, new ResultField(string, 100.0, o * 100.0 / l, n));
        return list;
    }

    private static boolean isDirectChild(String string, String string2) {
        return string2.length() > string.length() && string2.startsWith(string) && string2.indexOf(30, string.length() + 1) < 0;
    }

    private Map<String, FilledProfileResults.CounterCollector> getCounterValues() {
        Map<String, FilledProfileResults.CounterCollector> map = Maps.newTreeMap();
        this.entries
            .forEach(
                (string, profilerPathEntry) -> {
                    Object2LongMap<String> object2LongMap = profilerPathEntry.getCounters();
                    if (!object2LongMap.isEmpty()) {
                        List<String> list = SPLITTER.splitToList(string);
                        object2LongMap.forEach(
                            (stringx, long_) -> map.computeIfAbsent(stringx, stringxx -> new FilledProfileResults.CounterCollector())
                                .addValue(list.iterator(), long_)
                        );
                    }
                }
            );
        return map;
    }

    @Override
    public long getStartTimeNano() {
        return this.startTimeNano;
    }

    @Override
    public int getStartTimeTicks() {
        return this.startTimeTicks;
    }

    @Override
    public long getEndTimeNano() {
        return this.endTimeNano;
    }

    @Override
    public int getEndTimeTicks() {
        return this.endTimeTicks;
    }

    @Override
    public boolean saveResults(Path path) {
        Writer writer = null;

        try {
            Files.createDirectories(path.getParent());
            writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8);
            writer.write(this.getProfilerResults(this.getNanoDuration(), this.getTickDuration()));
            return true;
        } catch (Throwable throwable) {
            LOGGER.error("Could not save profiler results to {}", path, throwable);
            return false;
        } finally {
            IOUtils.closeQuietly(writer);
        }
    }

    protected String getProfilerResults(long timeSpan, int tickSpan) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("---- Minecraft Profiler Results ----\n");
        stringBuilder.append("// ");
        stringBuilder.append(getComment());
        stringBuilder.append("\n\n");
        stringBuilder.append("Version: ").append(SharedConstants.getCurrentVersion().getId()).append('\n');
        stringBuilder.append("Time span: ").append(timeSpan / 1000000L).append(" ms\n");
        stringBuilder.append("Tick span: ").append(tickSpan).append(" ticks\n");
        stringBuilder.append("// This is approximately ")
            .append(String.format(Locale.ROOT, "%.2f", tickSpan / ((float)timeSpan / 1.0E9F)))
            .append(" ticks per second. It should be ")
            .append(20)
            .append(" ticks per second\n\n");
        stringBuilder.append("--- BEGIN PROFILE DUMP ---\n\n");
        this.appendProfilerResults(0, "root", stringBuilder);
        stringBuilder.append("--- END PROFILE DUMP ---\n\n");
        Map<String, FilledProfileResults.CounterCollector> map = this.getCounterValues();
        if (!map.isEmpty()) {
            stringBuilder.append("--- BEGIN COUNTER DUMP ---\n\n");
            this.appendCounters(map, stringBuilder, tickSpan);
            stringBuilder.append("--- END COUNTER DUMP ---\n\n");
        }

        return stringBuilder.toString();
    }

    @Override
    public String getProfilerResults() {
        StringBuilder stringBuilder = new StringBuilder();
        this.appendProfilerResults(0, "root", stringBuilder);
        return stringBuilder.toString();
    }

    private static StringBuilder indentLine(StringBuilder builder, int indents) {
        builder.append(String.format(Locale.ROOT, "[%02d] ", indents));

        for (int i = 0; i < indents; i++) {
            builder.append("|   ");
        }

        return builder;
    }

    private void appendProfilerResults(int depth, String sectionPath, StringBuilder builder) {
        List<ResultField> list = this.getTimes(sectionPath);
        Object2LongMap<String> object2LongMap = ObjectUtils.firstNonNull(this.entries.get(sectionPath), EMPTY).getCounters();
        object2LongMap.forEach(
            (string, long_) -> indentLine(builder, depth)
                .append('#')
                .append(string)
                .append(' ')
                .append(long_)
                .append('/')
                .append(long_ / this.tickDuration)
                .append('\n')
        );
        if (list.size() >= 3) {
            for (int i = 1; i < list.size(); i++) {
                ResultField resultField = list.get(i);
                indentLine(builder, depth)
                    .append(resultField.name)
                    .append('(')
                    .append(resultField.count)
                    .append('/')
                    .append(String.format(Locale.ROOT, "%.0f", (float)resultField.count / this.tickDuration))
                    .append(')')
                    .append(" - ")
                    .append(String.format(Locale.ROOT, "%.2f", resultField.percentage))
                    .append("%/")
                    .append(String.format(Locale.ROOT, "%.2f", resultField.globalPercentage))
                    .append("%\n");
                if (!"unspecified".equals(resultField.name)) {
                    try {
                        this.appendProfilerResults(depth + 1, sectionPath + "\u001e" + resultField.name, builder);
                    } catch (Exception exception) {
                        builder.append("[[ EXCEPTION ").append(exception).append(" ]]");
                    }
                }
            }
        }
    }

    private void appendCounterResults(int i, String string, FilledProfileResults.CounterCollector counterCollector, int j, StringBuilder stringBuilder) {
        indentLine(stringBuilder, i)
            .append(string)
            .append(" total:")
            .append(counterCollector.selfValue)
            .append('/')
            .append(counterCollector.totalValue)
            .append(" average: ")
            .append(counterCollector.selfValue / j)
            .append('/')
            .append(counterCollector.totalValue / j)
            .append('\n');
        counterCollector.children
            .entrySet()
            .stream()
            .sorted(COUNTER_ENTRY_COMPARATOR)
            .forEach(entry -> this.appendCounterResults(i + 1, entry.getKey(), entry.getValue(), j, stringBuilder));
    }

    private void appendCounters(Map<String, FilledProfileResults.CounterCollector> map, StringBuilder stringBuilder, int i) {
        map.forEach((string, counterCollector) -> {
            stringBuilder.append("-- Counter: ").append(string).append(" --\n");
            this.appendCounterResults(0, "root", counterCollector.children.get("root"), i, stringBuilder);
            stringBuilder.append("\n\n");
        });
    }

    private static String getComment() {
        String[] strings = new String[]{
            "I'd Rather Be Surfing",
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
            return strings[(int)(Util.getNanos() % strings.length)];
        } catch (Throwable throwable) {
            return "Witty comment unavailable :(";
        }
    }

    @Override
    public int getTickDuration() {
        return this.tickDuration;
    }

    static class CounterCollector {
        long selfValue;
        long totalValue;
        final Map<String, FilledProfileResults.CounterCollector> children = Maps.newHashMap();

        public void addValue(Iterator<String> iterator, long l) {
            this.totalValue += l;
            if (!iterator.hasNext()) {
                this.selfValue += l;
            } else {
                this.children.computeIfAbsent(iterator.next(), string -> new FilledProfileResults.CounterCollector()).addValue(iterator, l);
            }
        }
    }
}

