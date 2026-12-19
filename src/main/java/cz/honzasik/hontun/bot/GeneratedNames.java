package cz.honzasik.hontun.bot;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class GeneratedNames {
    public static final int MAX = 1000;
    private static final Object LOCK = new Object();
    private static List<String> list;

    private GeneratedNames() {
    }

    public static Path file() {
        return BotSettings.dir().resolve("generated-names.txt");
    }

    public static List<String> list() {
        synchronized (LOCK) {
            load();
            return List.copyOf(list);
        }
    }

    public static int size() {
        synchronized (LOCK) {
            load();
            return list.size();
        }
    }

    public static int generate(int count) {
        int n = Math.max(1, Math.min(MAX, count));
        synchronized (LOCK) {
            list = new ArrayList<>(BotNames.generate(n));
            save();
            return list.size();
        }
    }

    public static void clear() {
        synchronized (LOCK) {
            list = new ArrayList<>();
            save();
        }
    }

    public static String take(Predicate<String> ok) {
        synchronized (LOCK) {
            load();
            for (int i = 0; i < list.size(); i++) {
                String n = list.get(i);
                if (!BotNames.valid(n) || !ok.test(n)) continue;
                list.remove(i);
                save();
                return n;
            }
            return null;
        }
    }

    private static void load() {
        if (list != null) return;
        list = new ArrayList<>();
        try {
            Path f = file();
            if (!Files.isRegularFile(f) || Files.size(f) > (64L << 10)) return;
            for (String line : Files.readAllLines(f, StandardCharsets.UTF_8)) {
                String n = line.strip();
                if (BotNames.valid(n) && list.size() < MAX) list.add(n);
            }
        } catch (IOException | RuntimeException ignored) {
        }
    }

    private static void save() {
        try {
            Files.createDirectories(file().getParent());
            Files.write(file(), list, StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException ignored) {
        }
    }
}
