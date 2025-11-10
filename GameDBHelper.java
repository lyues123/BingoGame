package lct.mgame.bingogame;  // 修正包名

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

/**
 * 遊戲數據庫幫助類
 * 功能：管理SQLite數據庫的創建、升級和數據操作
 * 作者：你的名字
 * 日期：2024年
 */
public class GameDBHelper extends SQLiteOpenHelper {

    // 數據庫常量定義
    private static final String DATABASE_NAME = "BingoGame.db"; // 數據庫名稱
    private static final int DATABASE_VERSION = 1; // 數據庫版本

    // 表名和列名常量
    private static final String TABLE_GAME_HISTORY = "game_history"; // 遊戲歷史表名
    private static final String COLUMN_ID = "id"; // 主鍵ID
    private static final String COLUMN_USERNAME = "username"; // 用戶名列
    private static final String COLUMN_ROUND_NUMBER = "round_number"; // 回合數列
    private static final String COLUMN_BINGO_NUMBERS = "bingo_numbers"; // Bingo數字列
    private static final String COLUMN_SYSTEM_TIME = "system_time"; // 系統時間列

    /**
     * 數據庫幫助類構造函數
     * @param context 應用上下文
     */
    public GameDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * 創建數據庫時調用的方法
     * @param db SQLite數據庫對象
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        // 創建遊戲歷史表的SQL語句
        String createTableQuery = "CREATE TABLE " + TABLE_GAME_HISTORY + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USERNAME + " TEXT NOT NULL, " +
                COLUMN_ROUND_NUMBER + " INTEGER NOT NULL, " +
                COLUMN_BINGO_NUMBERS + " TEXT NOT NULL, " +
                COLUMN_SYSTEM_TIME + " DATETIME DEFAULT CURRENT_TIMESTAMP" +
                ")";
        db.execSQL(createTableQuery); // 執行創表語句
    }

    /**
     * 升級數據庫時調用的方法
     * @param db SQLite數據庫對象
     * @param oldVersion 舊版本號
     * @param newVersion 新版本號
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 刪除舊表並重新創建（簡單的升級策略）
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GAME_HISTORY);
        onCreate(db);
    }

    /**
     * 添加遊戲記錄到數據庫
     * @param username 用戶名
     * @param roundNumber 回合數
     * @param bingoNumbers Bingo數字數組
     * @return 插入記錄的ID，-1表示插入失敗
     */
    public long addGameRecord(String username, int roundNumber, String[] bingoNumbers) {
        SQLiteDatabase db = this.getWritableDatabase(); // 獲取可寫數據庫

        // 將Bingo數字數組轉換為字符串（用逗號分隔）
        String numbersString = convertArrayToString(bingoNumbers);

        // 創建要插入的數據
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_ROUND_NUMBER, roundNumber);
        values.put(COLUMN_BINGO_NUMBERS, numbersString);

        // 插入數據並返回結果
        long result = db.insert(TABLE_GAME_HISTORY, null, values);
        db.close(); // 關閉數據庫連接
        return result;
    }

    /**
     * 獲取指定用戶的所有遊戲記錄
     * @param username 用戶名
     * @return 遊戲記錄列表
     */
    public List<GameRecord> getGameRecordsByUser(String username) {
        List<GameRecord> records = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase(); // 獲取可讀數據庫

        // 查詢指定用戶的遊戲記錄，按時間降序排列
        String query = "SELECT * FROM " + TABLE_GAME_HISTORY +
                " WHERE " + COLUMN_USERNAME + " = ?" +
                " ORDER BY " + COLUMN_SYSTEM_TIME + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{username});

        // 遍歷查詢結果
        if (cursor.moveToFirst()) {
            do {
                // 從游標中提取數據
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                int roundNumber = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ROUND_NUMBER));
                String bingoNumbers = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_BINGO_NUMBERS));
                String systemTime = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_SYSTEM_TIME));

                // 創建遊戲記錄對象並添加到列表
                GameRecord record = new GameRecord(id, username, roundNumber, bingoNumbers, systemTime);
                records.add(record);
            } while (cursor.moveToNext());
        }

        cursor.close(); // 關閉游標
        db.close(); // 關閉數據庫連接
        return records;
    }

    /**
     * 將字符串數組轉換為逗號分隔的字符串
     * @param array 字符串數組
     * @return 逗號分隔的字符串
     */
    private String convertArrayToString(String[] array) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < array.length; i++) {
            sb.append(array[i]);
            if (i < array.length - 1) {
                sb.append(","); // 添加逗號分隔符
            }
        }
        return sb.toString();
    }

    /**
     * 將逗號分隔的字符串轉換為字符串數組
     * @param str 逗號分隔的字符串
     * @return 字符串數組
     */
    public String[] convertStringToArray(String str) {
        return str.split(","); // 按逗號分割字符串
    }
}

/**
 * 遊戲記錄數據類
 * 用於封裝遊戲歷史記錄的數據
 */
class GameRecord {
    private int id; // 記錄ID
    private String username; // 用戶名
    private int roundNumber; // 回合數
    private String bingoNumbers; // Bingo數字字符串
    private String systemTime; // 系統時間

    /**
     * 遊戲記錄構造函數
     */
    public GameRecord(int id, String username, int roundNumber, String bingoNumbers, String systemTime) {
        this.id = id;
        this.username = username;
        this.roundNumber = roundNumber;
        this.bingoNumbers = bingoNumbers;
        this.systemTime = systemTime;
    }

    // Getter 方法
    public int getId() { return id; }
    public String getUsername() { return username; }
    public int getRoundNumber() { return roundNumber; }
    public String getBingoNumbers() { return bingoNumbers; }
    public String getSystemTime() { return systemTime; }
}