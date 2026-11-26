package view;

import javax.swing.JFrame;

import intent.GameIntentType;
import intent.GameReducer;
import intent.GameState;
import intent.GameIntent;
import intent.GameStatus;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class GameWindow extends JFrame {
     private static final int FRAME_DELAY_MS = 16;
     private final GameState state;
     private final GameReducer reducer;
     private final GamePanel panel;
     private final Object lock;
     private volatile boolean running;

     public GameWindow(String username){
          this.state = new GameState();
          state.setUsername(username);
          this.reducer = new GameReducer();
          this.lock = new Object();
          this.panel = new GamePanel(state, lock, this::dispatch);
          add(panel);
          setTitle("EcoWarrior");
          pack();
          setDefaultCloseOperation(EXIT_ON_CLOSE);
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

     private void dispatch(GameIntent intent){
          synchronized (lock){
               reducer.reduce(state, intent);
          }
          panel.repaint();
     }

     private void startLoop(){
          this.running = true;
          Thread thread = new Thread(() -> {
               while(running){
                    dispatch(new GameIntent(GameIntentType.TICK));
                    try{
                         Thread.sleep(FRAME_DELAY_MS);
                    } catch (InterruptedException e) {
                        this.running = false;
                    }
                    if(isGameOver()){
                         this.running = false;
                    }
               }
          });
          thread.start();
     }

     private boolean isGameOver(){
          synchronized (lock){
               return GameStatus.GAME_OVER == state.getStatus();
          }
     }
}
