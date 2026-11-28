package view;

import java.io.File;
import java.io.IOException;
import javax.sound.sampled.*;

public class AudioPlayer {
    private Clip clip;
    private FloatControl gainControl;
    private int volumePercent;
    private static final int DEFAULT_VOLUME_PERCENT = 70;
    private static final int MIN_PERCENT_VOLUME = 0;
    private static final int MAX_PERCENT_VOLUME = 100;
    private static final int DB_PER_DECADE = 20;

    public AudioPlayer(String path){
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(new File(path))){
            Clip newClip = AudioSystem.getClip();
            newClip.open(stream);
            this.clip = newClip;
            if(clip.isControlSupported(FloatControl.Type.MASTER_GAIN)){
                this.gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            }
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.out.println(e.getMessage());
        }
        setVolume(DEFAULT_VOLUME_PERCENT);
    }

    public void playLoop(){
        if(clip == null){
            return;
        }
        if(clip.isRunning()){
            return;
        }
        clip.loop(Clip.LOOP_CONTINUOUSLY);
    }
    public void stop(){
        if (clip == null){
            return;
        }
        clip.stop();
    }
    public int getVolume(){
        return this.volumePercent;
    }
    public void setVolume(int volume){
        this.volumePercent = Math.max(MIN_PERCENT_VOLUME, Math.min(MAX_PERCENT_VOLUME, volume));
        if(gainControl == null){
            return;
        }
        double decibel;
        if(volumePercent == MIN_PERCENT_VOLUME){
            decibel = gainControl.getMinimum();
        }
        else{
            decibel = DB_PER_DECADE * Math.log10(volumePercent / 100.0);
        }
        decibel = Math.max(gainControl.getMinimum(), Math.min(gainControl.getMaximum(), decibel));
        gainControl.setValue((float) decibel);
    }
}
