package net.minecraft.server;

import java.io.PrintStream;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.selector.options.EntitySelectorOptions;
import net.minecraft.commands.synchronization.ArgumentTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.locale.Language;
import net.minecraft.tags.StaticTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Bootstrap {
    public static final PrintStream STDOUT;
    private static volatile boolean isBootstrapped;
    private static final Logger LOGGER;

    public static void bootStrap() {
        if (!isBootstrapped) {
            isBootstrapped = true;
            if (Registry.REGISTRY.keySet().isEmpty()) {
                throw new IllegalStateException("Unable to load registries");
            } else {
                FireBlock.bootStrap();
                ComposterBlock.bootStrap();
                if (EntityType.getKey(EntityType.PLAYER) == null) {
                    throw new IllegalStateException("Failed loading EntityTypes");
                } else {
                    PotionBrewing.bootStrap();
                    EntitySelectorOptions.bootStrap();
                    DispenseItemBehavior.bootStrap();
                    CauldronInteraction.bootStrap();
                    ArgumentTypes.bootStrap();
                    StaticTags.bootStrap();
                    wrapStreams();
                }
            }
        }
    }

    private static <T> void checkTranslations(Iterable<T> iterable, Function<T, String> function, Set<String> set) {
        Language language = Language.getInstance();
        iterable.forEach((object) -> {
            String string = (String)function.apply(object);
            if (!language.has(string)) {
                set.add(string);
            }

        });
    }

    private static void checkGameruleTranslations(final Set<String> set) {
        final Language language = Language.getInstance();
        GameRules.visitGameRuleTypes(new GameRules.GameRuleTypeVisitor() {
            public <T extends GameRules.Value<T>> void visit(GameRules.Key<T> key, GameRules.Type<T> type) {
                if (!language.has(key.getDescriptionId())) {
                    set.add(key.getId());
                }

            }
        });
    }

    public static Set<String> getMissingTranslations() {
        Set<String> set = new TreeSet();
        checkTranslations(Registry.ATTRIBUTE, Attribute::getDescriptionId, set);
        checkTranslations(Registry.ENTITY_TYPE, EntityType::getDescriptionId, set);
        checkTranslations(Registry.MOB_EFFECT, MobEffect::getDescriptionId, set);
        checkTranslations(Registry.ITEM, Item::getDescriptionId, set);
        checkTranslations(Registry.ENCHANTMENT, Enchantment::getDescriptionId, set);
        checkTranslations(Registry.BLOCK, Block::getDescriptionId, set);
        checkTranslations(Registry.CUSTOM_STAT, (resourceLocation) -> {
            String var10000 = resourceLocation.toString();
            return "stat." + var10000.replace(':', '.');
        }, set);
        checkGameruleTranslations(set);
        return set;
    }

    public static void checkBootstrapCalled(Supplier<String> supplier) {
        if (!isBootstrapped) {
            throw createBootstrapException(supplier);
        }
    }

    private static RuntimeException createBootstrapException(Supplier<String> supplier) {
        try {
            String string = (String)supplier.get();
            return new IllegalArgumentException("Not bootstrapped (called from " + string + ")");
        } catch (Exception var3) {
            RuntimeException runtimeException = new IllegalArgumentException("Not bootstrapped (failed to resolve location)");
            runtimeException.addSuppressed(var3);
            return runtimeException;
        }
    }

    public static void validate() {
        checkBootstrapCalled(() -> {
            return "validate";
        });
        if (SharedConstants.IS_RUNNING_IN_IDE) {
            getMissingTranslations().forEach((string) -> {
                LOGGER.error((String)"Missing translations: {}", (Object)string);
            });
            Commands.validate();
            validateThatAllBiomeFeaturesHaveBiomeFilter();
        }

        DefaultAttributes.validate();
    }

    private static void validateThatAllBiomeFeaturesHaveBiomeFilter() {
        BuiltinRegistries.BIOME.stream().forEach((biome) -> {
            List<List<Supplier<PlacedFeature>>> list = biome.getGenerationSettings().features();
            list.stream().flatMap(Collection::stream).forEach((supplier) -> {
                if (!((PlacedFeature)supplier.get()).getPlacement().contains(BiomeFilter.biome())) {
                    Registry var10000 = BuiltinRegistries.PLACED_FEATURE;
                    Util.logAndPauseIfInIde("Placed feature " + var10000.getResourceKey((PlacedFeature)supplier.get()) + " is missing BiomeFilter.biome()");
                }

            });
        });
    }

    private static void wrapStreams() {
        if (LOGGER.isDebugEnabled()) {
            System.setErr(new DebugLoggedPrintStream("STDERR", System.err));
            System.setOut(new DebugLoggedPrintStream("STDOUT", STDOUT));
        } else {
            System.setErr(new LoggedPrintStream("STDERR", System.err));
            System.setOut(new LoggedPrintStream("STDOUT", STDOUT));
        }

    }

    public static void realStdoutPrintln(String string) {
        STDOUT.println(string);
    }

    static {
        STDOUT = System.out;
        LOGGER = LogManager.getLogger();
    }
}

