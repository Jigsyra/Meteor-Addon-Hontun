package cz.honzasik.hontun.bot.squad;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.events.game.GameLeftEvent;
import meteordevelopment.meteorclient.events.render.Render3DEvent;
import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.systems.modules.render.Freecam;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

/** Pins Meteor's Freecam to a bot's eyes so you see the world the way that bot does. */
final class PovCam {
    static final PovCam INSTANCE = new PovCam();

    private boolean subscribed;
    private int bot = -1;
    private boolean startedFreecam;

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
        Freecam fc = fc();
        if (sb == null || fc == null || !sb.pilot.ready) {
            SquadEngine.say(Component.literal("Bot has no position yet, so there is nothing to view"));
            return;
        }
        if (bot < 0) {
            startedFreecam = !fc.isActive();
            if (startedFreecam) fc.toggle();
        }
        bot = id;
        if (!subscribed) {
            MeteorClient.EVENT_BUS.subscribe(this);
            subscribed = true;
        }
        pin();
    }

    void stop() {
        if (bot < 0) return;
        bot = -1;
        Freecam fc = fc();
        if (startedFreecam && fc != null && fc.isActive()) fc.toggle();
        startedFreecam = false;
        if (subscribed) {
            MeteorClient.EVENT_BUS.unsubscribe(this);
            subscribed = false;
        }
    }

    private static Freecam fc() {
        Modules m = Modules.get();
        return m == null ? null : (Freecam) m.get(Freecam.class);
    }

    private void pin() {
        Freecam fc = fc();
        SquadBot sb = SquadEngine.INSTANCE.find(bot);
        Minecraft mc = Minecraft.getInstance();
        if (fc == null || sb == null || sb.leaving || !sb.pilot.ready || mc.level == null || !fc.isActive()) {
            stop();
            return;
        }
        Body b = sb.pilot.body;
        Vec3 e = b.eye();
        fc.pos.set(e.x, e.y, e.z);
        fc.prevPos.set(e.x, e.y, e.z);
        fc.yaw = b.yaw;
        fc.lastYaw = b.yaw;
        fc.pitch = b.pitch;
        fc.lastPitch = b.pitch;
    }

    @EventHandler
    private void onTick(TickEvent.Post event) {
        pin();
    }

    @EventHandler
    private void onRender(Render3DEvent event) {
        pin();
    }

    @EventHandler
    private void onLeave(GameLeftEvent event) {
        stop();
    }
}
