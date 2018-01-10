package net.minecraft.item;

import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;

public class FishItem extends FoodItem {
    private final boolean cooked;
    private final FishItem.Type type;

    public FishItem(FishItem.Type type, boolean bl, Item.Properties properties) {
        super(0, 0.0F, false, properties);
        this.type = type;
        this.cooked = bl;
    }

    @Override
    public int getHungerPoints(ItemStack itemStack) {
        FishItem.Type type = FishItem.Type.byItem(itemStack);
        return this.cooked && type.canBeCooked() ? type.getHungerPointsForCooked() : type.getHungerPointsForRaw();
    }

    @Override
    public float getSaturation(ItemStack itemStack) {
        return this.cooked && this.type.canBeCooked() ? this.type.getSaturationForCooked() : this.type.getSaturationForRaw();
    }

    @Override
    protected void addEatEffects(ItemStack itemStack, World world, PlayerEntity playerEntity) {
        FishItem.Type type = FishItem.Type.byItem(itemStack);
        if (type == FishItem.Type.PUFFERFISH) {
            playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 1200, 3));
            playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.HUNGER, 300, 2));
            playerEntity.addStatusEffect(new StatusEffectInstance(StatusEffects.NAUSEA, 300, 1));
        }

        super.addEatEffects(itemStack, world, playerEntity);
    }

    public enum Type {
        COD("cod", 2, 0.1F, 5, 0.6F),
        SALMON("salmon", 2, 0.1F, 6, 0.8F),
        CLOWNFISH("clownfish", 1, 0.1F),
        PUFFERFISH("pufferfish", 1, 0.1F);

        private final String key;
        private final int hungerPointsForRaw;
        private final float saturationForRaw;
        private final int hungerPointsForCooked;
        private final float saturationForCooked;
        private final boolean canBeCooked;

        Type(String string, int i, float f, int j, float g) {
            this.key = string;
            this.hungerPointsForRaw = i;
            this.saturationForRaw = f;
            this.hungerPointsForCooked = j;
            this.saturationForCooked = g;
            this.canBeCooked = j != 0;
        }

        Type(String string, int i, float f) {
            this(string, i, f, 0, 0.0F);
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

        public static FishItem.Type byItem(ItemStack itemStack) {
            Item item = itemStack.getItem();
            return item instanceof FishItem ? ((FishItem)item).type : COD;
        }
    }
}

