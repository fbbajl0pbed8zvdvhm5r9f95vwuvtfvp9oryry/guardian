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

    static void setupDispenserBehavior() {
        DispenserBlock.SPECIAL_ITEMS.put(Items.ARROW, new class_4905());
        DispenserBlock.SPECIAL_ITEMS.put(Items.EGG, new class_4914());
        DispenserBlock.SPECIAL_ITEMS.put(Items.SNOWBALL, new class_4915());
        DispenserBlock.SPECIAL_ITEMS.put(Items.EXPERIENCE_BOTTLE, new class_4916());
        DispenserBlock.SPECIAL_ITEMS.put(Items.POTION, new class_4917());
        DispenserBlock.SPECIAL_ITEMS.put(Items.SPAWN_EGG, new class_4919());
        DispenserBlock.SPECIAL_ITEMS.put(Items.FIREWORKS, new class_4920());
        DispenserBlock.SPECIAL_ITEMS.put(Items.FIRE_CHARGE, new class_4921());
        DispenserBlock.SPECIAL_ITEMS.put(Items.BOAT, new class_4922());
        class_4906 var0 = new class_4906();
        DispenserBlock.SPECIAL_ITEMS.put(Items.LAVA_BUCKET, var0);
        DispenserBlock.SPECIAL_ITEMS.put(Items.WATER_BUCKET, var0);
        DispenserBlock.SPECIAL_ITEMS.put(Items.BUCKET, new class_4907());
        DispenserBlock.SPECIAL_ITEMS.put(Items.FLINT_AND_STEEL, new class_4908());
        DispenserBlock.SPECIAL_ITEMS.put(Items.DYE, new class_4909());
        DispenserBlock.SPECIAL_ITEMS.put(Item.fromBlock(Blocks.TNT), new class_4910());
        DispenserBlock.SPECIAL_ITEMS.put(Items.SKULL, new class_4911());
        DispenserBlock.SPECIAL_ITEMS.put(Item.fromBlock(Blocks.PUMPKIN), new class_4912());
        DispenserBlock.SPECIAL_ITEMS.put(Item.fromBlock(Blocks.COMMAND_BLOCK), new class_4913());
    }

    public static void initialize() {
        if (!initialized) {
            initialized = true;
            if (LOGGER.isDebugEnabled()) {
                setOutputStreams();
            }

            Block.setup();
            FireBlock.registerDefaultFlammables();
            Item.setup();
            Stats.setup();
            setupDispenserBehavior();
        }
    }

    private static void setOutputStreams() {
        System.setErr(new PrintStreamLogger("STDERR", System.err));
        System.setOut(new PrintStreamLogger("STDOUT", SYSOUT));
    }

    @Environment(EnvType.CLIENT)
    public static void println(String var0) {
        SYSOUT.println(var0);
    }
}

