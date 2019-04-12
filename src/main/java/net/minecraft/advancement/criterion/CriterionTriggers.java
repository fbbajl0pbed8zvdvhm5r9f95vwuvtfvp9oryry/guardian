package net.minecraft.advancement.criterion;

import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_1237358;
import net.minecraft.unmapped.C_5020978;

public class CriterionTriggers {
    private static final Map<Identifier, CriterionTrigger<?>> ALL = Maps.newHashMap();
    public static final ImpossibleTrigger IMPOSSIBLE = register(new ImpossibleTrigger());
    public static final KilledTrigger PLAYER_KILLED_ENTITY = register(new KilledTrigger(new Identifier("player_killed_entity")));
    public static final KilledTrigger ENTITY_KILLED_PLAYER = register(new KilledTrigger(new Identifier("entity_killed_player")));
    public static final EnterBlockTrigger ENTER_BLOCK = register(new EnterBlockTrigger());
    public static final InventoryChangedTrigger INVENTORY_CHANGED = register(new InventoryChangedTrigger());
    public static final RecipeUnlockedTrigger RECIPE_UNLOCKED = register(new RecipeUnlockedTrigger());
    public static final PlayerHurtEntityTrigger PLAYER_HURT_ENTITY = register(new PlayerHurtEntityTrigger());
    public static final EntityHurtPlayerTrigger ENTITY_HURT_PLAYER = register(new EntityHurtPlayerTrigger());
    public static final EnchantedItemTrigger ENCHANTED_ITEM = register(new EnchantedItemTrigger());
    public static final FilledBucketTrigger FILLED_BUCKET = register(new FilledBucketTrigger());
    public static final BrewedPotionTrigger BREWED_POTION = register(new BrewedPotionTrigger());
    public static final ConstructBeaconTrigger CONSTRUCT_BEACON = register(new ConstructBeaconTrigger());
    public static final UsedEnderEyeTrigger USED_ENDER_EYE = register(new UsedEnderEyeTrigger());
    public static final SummonedEntityTrigger SUMMONED_ENTITY = register(new SummonedEntityTrigger());
    public static final BredAnimalsTrigger BRED_ANIMALS = register(new BredAnimalsTrigger());
    public static final LocationTrigger LOCATION = register(new LocationTrigger(new Identifier("location")));
    public static final LocationTrigger SLEPT_IN_BED = register(new LocationTrigger(new Identifier("slept_in_bed")));
    public static final CuredZombieVillagerTrigger CURED_ZOMBIE_VILLAGER = register(new CuredZombieVillagerTrigger());
    public static final VillagerTradeTrigger VILLAGER_TRADE = register(new VillagerTradeTrigger());
    public static final ItemDurabilityChangedTrigger ITEM_DURABILITY_CHANGED = register(new ItemDurabilityChangedTrigger());
    public static final LevitationTrigger LEVITATION = register(new LevitationTrigger());
    public static final ChangedDimensionTrigger CHANGED_DIMENSION = register(new ChangedDimensionTrigger());
    public static final TickTrigger TICK = register(new TickTrigger());
    public static final TameAnimalTrigger TAME_ANIMAL = register(new TameAnimalTrigger());
    public static final PlacedBlockTrigger PLACED_BLOCK = register(new PlacedBlockTrigger());
    public static final ConsumeItemTrigger CONSUME_ITEM = register(new ConsumeItemTrigger());
    public static final EffectsChangedTrigger EFFECTS_CHANGED = register(new EffectsChangedTrigger());
    public static final UsedTotemTrigger USED_TOTEM = register(new UsedTotemTrigger());
    public static final NetherTravelTrigger NETHER_TRAVEL = register(new NetherTravelTrigger());
    public static final FishingRodHookedTrigger FISHING_ROD_HOOKED = register(new FishingRodHookedTrigger());
    public static final ChanneledLightningTrigger CHANNELED_LIGHTNING = register(new ChanneledLightningTrigger());
    public static final C_1237358 f_9301516 = register(new C_1237358());
    public static final C_5020978 f_6240389 = register(new C_5020978());
    public static final LocationTrigger f_8733260 = register(new LocationTrigger(new Identifier("hero_of_the_village")));
    public static final LocationTrigger f_8927211 = register(new LocationTrigger(new Identifier("voluntary_exile")));

    private static <T extends CriterionTrigger<?>> T register(T criterionTrigger) {
        if (ALL.containsKey(criterionTrigger.getId())) {
            throw new IllegalArgumentException("Duplicate criterion id " + criterionTrigger.getId());
        }

        ALL.put(criterionTrigger.getId(), criterionTrigger);
        return criterionTrigger;
    }

    @Nullable
    public static <T extends CriterionTriggerInstance> CriterionTrigger<T> get(Identifier identifier) {
        return (CriterionTrigger<T>)ALL.get(identifier);
    }

    public static Iterable<? extends CriterionTrigger<?>> getAll() {
        return ALL.values();
    }
}

