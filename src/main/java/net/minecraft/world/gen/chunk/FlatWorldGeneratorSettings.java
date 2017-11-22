package net.minecraft.world.gen.chunk;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;

public class FlatWorldGeneratorSettings {
    private final List<FlatWorldLayer> layers = Lists.newArrayList();
    private final Map<String, Map<String, String>> features = Maps.newHashMap();
    private int biome;

    public int getBiome() {
        return this.biome;
    }

    public void setBiome(int i) {
        this.biome = i;
    }

    public Map<String, Map<String, String>> getFeatures() {
        return this.features;
    }

    public List<FlatWorldLayer> getLayers() {
        return this.layers;
    }

    public void processLayers() {
        int i = 0;

        for (FlatWorldLayer flatWorldLayer : this.layers) {
            flatWorldLayer.setY(i);
            i += flatWorldLayer.getSize();
        }
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();

        for (int i = 0; i < this.layers.size(); i++) {
            if (i > 0) {
                stringBuilder.append(",");
            }

            stringBuilder.append(this.layers.get(i));
        }

        stringBuilder.append(";");
        stringBuilder.append(this.biome);
        stringBuilder.append(";");
        if (!this.features.isEmpty()) {
            int j = 0;

            for (Entry<String, Map<String, String>> entry : this.features.entrySet()) {
                if (j++ > 0) {
                    stringBuilder.append(",");
                }

                stringBuilder.append(entry.getKey().toLowerCase(Locale.ROOT));
                Map<String, String> map = entry.getValue();
                if (!map.isEmpty()) {
                    stringBuilder.append("(");
                    int k = 0;

                    for (Entry<String, String> entry2 : map.entrySet()) {
                        if (k++ > 0) {
                            stringBuilder.append(" ");
                        }

                        stringBuilder.append(entry2.getKey());
                        stringBuilder.append("=");
                        stringBuilder.append(entry2.getValue());
                    }

                    stringBuilder.append(")");
                }
            }
        }

        return stringBuilder.toString();
    }

    @Nullable
    private static FlatWorldLayer parseLayer(String string, int i) {
        String[] strings = string.split("\\*", 2);
        int j;
        if (strings.length == 2) {
            try {
                j = MathHelper.clamp(Integer.parseInt(strings[0]), 0, 256 - i);
            } catch (NumberFormatException numberFormatException) {
                return null;
            }
        } else {
            j = 1;
        }

        Block block = Block.byKey(strings[strings.length - 1]);
        if (block == null) {
            return null;
        }

        FlatWorldLayer flatWorldLayer = new FlatWorldLayer(j, block);
        flatWorldLayer.setY(i);
        return flatWorldLayer;
    }

    private static List<FlatWorldLayer> getLayers(String string) {
        List<FlatWorldLayer> list = Lists.newArrayList();
        String[] strings = string.split(",");
        int i = 0;

        for (String string2 : strings) {
            FlatWorldLayer flatWorldLayer = parseLayer(string2, i);
            if (flatWorldLayer == null) {
                return Collections.emptyList();
            }

            list.add(flatWorldLayer);
            i += flatWorldLayer.getSize();
        }

        return list;
    }

    public static FlatWorldGeneratorSettings of(String string) {
        Iterator<String> iterator = Splitter.on(';').split(string).iterator();
        if (!iterator.hasNext()) {
            return ofDefault();
        }

        FlatWorldGeneratorSettings flatWorldGeneratorSettings = new FlatWorldGeneratorSettings();
        List<FlatWorldLayer> list = getLayers(iterator.next());
        if (list.isEmpty()) {
            return ofDefault();
        }

        flatWorldGeneratorSettings.getLayers().addAll(list);
        flatWorldGeneratorSettings.processLayers();
        int i = Biome.getId(Biomes.PLAINS);
        if (iterator.hasNext()) {
            i = MathHelper.parseInt(iterator.next(), i);
        }

        flatWorldGeneratorSettings.setBiome(i);
        if (iterator.hasNext()) {
            String[] strings = iterator.next().toLowerCase(Locale.ROOT).split(",");

            for (String string2 : strings) {
                String[] strings2 = string2.split("\\(", 2);
                Map<String, String> map = Maps.newHashMap();
                if (!strings2[0].isEmpty()) {
                    flatWorldGeneratorSettings.getFeatures().put(strings2[0], map);
                    if (strings2.length > 1 && strings2[1].endsWith(")") && strings2[1].length() > 1) {
                        String[] strings3 = strings2[1].substring(0, strings2[1].length() - 1).split(" ");

                        for (String string3 : strings3) {
                            String[] strings4 = string3.split("=", 2);
                            if (strings4.length == 2) {
                                map.put(strings4[0], strings4[1]);
                            }
                        }
                    }
                }
            }
        } else {
            flatWorldGeneratorSettings.getFeatures().put("village", Maps.newHashMap());
        }

        return flatWorldGeneratorSettings;
    }

    public static FlatWorldGeneratorSettings ofDefault() {
        FlatWorldGeneratorSettings flatWorldGeneratorSettings = new FlatWorldGeneratorSettings();
        flatWorldGeneratorSettings.setBiome(Biome.getId(Biomes.PLAINS));
        flatWorldGeneratorSettings.getLayers().add(new FlatWorldLayer(1, Blocks.BEDROCK));
        flatWorldGeneratorSettings.getLayers().add(new FlatWorldLayer(2, Blocks.DIRT));
        flatWorldGeneratorSettings.getLayers().add(new FlatWorldLayer(1, Blocks.GRASS_BLOCK));
        flatWorldGeneratorSettings.processLayers();
        flatWorldGeneratorSettings.getFeatures().put("village", Maps.newHashMap());
        return flatWorldGeneratorSettings;
    }
}

