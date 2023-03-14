package net.minecraft.client.renderer.item;

import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.CompassItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.world.item.armortrim.TrimMaterial;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LightBlock;

@Environment(EnvType.CLIENT)
public class ItemProperties {
    private static final Map<ResourceLocation, ItemPropertyFunction> GENERIC_PROPERTIES = Maps.newHashMap();
    private static final String TAG_CUSTOM_MODEL_DATA = "CustomModelData";
    private static final ResourceLocation DAMAGED = new ResourceLocation("damaged");
    private static final ResourceLocation DAMAGE = new ResourceLocation("damage");
    private static final ClampedItemPropertyFunction PROPERTY_DAMAGED = (stack, level, entity, seed) -> stack.isDamaged() ? 1.0F : 0.0F;
    private static final ClampedItemPropertyFunction PROPERTY_DAMAGE = (stack, level, entity, seed) -> Mth.clamp(
        (float)stack.getDamageValue() / stack.getMaxDamage(), 0.0F, 1.0F
    );
    private static final Map<Item, Map<ResourceLocation, ItemPropertyFunction>> PROPERTIES = Maps.newHashMap();

    private static ClampedItemPropertyFunction registerGeneric(ResourceLocation name, ClampedItemPropertyFunction property) {
        GENERIC_PROPERTIES.put(name, property);
        return property;
    }

    private static void registerCustomModelData(ItemPropertyFunction property) {
        GENERIC_PROPERTIES.put(new ResourceLocation("custom_model_data"), property);
    }

    private static void register(Item item, ResourceLocation name, ClampedItemPropertyFunction property) {
        PROPERTIES.computeIfAbsent(item, k -> Maps.newHashMap()).put(name, property);
    }

    @Nullable
    public static ItemPropertyFunction getProperty(Item item, ResourceLocation name) {
        if (item.getMaxDamage() > 0) {
            if (DAMAGE.equals(name)) {
                return PROPERTY_DAMAGE;
            }

            if (DAMAGED.equals(name)) {
                return PROPERTY_DAMAGED;
            }
        }

        ItemPropertyFunction itemPropertyFunction = GENERIC_PROPERTIES.get(name);
        if (itemPropertyFunction != null) {
            return itemPropertyFunction;
        }

        Map<ResourceLocation, ItemPropertyFunction> map = PROPERTIES.get(item);
        return map == null ? null : map.get(name);
    }

    static {
        registerGeneric(
            new ResourceLocation("lefthanded"), (stack, level, entity, seed) -> entity != null && entity.getMainArm() != HumanoidArm.RIGHT ? 1.0F : 0.0F
        );
        registerGeneric(
            new ResourceLocation("cooldown"),
            (stack, level, entity, seed) -> entity instanceof Player ? ((Player)entity).getCooldowns().getCooldownPercent(stack.getItem(), 0.0F) : 0.0F
        );
        ClampedItemPropertyFunction clampedItemPropertyFunction = (stack, level, entity, seed) -> {
            if (!stack.is(ItemTags.TRIMMABLE_ARMOR)) {
                return Float.NEGATIVE_INFINITY;
            } else if (level == null) {
                return 0.0F;
            } else {
                return !level.enabledFeatures().contains(FeatureFlags.UPDATE_1_20)
                    ? Float.NEGATIVE_INFINITY
                    : ArmorTrim.getTrim(level.registryAccess(), stack)
                        .map(ArmorTrim::material)
                        .map(Holder::value)
                        .map(TrimMaterial::itemModelIndex)
                        .orElse(0.0F);
            }
        };
        registerGeneric(ItemModelGenerators.TRIM_TYPE_PREDICATE_ID, clampedItemPropertyFunction);
        registerCustomModelData((stack, level, entity, seed) -> stack.hasTag() ? stack.getTag().getInt("CustomModelData") : 0.0F);
        register(Items.BOW, new ResourceLocation("pull"), (stack, level, entity, seed) -> {
            if (entity == null) {
                return 0.0F;
            } else {
                return entity.getUseItem() != stack ? 0.0F : (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / 20.0F;
            }
        });
        register(
            Items.BRUSH,
            new ResourceLocation("brushing"),
            (stack, level, entity, seed) -> entity != null && entity.getUseItem() == stack ? entity.getUseItemRemainingTicks() % 10 / 10.0F : 0.0F
        );
        register(
            Items.BOW,
            new ResourceLocation("pulling"),
            (itemStack, clientLevel, livingEntity, i) -> livingEntity != null && livingEntity.isUsingItem() && livingEntity.getUseItem() == itemStack
                ? 1.0F
                : 0.0F
        );
        register(Items.BUNDLE, new ResourceLocation("filled"), (itemStack, clientLevel, livingEntity, i) -> BundleItem.getFullnessDisplay(itemStack));
        register(Items.CLOCK, new ResourceLocation("time"), new ClampedItemPropertyFunction() {
            private double rotation;
            private double rota;
            private long lastUpdateTick;

            @Override
            public float unclampedCall(ItemStack stack, @Nullable ClientLevel levelx, @Nullable LivingEntity entity, int seed) {
                Entity entity2 = entity != null ? entity : stack.getEntityRepresentation();
                if (entity2 == null) {
                    return 0.0F;
                }

                if (levelx == null && entity2.level instanceof ClientLevel levelx) {
                    ;
                }

                if (levelx == null) {
                    return 0.0F;
                }

                double d;
                if (levelx.dimensionType().natural()) {
                    d = levelx.getTimeOfDay(1.0F);
                } else {
                    d = Math.random();
                }

                d = this.wobble(levelx, d);
                return (float)d;
            }

            private double wobble(Level level, double d) {
                if (level.getGameTime() != this.lastUpdateTick) {
                    this.lastUpdateTick = level.getGameTime();
                    double e = d - this.rotation;
                    e = Mth.positiveModulo(e + 0.5, 1.0) - 0.5;
                    this.rota += e * 0.1;
                    this.rota *= 0.9;
                    this.rotation = Mth.positiveModulo(this.rotation + this.rota, 1.0);
                }

                return this.rotation;
            }
        });
        register(
            Items.COMPASS,
            new ResourceLocation("angle"),
            new CompassItemPropertyFunction(
                (clientLevel, itemStack, entity) -> CompassItem.isLodestoneCompass(itemStack)
                    ? CompassItem.getLodestonePosition(itemStack.getOrCreateTag())
                    : CompassItem.getSpawnPosition(clientLevel)
            )
        );
        register(
            Items.RECOVERY_COMPASS,
            new ResourceLocation("angle"),
            new CompassItemPropertyFunction(
                (clientLevel, itemStack, entity) -> entity instanceof Player player ? player.getLastDeathLocation().orElse(null) : null
            )
        );
        register(
            Items.CROSSBOW,
            new ResourceLocation("pull"),
            (stack, level, entity, seed) -> {
                if (entity == null) {
                    return 0.0F;
                } else {
                    return CrossbowItem.isCharged(stack)
                        ? 0.0F
                        : (float)(stack.getUseDuration() - entity.getUseItemRemainingTicks()) / CrossbowItem.getChargeDuration(stack);
                }
            }
        );
        register(
            Items.CROSSBOW,
            new ResourceLocation("pulling"),
            (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack && !CrossbowItem.isCharged(stack)
                ? 1.0F
                : 0.0F
        );
        register(Items.CROSSBOW, new ResourceLocation("charged"), (stack, level, entity, seed) -> CrossbowItem.isCharged(stack) ? 1.0F : 0.0F);
        register(
            Items.CROSSBOW,
            new ResourceLocation("firework"),
            (stack, level, entity, seed) -> CrossbowItem.isCharged(stack) && CrossbowItem.containsChargedProjectile(stack, Items.FIREWORK_ROCKET) ? 1.0F : 0.0F
        );
        register(Items.ELYTRA, new ResourceLocation("broken"), (stack, level, entity, seed) -> ElytraItem.isFlyEnabled(stack) ? 0.0F : 1.0F);
        register(Items.FISHING_ROD, new ResourceLocation("cast"), (itemStack, clientLevel, livingEntity, i) -> {
            if (livingEntity == null) {
                return 0.0F;
            }

            boolean bl = livingEntity.getMainHandItem() == itemStack;
            boolean bl2 = livingEntity.getOffhandItem() == itemStack;
            if (livingEntity.getMainHandItem().getItem() instanceof FishingRodItem) {
                bl2 = false;
            }

            return (bl || bl2) && livingEntity instanceof Player && ((Player)livingEntity).fishing != null ? 1.0F : 0.0F;
        });
        register(
            Items.SHIELD,
            new ResourceLocation("blocking"),
            (itemStack, clientLevel, livingEntity, i) -> livingEntity != null && livingEntity.isUsingItem() && livingEntity.getUseItem() == itemStack
                ? 1.0F
                : 0.0F
        );
        register(
            Items.TRIDENT,
            new ResourceLocation("throwing"),
            (itemStack, clientLevel, livingEntity, i) -> livingEntity != null && livingEntity.isUsingItem() && livingEntity.getUseItem() == itemStack
                ? 1.0F
                : 0.0F
        );
        register(Items.LIGHT, new ResourceLocation("level"), (itemStack, clientLevel, livingEntity, i) -> {
            CompoundTag compoundTag = itemStack.getTagElement("BlockStateTag");

            try {
                if (compoundTag != null) {
                    Tag tag = compoundTag.get(LightBlock.LEVEL.getName());
                    if (tag != null) {
                        return Integer.parseInt(tag.getAsString()) / 16.0F;
                    }
                }
            } catch (NumberFormatException var6) {
            }

            return 1.0F;
        });
        register(
            Items.GOAT_HORN,
            new ResourceLocation("tooting"),
            (itemStack, clientLevel, livingEntity, i) -> livingEntity != null && livingEntity.isUsingItem() && livingEntity.getUseItem() == itemStack
                ? 1.0F
                : 0.0F
        );
    }
}

