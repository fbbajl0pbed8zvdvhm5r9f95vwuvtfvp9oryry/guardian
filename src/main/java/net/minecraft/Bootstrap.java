package net.minecraft;

import java.io.PrintStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.FireBlock;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.PrintStreamLogger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Bootstrap {
    private static final PrintStream SYSOUT = System.out;
    private static boolean initialized = false;
    private static final Logger LOGGER = LogManager.getLogger();

    public static boolean isInitialized() {
        return initialized;
    }

    static void registerDispenseBehaviors() {
        DispenserBlock.BEHAVIORS.put(Items.ARROW, new Bootstrap__10164769());
        DispenserBlock.BEHAVIORS.put(Items.EGG, new Bootstrap__14030265());
        DispenserBlock.BEHAVIORS.put(Items.SNOWBALL, new Bootstrap__91057592());
        DispenserBlock.BEHAVIORS.put(Items.EXPERIENCE_BOTTLE, new Bootstrap__29490797());
        DispenserBlock.BEHAVIORS.put(Items.POTION, new Bootstrap__45686073());
        DispenserBlock.BEHAVIORS.put(Items.SPAWN_EGG, new Bootstrap__61132505());
        DispenserBlock.BEHAVIORS.put(Items.FIREWORKS, new Bootstrap__26924956());
        DispenserBlock.BEHAVIORS.put(Items.FIRE_CHARGE, new Bootstrap__45763565());
        DispenserBlock.BEHAVIORS.put(Items.BOAT, new Bootstrap__44668523());
        Bootstrap__49887269 var0 = new Bootstrap__49887269();
        DispenserBlock.BEHAVIORS.put(Items.LAVA_BUCKET, var0);
        DispenserBlock.BEHAVIORS.put(Items.WATER_BUCKET, var0);
        DispenserBlock.BEHAVIORS.put(Items.BUCKET, new Bootstrap__73665004());
        DispenserBlock.BEHAVIORS.put(Items.FLINT_AND_STEEL, new Bootstrap__46052348());
        DispenserBlock.BEHAVIORS.put(Items.DYE, new Bootstrap__28306133());
        DispenserBlock.BEHAVIORS.put(Item.byBlock(Blocks.TNT), new Bootstrap__83464807());
        DispenserBlock.BEHAVIORS.put(Items.SKULL, new Bootstrap__76645586());
        DispenserBlock.BEHAVIORS.put(Item.byBlock(Blocks.PUMPKIN), new Bootstrap__21536869());
        DispenserBlock.BEHAVIORS.put(Item.byBlock(Blocks.COMMAND_BLOCK), new Bootstrap__64848471());
    }

    public static void init() {
        if (!initialized) {
            initialized = true;
            if (LOGGER.isDebugEnabled()) {
                wrapPrintStreams();
            }

            Block.init();
            FireBlock.init();
            Item.init();
            Stats.init();
            registerDispenseBehaviors();
        }
    }

    private static void wrapPrintStreams() {
        System.setErr(new PrintStreamLogger("STDERR", System.err));
        System.setOut(new PrintStreamLogger("STDOUT", SYSOUT));
    }

    @Environment(EnvType.CLIENT)
    public static void sysout(String var0) {
        SYSOUT.println(var0);
    }
}

