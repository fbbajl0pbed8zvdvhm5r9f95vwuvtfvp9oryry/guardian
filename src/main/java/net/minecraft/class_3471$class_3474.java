package net.minecraft;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.util.Pair;
import net.minecraft.util.math.Direction;

class class_3471$class_3474 {
    private final Random field_15438;
    private final class_3471$class_3478 field_15440;
    private final class_3471$class_3478 field_15439;
    private final class_3471$class_3478[] field_15443;
    private final int field_15442;
    private final int field_15441;

    public class_3471$class_3474(Random random) {
        this.field_15438 = random;
        int i = 11;
        this.field_15442 = 7;
        this.field_15441 = 4;
        this.field_15440 = new class_3471$class_3478(11, 11, 5);
        this.field_15440.method_15062(this.field_15442, this.field_15441, this.field_15442 + 1, this.field_15441 + 1, 3);
        this.field_15440.method_15062(this.field_15442 - 1, this.field_15441, this.field_15442 - 1, this.field_15441 + 1, 2);
        this.field_15440.method_15062(this.field_15442 + 2, this.field_15441 - 2, this.field_15442 + 3, this.field_15441 + 3, 5);
        this.field_15440.method_15062(this.field_15442 + 1, this.field_15441 - 2, this.field_15442 + 1, this.field_15441 - 1, 1);
        this.field_15440.method_15062(this.field_15442 + 1, this.field_15441 + 2, this.field_15442 + 1, this.field_15441 + 3, 1);
        this.field_15440.method_15065(this.field_15442 - 1, this.field_15441 - 1, 1);
        this.field_15440.method_15065(this.field_15442 - 1, this.field_15441 + 2, 1);
        this.field_15440.method_15062(0, 0, 11, 1, 5);
        this.field_15440.method_15062(0, 9, 11, 11, 5);
        this.method_15045(this.field_15440, this.field_15442, this.field_15441 - 2, Direction.WEST, 6);
        this.method_15045(this.field_15440, this.field_15442, this.field_15441 + 3, Direction.WEST, 6);
        this.method_15045(this.field_15440, this.field_15442 - 2, this.field_15441 - 1, Direction.WEST, 3);
        this.method_15045(this.field_15440, this.field_15442 - 2, this.field_15441 + 2, Direction.WEST, 3);

        while (this.method_15046(this.field_15440)) {
        }

        this.field_15443 = new class_3471$class_3478[3];
        this.field_15443[0] = new class_3471$class_3478(11, 11, 5);
        this.field_15443[1] = new class_3471$class_3478(11, 11, 5);
        this.field_15443[2] = new class_3471$class_3478(11, 11, 5);
        this.method_15042(this.field_15440, this.field_15443[0]);
        this.method_15042(this.field_15440, this.field_15443[1]);
        this.field_15443[0].method_15062(this.field_15442 + 1, this.field_15441, this.field_15442 + 1, this.field_15441 + 1, 8388608);
        this.field_15443[1].method_15062(this.field_15442 + 1, this.field_15441, this.field_15442 + 1, this.field_15441 + 1, 8388608);
        this.field_15439 = new class_3471$class_3478(
            class_3471$class_3478.method_15063(this.field_15440), class_3471$class_3478.method_15064(this.field_15440), 5
        );
        this.method_15048();
        this.method_15042(this.field_15439, this.field_15443[2]);
    }

    public static boolean method_15047(class_3471$class_3478 lvt0, int i, int j) {
        int k = lvt0.method_15066(i, j);
        return k == 1 || k == 2 || k == 3 || k == 4;
    }

    public boolean method_15039(class_3471$class_3478 lvt1, int i, int j, int k, int l) {
        return (this.field_15443[k].method_15066(i, j) & 65535) == l;
    }

    @Nullable
    public Direction method_15040(class_3471$class_3478 lvt1, int i, int j, int k, int l) {
        for (Direction direction : Direction.Type.HORIZONTAL) {
            if (this.method_15039(lvt1, i + direction.getOffsetX(), j + direction.getOffsetZ(), k, l)) {
                return direction;
            }
        }

        return null;
    }

    private void method_15045(class_3471$class_3478 lvt1, int i, int j, Direction direction, int k) {
        if (k > 0) {
            lvt1.method_15065(i, j, 1);
            lvt1.method_15061(i + direction.getOffsetX(), j + direction.getOffsetZ(), 0, 1);

            for (int l = 0; l < 8; l++) {
                Direction direction2 = Direction.fromHorizontal(this.field_15438.nextInt(4));
                if (direction2 != direction.getOpposite() && (direction2 != Direction.EAST || !this.field_15438.nextBoolean())) {
                    int m = i + direction.getOffsetX();
                    int n = j + direction.getOffsetZ();
                    if (lvt1.method_15066(m + direction2.getOffsetX(), n + direction2.getOffsetZ()) == 0
                        && lvt1.method_15066(m + direction2.getOffsetX() * 2, n + direction2.getOffsetZ() * 2) == 0) {
                        this.method_15045(
                            lvt1, i + direction.getOffsetX() + direction2.getOffsetX(), j + direction.getOffsetZ() + direction2.getOffsetZ(), direction2, k - 1
                        );
                        break;
                    }
                }
            }

            Direction direction3 = direction.rotateYClockwise();
            Direction direction4 = direction.rotateYCounterclockwise();
            lvt1.method_15061(i + direction3.getOffsetX(), j + direction3.getOffsetZ(), 0, 2);
            lvt1.method_15061(i + direction4.getOffsetX(), j + direction4.getOffsetZ(), 0, 2);
            lvt1.method_15061(i + direction.getOffsetX() + direction3.getOffsetX(), j + direction.getOffsetZ() + direction3.getOffsetZ(), 0, 2);
            lvt1.method_15061(i + direction.getOffsetX() + direction4.getOffsetX(), j + direction.getOffsetZ() + direction4.getOffsetZ(), 0, 2);
            lvt1.method_15061(i + direction.getOffsetX() * 2, j + direction.getOffsetZ() * 2, 0, 2);
            lvt1.method_15061(i + direction3.getOffsetX() * 2, j + direction3.getOffsetZ() * 2, 0, 2);
            lvt1.method_15061(i + direction4.getOffsetX() * 2, j + direction4.getOffsetZ() * 2, 0, 2);
        }
    }

    private boolean method_15046(class_3471$class_3478 lvt1) {
        boolean bl = false;

        for (int i = 0; i < class_3471$class_3478.method_15064(lvt1); i++) {
            for (int j = 0; j < class_3471$class_3478.method_15063(lvt1); j++) {
                if (lvt1.method_15066(j, i) == 0) {
                    int k = 0;
                    k += method_15047(lvt1, j + 1, i) ? 1 : 0;
                    k += method_15047(lvt1, j - 1, i) ? 1 : 0;
                    k += method_15047(lvt1, j, i + 1) ? 1 : 0;
                    k += method_15047(lvt1, j, i - 1) ? 1 : 0;
                    if (k >= 3) {
                        lvt1.method_15065(j, i, 2);
                        bl = true;
                    } else if (k == 2) {
                        int l = 0;
                        l += method_15047(lvt1, j + 1, i + 1) ? 1 : 0;
                        l += method_15047(lvt1, j - 1, i + 1) ? 1 : 0;
                        l += method_15047(lvt1, j + 1, i - 1) ? 1 : 0;
                        l += method_15047(lvt1, j - 1, i - 1) ? 1 : 0;
                        if (l <= 1) {
                            lvt1.method_15065(j, i, 2);
                            bl = true;
                        }
                    }
                }
            }
        }

        return bl;
    }

    private void method_15048() {
        List<Pair<Integer, Integer>> list = Lists.newArrayList();
        class_3471$class_3478 lvt2 = this.field_15443[1];

        for (int i = 0; i < class_3471$class_3478.method_15064(this.field_15439); i++) {
            for (int j = 0; j < class_3471$class_3478.method_15063(this.field_15439); j++) {
                int k = lvt2.method_15066(j, i);
                int l = k & 983040;
                if (l == 131072 && (k & 2097152) == 2097152) {
                    list.add(new Pair<>(j, i));
                }
            }
        }

        if (list.isEmpty()) {
            this.field_15439.method_15062(0, 0, class_3471$class_3478.method_15063(this.field_15439), class_3471$class_3478.method_15064(this.field_15439), 5);
        } else {
            Pair<Integer, Integer> pair = list.get(this.field_15438.nextInt(list.size()));
            int m = lvt2.method_15066(pair.getLeft(), pair.getRight());
            lvt2.method_15065(pair.getLeft(), pair.getRight(), m | 4194304);
            Direction direction = this.method_15040(this.field_15440, pair.getLeft(), pair.getRight(), 1, m & 65535);
            int n = pair.getLeft() + direction.getOffsetX();
            int o = pair.getRight() + direction.getOffsetZ();

            for (int p = 0; p < class_3471$class_3478.method_15064(this.field_15439); p++) {
                for (int q = 0; q < class_3471$class_3478.method_15063(this.field_15439); q++) {
                    if (!method_15047(this.field_15440, q, p)) {
                        this.field_15439.method_15065(q, p, 5);
                    } else if (q == pair.getLeft() && p == pair.getRight()) {
                        this.field_15439.method_15065(q, p, 3);
                    } else if (q == n && p == o) {
                        this.field_15439.method_15065(q, p, 3);
                        this.field_15443[2].method_15065(q, p, 8388608);
                    }
                }
            }

            List<Direction> list2 = Lists.newArrayList();

            for (Direction direction2 : Direction.Type.HORIZONTAL) {
                if (this.field_15439.method_15066(n + direction2.getOffsetX(), o + direction2.getOffsetZ()) == 0) {
                    list2.add(direction2);
                }
            }

            if (list2.isEmpty()) {
                this.field_15439
                    .method_15062(0, 0, class_3471$class_3478.method_15063(this.field_15439), class_3471$class_3478.method_15064(this.field_15439), 5);
                lvt2.method_15065(pair.getLeft(), pair.getRight(), m);
            } else {
                Direction direction3 = list2.get(this.field_15438.nextInt(list2.size()));
                this.method_15045(this.field_15439, n + direction3.getOffsetX(), o + direction3.getOffsetZ(), direction3, 4);

                while (this.method_15046(this.field_15439)) {
                }
            }
        }
    }

    private void method_15042(class_3471$class_3478 lvt1, class_3471$class_3478 lvt2) {
        List<Pair<Integer, Integer>> list = Lists.newArrayList();

        for (int i = 0; i < class_3471$class_3478.method_15064(lvt1); i++) {
            for (int j = 0; j < class_3471$class_3478.method_15063(lvt1); j++) {
                if (lvt1.method_15066(j, i) == 2) {
                    list.add(new Pair<>(j, i));
                }
            }
        }

        Collections.shuffle(list, this.field_15438);
        int k = 10;

        for (Pair<Integer, Integer> pair : list) {
            int l = pair.getLeft();
            int m = pair.getRight();
            if (lvt2.method_15066(l, m) == 0) {
                int n = l;
                int o = l;
                int p = m;
                int q = m;
                int r = 65536;
                if (lvt2.method_15066(l + 1, m) == 0
                    && lvt2.method_15066(l, m + 1) == 0
                    && lvt2.method_15066(l + 1, m + 1) == 0
                    && lvt1.method_15066(l + 1, m) == 2
                    && lvt1.method_15066(l, m + 1) == 2
                    && lvt1.method_15066(l + 1, m + 1) == 2) {
                    o++;
                    q++;
                    r = 262144;
                } else if (lvt2.method_15066(l - 1, m) == 0
                    && lvt2.method_15066(l, m + 1) == 0
                    && lvt2.method_15066(l - 1, m + 1) == 0
                    && lvt1.method_15066(l - 1, m) == 2
                    && lvt1.method_15066(l, m + 1) == 2
                    && lvt1.method_15066(l - 1, m + 1) == 2) {
                    n--;
                    q++;
                    r = 262144;
                } else if (lvt2.method_15066(l - 1, m) == 0
                    && lvt2.method_15066(l, m - 1) == 0
                    && lvt2.method_15066(l - 1, m - 1) == 0
                    && lvt1.method_15066(l - 1, m) == 2
                    && lvt1.method_15066(l, m - 1) == 2
                    && lvt1.method_15066(l - 1, m - 1) == 2) {
                    n--;
                    p--;
                    r = 262144;
                } else if (lvt2.method_15066(l + 1, m) == 0 && lvt1.method_15066(l + 1, m) == 2) {
                    o++;
                    r = 131072;
                } else if (lvt2.method_15066(l, m + 1) == 0 && lvt1.method_15066(l, m + 1) == 2) {
                    q++;
                    r = 131072;
                } else if (lvt2.method_15066(l - 1, m) == 0 && lvt1.method_15066(l - 1, m) == 2) {
                    n--;
                    r = 131072;
                } else if (lvt2.method_15066(l, m - 1) == 0 && lvt1.method_15066(l, m - 1) == 2) {
                    p--;
                    r = 131072;
                }

                int s = this.field_15438.nextBoolean() ? n : o;
                int t = this.field_15438.nextBoolean() ? p : q;
                int u = 2097152;
                if (!lvt1.method_15067(s, t, 1)) {
                    s = s == n ? o : n;
                    t = t == p ? q : p;
                    if (!lvt1.method_15067(s, t, 1)) {
                        t = t == p ? q : p;
                        if (!lvt1.method_15067(s, t, 1)) {
                            s = s == n ? o : n;
                            t = t == p ? q : p;
                            if (!lvt1.method_15067(s, t, 1)) {
                                u = 0;
                                s = n;
                                t = p;
                            }
                        }
                    }
                }

                for (int v = p; v <= q; v++) {
                    for (int w = n; w <= o; w++) {
                        if (w == s && v == t) {
                            lvt2.method_15065(w, v, 1048576 | u | r | k);
                        } else {
                            lvt2.method_15065(w, v, r | k);
                        }
                    }
                }

                k++;
            }
        }
    }
}

