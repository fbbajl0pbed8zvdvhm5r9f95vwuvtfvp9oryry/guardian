package net.minecraft.server.command;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SetBlockCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "setblock";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.setblock.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length >= 4) {
            int var3 = var1.getPosition().x;
            int var4 = var1.getPosition().y;
            int var5 = var1.getPosition().z;
            var3 = MathHelper.floor(method_6332(var1, var3, var2[0]));
            var4 = MathHelper.floor(method_6332(var1, var4, var2[1]));
            var5 = MathHelper.floor(method_6332(var1, var5, var2[2]));
            Block var6 = AbstractCommand.getBlock(var1, var2[3]);
            int var7 = 0;
            if (var2.length >= 5) {
                var7 = getClampedInt(var1, var2[4], 0, 15);
            }

            World var8 = var1.getWorld();
            if (!var8.isPosLoaded(var3, var4, var5)) {
                throw new CommandException("commands.setblock.outOfWorld");
            }

            NbtCompound var9 = new NbtCompound();
            boolean var10 = false;
            if (var2.length >= 7 && var6.hasBlockEntity()) {
                String var11 = method_4635(var1, var2, 6).asUnformattedString();

                try {
                    NbtElement var12 = StringNbtReader.method_7377(var11);
                    if (!(var12 instanceof NbtCompound)) {
                        throw new CommandException("commands.setblock.tagError", "Not a valid tag");
                    }

                    var9 = (NbtCompound)var12;
                    var10 = true;
                } catch (NbtException var13) {
                    throw new CommandException("commands.setblock.tagError", var13.getMessage());
                }
            }

            if (var2.length >= 6) {
                if (var2[5].equals("destroy")) {
                    var8.method_4715(var3, var4, var5, true);
                } else if (var2[5].equals("keep") && !var8.isAir(var3, var4, var5)) {
                    throw new CommandException("commands.setblock.noChange");
                }
            }

            if (!var8.setBlock(var3, var4, var5, var6, var7, 3)) {
                throw new CommandException("commands.setblock.noChange");
            }

            if (var10) {
                BlockEntity var17 = var8.getBlockEntity(var3, var4, var5);
                if (var17 != null) {
                    var9.putInt("x", var3);
                    var9.putInt("y", var4);
                    var9.putInt("z", var5);
                    var17.fromNbt(var9);
                }
            }

            method_2890(var1, "commands.setblock.success");
        } else {
            throw new IncorrectUsageException("commands.setblock.usage");
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        if (var2.length == 4) {
            return method_2893(var2, Block.REGISTRY.keySet());
        } else {
            return var2.length == 6 ? method_2894(var2, "replace", "destroy", "keep") : null;
        }
    }
}

