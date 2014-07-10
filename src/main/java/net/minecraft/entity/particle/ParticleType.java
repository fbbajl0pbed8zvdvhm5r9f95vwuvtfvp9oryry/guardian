package net.minecraft.entity.particle;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Map;

public enum ParticleType {
    EXPLOSION_NORMAL("explode", 0, true),
    EXPLOSION_LARGE("largeexplode", 1, true),
    EXPLOSION_HUGE("hugeexplosion", 2, true),
    FIREWORKS_SPARK("fireworksSpark", 3, false),
    WATER_BUBBLE("bubble", 4, false),
    WATER_SPLASH("splash", 5, false),
    WATER_WAKE("wake", 6, false),
    SUSPENDED("suspended", 7, false),
    SUSPENDED_DEPTH("depthsuspend", 8, false),
    CRIT("crit", 9, false),
    CRIT_MAGIC("magicCrit", 10, false),
    SMOKE_NORMAL("smoke", 11, false),
    SMOKE_LARGE("largesmoke", 12, false),
    SPELL("spell", 13, false),
    SPELL_INSTANT("instantSpell", 14, false),
    SPELL_MOB("mobSpell", 15, false),
    SPELL_MOB_AMBIENT("mobSpellAmbient", 16, false),
    SPELL_WITCH("witchMagic", 17, false),
    DRIP_WATER("dripWater", 18, false),
    DRIP_LAVA("dripLava", 19, false),
    VILLAGER_ANGRY("angryVillager", 20, false),
    VILLAGER_HAPPY("happyVillager", 21, false),
    TOWN_AURA("townaura", 22, false),
    NOTE("note", 23, false),
    PORTAL("portal", 24, false),
    ENCHANTMENT_TABLE("enchantmenttable", 25, false),
    FLAME("flame", 26, false),
    LAVA("lava", 27, false),
    FOOTSTEP("footstep", 28, false),
    CLOUD("cloud", 29, false),
    REDSTONE("reddust", 30, false),
    SNOWBALL("snowballpoof", 31, false),
    SNOW_SHOVEL("snowshovel", 32, false),
    SLIME("slime", 33, false),
    HEART("heart", 34, false),
    BARRIER("barrier", 35, false),
    ITEM_CRACK("iconcrack_", 36, false, 1),
    BLOCK_CRACK("blockcrack_", 37, false, 1),
    BLOCK_DUST("blockdust_", 38, false, 1),
    WATER_DROP("droplet", 39, false),
    ITEM_TAKE("take", 40, false),
    MOB_APPEARANCE("mobappearance", 41, true);

    private final String key;
    private final int id;
    private final boolean ignoreDistance;
    private final int parameterCount;
    private static final Map BY_ID = Maps.newHashMap();
    private static final String[] BASIC_TYPES;

    ParticleType(String var3, int var4, boolean var5, int var6) {
        this.key = var3;
        this.id = var4;
        this.ignoreDistance = var5;
        this.parameterCount = var6;
    }

    ParticleType(String var3, int var4, boolean var5) {
        this(var3, var4, var5, 0);
    }

    public static String[] getBasicTypes() {
        return BASIC_TYPES;
    }

    public String getKey() {
        return this.key;
    }

    public int getId() {
        return this.id;
    }

    public int getParameterCount() {
        return this.parameterCount;
    }

    public boolean ignoreDistance() {
        return this.ignoreDistance;
    }

    public boolean hasParameters() {
        return this.parameterCount > 0;
    }

    public static ParticleType byId(int var0) {
        return (ParticleType)BY_ID.get(var0);
    }

    static {
        ArrayList var0 = Lists.newArrayList();

        for (ParticleType var4 : values()) {
            BY_ID.put(var4.getId(), var4);
            if (!var4.getKey().endsWith("_")) {
                var0.add(var4.getKey());
            }
        }

        BASIC_TYPES = var0.toArray(new String[var0.size()]);
    }
}

