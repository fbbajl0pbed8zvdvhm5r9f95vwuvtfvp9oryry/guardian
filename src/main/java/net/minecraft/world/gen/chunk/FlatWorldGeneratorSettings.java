package net.minecraft.world.gen.chunk;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.biome.Biome;

public class FlatWorldGeneratorSettings {
    private final List layers = new ArrayList();
    private int biome = 0;

    public int getBiome() {
        return this.biome;
    }

    public void setBiome(int var1) {
        this.biome = var1;
    }

    public List getLayers() {
        return this.layers;
    }

    public void processLayers() {
        int var1 = 0;

        for (FlatWorldLayer var3 : this.layers) {
            var3.setY(var1);
            var1 += var3.getSize();
        }
    }

    @Override
    public String toString() {
        StringBuilder var1 = new StringBuilder();
        var1.append(1);
        var1.append(";");

        for (int var2 = 0; var2 < this.layers.size(); var2++) {
            if (var2 > 0) {
                var1.append(",");
            }

            var1.append(((FlatWorldLayer)this.layers.get(var2)).toString());
        }

        var1.append(";");
        var1.append(this.biome);
        return var1.toString();
    }

    private static FlatWorldLayer parseLayer(String var0, int var1) {
        String[] var2 = var0.split("x", 2);
        int var3 = 1;
        int var5 = 0;
        if (var2.length == 2) {
            try {
                var3 = Integer.parseInt(var2[0]);
                if (var1 + var3 >= 256) {
                    var3 = 256 - var1;
                }

                if (var3 < 0) {
                    var3 = 0;
                }
            } catch (Throwable var7) {
                return null;
            }
        }

        int var4;
        try {
            String var6 = var2[var2.length - 1];
            var2 = var6.split(":", 2);
            var4 = Integer.parseInt(var2[0]);
            if (var2.length > 1) {
                var5 = Integer.parseInt(var2[1]);
            }

            if (Block.BY_ID[var4] == null) {
                var4 = 0;
                var5 = 0;
            }

            if (var5 < 0 || var5 > 15) {
                var5 = 0;
            }
        } catch (Throwable var8) {
            return null;
        }

        FlatWorldLayer var10 = new FlatWorldLayer(var3, var4, var5);
        var10.setY(var1);
        return var10;
    }

    private static List getLayers(String var0) {
        if (var0 != null && var0.length() >= 1) {
            ArrayList var1 = new ArrayList();
            String[] var2 = var0.split(",");
            int var3 = 0;

            for (String var7 : var2) {
                FlatWorldLayer var8 = parseLayer(var7, var3);
                if (var8 == null) {
                    return null;
                }

                var1.add(var8);
                var3 += var8.getSize();
            }

            return var1;
        } else {
            return null;
        }
    }

    public static FlatWorldGeneratorSettings of(String var0) {
        if (var0 == null) {
            return ofDefault();
        }

        String[] var1 = var0.split(";");
        int var2 = var1.length == 1 ? 0 : MathHelper.parseInt(var1[0], 0);
        if (var2 >= 0 && var2 <= 1) {
            FlatWorldGeneratorSettings var3 = new FlatWorldGeneratorSettings();
            int var4 = var1.length == 1 ? 0 : 1;
            List var5 = getLayers(var1[var4++]);
            if (var5 != null && !var5.isEmpty()) {
                var3.getLayers().addAll(var5);
                var3.processLayers();
                int var6 = Biome.PLAINS.id;
                if (var2 > 0 && var1.length > var4) {
                    var6 = MathHelper.parseInt(var1[var4++], var6);
                }

                var3.setBiome(var6);
                return var3;
            } else {
                return ofDefault();
            }
        } else {
            return ofDefault();
        }
    }

    public static FlatWorldGeneratorSettings ofDefault() {
        FlatWorldGeneratorSettings var0 = new FlatWorldGeneratorSettings();
        var0.setBiome(Biome.PLAINS.id);
        var0.getLayers().add(new FlatWorldLayer(1, Block.BEDROCK.id));
        var0.getLayers().add(new FlatWorldLayer(2, Block.DIRT.id));
        var0.getLayers().add(new FlatWorldLayer(1, Block.GRASS.id));
        var0.processLayers();
        return var0;
    }
}

