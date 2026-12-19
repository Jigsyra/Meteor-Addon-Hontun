package cz.honzasik.hontun.bot.squad;

import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.IntConsumer;

public final class Squad {
    public static final int CAP = SquadEngine.CAP;

    public enum Mark { OK, FAIL, WAIT, NOTE, CHAT, WARN, LEFT }

    public record View(int id, String name, String server, String status, boolean ready, boolean afk, boolean talks) {
    }

    public record Line(long at, Mark mark, int bot, String text) {
    }

    public record Sent(int sent, int skipped, String error) {
    }

    private Squad() {
    }

    public static String blocked() {
        return SquadEngine.INSTANCE.blocked();
    }

    public static String join(int count) {
        return SquadEngine.INSTANCE.join(count);
    }

    public static List<View> members() {
        return SquadEngine.INSTANCE.views();
    }

    public static int size() {
        int n = 0;
        for (SquadBot sb : SquadEngine.INSTANCE.members) if (!sb.leaving) n++;
        return n;
    }

    public static int free() {
        return SquadEngine.INSTANCE.free();
    }

    public static int pending() {
        return SquadEngine.INSTANCE.pending();
    }

    public static int version() {
        return SquadEngine.INSTANCE.version();
    }

    public static boolean exists(int id) {
        return SquadEngine.INSTANCE.find(id) != null;
    }

    public static boolean isAfk(int id) {
        SquadBot sb = SquadEngine.INSTANCE.find(id);
        return sb != null && sb.afk;
    }

    public static List<Integer> ids() {
        List<Integer> out = new ArrayList<>();
        for (SquadBot sb : SquadEngine.INSTANCE.members) if (!sb.leaving) out.add(sb.id);
        return out;
    }

    public static boolean leave(int id) {
        return SquadEngine.INSTANCE.leave(id);
    }

    public static int leaveAll() {
        return SquadEngine.INSTANCE.leaveAll();
    }

    public static boolean afk(int id, boolean on) {
        return SquadEngine.INSTANCE.afk(id, on);
    }

    public static int nearest() {
        return SquadEngine.INSTANCE.nearest(-1);
    }

    public static int nearest(boolean afk) {
        return SquadEngine.INSTANCE.nearest(afk ? 1 : 0);
    }

    public static List<Integer> queuedIds() {
        return SquadEngine.INSTANCE.queuedIds();
    }

    public static Sent send(Collection<Integer> ids, String text) {
        return SquadEngine.INSTANCE.send(ids, text);
    }

    public static List<Line> console() {
        return SquadEngine.INSTANCE.console();
    }

    public static int consoleVersion() {
        return SquadEngine.INSTANCE.consoleVersion();
    }

    public static void clearConsole() {
        SquadEngine.INSTANCE.clearConsole();
    }

    public static boolean playerName(String name) {
        if (name == null || name.isEmpty() || name.length() > 16) return false;
        for (int i = 0; i < name.length(); i++) if (!playerNameChar(name.charAt(i))) return false;
        return true;
    }

    public static boolean playerNameChar(int c) {
        return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || c == '_' || c == '-' || c == '.' || c == '+';
    }

    public static void pick(IntConsumer action) {
        SquadPicker.INSTANCE.start(action);
    }

    public static Component pickHint() {
        return SquadPicker.hint();
    }

    public static String target() {
        return SquadEngine.INSTANCE.target();
    }

    public static String target(String name) {
        return SquadEngine.INSTANCE.target(name);
    }

    public static List<String> players() {
        return SquadEngine.INSTANCE.players();
    }

    public static List<net.minecraft.world.item.ItemStack> inventory(int id) {
        SquadBot sb = SquadEngine.INSTANCE.find(id);
        List<net.minecraft.world.item.ItemStack> out = new ArrayList<>(46);
        for (int i = 0; i < 46; i++) out.add(sb == null ? net.minecraft.world.item.ItemStack.EMPTY : sb.inv.get(i));
        return out;
    }

    public static net.minecraft.world.item.ItemStack cursor(int id) {
        SquadBot sb = SquadEngine.INSTANCE.find(id);
        return sb == null ? net.minecraft.world.item.ItemStack.EMPTY : sb.cursor;
    }

    public static int heldSlot(int id) {
        SquadBot sb = SquadEngine.INSTANCE.find(id);
        return sb == null ? 0 : sb.held;
    }

    /** Sends a container click for the bot's own inventory (container 0), like a real player clicking a slot. */
    public static void click(int id, int slot, int button, net.minecraft.world.inventory.ContainerInput type) {
        SquadBot sb = SquadEngine.INSTANCE.find(id);
        if (sb == null) return;
        sb.manual.extra.add(new net.minecraft.network.protocol.game.ServerboundContainerClickPacket(0, sb.stateId, (short) slot, (byte) button, type,
            new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>(), net.minecraft.network.HashedStack.EMPTY));
    }

    public static int povBot() {
        return PovCam.INSTANCE.bot();
    }

    public static void pov(int id) {
        PovCam.INSTANCE.toggle(id);
    }

    public static boolean isBot(String name) {
        return SquadEngine.INSTANCE.isBot(name);
    }
}
