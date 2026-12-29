package corundum.rubinated_nether.backport.event;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.MutableHashedLinkedMap;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;

public final class CreativeTabInserts {
    private CreativeTabInserts() {}

    public static void insertAfter(BuildCreativeModeTabContentsEvent event, ItemStack existingEntry, ItemStack newEntry, CreativeModeTab.TabVisibility visibility) {
        var entries = event.getEntries();
        if (isLast(entries, existingEntry)) entries.put(newEntry, visibility);
        else entries.putAfter(existingEntry, newEntry, visibility);
    }

    private static boolean isLast(MutableHashedLinkedMap<ItemStack, CreativeModeTab.TabVisibility> entries, ItemStack stack) {
        ItemStack last = null;
        for (var entry : entries) last = entry.getKey();
        return last != null && ItemStack.isSameItemSameTags(last, stack);
    }

    public static void insertBefore(BuildCreativeModeTabContentsEvent event, ItemStack existingEntry, ItemStack newEntry, CreativeModeTab.TabVisibility visibility) {
        event.getEntries().putBefore(existingEntry, newEntry, visibility);
    }
}
