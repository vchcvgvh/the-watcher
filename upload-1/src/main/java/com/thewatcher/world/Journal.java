package com.thewatcher.world;

import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.WrittenBookContentComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.RawFilteredPair;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** The journal of whoever lived in the cabin, left in their chest. */
public final class Journal {
    private Journal() {}

    private static final String[] PAGES = {
            "Day 1\n\nFinished the cabin today. Good spot, close to the trees, nobody around for miles.\n\nI think I'll be happy here.",
            "Day 4\n\nThere's someone at the treeline in the evenings. Very tall. Just standing there.\n\nI waved. It didn't wave back.",
            "Day 6\n\nIt's closer every night. I've stopped looking out of the windows after dark.\n\nI can still feel it looking in.",
            "Day 9\n\nI took the door off. If it wants to come in it will, and I'd rather see it coming.\n\nWhen I blink it moves.",
            "Day 11\n\nIt doesn't have a face. I don't know how I know that, but I know. Something with no face, smiling.",
            "Day 12\n\nFound a ring of stones in the forest with skulls on top. There was a black stone in the middle, crying.\n\nI stood on it.\n\nI was somewhere else.",
            "Day ?\n\nthe hallways go on forever. the lights buzz. i followed the knocking and i got out but i don't think all of me came back",
            "dont sleep\ndont sleep\ndont sleep\ndont sleep\n\nevery time i sleep i wake up somewhere wrong",
            "it is in the doorway\n\nit has been in the doorway for an hour\n\nif you are reading this\n\ndon't look up",
    };

    /** Found at the top of the watchtower. */
    public static final String[] WATCH_LOG = {
            "Watch log\n\nNight 1: quiet. Wind in the trees.\nNight 2: quiet.\nNight 3: a tall figure at the edge of the forest. Gone by dawn.",
            "Night 5: it was closer.\nNight 6: closer.\nNight 7: it was standing at the bottom of the tower, looking up at me. All night.",
            "Night 8: I counted the steps on the way up. There are more than there were.",
            "Night 9: I can hear it on the stairs.\n\nIt stops when I stop breathing.",
            "Night 10: it's at the top of the stairs. I'm not going to turn around. I'm going to keep watching the trees.\n\nI'm going to keep watching the",
    };

    /** Found in the burned house. */
    public static final String[] LAST_PAGES = {
            "We burned it. We had to. It got in through the children's window and it wouldn't come out.",
            "Fire doesn't hurt it.\n\nIt stood in the flames and watched us. It didn't have a face. It was smiling anyway.",
            "If you found this, don't go to the shrine in the woods. Don't stand on the black stone. That's how it found us.",
    };

    public static ItemStack create() { return create("journal", PAGES); }

    public static ItemStack create(String title, String[] text) {
        List<RawFilteredPair<Text>> pages = new ArrayList<>();
        for (String p : text) pages.add(RawFilteredPair.of(Text.literal(p)));
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        book.set(DataComponentTypes.WRITTEN_BOOK_CONTENT,
                new WrittenBookContentComponent(RawFilteredPair.of(title), "?", 3, pages, true));
        return book;
    }

    public static void fillChest(WorldAccess world, BlockPos pos, Random r) { fillChest(world, pos, r, create()); }

    public static void fillChest(WorldAccess world, BlockPos pos, Random r, ItemStack book) {
        if (!(world.getBlockEntity(pos) instanceof ChestBlockEntity chest)) return;
        chest.setStack(13, book);
        chest.setStack(r.nextInt(9), new ItemStack(Items.BONE, 1 + r.nextInt(3)));
        chest.setStack(18 + r.nextInt(9), new ItemStack(Items.ROTTEN_FLESH, 1 + r.nextInt(4)));
        chest.setStack(9 + r.nextInt(3), new ItemStack(Items.STRING, 2));
    }
}
