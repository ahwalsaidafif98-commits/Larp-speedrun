package com.mclarp.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;

/** Halaman panduan "Tata Cara Speedrun" (Any% Random Seed, 1.16). */
public class GuideScreen extends Screen {

    private static final String[][] PAGES = {
        {
            "1. Awal (0-5 menit)",
            "- Pukul pohon, buat crafting table, wooden pickaxe.",
            "- Buat stone pickaxe dan furnace, lalu cari besi.",
            "- Ambil pasir/gravel bila perlu (flint untuk flint & steel).",
            "- Tujuan awal: besi untuk bucket dan flint & steel."
        },
        {
            "2. Portal Nether",
            "- Cara cepat: cari ruined portal, atau buat portal sendiri.",
            "- Buat obsidian: tuang air ke lava (bawa bucket).",
            "- Butuh 10 obsidian untuk portal (tanpa sudut), + flint & steel.",
            "- Bawa blok, air bucket, makanan, dan pickaxe sebelum masuk."
        },
        {
            "3. Nether: Ender Pearl & Blaze Rod",
            "- Pakai sepatu/helm emas agar piglin tidak menyerang.",
            "- Barter ingot emas ke piglin untuk ender pearl (peluang kecil).",
            "- Cari nether fortress, bunuh blaze untuk blaze rod.",
            "- Targetkan kira-kira 7-8 blaze rod dan 10-12 ender pearl."
        },
        {
            "4. Eye of Ender & Stronghold",
            "- Eye of Ender = ender pearl + blaze powder (dari blaze rod).",
            "- Lempar eye, ikuti arahnya; segitiga koordinat dengan F3.",
            "- Cari portal End di stronghold, isi frame yang kosong.",
            "- Siapkan blok, bucket air, dan makanan sebelum lompat."
        },
        {
            "5. The End",
            "- Bawa banyak bed: ledakkan saat naga hinggap (bed bomb).",
            "- Hancurkan end crystal dulu (pilar) agar naga tidak pulih.",
            "- Waspada void; jangan jatuh. Bawa blok untuk menjembatani.",
            "- Bunuh Ender Dragon = selesai!"
        },
        {
            "6. Melawan Bot di mclarp",
            "- Hitung mundur 5 detik, lalu timer jalan. Penunjuk struktur ada di HUD.",
            "- Tahap: besi, Nether, Bastion, Fortress, blaze rod, stronghold, End, naga.",
            "- Menang bila kamu membunuh naga sebelum bot.",
            "- Ubah tingkat bot (Mudah/Sedang/Susah) di menu mclarp."
        },
        {
            "7. Bantuan: Night Vision & ESP",
            "- N = night vision, X = ESP/X-Ray (kotak tembus dinding).",
            "- Z = ganti mode ESP: sesuai tahap (mis. tahap besi -> bijih",
            "  besi, batu bara) atau semua target. Tombol bisa diubah di Controls.",
            "- Memakai bantuan saat balapan menandai hasil sebagai cheat."
        }
    };

    private final Screen parent;
    private int page = 0;
    private Button prev;
    private Button next;

    public GuideScreen(Screen parent) {
        super(new StringTextComponent("Tata Cara Speedrun"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int y = this.height - 28;
        prev = this.addButton(new Button(this.width / 2 - 154, y, 100, 20,
                new StringTextComponent("< Sebelumnya"), b -> turn(-1)));
        this.addButton(new Button(this.width / 2 - 50, y, 100, 20,
                new StringTextComponent("Kembali"), b -> this.onClose()));
        next = this.addButton(new Button(this.width / 2 + 54, y, 100, 20,
                new StringTextComponent("Berikutnya >"), b -> turn(1)));
        updateButtons();
    }

    private void turn(int d) {
        page = Math.max(0, Math.min(PAGES.length - 1, page + d));
        updateButtons();
    }

    private void updateButtons() {
        prev.active = page > 0;
        next.active = page < PAGES.length - 1;
    }

    @Override
    public void render(MatrixStack ms, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(ms);
        drawCenteredString(ms, this.font, "Tata Cara Speedrun  (" + (page + 1) + "/" + PAGES.length + ")",
                this.width / 2, 16, 0xFFFFFF);
        String[] lines = PAGES[page];
        int y = 44;
        for (int i = 0; i < lines.length; i++) {
            int color = (i == 0) ? 0xFFFF55 : 0xDDDDDD;
            drawString(ms, this.font, lines[i], 20, y, color);
            y += (i == 0) ? 16 : 14;
        }
        super.render(ms, mouseX, mouseY, partialTicks);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }
}
