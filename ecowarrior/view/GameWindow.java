package view;

import intent.*;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;

public class GameWindow extends JFrame {
     private static final int FRAME_DELAY_MS = 16;

     private final GameState state;
     private final GameReducer reducer;
     private final GamePanel panel;
     private final Object lock;
     private volatile boolean running;
     private final StartMenu menu;
     private final BitMapFont font;
     private volatile boolean shopDialogOpen;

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

     private void dispatch(GameIntent intent) {
          synchronized (lock) {
               reducer.reduce(state, intent);
          }
          panel.repaint();
     }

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
                    dispatch(new GameIntent(GameIntentType.CLOSE_SHOP));
                    shopDialogOpen = false;
               });
          }
     }
}