package lct.mgame.bingogame;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * 主遊戲活動頁面
 * 功能：顯示Bingo遊戲主界面，處理遊戲邏輯
 * 作者：你的名字
 * 日期：2024年
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private TextView[][] cells = new TextView[5][5];
    private boolean[][] marked = new boolean[5][5];
    private TextView statusText;
    private Button resetButton;
    private Button historyButton;
    private ImageView configImage;
    private SharedPreferences sharedPreferences;
    private GameDBHelper dbHelper;  // 新增數據庫幫助類
    private int currentRound = 1;   // 新增回合計數器
    private boolean isGameCompleted = false;  // 新增遊戲完成標記

    /**
     * 活動創建時調用的方法
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d(TAG, "onCreate started");

        // 第一步：先檢查登入狀態，再設置佈局
        sharedPreferences = getSharedPreferences("login.xml", MODE_PRIVATE);
        boolean isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false);

        Log.d(TAG, "Login status: " + isLoggedIn);

        if (!isLoggedIn) {
            Log.d(TAG, "User not logged in, redirecting to LoginActivity");
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
            return;
        }

        Log.d(TAG, "User is logged in, setting content view");

        try {
            setContentView(R.layout.activity_main);
            Log.d(TAG, "Content view set successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error setting content view: " + e.getMessage());
            Toast.makeText(this, "佈局加載錯誤", Toast.LENGTH_LONG).show();
            return;
        }

        // 第二步：添加異常處理
        try {
            dbHelper = new GameDBHelper(this);  // 初始化數據庫
            setupToolbar();
            initializeGame();
            setupClickListeners();
            setupConfigButton();
            loadGameSettings();
            Log.d(TAG, "All initialization completed successfully");
        } catch (Exception e) {
            Log.e(TAG, "Initialization error: " + e.getMessage(), e);
            Toast.makeText(this, "初始化錯誤: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    // ... 其他現有方法保持不變（setupToolbar, initializeGame, setupConfigButton等）

    /**
     * 初始化遊戲界面和格子
     */
    private void initializeGame() {
        try {
            statusText = findViewById(R.id.statusText);
            resetButton = findViewById(R.id.resetButton);
            historyButton = findViewById(R.id.historyButton);  // 初始化歷史記錄按鈕

            // 初始化所有格子（現有代碼保持不變）
            int[][] cellIds = {
                    {R.id.cell_00, R.id.cell_01, R.id.cell_02, R.id.cell_03, R.id.cell_04},
                    {R.id.cell_10, R.id.cell_11, R.id.cell_12, R.id.cell_13, R.id.cell_14},
                    {R.id.cell_20, R.id.cell_21, R.id.cell_22, R.id.cell_23, R.id.cell_24},
                    {R.id.cell_30, R.id.cell_31, R.id.cell_32, R.id.cell_33, R.id.cell_34},
                    {R.id.cell_40, R.id.cell_41, R.id.cell_42, R.id.cell_43, R.id.cell_44}
            };

            for (int i = 0; i < 5; i++) {
                for (int j = 0; j < 5; j++) {
                    TextView cell = findViewById(cellIds[i][j]);
                    if (cell != null) {
                        cells[i][j] = cell;
                        marked[i][j] = false;

                        if (i == 2 && j == 2) {
                            marked[i][j] = true;
                            cells[i][j].setBackgroundColor(Color.YELLOW);
                            cells[i][j].setTextColor(Color.BLACK);
                        } else {
                            cells[i][j].setBackgroundColor(Color.WHITE);
                            cells[i][j].setTextColor(Color.BLACK);
                        }
                    }
                }
            }

            isGameCompleted = false;  // 重置遊戲完成狀態
        } catch (Exception e) {
            Log.e(TAG, "Game initialization error: " + e.getMessage());
            throw e;
        }
    }

    /**
     * 設置點擊監聽器
     */
    private void setupClickListeners() {
        try {
            // 為每個可點擊的格子設置點擊監聽器
            for (int i = 0; i < 5; i++) {
                for (int j = 0; j < 5; j++) {
                    final int row = i;
                    final int col = j;

                    if (i == 2 && j == 2) continue;

                    if (cells[i][j] != null) {
                        cells[i][j].setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (!isGameCompleted) {  // 只有遊戲未完成時才能點擊
                                    markCell(row, col);
                                } else {
                                    Toast.makeText(MainActivity.this, "遊戲已完成，請重新開始", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
                    }
                }
            }

            // 重新開始按鈕
            if (resetButton != null) {
                resetButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        resetGame();
                    }
                });
            }

            // 歷史記錄按鈕
            if (historyButton != null) {
                historyButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
                        startActivity(intent);
                        Log.d(TAG, "Navigating to HistoryActivity");
                    }
                });
            }
        } catch (Exception e) {
            Log.e(TAG, "Click listeners setup error: " + e.getMessage());
        }
    }

    /**
     * 檢查是否達成Bingo連線 - 修改此方法添加保存記錄
     */
    private void checkBingo() {
        int bingoCount = 0;

        // 檢查行
        for (int i = 0; i < 5; i++) {
            boolean rowBingo = true;
            for (int j = 0; j < 5; j++) {
                if (!marked[i][j]) {
                    rowBingo = false;
                    break;
                }
            }
            if (rowBingo) bingoCount++;
        }

        // 檢查列
        for (int j = 0; j < 5; j++) {
            boolean colBingo = true;
            for (int i = 0; i < 5; i++) {
                if (!marked[i][j]) {
                    colBingo = false;
                    break;
                }
            }
            if (colBingo) bingoCount++;
        }

        // 檢查對角線
        boolean diag1Bingo = true;
        boolean diag2Bingo = true;
        for (int i = 0; i < 5; i++) {
            if (!marked[i][i]) diag1Bingo = false;
            if (!marked[i][4 - i]) diag2Bingo = false;
        }
        if (diag1Bingo) bingoCount++;
        if (diag2Bingo) bingoCount++;

        // 更新狀態
        if (statusText != null) {
            if (bingoCount > 0) {
                statusText.setText("BINGO! 完成 " + bingoCount + " 條線！");
                statusText.setTextColor(Color.RED);

                // 保存遊戲記錄到數據庫（只在第一次Bingo時保存）
                if (!isGameCompleted) {
                    saveGameRecord(bingoCount);
                    isGameCompleted = true;
                }

                // 顯示Bingo慶祝訊息
                if (bingoCount >= 3) {
                    Toast.makeText(this, "🎉 太厲害了！完成 " + bingoCount + " 條Bingo線！", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "恭喜！完成 " + bingoCount + " 條Bingo線！", Toast.LENGTH_LONG).show();
                }
            } else {
                statusText.setText("點擊格子標記，連成一線即Bingo！");
                statusText.setTextColor(Color.DKGRAY);
            }
        }
    }

    /**
     * 保存遊戲記錄到SQLite數據庫
     * @param bingoCount 完成的Bingo線數量
     */
    private void saveGameRecord(int bingoCount) {
        try {
            String username = sharedPreferences.getString("username", "未知用戶");

            // 獲取Bingo的五個數字（這裡獲取第一條完成的Bingo線的數字）
            String[] bingoNumbers = getBingoNumbers();

            // 保存到數據庫
            long result = dbHelper.addGameRecord(username, currentRound, bingoNumbers);

            if (result != -1) {
                Log.d(TAG, "遊戲記錄保存成功，記錄ID: " + result);
                Toast.makeText(this, "遊戲記錄已保存！", Toast.LENGTH_SHORT).show();

                // 增加回合數
                currentRound++;
            } else {
                Log.e(TAG, "遊戲記錄保存失敗");
                Toast.makeText(this, "遊戲記錄保存失敗", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Log.e(TAG, "保存遊戲記錄時發生錯誤: " + e.getMessage());
            Toast.makeText(this, "保存記錄時發生錯誤", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 獲取Bingo的數字（獲取第一條完成的Bingo線的數字）
     * @return Bingo數字數組
     */
    private String[] getBingoNumbers() {
        String[] numbers = new String[5];

        // 查找第一條完成的Bingo線
        // 檢查行
        for (int i = 0; i < 5; i++) {
            boolean rowBingo = true;
            for (int j = 0; j < 5; j++) {
                if (!marked[i][j]) {
                    rowBingo = false;
                    break;
                }
            }
            if (rowBingo) {
                // 獲取這一行的數字
                for (int j = 0; j < 5; j++) {
                    numbers[j] = cells[i][j].getText().toString();
                }
                return numbers;
            }
        }

        // 如果沒有找到完成的Bingo線，返回當前標記的格子數字
        int index = 0;
        for (int i = 0; i < 5 && index < 5; i++) {
            for (int j = 0; j < 5 && index < 5; j++) {
                if (marked[i][j] && !(i == 2 && j == 2)) { // 跳過FREE格子
                    numbers[index] = cells[i][j].getText().toString();
                    index++;
                }
            }
        }

        return numbers;
    }

    /**
     * 重置遊戲
     */
    private void resetGame() {
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                marked[i][j] = false;
                if (cells[i][j] != null) {
                    cells[i][j].setBackgroundColor(Color.WHITE);
                    cells[i][j].setTextColor(Color.BLACK);

                    if (i == 2 && j == 2) {
                        marked[i][j] = true;
                        cells[i][j].setBackgroundColor(Color.YELLOW);
                        cells[i][j].setTextColor(Color.BLACK);
                    }
                }
            }
        }

        if (statusText != null) {
            statusText.setText("遊戲已重置！點擊格子開始遊戲");
            statusText.setTextColor(Color.DKGRAY);
        }

        // 重置遊戲完成狀態
        isGameCompleted = false;

        Toast.makeText(this, "遊戲已重新開始", Toast.LENGTH_SHORT).show();
    }
    /**
     * 設置頂部工具欄
     */
    private void setupToolbar() {
        try {
            Toolbar toolbar = findViewById(R.id.toolbar);
            if (toolbar != null) {
                setSupportActionBar(toolbar);

                // 顯示當前用戶名
                String username = sharedPreferences.getString("username", "玩家");
                TextView titleText = findViewById(R.id.titleText);
                if (titleText != null) {
                    titleText.setText("BINGO - " + username);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Toolbar setup error: " + e.getMessage());
        }
    }

    /**
     * 設置設定按鈕的點擊事件
     */
    private void setupConfigButton() {
        try {
            configImage = findViewById(R.id.configImage);
            if (configImage != null) {
                configImage.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        // 跳轉到設定頁面
                        Intent intent = new Intent(MainActivity.this, ConfigActivity.class);
                        startActivity(intent);
                        Log.d(TAG, "Navigating to ConfigActivity");
                    }
                });
                Log.d(TAG, "Config button setup successfully");
            } else {
                Log.e(TAG, "Config ImageView not found");
            }
        } catch (Exception e) {
            Log.e(TAG, "Config button setup error: " + e.getMessage());
            Toast.makeText(this, "設定按鈕初始化錯誤", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 標記或取消標記格子
     * @param row 行索引
     * @param col 列索引
     */
    private void markCell(int row, int col) {
        if (marked[row][col]) {
            // 如果已經標記，取消標記
            marked[row][col] = false;
            cells[row][col].setBackgroundColor(Color.WHITE);
            cells[row][col].setTextColor(Color.BLACK);
        } else {
            // 標記格子
            marked[row][col] = true;
            cells[row][col].setBackgroundColor(Color.GREEN);
            cells[row][col].setTextColor(Color.WHITE);

            // 根據設定播放音效或震動
            applyGameEffects();
        }

        // 檢查是否Bingo
        checkBingo();
    }

    /**
     * 應用遊戲效果（音效、震動）
     */
    private void applyGameEffects() {
        boolean soundEnabled = sharedPreferences.getBoolean("soundEnabled", true);
        boolean vibrationEnabled = sharedPreferences.getBoolean("vibrationEnabled", true);

        // 這裡可以添加音效和震動的代碼
        if (soundEnabled) {
            // 播放點擊音效
            Toast.makeText(this, "✓", Toast.LENGTH_SHORT).show();
        }

        if (vibrationEnabled) {
            // 觸發震動（需要權限）
            // Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
            // if (vibrator != null && vibrator.hasVibrator()) {
            //     vibrator.vibrate(50);
            // }
        }
    }

    /**
     * 加載遊戲設定
     */
    private void loadGameSettings() {
        try {
            // 加載遊戲設定
            boolean soundEnabled = sharedPreferences.getBoolean("soundEnabled", true);
            boolean vibrationEnabled = sharedPreferences.getBoolean("vibrationEnabled", true);
            String difficulty = sharedPreferences.getString("difficulty", "medium");

            // 根據難度調整遊戲顯示
            if (statusText != null) {
                switch (difficulty) {
                    case "easy":
                        statusText.setText("當前難度: 簡單 - 點擊格子開始遊戲");
                        break;
                    case "hard":
                        statusText.setText("當前難度: 困難 - 點擊格子開始遊戲");
                        break;
                    default:
                        statusText.setText("當前難度: 普通 - 點擊格子開始遊戲");
                        break;
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Load game settings error: " + e.getMessage());
        }
    }

    /**
     * 活動恢復時調用的方法
     */
    @Override
    protected void onResume() {
        super.onResume();
        // 當從設定頁面返回時，重新加載設定和用戶名
        loadGameSettings();
        setupToolbar(); // 刷新用戶名顯示
    }
    /**
     * 活動銷毀時調用的方法
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 關閉數據庫連接
        if (dbHelper != null) {
            dbHelper.close();
        }
    }

    // ... 其他現有方法保持不變（applyGameEffects, loadGameSettings, onResume等）
}