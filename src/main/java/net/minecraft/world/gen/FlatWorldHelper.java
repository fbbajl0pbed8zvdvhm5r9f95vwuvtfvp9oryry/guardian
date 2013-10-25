package net.minecraft.world.gen;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.layer.FlatWorldLayer;

public class FlatWorldHelper {
    private final List layers = new ArrayList();
    private final Map structures = new HashMap();
    private int biomeId;

    public int getBiomeId() {
        return this.biomeId;
    }

    public void setBiomeId(int var1) {
        this.biomeId = var1;
    }

    public Map getStructures() {
        return this.structures;
    }

    public List getLayers() {
        return this.layers;
    }

    public void updateLayerLevel() {
        int var1 = 0;

        for (FlatWorldLayer var3 : this.layers) {
            var3.setLayerLevel(var1);
            var1 += var3.getThickness();
        }
    }

    @Override
    public String toString() {
        StringBuilder var1 = new StringBuilder();
        var1.append(2);
        var1.append(";");

        for (int var2 = 0; var2 < this.layers.size(); var2++) {
            if (var2 > 0) {
                var1.append(",");
            }

            var1.append(((FlatWorldLayer)this.layers.get(var2)).toString());
        }

        var1.append(";");
        var1.append(this.biomeId);
        if (!this.structures.isEmpty()) {
            var1.append(";");
            int var9 = 0;

            for (Entry var4 : this.structures.entrySet()) {
                if (var9++ > 0) {
                    var1.append(",");
                }

                var1.append(((String)var4.getKey()).toLowerCase());
                Map var5 = (Map)var4.getValue();
                if (!var5.isEmpty()) {
                    var1.append("(");
                    int var6 = 0;

                    for (Entry var8 : var5.entrySet()) {
                        if (var6++ > 0) {
                            var1.append(" ");
                        }

                        var1.append((String)var8.getKey());
                        var1.append("=");
                        var1.append((String)var8.getValue());
                    }

                    var1.append(")");
                }
            }
        } else {
            var1.append(";");
        }

        return var1.toString();
    }

    private static FlatWorldLayer method_4102(String var0, int var1) {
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

            if (Block.getById(var4) == Blocks.AIR) {
                var4 = 0;
                var5 = 0;
            }

            if (var5 < 0 || var5 > 15) {
                var5 = 0;
            }
        } catch (Throwable var8) {
            return null;
        }

        FlatWorldLayer var10 = new FlatWorldLayer(var3, Block.getById(var4), var5);
        var10.setLayerLevel(var1);
        return var10;
    }

    private static List method_4104(String var0) {
        if (var0 != null && var0.length() >= 1) {
            ArrayList var1 = new ArrayList();
            String[] var2 = var0.split(",");
            int var3 = 0;

            for (String var7 : var2) {
                FlatWorldLayer var8 = method_4102(var7, var3);
                if (var8 == null) {
                    return null;
                }

                var1.add(var8);
                var3 += var8.getThickness();
            }

            return var1;
        } else {
            return null;
        }
    }

    public static FlatWorldHelper getHelper(String var0) {
        if (var0 == null) {
            return createDefault();
        }

        String[] var1 = var0.split(";", -1);
        int var2 = var1.length == 1 ? 0 : MathHelper.parseInt(var1[0], 0);
        if (var2 >= 0 && var2 <= 2) {
            FlatWorldHelper var3 = new FlatWorldHelper();
            int var4 = var1.length == 1 ? 0 : 1;
            List var5 = method_4104(var1[var4++]);
            if (var5 != null && !var5.isEmpty()) {
                var3.getLayers().addAll(var5);
                var3.updateLayerLevel();
                int var6 = Biome.PLAINS.id;
                if (var2 > 0 && var1.length > var4) {
                    var6 = MathHelper.parseInt(var1[var4++], var6);
                }

                var3.setBiomeId(var6);
                if (var2 > 0 && var1.length > var4) {
                    String[] var7 = var1[var4++].toLowerCase().split(",");

                    for (String var11 : var7) {
                        String[] var12 = var11.split("\\(", 2);
                        HashMap var13 = new HashMap();
                        if (var12[0].length() > 0) {
                            var3.getStructures().put(var12[0], var13);
                            if (var12.length > 1 && var12[1].endsWith(")") && var12[1].length() > 1) {
                                String[] var14 = var12[1].substring(0, var12[1].length() - 1).split(" ");

                                for (int var15 = 0; var15 < var14.length; var15++) {
                                    String[] var16 = var14[var15].split("=", 2);
                                    if (var16.length == 2) {
                                        var13.put(var16[0], var16[1]);
                                    }
                                }
                            }
                        }
                    }
                } else {
                    var3.getStructures().put("village", new HashMap());
                }

                return var3;
            } else {
                return createDefault();
            }
        } else {
            return createDefault();
        }
    }

    public static FlatWorldHelper createDefault() {
        FlatWorldHelper var0 = new FlatWorldHelper();
        var0.setBiomeId(Biome.PLAINS.id);
        var0.getLayers().add(new FlatWorldLayer(1, Blocks.BEDROCK));
        var0.getLayers().add(new FlatWorldLayer(2, Blocks.DIRT));
        var0.getLayers().add(new FlatWorldLayer(1, Blocks.GRASS));
        var0.updateLayerLevel();
        var0.getStructures().put("village", new HashMap());
        return var0;
    }
}

