package net.minecraft.network.chat;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;

public class LastSeenMessagesValidator {
    private static final int NOT_FOUND = Integer.MIN_VALUE;
    private LastSeenMessages lastSeenMessages;
    private final ObjectList<LastSeenMessages.Entry> pendingEntries;

    public LastSeenMessagesValidator() {
        this.lastSeenMessages = LastSeenMessages.EMPTY;
        this.pendingEntries = new ObjectArrayList();
    }

    public void addPending(LastSeenMessages.Entry entry) {
        this.pendingEntries.add(entry);
    }

    public int pendingMessagesCount() {
        return this.pendingEntries.size();
    }

    private boolean hasDuplicateProfiles(LastSeenMessages lastSeenMessages) {
        Set<UUID> set = new HashSet(lastSeenMessages.entries().size());
        Iterator var3 = lastSeenMessages.entries().iterator();

        LastSeenMessages.Entry entry;
        do {
            if (!var3.hasNext()) {
                return false;
            }

            entry = (LastSeenMessages.Entry)var3.next();
        } while(set.add(entry.profileId()));

        return true;
    }

    private int calculateIndices(List<LastSeenMessages.Entry> list, int[] is, @Nullable LastSeenMessages.Entry entry) {
        Arrays.fill(is, Integer.MIN_VALUE);
        List<LastSeenMessages.Entry> list2 = this.lastSeenMessages.entries();
        int i = list2.size();

        int l;
        int m;
        for(l = i - 1; l >= 0; --l) {
            m = list.indexOf(list2.get(l));
            if (m != -1) {
                is[m] = -l - 1;
            }
        }

        l = Integer.MIN_VALUE;
        m = this.pendingEntries.size();

        for(int n = 0; n < m; ++n) {
            LastSeenMessages.Entry entry2 = (LastSeenMessages.Entry)this.pendingEntries.get(n);
            int o = list.indexOf(entry2);
            if (o != -1) {
                is[o] = n;
            }

            if (entry2.equals(entry)) {
                l = n;
            }
        }

        return l;
    }

    public Set<ErrorCondition> validateAndUpdate(LastSeenMessages.Update update) {
        EnumSet<ErrorCondition> enumSet = EnumSet.noneOf(ErrorCondition.class);
        LastSeenMessages lastSeenMessages = update.lastSeen();
        LastSeenMessages.Entry entry = (LastSeenMessages.Entry)update.lastReceived().orElse((Object)null);
        List<LastSeenMessages.Entry> list = lastSeenMessages.entries();
        int i = this.lastSeenMessages.entries().size();
        int j = Integer.MIN_VALUE;
        int k = list.size();
        if (k < i) {
            enumSet.add(LastSeenMessagesValidator.ErrorCondition.REMOVED_MESSAGES);
        }

        int[] is = new int[k];
        int l = this.calculateIndices(list, is, entry);

        for(int m = k - 1; m >= 0; --m) {
            int n = is[m];
            if (n != Integer.MIN_VALUE) {
                if (n < j) {
                    enumSet.add(LastSeenMessagesValidator.ErrorCondition.OUT_OF_ORDER);
                } else {
                    j = n;
                }
            } else {
                enumSet.add(LastSeenMessagesValidator.ErrorCondition.UNKNOWN_MESSAGES);
            }
        }

        if (entry != null) {
            if (l != Integer.MIN_VALUE && l >= j) {
                j = l;
            } else {
                enumSet.add(LastSeenMessagesValidator.ErrorCondition.UNKNOWN_MESSAGES);
            }
        }

        if (j >= 0) {
            this.pendingEntries.removeElements(0, j + 1);
        }

        if (this.hasDuplicateProfiles(lastSeenMessages)) {
            enumSet.add(LastSeenMessagesValidator.ErrorCondition.DUPLICATED_PROFILES);
        }

        this.lastSeenMessages = lastSeenMessages;
        return enumSet;
    }

    public static enum ErrorCondition {
        OUT_OF_ORDER("messages received out of order"),
        DUPLICATED_PROFILES("multiple entries for single profile"),
        UNKNOWN_MESSAGES("unknown message"),
        REMOVED_MESSAGES("previously present messages removed from context");

        private final String message;

        private ErrorCondition(String string) {
            this.message = string;
        }

        public String message() {
            return this.message;
        }
    }
}

