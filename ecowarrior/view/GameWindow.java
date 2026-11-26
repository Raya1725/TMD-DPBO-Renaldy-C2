package view;

import javax.swing.JFrame;

import intent.GameReducer;
import intent.GameState;
import intent.GameIntent;

public class GameWindow extends JFrame {
     private final GameState state;
     private final GameReducer reducer;
     private final GamePanel panel;
     private final Object lock;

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
          setVisible(true);
     }

     private void dispatch(GameIntent intent){
          synchronized (lock){
               reducer.reduce(state, intent);
          }
          System.out.println(state.getStatus());
          panel.repaint();
     }
}
