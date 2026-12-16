package intent;

import model.TabelTachievement;
import model.Tachievement;
import java.util.ArrayList;

public class TachievementReducer {
    private static final String ERROR_EMPTY_USERNAME = "Username tidak boleh kosong";

    private TachievementRow fillTachievementRow(Tachievement tachievement){
        return new TachievementRow(tachievement.getUsername(), tachievement.getDestroyer(), tachievement.getFire(), tachievement.getAchievement());
    }

    public TachievementState reduce(TachievementState currentState, TachievementIntent intent){
        if(intent.getType() == TachievementIntentType.LOAD_TACHIEVEMENT){
            loadData(currentState);
        }
        else if(intent.getType() == TachievementIntentType.PLAY){
            startPlay(currentState, intent);
        }
        else if(intent.getType() == TachievementIntentType.SAVE_HASIL){
            saveData(currentState, intent);
        }
        return currentState;
    }

    private void loadData(TachievementState currentState){
        TabelTachievement table = null;
        try{
            table = new TabelTachievement();
            ArrayList<Tachievement> data = table.getAllData();
            ArrayList<TachievementRow> dataRow = new ArrayList<>();
            for(Tachievement t : data){
                dataRow.add(fillTachievementRow(t));
            }
            currentState.setData(dataRow);
            currentState.setError(null);
            currentState.setCanPlay(false);

        } catch (Exception e) {
            currentState.setError(e.toString());
            currentState.setData(new ArrayList<>());
            currentState.setCanPlay(false);
        }
        finally {
            if(table != null){
                table.close();
            }
        }
    }

    private void startPlay(TachievementState currentState, TachievementIntent intent){
        if(intent.getUsername() == null || intent.getUsername().isBlank()){
            currentState.setError(ERROR_EMPTY_USERNAME);
            currentState.setCanPlay(false);
            return;
        }
        TabelTachievement table = null;
        try{
            table = new TabelTachievement();
            Tachievement tachievement;
            tachievement = table.getDataByUsername(intent.getUsername());
            if(tachievement == null){
                table.insertData(intent.getUsername(), 0, 0,0);
            }
            currentState.setUsername(intent.getUsername());
            currentState.setCanPlay(true);
            currentState.setError(null);
        }catch (Exception e){
            currentState.setError(e.toString());
            currentState.setCanPlay(false);
        }
        finally {
            if(table != null){
                table.close();
            }
        }
    }

    private void saveData(TachievementState currentState, TachievementIntent intent){
        TabelTachievement table = null;
        try{
            table = new TabelTachievement();
            Tachievement tachievement;
            tachievement = table.getDataByUsername(intent.getUsername());
            if(tachievement == null){
                currentState.setError("Tidak ditemukan username, data error");
                currentState.setCanPlay(false);
                return;
            }
            int totalDestroyer = tachievement.getDestroyer() + intent.getDestroyer();
            int totalFire = tachievement.getFire() + intent.getFire();
            int achievementBaru = Tachievement.hitungAchievement(totalDestroyer, totalFire);
            table.updateData(intent.getUsername(), totalDestroyer, totalFire, achievementBaru);
            loadData(currentState);
        } catch (Exception e) {
            currentState.setError(e.toString());
            currentState.setCanPlay(false);
        }
        finally {
            if(table != null){
                table.close();
            }
        }
    }
}
