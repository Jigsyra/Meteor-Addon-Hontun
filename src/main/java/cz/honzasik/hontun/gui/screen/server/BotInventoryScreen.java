package cz.honzasik.hontun.gui.screen.server;

import com.mojang.blaze3d.platform.InputConstants;
import cz.honzasik.hontun.bot.squad.Squad;
import meteordevelopment.meteorclient.gui.GuiTheme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Inventory of one bot, drawn and clicked like the vanilla survival inventory (container 0 of the bot). */
public class BotInventoryScreen extends Screen {
    private static final Identifier TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/inventory.png");
    private static final int W = 176, H = 166, OFFHAND = 45, OUTSIDE = -999;

    private final int bot;
    private int left, top, lastX, lastY;

    public BotInventoryScreen(GuiTheme theme, int bot) {
        super(Component.literal("Bot #" + bot + " inventory"));
        this.bot = bot;
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
    }

    /** Vanilla survival layout: armor 5-8, main 9-35, hotbar 36-44, offhand 45. Returns {x, y} inside the panel or null. */
    private static int[] pos(int slot) {
        if (slot >= 5 && slot <= 8) return new int[]{8, 8 + 18 * (slot - 5)};
        if (slot >= 9 && slot <= 35) return new int[]{8 + 18 * ((slot - 9) % 9), 84 + 18 * ((slot - 9) / 9)};
        if (slot >= 36 && slot <= 44) return new int[]{8 + 18 * (slot - 36), 142};
        if (slot == OFFHAND) return new int[]{77, 62};
        return null;
    }

    private static final int[] SLOTS = buildSlots();

    private static int[] buildSlots() {
        int[] s = new int[41];
        int n = 0;
        for (int i = 5; i <= 45; i++) s[n++] = i;
        return s;
    }

    private int slotAt(double mx, double my) {
        for (int slot : SLOTS) {
            int[] p = pos(slot);
            double x = mx - left - p[0], y = my - top - p[1];
            if (x >= 0 && x < 16 && y >= 0 && y < 16) return slot;
        }
        return -1;
    }

    private static boolean down(int key) {
        Minecraft mc = Minecraft.getInstance();
        return InputConstants.isKeyDown(mc.getWindow(), key);
    }

    private static boolean shift() {
        return down(InputConstants.KEY_LSHIFT) || down(InputConstants.KEY_RSHIFT);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        super.extractRenderState(g, mx, my, delta);
        lastX = mx;
        lastY = my;
        g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, left, top, 0.0f, 0.0f, W, H, 256, 256);
        g.text(font, Component.literal("Bot #" + bot), left + 97, top + 8, 0xFF404040);
        List<ItemStack> inv = Squad.inventory(bot);
        int hover = slotAt(mx, my);
        int held = 36 + Squad.heldSlot(bot);
        for (int slot : SLOTS) {
            int[] p = pos(slot);
            int x = left + p[0], y = top + p[1];
            if (slot == held) g.fill(x - 1, y - 1, x + 17, y + 17, 0x80FFD23C);
            ItemStack s = inv.get(slot);
            if (!s.isEmpty()) {
                g.item(s, x, y);
                g.itemDecorations(font, s, x, y);
            }
            if (slot == hover) g.fill(x, y, x + 16, y + 16, 0x80FFFFFF);
        }
        ItemStack cursor = Squad.cursor(bot);
        if (!cursor.isEmpty()) {
            g.item(cursor, mx - 8, my - 8);
            g.itemDecorations(font, cursor, mx - 8, my - 8);
        } else if (hover >= 0 && !inv.get(hover).isEmpty()) {
            g.setTooltipForNextFrame(inv.get(hover).getHoverName(), mx, my);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
        int button = e.button();
        if (button != 0 && button != 1) return super.mouseClicked(e, doubleClick);
        int slot = slotAt(e.x(), e.y());
        if (slot >= 0) {
            if (shift()) Squad.click(bot, slot, 0, ContainerInput.QUICK_MOVE);
            else Squad.click(bot, slot, button, ContainerInput.PICKUP);
            return true;
        }
        boolean inside = e.x() >= left && e.x() < left + W && e.y() >= top && e.y() < top + H;
        if (!inside && !Squad.cursor(bot).isEmpty()) {
            Squad.click(bot, OUTSIDE, button, ContainerInput.PICKUP);
            return true;
        }
        return super.mouseClicked(e, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent input) {
        int key = input.key();
        if (key == InputConstants.KEY_E) {
            onClose();
            return true;
        }
        int slot = slotAt(lastX, lastY);
        if (slot >= 0) {
            if (key >= InputConstants.KEY_1 && key <= InputConstants.KEY_9) {
                Squad.click(bot, slot, key - InputConstants.KEY_1, ContainerInput.SWAP);
                return true;
            }
            if (key == InputConstants.KEY_F) {
                Squad.click(bot, slot, 40, ContainerInput.SWAP);
                return true;
            }
            if (key == InputConstants.KEY_Q) {
                Squad.click(bot, slot, down(InputConstants.KEY_LCONTROL) ? 1 : 0, ContainerInput.THROW);
                return true;
            }
        }
        return super.keyPressed(input);
    }

    @Override
    public void tick() {
        super.tick();
        if (!Squad.exists(bot)) onClose();
    }
}
