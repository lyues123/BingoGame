package lct.mgame.bingogame;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

/**
 * 歷史記錄活動頁面
 * 功能：顯示用戶的遊戲歷史記錄從SQLite數據庫
 */
public class HistoryActivity extends AppCompatActivity {

    private ListView historyListView;
    private GameDBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        historyListView = findViewById(R.id.historyListView);
        dbHelper = new GameDBHelper(this);

        loadGameHistory();
    }

    private void loadGameHistory() {
        String username = getSharedPreferences("login.xml", MODE_PRIVATE)
                .getString("username", "未知用戶");

        List<GameRecord> records = dbHelper.getGameRecordsByUser(username);

        if (records.isEmpty()) {
            Toast.makeText(this, "暫無遊戲記錄", Toast.LENGTH_SHORT).show();
        } else {
            String[] historyItems = new String[records.size()];
            for (int i = 0; i < records.size(); i++) {
                GameRecord record = records.get(i);
                historyItems[i] = "回合 " + record.getRoundNumber() +
                        " - Bingo數字: " + record.getBingoNumbers() +
                        " - 時間: " + record.getSystemTime();
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this, android.R.layout.simple_list_item_1, historyItems);
            historyListView.setAdapter(adapter);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}