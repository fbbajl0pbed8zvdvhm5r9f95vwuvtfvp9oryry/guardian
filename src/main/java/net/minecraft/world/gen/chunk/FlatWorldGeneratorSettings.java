package net.minecraft.world.gen.chunk;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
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
        stringBuilder.append(3);
        stringBuilder.append(";");

        for (int i = 0; i < this.layers.size(); i++) {
            if (i > 0) {
                stringBuilder.append(",");
            }

            stringBuilder.append(this.layers.get(i));
        }

        stringBuilder.append(";");
        stringBuilder.append(this.biome);
        if (this.features.isEmpty()) {
            stringBuilder.append(";");
        } else {
            stringBuilder.append(";");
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

    private static FlatWorldLayer parseLayer(int i, String string, int j) {
        String[] strings = i >= 3 ? string.split("\\*", 2) : string.split("x", 2);
        int k = 1;
        int l = 0;
        if (strings.length == 2) {
            try {
                k = Integer.parseInt(strings[0]);
                if (j + k >= 256) {
                    k = 256 - j;
                }

                if (k < 0) {
                    k = 0;
                }
            } catch (Throwable throwable) {
                return null;
            }
        }

        Block block;
        try {
            String string2 = strings[strings.length - 1];
            if (i < 3) {
                strings = string2.split(":", 2);
                if (strings.length > 1) {
                    l = Integer.parseInt(strings[1]);
                }

                block = Block.byId(Integer.parseInt(strings[0]));
            } else {
                strings = string2.split(":", 3);
                block = strings.length > 1 ? Block.byKey(strings[0] + ":" + strings[1]) : null;
                if (block != null) {
                    l = strings.length > 2 ? Integer.parseInt(strings[2]) : 0;
                } else {
                    block = Block.byKey(strings[0]);
                    if (block != null) {
                        l = strings.length > 1 ? Integer.parseInt(strings[1]) : 0;
                    }
                }

                if (block == null) {
                    return null;
                }
            }

            if (block == Blocks.AIR) {
                l = 0;
            }

            if (l < 0 || l > 15) {
                l = 0;
            }
        } catch (Throwable throwable2) {
            return null;
        }

        FlatWorldLayer flatWorldLayer = new FlatWorldLayer(i, k, block, l);
        flatWorldLayer.setY(j);
        return flatWorldLayer;
    }

    private static List<FlatWorldLayer> getLayers(int i, String string) {
        if (string != null && string.length() >= 1) {
            List<FlatWorldLayer> list = Lists.newArrayList();
            String[] strings = string.split(",");
            int j = 0;

            for (String string2 : strings) {
                FlatWorldLayer flatWorldLayer = parseLayer(i, string2, j);
                if (flatWorldLayer == null) {
                    return null;
                }

                list.add(flatWorldLayer);
                j += flatWorldLayer.getSize();
            }

            return list;
        } else {
            return null;
        }
    }

    public static FlatWorldGeneratorSettings of(String string) {
        if (string == null) {
            return ofDefault();
        }

        String[] strings = string.split(";", -1);
        int i = strings.length == 1 ? 0 : MathHelper.parseInt(strings[0], 0);
        if (i >= 0 && i <= 3) {
            FlatWorldGeneratorSettings flatWorldGeneratorSettings = new FlatWorldGeneratorSettings();
            int j = strings.length == 1 ? 0 : 1;
            List<FlatWorldLayer> list = getLayers(i, strings[j++]);
            if (list != null && !list.isEmpty()) {
                flatWorldGeneratorSettings.getLayers().addAll(list);
                flatWorldGeneratorSettings.processLayers();
                int k = Biome.getId(Biomes.PLAINS);
                if (i > 0 && strings.length > j) {
                    k = MathHelper.parseInt(strings[j++], k);
                }

                flatWorldGeneratorSettings.setBiome(k);
                if (i > 0 && strings.length > j) {
                    String[] strings2 = strings[j++].toLowerCase(Locale.ROOT).split(",");

                    for (String string2 : strings2) {
                        String[] strings3 = string2.split("\\(", 2);
                        Map<String, String> map = Maps.newHashMap();
                        if (!strings3[0].isEmpty()) {
                            flatWorldGeneratorSettings.getFeatures().put(strings3[0], map);
                            if (strings3.length > 1 && strings3[1].endsWith(")") && strings3[1].length() > 1) {
                                String[] strings4 = strings3[1].substring(0, strings3[1].length() - 1).split(" ");

                                for (String string3 : strings4) {
                                    String[] strings5 = string3.split("=", 2);
                                    if (strings5.length == 2) {
                                        map.put(strings5[0], strings5[1]);
                                    }
                                }
                            }
                        }
                    }
                } else {
                    flatWorldGeneratorSettings.getFeatures().put("village", Maps.newHashMap());
                }

                return flatWorldGeneratorSettings;
            } else {
                return ofDefault();
            }
        } else {
            return ofDefault();
        }
    }

    public static FlatWorldGeneratorSettings ofDefault() {
        FlatWorldGeneratorSettings flatWorldGeneratorSettings = new FlatWorldGeneratorSettings();
        flatWorldGeneratorSettings.setBiome(Biome.getId(Biomes.PLAINS));
        flatWorldGeneratorSettings.getLayers().add(new FlatWorldLayer(1, Blocks.BEDROCK));
        flatWorldGeneratorSettings.getLayers().add(new FlatWorldLayer(2, Blocks.DIRT));
        flatWorldGeneratorSettings.getLayers().add(new FlatWorldLayer(1, Blocks.GRASS));
        flatWorldGeneratorSettings.processLayers();
        flatWorldGeneratorSettings.getFeatures().put("village", Maps.newHashMap());
        return flatWorldGeneratorSettings;
    }
}

