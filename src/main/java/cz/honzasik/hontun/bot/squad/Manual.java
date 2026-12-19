package cz.honzasik.hontun.bot.squad;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/** Input written by the POV controller on the client thread and read by the bot's Pilot on the engine thread. */
final class Manual {
    volatile boolean on;
    volatile boolean fwd, back, left, right, jump, sneak, sprint;
    volatile boolean attack, use;
    volatile float yaw, pitch;
    final AtomicInteger slot = new AtomicInteger(-1);
    final AtomicBoolean swap = new AtomicBoolean();
    final AtomicBoolean drop = new AtomicBoolean();

    void clear() {
        fwd = back = left = right = jump = sneak = sprint = attack = use = false;
    }
}
