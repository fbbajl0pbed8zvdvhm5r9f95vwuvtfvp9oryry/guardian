package net.minecraft.item;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.effect.PotionHelper;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;

public class FishItem extends FoodItem {
    private final boolean cooked;

    public FishItem(boolean bl) {
        super(0, 0.0F, false);
        this.cooked = bl;
    }

    @Override
    public int getHungerPoints(ItemStack itemStack) {
        FishItem.Type type = FishItem.Type.byItem(itemStack);
        return this.cooked && type.canBeCooked() ? type.getHungerPointsForCooked() : type.getHungerPointsForRaw();
    }

    @Override
    public float getSaturation(ItemStack itemStack) {
        FishItem.Type type = FishItem.Type.byItem(itemStack);
        return this.cooked && type.canBeCooked() ? type.getSaturationForCooked() : type.getSaturationForRaw();
    }

    @Override
    public String asPotionIngredient(ItemStack itemStack) {
        return FishItem.Type.byItem(itemStack) == FishItem.Type.PUFFERFISH ? PotionHelper.PUFFERFISH : null;
    }

    @Override
    protected void addEatEffects(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        FishItem.Type type = FishItem.Type.byItem(itemStack);
        if (type == FishItem.Type.PUFFERFISH) {
            playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffect.POISON.id, 1200, 3));
            playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffect.HUNGER.id, 300, 2));
            playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffect.NAUSEA.id, 300, 1));
        }

        super.addEatEffects(itemStack, world, playerEntity);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, List<ItemStack> list) {
        for (FishItem.Type type : FishItem.Type.values()) {
            if (!this.cooked || type.canBeCooked()) {
                list.add(new ItemStack(this, 1, type.getId()));
            }
        }
    }

    @Override
    public String getTranslationKey(ItemStack itemStack) {
        FishItem.Type type = FishItem.Type.byItem(itemStack);
        return this.getTranslationKey() + "." + type.getKey() + "." + (this.cooked && type.canBeCooked() ? "cooked" : "raw");
    }

    public enum Type {
        COD(0, "cod", 2, 0.1F, 5, 0.6F),
        SALMON(1, "salmon", 2, 0.1F, 6, 0.8F),
        CLOWNFISH(2, "clownfish", 1, 0.1F),
        PUFFERFISH(3, "pufferfish", 1, 0.1F);

        private static final Map<Integer, FishItem.Type> BY_ID = Maps.newHashMap();
        private final int id;
        private final String key;
        private final int hungerPointsForRaw;
        private final float saturationForRaw;
        private final int hungerPointsForCooked;
        private final float saturationForCooked;
        private boolean canBeCooked = false;

        Type(int i, String string, int j, float f, int k, float g) {
            this.id = i;
            this.key = string;
            this.hungerPointsForRaw = j;
            this.saturationForRaw = f;
            this.hungerPointsForCooked = k;
            this.saturationForCooked = g;
            this.canBeCooked = true;
        }

        Type(int i, String string, int j, float f) {
            this.id = i;
            this.key = string;
            this.hungerPointsForRaw = j;
            this.saturationForRaw = f;
            this.hungerPointsForCooked = 0;
            this.saturationForCooked = 0.0F;
            this.canBeCooked = false;
        }

        public int getId() {
            return this.id;
        }

        public String getKey() {
            return this.key;
        }

        public int getHungerPointsForRaw() {
            return this.hungerPointsForRaw;
        }

        public float getSaturationForRaw() {
            return this.saturationForRaw;
        }

        public int getHungerPointsForCooked() {
            return this.hungerPointsForCooked;
        }

        public float getSaturationForCooked() {
            return this.saturationForCooked;
        }

        public boolean canBeCooked() {
            return this.canBeCooked;
        }

        public static FishItem.Type byId(int i) {
            FishItem.Type type = BY_ID.get(i);
            return type == null ? COD : type;
        }

        public static FishItem.Type byItem(ItemStack itemStack) {
            return itemStack.getItem() instanceof FishItem ? byId(itemStack.getMetadata()) : COD;
        }

        static {
            for (FishItem.Type type : values()) {
                BY_ID.put(type.getId(), type);
            }
        }
    }
}

