package com.mclarp;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * Logika balapan speedrun ala MCSR Ranked: hitung mundur, timer, split (timeline), kamu vs bot.
 * Murni Java (tanpa kelas client), aman dipanggil dari thread client maupun server.
 */
public final class RaceManager {

    public enum State { IDLE, ARMED, COUNTDOWN, RUNNING, FINISHED }

    public enum Difficulty {
        MUDAH("Mudah", 1.6, 900),
        SEDANG("Sedang", 1.2, 1100),
        SUSAH("Susah", 0.9, 1300);

        public final String label;
        public final double factor;
        public final int rating;

        Difficulty(String label, double factor, int rating) {
            this.label = label;
            this.factor = factor;
            this.rating = rating;
        }

        public Difficulty next() {
            Difficulty[] v = values();
            return v[(ordinal() + 1) % v.length];
        }
    }

    /** Timeline ala MCSR: besi, Nether, Bastion, Fortress, blaze rod, stronghold, End, naga. */
    public enum Milestone {
        IRON("minecraft:story/smelt_iron", "Lebur besi", 300),
        NETHER("minecraft:story/enter_the_nether", "Masuk Nether", 480),
        BASTION("minecraft:nether/find_bastion", "Temukan Bastion", 660),
        FORTRESS("minecraft:nether/find_fortress", "Temukan Fortress", 840),
        BLAZE("minecraft:nether/obtain_blaze_rod", "Dapat blaze rod", 960),
        EYE("minecraft:story/follow_ender_eye", "Masuk stronghold", 1260),
        END("minecraft:story/enter_the_end", "Masuk The End", 1500),
        DRAGON("minecraft:end/kill_dragon", "Bunuh Ender Dragon", 1680);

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
    public static final int COUNTDOWN_TICKS = 100;

    private static State state = State.IDLE;
    private static Difficulty difficulty = Difficulty.MUDAH;
    private static long seed;
    private static long ticks;
    private static int countdownTicks;
    private static String result = "";
    private static boolean cheated = false;
    private static boolean playerWon = false;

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

    /** Dipanggil saat dunia dibuat; hitung mundur dimulai saat pemain masuk dunia. */
    public static synchronized void arm(long worldSeed) {
        reset();
        seed = worldSeed;
        state = State.ARMED;
    }

    public static synchronized void reset() {
        state = State.IDLE;
        ticks = 0;
        countdownTicks = 0;
        result = "";
        cheated = false;
        playerWon = false;
        messages.clear();
        for (int i = 0; i < M.length; i++) {
            playerDone[i] = false;
            botDone[i] = false;
            playerTime[i] = 0;
            botTime[i] = 0;
        }
    }

    private static void beginCountdown() {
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
        countdownTicks = COUNTDOWN_TICKS;
        state = State.COUNTDOWN;
        messages.add("[mclarp] Seed: " + seed + " | Lawan: Bot (" + difficulty.label + ")");
        messages.add("[mclarp] Bersiap... balapan dimulai sebentar lagi.");
    }

    private static void beginRun() {
        ticks = 0;
        state = State.RUNNING;
        messages.add("[mclarp] GO! Kalahkan bot sampai membunuh Ender Dragon.");
    }

    /** Dipanggil tiap tick client. */
    public static synchronized void clientTick(boolean inWorld, boolean paused) {
        if (state == State.ARMED && inWorld) {
            beginCountdown();
        } else if ((state == State.COUNTDOWN || state == State.RUNNING || state == State.FINISHED) && !inWorld) {
            reset();
            return;
        }

        if (paused) {
            return;
        }
        if (state == State.COUNTDOWN) {
            countdownTicks--;
            if (countdownTicks <= 0) {
                beginRun();
            }
            return;
        }
        if (state != State.RUNNING) {
            return;
        }
        ticks++;
        long sec = ticks / 20;
        for (int i = 0; i < M.length; i++) {
            if (!botDone[i] && sec >= botTime[i]) {
                botDone[i] = true;
                messages.add("[Bot] " + M[i].label + " (" + format(botTime[i]) + ")"
                        + compare(i, botTime[i], playerDone[i], playerTime[i], true));
                if (i == M.length - 1 && !playerDone[i]) {
                    state = State.FINISHED;
                    playerWon = false;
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
                messages.add("[Kamu] " + M[i].label + " (" + format(sec) + ")"
                        + compare(i, sec, botDone[i], botTime[i], false));
                if (i == M.length - 1) {
                    state = State.FINISHED;
                    playerWon = true;
                    result = "Kamu menang di " + format(sec) + (cheated ? " (pakai bantuan)" : "");
                    messages.add("[mclarp] Selamat! Kamu mengalahkan bot dengan waktu " + format(sec)
                            + (cheated ? " (pakai night vision/ESP)." : "."));
                }
            }
        }
    }

    /** Selisih waktu vs lawan, bila lawan sudah melewati tahap yang sama. */
    private static String compare(int i, long mine, boolean otherDone, long otherTime, boolean isBot) {
        if (!otherDone) {
            return isBot ? "" : "  (bot belum)";
        }
        long diff = mine - otherTime;
        if (diff == 0) {
            return "  (sama)";
        }
        String s = format(Math.abs(diff));
        if (isBot) {
            return diff < 0 ? "  (bot lebih cepat " + s + ")" : "  (kamu lebih cepat " + s + ")";
        }
        return diff < 0 ? "  (lebih cepat " + s + " dari bot)" : "  (lebih lambat " + s + " dari bot)";
    }

    /** Menandai bahwa pemain memakai bantuan (night vision / ESP) selama balapan. */
    public static synchronized void markCheat() {
        if ((state == State.RUNNING || state == State.COUNTDOWN) && !cheated) {
            cheated = true;
            messages.add("[mclarp] Bantuan (night vision/ESP) dipakai. Hasil balapan ditandai cheat.");
        }
    }

    // ---------- baca status (untuk HUD / layar) ----------

    public static synchronized State getState() {
        return state;
    }

    public static synchronized boolean isActive() {
        return state == State.COUNTDOWN || state == State.RUNNING;
    }

    public static synchronized long getSeconds() {
        return ticks / 20;
    }

    /** Detik tersisa hitung mundur (5..1), 0 bila tidak sedang hitung mundur. */
    public static synchronized int getCountdown() {
        return state == State.COUNTDOWN ? (countdownTicks + 19) / 20 : 0;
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
        Milestone m = nextMilestoneAny();
        return m == null ? "Selesai" : m.label;
    }

    private static Milestone nextMilestoneAny() {
        for (int i = 0; i < M.length; i++) {
            if (!playerDone[i]) {
                return M[i];
            }
        }
        return null;
    }

    /** Tahap yang sedang dikejar pemain, atau null bila balapan tidak berjalan / sudah selesai. */
    public static synchronized Milestone nextMilestone() {
        if (state != State.RUNNING && state != State.COUNTDOWN) {
            return null;
        }
        return nextMilestoneAny();
    }

    public static synchronized boolean isDone(Milestone m) {
        return playerDone[m.ordinal()];
    }

    public static synchronized boolean isCheated() {
        return cheated;
    }

    public static synchronized boolean didPlayerWin() {
        return playerWon;
    }

    public static synchronized String getResult() {
        return result;
    }

    public static synchronized long getSeed() {
        return seed;
    }

    // ---------- data split untuk layar hasil ----------

    public static String splitLabel(int i) {
        return M[i].label;
    }

    /** Waktu pemain (detik) untuk split i, atau -1 bila belum tercapai. */
    public static synchronized long splitPlayer(int i) {
        return playerDone[i] ? playerTime[i] : -1;
    }

    /** Waktu bot (detik) untuk split i, atau -1 bila belum tercapai. */
    public static synchronized long splitBot(int i) {
        return botDone[i] ? botTime[i] : -1;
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
