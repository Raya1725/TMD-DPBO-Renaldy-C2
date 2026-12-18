package view;

import intent.*;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;

/**
 * Jendela utama permainan EcoWarrior yang mengelola siklus hidup game loop, sinkronisasi state,
 * pembukaan dialog toko, dan transisi kembali ke menu utama saat sesi berakhir.
 */
public class GameWindow extends JFrame {
    // Jeda ~16 ms per iterasi menargetkan laju simulasi sekitar 60 frame/tick per detik.
    private static final int FRAME_DELAY_MS = 16;

    private final GameState state;
    private final GameReducer reducer;
    private final GamePanel panel;
    // Lock bersama untuk menyinkronkan akses GameState antara thread game loop dan Swing EDT.
    private final Object lock;
    // Volatile memastikan perubahan status berhenti dari EDT langsung terlihat oleh thread game loop.
    private volatile boolean running;
    private final StartMenu menu;
    private final BitMapFont font;
    private volatile boolean shopDialogOpen;

    /**
     * Membuat jendela permainan baru, menginisialisasi state awal pemain,
     * menampilkan kanvas gim, dan langsung memulai thread game loop.
     *
     * <p>Kompleksitas Waktu: O(A) untuk memuat aset pada {@link GamePanel} dan inisialisasi peta.
     * Kompleksitas Memori: O(A) untuk aset visual dan entitas state permainan.
     *
     * @param username nama pemain aktif untuk sesi ini
     * @param menu     referensi menu utama untuk menyimpan skor dan kembali setelah gim selesai
     * @param font     font bitmap untuk HUD, dialog toko, dan dialog Game Over
     */
    public GameWindow(String username, StartMenu menu, BitMapFont font) {
        this.state = new GameState();
        state.setUsername(username);
        this.reducer = new GameReducer();
        this.lock = new Object();
        this.font = font;
        this.panel = new GamePanel(state, lock, this::dispatch, this.font);
        this.menu = menu;
        add(panel);
        setTitle("EcoWarrior");
        setResizable(false);
        pack();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        // Hentikan loop simulasi saat pemain menutup jendela lewat tombol silang agar thread tidak bocor.
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                super.windowClosing(e);
                running = false;
            }
        });
        setVisible(true);
        startLoop();
    }

    // Meneruskan setiap intent ke reducer secara atomik lalu menjadwalkan penggambaran ulang kanvas.
    private void dispatch(GameIntent intent) {
        synchronized (lock) {
            reducer.reduce(state, intent);
        }
        panel.repaint();
    }

    // Menjalankan simulasi di thread terpisah agar sleep dan kalkulasi tick tidak membekukan Swing EDT.
    private void startLoop() {
        this.running = true;
        Thread thread = new Thread(() -> {
            while (running) {
                dispatch(new GameIntent(GameIntentType.TICK));
                checkShopOpen();
                try {
                    Thread.sleep(FRAME_DELAY_MS);
                } catch (InterruptedException e) {
                    this.running = false;
                }
                if (isGameOver()) {
                    this.running = false;
                }
            }
            finishGame();
        });
        thread.start();
    }

    private boolean isGameOver() {
        synchronized (lock) {
            return GameStatus.GAME_OVER == state.getStatus();
        }
    }

    // Menyelesaikan sesi gim, menutup jendela terkait, dan menentukan apakah hasil disimpan ke leaderboard.
    private void finishGame() {
        int desKalah;
        int apiPadam;
        int achievementTotal;
        GameOverReason reason;
        String username;
        boolean devModeUsed;
        // Ambil snapshot di dalam lock agar data yang dibaca di EDT tetap konsisten.
        synchronized (lock) {
            desKalah = state.getDestroyerDefeated();
            apiPadam = state.getFireExtinguished();
            achievementTotal = state.getAchievement();
            reason = state.getReason();
            username = state.getUsername();
            devModeUsed = state.isDevModeUsed();
        }
        // Seluruh manipulasi komponen Swing (dialog, dispose, menu) wajib dijalankan di EDT.
        SwingUtilities.invokeLater(() -> {
            panel.closeDevPanel();
            if (reason == GameOverReason.FOREST_BURNT) {
                repaint();
                new GameOverDialog(this, username, desKalah, apiPadam, achievementTotal, this.font).setVisible(true);
            }
            dispose();
            // Lewati SAVE_HASIL saat dev mode dipakai; showMenu tetap memuat ulang leaderboard dan BGM.
            if (devModeUsed) {
                menu.showMenu();
                return;
            }
            menu.saveAndShow(username, desKalah, apiPadam, achievementTotal);
        });
    }

    // Memeriksa apakah reducer menjeda gim untuk membuka toko dan memastikan dialog hanya terbuka satu kali.
    private void checkShopOpen() {
        boolean perluBuka;
        synchronized (lock) {
            perluBuka = state.getStatus() == GameStatus.PAUSED && !shopDialogOpen;
            if (perluBuka) {
                shopDialogOpen = true;
            }
        }
        if (perluBuka) {
            SwingUtilities.invokeLater(() -> {
                new ShopDialog(
                        this,
                        font,
                        () -> {
                            synchronized (lock) {
                                return state.snapshotOffer();
                            }
                        },
                        () -> {
                            synchronized (lock) {
                                return state.getAchievement();
                            }
                        },
                        this::dispatch
                ).setVisible(true);
                // Setelah dialog modal ditutup, kirim CLOSE_SHOP agar status kembali ke PLAYING.
                dispatch(new GameIntent(GameIntentType.CLOSE_SHOP));
                shopDialogOpen = false;
            });
        }
    }
}
