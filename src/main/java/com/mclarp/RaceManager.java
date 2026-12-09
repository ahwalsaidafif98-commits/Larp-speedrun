package com.mclarp;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * Logika balapan speedrun: kamu vs bot. Murni Java (tanpa kelas client),
 * aman dipanggil dari thread client maupun server.
 */
public final class RaceManager {

    public enum State { IDLE, ARMED, RUNNING, FINISHED }

    public enum Difficulty {
        MUDAH("Mudah", 1.6),
        SEDANG("Sedang", 1.2),
        SUSAH("Susah", 0.9);

        public final String label;
        public final double factor;

        Difficulty(String label, double factor) {
            this.label = label;
            this.factor = factor;
        }

        public Difficulty next() {
            Difficulty[] v = values();
            return v[(ordinal() + 1) % v.length];
        }
    }

    public enum Milestone {
        STONE("minecraft:story/mine_stone", "Dapat batu", 120),
        IRON("minecraft:story/smelt_iron", "Lebur besi", 480),
        NETHER("minecraft:story/enter_the_nether", "Masuk Nether", 900),
        BLAZE("minecraft:nether/obtain_blaze_rod", "Dapat blaze rod", 1500),
        EYE("minecraft:story/follow_ender_eye", "Masuk stronghold", 2100),
        END("minecraft:story/enter_the_end", "Masuk The End", 2600),
        DRAGON("minecraft:end/kill_dragon", "Bunuh Ender Dragon", 3000);

        public final String advancementId;
        public final String label;
        public final int baseSeconds;

        Milestone(String advancementId, String label, int baseSeconds) {
            this.advancementId = advancementId;
            this.label = label;
            this.baseSeconds = baseSeconds;
        }
    }

    private static final Milestone[] M = Milestone.values();

    private static State state = State.IDLE;
    private static Difficulty difficulty = Difficulty.MUDAH;
    private static long seed;
    private static long ticks;
    private static String result = "";
    private static boolean cheated = false;

    private static final boolean[] playerDone = new boolean[M.length];
    private static final long[] playerTime = new long[M.length];
    private static final boolean[] botDone = new boolean[M.length];
    private static final long[] botTime = new long[M.length];

    private static final Deque<String> messages = new ArrayDeque<String>();

    private RaceManager() {
    }

    // ---------- pengaturan ----------

    public static synchronized Difficulty getDifficulty() {
        return difficulty;
    }

    public static synchronized void cycleDifficulty() {
        difficulty = difficulty.next();
    }

    // ---------- siklus balapan ----------

    /** Dipanggil saat tombol mulai ditekan; balapan benar-benar mulai saat pemain masuk dunia. */
    public static synchronized void arm(long worldSeed) {
        reset();
        seed = worldSeed;
        state = State.ARMED;
    }

    public static synchronized void reset() {
        state = State.IDLE;
        ticks = 0;
        result = "";
        cheated = false;
        messages.clear();
        for (int i = 0; i < M.length; i++) {
            playerDone[i] = false;
            botDone[i] = false;
            playerTime[i] = 0;
            botTime[i] = 0;
        }
    }

    private static void start() {
        Random rnd = new Random();
        long prev = 0;
        for (int i = 0; i < M.length; i++) {
            double jitter = 0.9 + rnd.nextDouble() * 0.2;
            long t = Math.round(M[i].baseSeconds * difficulty.factor * jitter);
            if (t < prev + 10) {
                t = prev + 10;
            }
            botTime[i] = t;
            prev = t;
        }
        ticks = 0;
        state = State.RUNNING;
        messages.add("[mclarp] Speedrun dimulai! Seed: " + seed + " | Bot: " + difficulty.label);
        messages.add("[mclarp] Target: kalahkan bot sampai membunuh Ender Dragon.");
    }

    /** Dipanggil tiap tick client. */
    public static synchronized void clientTick(boolean inWorld, boolean paused) {
        if (state == State.ARMED && inWorld) {
            start();
        } else if ((state == State.RUNNING || state == State.FINISHED) && !inWorld) {
            reset();
            return;
        }

        if (state != State.RUNNING || paused) {
            return;
        }
        ticks++;
        long sec = ticks / 20;
        for (int i = 0; i < M.length; i++) {
            if (!botDone[i] && sec >= botTime[i]) {
                botDone[i] = true;
                messages.add("[Bot] " + M[i].label + " (" + format(botTime[i]) + ")");
                if (i == M.length - 1 && !playerDone[i]) {
                    state = State.FINISHED;
                    result = "Bot menang di " + format(botTime[i]);
                    messages.add("[mclarp] Bot membunuh Ender Dragon lebih dulu. Kamu kalah!");
                }
            }
        }
    }

    /** Dipanggil dari AdvancementEvent. */
    public static synchronized void onAdvancement(String id) {
        if (state != State.RUNNING) {
            return;
        }
        long sec = ticks / 20;
        for (int i = 0; i < M.length; i++) {
            if (M[i].advancementId.equals(id) && !playerDone[i]) {
                playerDone[i] = true;
                playerTime[i] = sec;
                messages.add("[Kamu] " + M[i].label + " (" + format(sec) + ")");
                if (i == M.length - 1) {
                    state = State.FINISHED;
                    result = "Kamu menang di " + format(sec) + (cheated ? " (pakai cheat)" : "");
                    messages.add("[mclarp] Selamat! Kamu mengalahkan bot dengan waktu " + format(sec)
                            + (cheated ? " (pakai night vision/ESP)." : "."));
                }
            }
        }
    }

    // ---------- baca status (untuk HUD / layar) ----------

    public static synchronized State getState() {
        return state;
    }

    public static synchronized long getSeconds() {
        return ticks / 20;
    }

    public static synchronized int playerCount() {
        return count(playerDone);
    }

    public static synchronized int botCount() {
        return count(botDone);
    }

    public static synchronized int total() {
        return M.length;
    }

    public static synchronized String nextTarget() {
        for (int i = 0; i < M.length; i++) {
            if (!playerDone[i]) {
                return M[i].label;
            }
        }
        return "Selesai";
    }

    /** Tahap yang sedang dikejar pemain, atau null bila balapan tidak berjalan / sudah selesai. */
    public static synchronized Milestone nextMilestone() {
        if (state != State.RUNNING) {
            return null;
        }
        for (int i = 0; i < M.length; i++) {
            if (!playerDone[i]) {
                return M[i];
            }
        }
        return null;
    }

    /** Menandai bahwa pemain memakai bantuan (night vision / ESP) selama balapan. */
    public static synchronized void markCheat() {
        if (state == State.RUNNING && !cheated) {
            cheated = true;
            messages.add("[mclarp] Bantuan (night vision/ESP) dipakai. Hasil balapan ditandai cheat.");
        }
    }

    public static synchronized boolean isCheated() {
        return cheated;
    }

    public static synchronized String getResult() {
        return result;
    }

    public static synchronized long getSeed() {
        return seed;
    }

    public static synchronized List<String> drainMessages() {
        List<String> out = new ArrayList<String>(messages);
        messages.clear();
        return out;
    }

    private static int count(boolean[] arr) {
        int c = 0;
        for (boolean b : arr) {
            if (b) {
                c++;
            }
        }
        return c;
    }

    public static String format(long totalSeconds) {
        long h = totalSeconds / 3600;
        long m = (totalSeconds % 3600) / 60;
        long s = totalSeconds % 60;
        if (h > 0) {
            return String.format("%d:%02d:%02d", h, m, s);
        }
        return String.format("%02d:%02d", m, s);
    }
}
