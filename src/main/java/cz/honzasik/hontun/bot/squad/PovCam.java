package cz.honzasik.hontun.bot.squad;

import com.mojang.blaze3d.platform.InputConstants;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.game.GameLeftEvent;
import meteordevelopment.meteorclient.events.meteor.KeyInputEvent;
import meteordevelopment.meteorclient.events.meteor.MouseClickEvent;
import meteordevelopment.meteorclient.events.meteor.MouseScrollEvent;
import meteordevelopment.meteorclient.events.render.Render2DEvent;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.renderer.text.TextRenderer;
import meteordevelopment.meteorclient.utils.misc.input.KeyAction;
import meteordevelopment.meteorclient.utils.render.color.Color;
import meteordevelopment.orbit.EventHandler;
import meteordevelopment.orbit.EventPriority;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;


/**
 * Takes over a bot like a real player: the camera becomes the bot's own entity, the keyboard and mouse drive the bot,
 * and the local player is left untouched because every input is eaten while this is active.
 */
final class PovCam {
    static final PovCam INSTANCE = new PovCam();

    private static final Color WHITE = new Color(255, 255, 255, 255);
    private static final Color GOLD = new Color(255, 200, 60, 255);
    private static final int EXIT = InputConstants.KEY_BACKSPACE;

    private boolean subscribed;
    private int bot = -1;
    private net.minecraft.world.entity.Entity previous;
    private double lastX, lastY;
    private boolean haveMouse;
    private float yaw, pitch;
    private float playerYaw, playerPitch;
    private int scroll;
    private double px, py, pz, cx, cy, cz;

    private PovCam() {
    }

    int bot() {
        return bot;
    }

    void toggle(int id) {
        if (bot == id) {
            stop();
            return;
        }
        SquadBot sb = SquadEngine.INSTANCE.find(id);
        Minecraft mc = Minecraft.getInstance();
        AbstractClientPlayer e = sb == null ? null : sb.entity;
        if (sb == null || e == null || e.isRemoved() || !sb.pilot.ready || mc.player == null) {
            SquadEngine.say(Component.literal("Bot is not in view range yet, so there is nothing to see through its eyes"));
            return;
        }
        if (bot >= 0) release();
        bot = id;
        if (!subscribed) {
            MeteorClient.EVENT_BUS.subscribe(this);
            subscribed = true;
        }
        previous = mc.getCameraEntity();
        playerYaw = mc.player.getYRot();
        playerPitch = mc.player.getXRot();
        Body b = sb.pilot.body;
        yaw = b.yaw;
        pitch = b.pitch;
        haveMouse = false;
        px = cx = b.x;
        py = cy = b.y;
        pz = cz = b.z;
        sb.manual.clear();
        sb.manual.yaw = yaw;
        sb.manual.pitch = pitch;
        sb.manual.on = true;
        mc.setCameraEntity(e);
        SquadEngine.say(Component.literal("POV " + sb.name + ": WASD move, mouse look, left click hit or break, right click place or eat, 1-9 hotbar, E inventory, F offhand, Q drop, Backspace exit"));
    }

    void stop() {
        release();
        bot = -1;
        if (subscribed) {
            MeteorClient.EVENT_BUS.unsubscribe(this);
            subscribed = false;
        }
    }

    private void release() {
        SquadBot sb = SquadEngine.INSTANCE.find(bot);
        if (sb != null) {
            sb.manual.clear();
            sb.manual.on = false;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.setCameraEntity(previous != null && !previous.isRemoved() ? previous : mc.player);
            mc.player.setYRot(playerYaw);
            mc.player.setXRot(playerPitch);
        }
        previous = null;
    }

    private SquadBot live() {
        SquadBot sb = SquadEngine.INSTANCE.find(bot);
        Minecraft mc = Minecraft.getInstance();
        if (sb == null || sb.leaving || mc.level == null || mc.player == null || sb.entity == null || sb.entity.isRemoved()) {
            stop();
            SquadEngine.say(Component.literal("POV ended: the bot left or went out of view"));
            return null;
        }
        return sb;
    }

    private void look(SquadBot sb, Minecraft mc) {
        if (mc.gui.screen() != null || !mc.mouseHandler.isMouseGrabbed()) {
            haveMouse = false;
            return;
        }
        double x = mc.mouseHandler.xpos(), y = mc.mouseHandler.ypos();
        if (haveMouse) {
            double s = mc.options.sensitivity().get() * 0.6 + 0.2;
            double k = s * s * s * 8.0 * 0.15;
            yaw += (float) ((x - lastX) * k);
            pitch = Mth.clamp(pitch + (float) ((y - lastY) * k), -90.0f, 90.0f);
        }
        lastX = x;
        lastY = y;
        haveMouse = true;
        sb.manual.yaw = yaw;
        sb.manual.pitch = pitch;
        mc.player.setYRot(playerYaw);
        mc.player.setXRot(playerPitch);
    }

    private void camera(SquadBot sb, double t) {
        AbstractClientPlayer e = sb.entity;
        double dx = cx - px, dy = cy - py, dz = cz - pz;
        boolean jump = dx * dx + dy * dy + dz * dz > 64.0;
        double x = jump ? cx : px + dx * t, y = jump ? cy : py + dy * t, z = jump ? cz : pz + dz * t;
        e.xo = x;
        e.yo = y;
        e.zo = z;
        e.setPos(x, y, z);
        e.setYRot(yaw);
        e.yRotO = yaw;
        e.setXRot(pitch);
        e.xRotO = pitch;
        e.setYHeadRot(yaw);
        e.yHeadRotO = yaw;
        e.yBodyRot = yaw;
        e.yBodyRotO = yaw;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        SquadBot sb = live();
        if (sb == null) return;
        Minecraft mc = Minecraft.getInstance();
        Body body = sb.pilot.body;
        px = cx;
        py = cy;
        pz = cz;
        cx = body.x;
        cy = body.y;
        cz = body.z;
        if (mc.gui.screen() != null) sb.manual.clear();
        look(sb, mc);
        if (mc.gui.screen() == null && mc.mouseHandler.isMouseGrabbed()) {
            long h = mc.getWindow().handle();
            sb.manual.attack = org.lwjgl.glfw.GLFW.glfwGetMouseButton(h, org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LEFT) == org.lwjgl.glfw.GLFW.GLFW_PRESS;
            sb.manual.use = org.lwjgl.glfw.GLFW.glfwGetMouseButton(h, org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_RIGHT) == org.lwjgl.glfw.GLFW.GLFW_PRESS;
        }
        net.minecraft.world.phys.HitResult hr = mc.hitResult;
        sb.manual.target = mc.gui.screen() == null && hr instanceof net.minecraft.world.phys.EntityHitResult eh && eh.getEntity() != sb.entity ? eh.getEntity().getId() : -1;
        int s = scroll;
        scroll = 0;
        if (s != 0) sb.manual.slot.set(Math.floorMod(sb.held + s, 9));
    }

    @EventHandler
    private void onRender(Render3DEvent event) {
        SquadBot sb = live();
        if (sb == null) return;
        look(sb, Minecraft.getInstance());
        camera(sb, event.tickDelta);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    private void onKey(KeyInputEvent event) {
        SquadBot sb = SquadEngine.INSTANCE.find(bot);
        Minecraft mc = Minecraft.getInstance();
        if (sb == null || mc.gui.screen() != null) return;
        int key = event.key();
        boolean down = event.action != KeyAction.Release;
        Manual m = sb.manual;
        switch (key) {
            case InputConstants.KEY_W -> m.fwd = down;
            case InputConstants.KEY_S -> m.back = down;
            case InputConstants.KEY_A -> m.left = down;
            case InputConstants.KEY_D -> m.right = down;
            case InputConstants.KEY_SPACE -> m.jump = down;
            case InputConstants.KEY_LSHIFT -> m.sneak = down;
            case InputConstants.KEY_LCONTROL -> m.sprint = down;
            case InputConstants.KEY_F -> {
                if (event.action == KeyAction.Press) m.swap.set(true);
            }
            case InputConstants.KEY_Q -> {
                if (event.action == KeyAction.Press) m.drop.set(true);
            }
            case InputConstants.KEY_E -> {
                if (event.action == KeyAction.Press) {
                    m.clear();
                    mc.gui.setScreen(new cz.honzasik.hontun.gui.screen.server.BotInventoryScreen(meteordevelopment.meteorclient.gui.GuiThemes.get(), bot));
                }
            }
            case EXIT -> {
                if (event.action == KeyAction.Press) stop();
            }
            default -> {
                if (key >= InputConstants.KEY_1 && key <= InputConstants.KEY_9) {
                    if (event.action == KeyAction.Press) m.slot.set(key - InputConstants.KEY_1);
                } else {
                    return;
                }
            }
        }
        event.cancel();
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    private void onClick(MouseClickEvent event) {
        SquadBot sb = SquadEngine.INSTANCE.find(bot);
        Minecraft mc = Minecraft.getInstance();
        if (sb == null || mc.gui.screen() != null) return;
        if (event.button() != 0 && event.button() != 1) return;
        event.cancel();
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    private void onScroll(MouseScrollEvent event) {
        if (SquadEngine.INSTANCE.find(bot) == null || Minecraft.getInstance().gui.screen() != null) return;
        scroll += event.value > 0 ? -1 : 1;
        event.cancel();
    }

    @EventHandler
    private void onHud(Render2DEvent event) {
        SquadBot sb = SquadEngine.INSTANCE.find(bot);
        if (sb == null) return;
        TextRenderer t = TextRenderer.get();
        double x = event.screenWidth / 2.0 - 150.0, y = event.screenHeight - 78.0;
        t.begin(event.graphics, 1.0);
        t.render("POV " + sb.name + "   Backspace to exit", x, y - 14.0, GOLD, true);
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < 9; i++) {
            ItemStack s = sb.slotItem(i);
            String n = s.isEmpty() ? "-" : s.getHoverName().getString() + (s.getCount() > 1 ? " x" + s.getCount() : "");
            line.append(i == sb.held ? "[" + (i + 1) + ":" + n + "] " : (i + 1) + ":" + n + " ");
        }
        t.render(line.toString(), x - 100.0, y, WHITE, true);
        ItemStack off = sb.offhandItem();
        t.render("Offhand: " + (off.isEmpty() ? "-" : off.getHoverName().getString() + (off.getCount() > 1 ? " x" + off.getCount() : "")), x, y + 12.0, WHITE, true);
        t.end();
    }

    @EventHandler
    private void onLeave(GameLeftEvent event) {
        stop();
    }
}
