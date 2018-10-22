package net.minecraft;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic4CommandExceptionType;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.AbstractTeam;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.world.BlockView;

public class class_4431 {
    private static final Dynamic4CommandExceptionType field_21789 = new Dynamic4CommandExceptionType(
        (object, object2, object3, object4) -> new TranslatableText("commands.spreadplayers.failed.teams", object, object2, object3, object4)
    );
    private static final Dynamic4CommandExceptionType field_21790 = new Dynamic4CommandExceptionType(
        (object, object2, object3, object4) -> new TranslatableText("commands.spreadplayers.failed.entities", object, object2, object3, object4)
    );

    public static void method_21017(CommandDispatcher<class_3915> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.method_17529("spreadplayers")
                .requires(lvt0 -> lvt0.method_17575(2))
                .then(
                    CommandManager.method_17530("center", class_4284.method_19539())
                        .then(
                            CommandManager.method_17530("spreadDistance", FloatArgumentType.floatArg(0.0F))
                                .then(
                                    CommandManager.method_17530("maxRange", FloatArgumentType.floatArg(1.0F))
                                        .then(
                                            CommandManager.method_17530("respectTeams", BoolArgumentType.bool())
                                                .then(
                                                    CommandManager.method_17530("targets", class_4062.method_17899())
                                                        .executes(
                                                            commandContext -> method_21015(
                                                                commandContext.getSource(),
                                                                class_4284.method_19541(commandContext, "center"),
                                                                FloatArgumentType.getFloat(commandContext, "spreadDistance"),
                                                                FloatArgumentType.getFloat(commandContext, "maxRange"),
                                                                BoolArgumentType.getBool(commandContext, "respectTeams"),
                                                                class_4062.method_17901(commandContext, "targets")
                                                            )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        );
    }

    private static int method_21015(class_3915 lvt0, Vec2f vec2f, float f, float g, boolean bl, Collection<? extends Entity> collection) throws CommandSyntaxException {
        Random random = new Random();
        double d = vec2f.x - g;
        double e = vec2f.y - g;
        double h = vec2f.x + g;
        double i = vec2f.y + g;
        class_4431.class_1598[] lvt15 = method_21022(random, bl ? method_21020(collection) : collection.size(), d, e, h, i);
        method_21016(vec2f, f, lvt0.method_17468(), random, d, e, h, i, lvt15, bl);
        double j = method_21021(collection, lvt0.method_17468(), lvt15, bl);
        lvt0.method_17459(
            new TranslatableText(
                "commands.spreadplayers.success." + (bl ? "teams" : "entities"), lvt15.length, vec2f.x, vec2f.y, String.format(Locale.ROOT, "%.2f", j)
            ),
            true
        );
        return lvt15.length;
    }

    private static int method_21020(Collection<? extends Entity> collection) {
        Set<AbstractTeam> set = Sets.newHashSet();

        for (Entity entity : collection) {
            if (entity instanceof PlayerEntity) {
                set.add(entity.getScoreboardTeam());
            } else {
                set.add(null);
            }
        }

        return set.size();
    }

    private static void method_21016(
        Vec2f vec2f, double d, ServerWorld serverWorld, Random random, double e, double f, double g, double h, class_4431.class_1598[] lvt13, boolean bl
    ) throws CommandSyntaxException {
        boolean bl2 = true;
        double i = Float.MAX_VALUE;

        int j;
        for (j = 0; j < 10000 && bl2; j++) {
            bl2 = false;
            i = Float.MAX_VALUE;

            for (int k = 0; k < lvt13.length; k++) {
                class_4431.class_1598 lvt20 = lvt13[k];
                int l = 0;
                class_4431.class_1598 lvt22 = new class_4431.class_1598();

                for (int m = 0; m < lvt13.length; m++) {
                    if (k != m) {
                        class_4431.class_1598 lvt24 = lvt13[m];
                        double n = lvt20.method_5560(lvt24);
                        i = Math.min(n, i);
                        if (n < d) {
                            l++;
                            lvt22.field_6263 = lvt22.field_6263 + (lvt24.field_6263 - lvt20.field_6263);
                            lvt22.field_6264 = lvt22.field_6264 + (lvt24.field_6264 - lvt20.field_6264);
                        }
                    }
                }

                if (l > 0) {
                    lvt22.field_6263 = lvt22.field_6263 / l;
                    lvt22.field_6264 = lvt22.field_6264 / l;
                    double o = lvt22.method_5562();
                    if (o > 0.0) {
                        lvt22.method_5557();
                        lvt20.method_5564(lvt22);
                    } else {
                        lvt20.method_5561(random, e, f, g, h);
                    }

                    bl2 = true;
                }

                if (lvt20.method_5558(e, f, g, h)) {
                    bl2 = true;
                }
            }

            if (!bl2) {
                for (class_4431.class_1598 lvt22 : lvt13) {
                    if (!lvt22.method_21026(serverWorld)) {
                        lvt22.method_5561(random, e, f, g, h);
                        bl2 = true;
                    }
                }
            }
        }

        if (i == Float.MAX_VALUE) {
            i = 0.0;
        }

        if (j >= 10000) {
            if (bl) {
                throw field_21789.create(lvt13.length, vec2f.x, vec2f.y, String.format(Locale.ROOT, "%.2f", i));
            } else {
                throw field_21790.create(lvt13.length, vec2f.x, vec2f.y, String.format(Locale.ROOT, "%.2f", i));
            }
        }
    }

    private static double method_21021(Collection<? extends Entity> collection, ServerWorld serverWorld, class_4431.class_1598[] lvt2, boolean bl) {
        double d = 0.0;
        int i = 0;
        Map<AbstractTeam, class_4431.class_1598> map = Maps.newHashMap();

        for (Entity entity : collection) {
            class_4431.class_1598 lvt10;
            if (bl) {
                AbstractTeam abstractTeam = entity instanceof PlayerEntity ? entity.getScoreboardTeam() : null;
                if (!map.containsKey(abstractTeam)) {
                    map.put(abstractTeam, lvt2[i++]);
                }

                lvt10 = map.get(abstractTeam);
            } else {
                lvt10 = lvt2[i++];
            }

            entity.refreshPositionAfterTeleport(
                MathHelper.floor(lvt10.field_6263) + 0.5F, lvt10.method_21024(serverWorld), MathHelper.floor(lvt10.field_6264) + 0.5
            );
            double e = Double.MAX_VALUE;

            for (class_4431.class_1598 lvt16 : lvt2) {
                if (lvt10 != lvt16) {
                    double f = lvt10.method_5560(lvt16);
                    e = Math.min(f, e);
                }
            }

            d += e;
        }

        return collection.size() < 2 ? 0.0 : d / collection.size();
    }

    private static class_4431.class_1598[] method_21022(Random random, int i, double d, double e, double f, double g) {
        class_4431.class_1598[] lvt10 = new class_4431.class_1598[i];

        for (int j = 0; j < lvt10.length; j++) {
            class_4431.class_1598 lvt12 = new class_4431.class_1598();
            lvt12.method_5561(random, d, e, f, g);
            lvt10[j] = lvt12;
        }

        return lvt10;
    }

    static class class_1598 {
        private double field_6263;
        private double field_6264;

        double method_5560(class_4431.class_1598 lvt1) {
            double d = this.field_6263 - lvt1.field_6263;
            double e = this.field_6264 - lvt1.field_6264;
            return Math.sqrt(d * d + e * e);
        }

        void method_5557() {
            double d = this.method_5562();
            this.field_6263 /= d;
            this.field_6264 /= d;
        }

        float method_5562() {
            return MathHelper.sqrt(this.field_6263 * this.field_6263 + this.field_6264 * this.field_6264);
        }

        public void method_5564(class_4431.class_1598 lvt1) {
            this.field_6263 = this.field_6263 - lvt1.field_6263;
            this.field_6264 = this.field_6264 - lvt1.field_6264;
        }

        public boolean method_5558(double d, double e, double f, double g) {
            boolean bl = false;
            if (this.field_6263 < d) {
                this.field_6263 = d;
                bl = true;
            } else if (this.field_6263 > f) {
                this.field_6263 = f;
                bl = true;
            }

            if (this.field_6264 < e) {
                this.field_6264 = e;
                bl = true;
            } else if (this.field_6264 > g) {
                this.field_6264 = g;
                bl = true;
            }

            return bl;
        }

        public int method_21024(BlockView blockView) {
            BlockPos blockPos = new BlockPos(this.field_6263, 256.0, this.field_6264);

            while (blockPos.getY() > 0) {
                blockPos = blockPos.down();
                if (!blockView.getBlockState(blockPos).isAir()) {
                    return blockPos.getY() + 1;
                }
            }

            return 257;
        }

        public boolean method_21026(BlockView blockView) {
            BlockPos blockPos = new BlockPos(this.field_6263, 256.0, this.field_6264);

            while (blockPos.getY() > 0) {
                blockPos = blockPos.down();
                BlockState blockState = blockView.getBlockState(blockPos);
                if (!blockState.isAir()) {
                    Material material = blockState.getMaterial();
                    return !material.isFluid() && material != Material.FIRE;
                }
            }

            return false;
        }

        public void method_5561(Random random, double d, double e, double f, double g) {
            this.field_6263 = MathHelper.nextDouble(random, d, f);
            this.field_6264 = MathHelper.nextDouble(random, e, g);
        }
    }
}

