package net.minecraft;

import java.io.PrintStream;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.ComposterBlock;
import net.minecraft.block.FireBlock;
import net.minecraft.block.dispenser.DispenseBehavior;
import net.minecraft.command.argument.EntitySelectorOptions;
import net.minecraft.command.serdes.ArgumentSerializers;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.item.Item;
import net.minecraft.locale.Language;
import net.minecraft.potion.BrewingRecipes;
import net.minecraft.util.DebugPrintStreamLogger;
import net.minecraft.util.PrintStreamLogger;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Bootstrap {
    public static final PrintStream SYSOUT = System.out;
    private static boolean initialized;
    private static final Logger LOGGER = LogManager.getLogger();

    public static void init() {
        if (!initialized) {
            initialized = true;
            if (Registry.REGISTRY.m_59869255()) {
                throw new IllegalStateException("Unable to load registries");
            }

            FireBlock.init();
            ComposterBlock.init();
            if (EntityType.getKey(EntityType.PLAYER) == null) {
                throw new IllegalStateException("Failed loading EntityTypes");
            }

            BrewingRecipes.init();
            EntitySelectorOptions.init();
            DispenseBehavior.m_48645463();
            ArgumentSerializers.init();
            wrapPrintStreams();
        }
    }

    private static <T> void validate(Registry<T> registry, Function<T, String> function, Set<String> set) {
        Language language = Language.getInstance();
        registry.iterator().forEachRemaining(object -> {
            String string = function.apply((T)object);
            if (!language.contains(string)) {
                set.add(string);
            }
        });
    }

    public static Set<String> m_47895462() {
        Set<String> set = new TreeSet<>();
        validate(Registry.ENTITY_TYPE, EntityType::getTranslationKey, set);
        validate(Registry.STATUS_EFFECT, StatusEffect::getTranslationKey, set);
        validate(Registry.ITEM, Item::getTranslationKey, set);
        validate(Registry.ENCHANTMENT, Enchantment::getTranslationKey, set);
        validate(Registry.BIOME, Biome::getTranslationKey, set);
        validate(Registry.BLOCK, Block::getTranslationKey, set);
        validate(Registry.CUSTOM_STAT, identifier -> "stat." + identifier.toString().replace(':', '.'), set);
        return set;
    }

    public static void m_55361936() {
        if (!initialized) {
            throw new IllegalArgumentException("Not bootstrapped");
        }

        if (!SharedConstants.isDevelopment) {
            m_47895462().forEach(string -> LOGGER.error("Missing translations: " + string));
        }
    }

    private static void wrapPrintStreams() {
        if (LOGGER.isDebugEnabled()) {
            System.setErr(new DebugPrintStreamLogger("STDERR", System.err));
            System.setOut(new DebugPrintStreamLogger("STDOUT", SYSOUT));
        } else {
            System.setErr(new PrintStreamLogger("STDERR", System.err));
            System.setOut(new PrintStreamLogger("STDOUT", SYSOUT));
        }
    }

    @Environment(EnvType.CLIENT)
    public static void sysout(String string) {
        SYSOUT.println(string);
    }
}

