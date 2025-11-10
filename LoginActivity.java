package lct.mgame.bingogame;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

/**
 * 登入活動頁面
 * 功能：處理用戶登入驗證，使用SharedPreferences存儲登入資料
 * 作者：你的名字
 * 日期：2024年
 */
public class LoginActivity extends AppCompatActivity {

    // 界面元件聲明
    private EditText usernameEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private SharedPreferences sharedPreferences;

    // 預設登入資料
    private static final String DEFAULT_USERNAME = "Tommy";
    private static final String DEFAULT_PASSWORD = "123456";
    private static final String SHARED_PREFS_NAME = "login.xml";

    /**
     * 活動創建時調用的方法
     * @param savedInstanceState 保存的實例狀態
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login); // 設置佈局文件

        initializeViews(); // 初始化界面元件
        setupLoginButton(); // 設置登入按鈕點擊事件
    }

    /**
     * 初始化所有界面元件
     */
    private void initializeViews() {
        // 獲取界面元件引用
        TextView welcomeText = findViewById(R.id.welcomeText);
        usernameEditText = findViewById(R.id.usernameEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);

        // 初始化SharedPreferences用於存儲登入資料
        sharedPreferences = getSharedPreferences(SHARED_PREFS_NAME, MODE_PRIVATE);
    }

    /**
     * 設置登入按鈕的點擊事件監聽器
     */
    private void setupLoginButton() {
        loginButton.setOnClickListener(v -> {
            // 獲取用戶輸入的用戶名和密碼
            String username = usernameEditText.getText().toString().trim();
            String password = passwordEditText.getText().toString().trim();

            // 驗證登入資料
            if (validateLogin(username, password)) {
                // 登入成功，保存資料並跳轉到主頁面
                saveLoginData(username, password);
                navigateToMainActivity();
            } else {
                // 登入失敗，顯示錯誤對話框
                showErrorDialog();
            }
        });
    }

    /**
     * 驗證用戶名和密碼是否正確
     * @param username 用戶名
     * @param password 密碼
     * @return 驗證結果（true=成功，false=失敗）
     */
    private boolean validateLogin(String username, String password) {
        // 檢查是否與預設資料匹配
        return username.equals(DEFAULT_USERNAME) && password.equals(DEFAULT_PASSWORD);
    }

    /**
     * 保存登入資料到SharedPreferences
     * @param username 用戶名
     * @param password 密碼
     */
    private void saveLoginData(String username, String password) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("username", username); // 保存用戶名
        editor.putString("password", password); // 保存密碼
        editor.putBoolean("isLoggedIn", true); // 設置登入狀態
        editor.apply(); // 提交保存
    }

    /**
     * 跳轉到主活動頁面
     */
    private void navigateToMainActivity() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent); // 啟動主活動
        finish(); // 結束當前登入活動
    }

    /**
     * 顯示登入錯誤對話框
     */
    private void showErrorDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("登入失敗") // 設置對話框標題
                .setMessage("您輸入的資料不正確！請重新輸入！") // 設置錯誤訊息
                .setPositiveButton("確定", (dialog, which) -> {
                    // 點擊確定後清空輸入框
                    usernameEditText.setText("");
                    passwordEditText.setText("");
                    usernameEditText.requestFocus(); // 將焦點設置到用戶名輸入框
                })
                .setCancelable(false) // 禁止點擊外部關閉
                .show(); // 顯示對話框
    }
}