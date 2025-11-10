package lct.mgame.bingogame;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ConfigActivity extends AppCompatActivity {

    private SharedPreferences sharedPreferences;
    private CheckBox soundCheckBox;
    private CheckBox vibrationCheckBox;
    private RadioGroup difficultyRadioGroup;
    private Button saveConfigButton;
    private Button logoutButton;
    private TextView currentUserText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_config);

        sharedPreferences = getSharedPreferences("BingoPrefs", MODE_PRIVATE);

        initializeViews();
        loadConfigSettings();
        setupButtonListeners();
    }

    private void initializeViews() {
        soundCheckBox = findViewById(R.id.soundCheckBox);
        vibrationCheckBox = findViewById(R.id.vibrationCheckBox);
        difficultyRadioGroup = findViewById(R.id.difficultyRadioGroup);
        saveConfigButton = findViewById(R.id.saveConfigButton);
        logoutButton = findViewById(R.id.logoutButton);
        currentUserText = findViewById(R.id.currentUserText);

        String username = sharedPreferences.getString("username", "未登入");
        currentUserText.setText("當前用戶: " + username);
    }

    private void loadConfigSettings() {
        boolean soundEnabled = sharedPreferences.getBoolean("soundEnabled", true);
        soundCheckBox.setChecked(soundEnabled);

        boolean vibrationEnabled = sharedPreferences.getBoolean("vibrationEnabled", true);
        vibrationCheckBox.setChecked(vibrationEnabled);

        String difficulty = sharedPreferences.getString("difficulty", "medium");
        switch (difficulty) {
            case "easy":
                difficultyRadioGroup.check(R.id.easyRadio);
                break;
            case "hard":
                difficultyRadioGroup.check(R.id.hardRadio);
                break;
            default:
                difficultyRadioGroup.check(R.id.mediumRadio);
                break;
        }
    }

    private void setupButtonListeners() {
        saveConfigButton.setOnClickListener(v -> saveConfig());
        logoutButton.setOnClickListener(v -> logout());
    }

    private void saveConfig() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("soundEnabled", soundCheckBox.isChecked());
        editor.putBoolean("vibrationEnabled", vibrationCheckBox.isChecked());

        String difficulty = "medium";
        int selectedId = difficultyRadioGroup.getCheckedRadioButtonId();
        if (selectedId == R.id.easyRadio) {
            difficulty = "easy";
        } else if (selectedId == R.id.hardRadio) {
            difficulty = "hard";
        }
        editor.putString("difficulty", difficulty);

        editor.apply();
        Toast.makeText(this, "設定已保存！", Toast.LENGTH_SHORT).show();

        // 返回主页面
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void logout() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear(); // 清除所有保存的数据
        editor.apply();

        Toast.makeText(this, "已登出", Toast.LENGTH_SHORT).show();

        // 跳转到登录页面
        Intent intent = new Intent(ConfigActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }
}