package cz.honzasik.hontun.gui.screen.server;

import cz.honzasik.hontun.bot.squad.Squad;
import meteordevelopment.meteorclient.gui.GuiTheme;
import meteordevelopment.meteorclient.gui.WindowScreen;
import meteordevelopment.meteorclient.gui.widgets.containers.WHorizontalList;
import meteordevelopment.meteorclient.gui.widgets.containers.WTable;
import meteordevelopment.meteorclient.gui.widgets.pressable.WButton;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Inventory of one bot: pick a slot, then swap it to a hotbar slot or the offhand, quick-move it or drop it. */
public class BotInventoryScreen extends WindowScreen {
    private static final int ARMOR_FROM = 5, ARMOR_TO = 8, MAIN_FROM = 9, MAIN_TO = 35, HOTBAR_FROM = 36, HOTBAR_TO = 44, OFFHAND = 45;

    private final int bot;
    private int selected = -1;
    private int sig;
    private int age;

    public BotInventoryScreen(GuiTheme theme, int bot) {
        super(theme, "Bot #" + bot + " inventory");
        this.bot = bot;
    }

    @Override
    public void initWidgets() {
        List<ItemStack> inv = Squad.inventory(bot);
        sig = signature(inv);
        add(theme.label("Pick a slot, then use the buttons under it. Held hotbar slot: " + (Squad.heldSlot(bot) + 1)));
        group("Offhand", inv, OFFHAND, OFFHAND);
        group("Hotbar", inv, HOTBAR_FROM, HOTBAR_TO);
        group("Inventory", inv, MAIN_FROM, MAIN_TO);
        group("Armor", inv, ARMOR_FROM, ARMOR_TO);
        add(theme.horizontalSeparator()).expandX();
        if (selected >= 0) {
            add(theme.label("Selected slot " + selected + ": " + name(inv.get(selected))));
            WHorizontalList swap = add(theme.horizontalList()).expandX().widget();
            for (int i = 0; i < 9; i++) {
                int hot = i;
                WButton b = swap.add(theme.button("To " + (i + 1))).widget();
                b.action = () -> act(selected, hot, ContainerInput.SWAP);
            }
            WHorizontalList more = add(theme.horizontalList()).expandX().widget();
            WButton off = more.add(theme.button("To offhand")).widget();
            off.action = () -> act(selected, 40, ContainerInput.SWAP);
            WButton quick = more.add(theme.button("Quick move")).widget();
            quick.action = () -> act(selected, 0, ContainerInput.QUICK_MOVE);
            WButton drop = more.add(theme.button("Drop one")).widget();
            drop.action = () -> act(selected, 0, ContainerInput.THROW);
            WButton all = more.add(theme.button("Drop stack")).widget();
            all.action = () -> act(selected, 1, ContainerInput.THROW);
        }
    }

    private void group(String title, List<ItemStack> inv, int from, int to) {
        add(theme.label(title)).expandX();
        WTable t = add(theme.table()).expandX().widget();
        int col = 0;
        for (int i = from; i <= to; i++) {
            int slot = i;
            ItemStack s = inv.get(i);
            t.add(theme.item(s));
            WButton b = t.add(theme.button((slot == selected ? "> " : "") + name(s))).widget();
            b.action = () -> {
                selected = slot;
                reload();
            };
            if (++col == 3) {
                t.row();
                col = 0;
            }
        }
        if (col != 0) t.row();
    }

    private void act(int slot, int button, ContainerInput type) {
        Squad.click(bot, slot, button, type);
        age = -4;
    }

    private static String name(ItemStack s) {
        return s.isEmpty() ? "empty" : s.getHoverName().getString() + (s.getCount() > 1 ? " x" + s.getCount() : "");
    }

    private static int signature(List<ItemStack> inv) {
        int h = 1;
        for (ItemStack s : inv) h = h * 31 + (s.isEmpty() ? 0 : s.getItem().hashCode() * 17 + s.getCount());
        return h;
    }

    @Override
    public void tick() {
        super.tick();
        if (++age < 5) return;
        age = 0;
        if (!Squad.exists(bot)) {
            onClose();
            return;
        }
        if (signature(Squad.inventory(bot)) != sig) reload();
    }
}
