package com.aiphoneassistant.ui;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.accessibility.AccessibilityManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.aiphoneassistant.R;
import com.aiphoneassistant.data.AppDatabase;
import com.aiphoneassistant.data.PrefsManager;

import java.util.List;

/**
 * SettingsActivity - Configure the AI assistant.
 * - Gemini API key
 * - Language preference
 * - Enable/disable services
 * - Clear conversation history
 */
public class SettingsActivity extends AppCompatActivity {

    private PrefsManager prefs;

    private EditText apiKeyInput;
    private Spinner languageSpinner;
    private Switch darkModeSwitch;
    private Button enableAccessibilityBtn;
    private Button enableOverlayBtn;
    private Button clearHistoryBtn;
    private Button saveBtn;
    private TextView accessibilityStatus;
    private TextView overlayStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs = new PrefsManager(this);

        // Setup toolbar with back button
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Settings");
        }

        initViews();
        loadSettings();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateServiceStatuses();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void initViews() {
        apiKeyInput = findViewById(R.id.api_key_input);
        languageSpinner = findViewById(R.id.language_spinner);
        darkModeSwitch = findViewById(R.id.dark_mode_switch);
        enableAccessibilityBtn = findViewById(R.id.btn_enable_accessibility);
        enableOverlayBtn = findViewById(R.id.btn_enable_overlay);
        clearHistoryBtn = findViewById(R.id.btn_clear_history);
        saveBtn = findViewById(R.id.btn_save_settings);
        accessibilityStatus = findViewById(R.id.accessibility_status);
        overlayStatus = findViewById(R.id.overlay_status);

        // Setup language spinner
        String[] languages = {"Auto-detect", "English", "বাংলা (Bangla)"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, languages
        );
        languageSpinner.setAdapter(adapter);
    }

    private void loadSettings() {
        // Load API key
        String apiKey = prefs.getGeminiApiKey();
        if (apiKey != null && !apiKey.isEmpty()) {
            apiKeyInput.setText(apiKey);
        }

        // Load language preference
        String lang = prefs.getLanguagePreference();
        switch (lang) {
            case "en": languageSpinner.setSelection(1); break;
            case "bn": languageSpinner.setSelection(2); break;
            default: languageSpinner.setSelection(0); break;
        }

        // Load dark mode
        darkModeSwitch.setChecked(prefs.isDarkMode());
    }

    private void setupListeners() {
        // Save button
        saveBtn.setOnClickListener(v -> saveSettings());

        // Enable Accessibility Service
        enableAccessibilityBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
            startActivity(intent);
            Toast.makeText(this,
                    "Find 'AI Phone Assistant' and turn it ON",
                    Toast.LENGTH_LONG).show();
        });

        // Enable Overlay permission
        enableOverlayBtn.setOnClickListener(v -> {
            Intent intent = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())
            );
            startActivity(intent);
        });

        // Clear history
        clearHistoryBtn.setOnClickListener(v -> {
            new Thread(() -> {
                AppDatabase.getInstance(this).conversationDao().deleteAll();
                runOnUiThread(() ->
                        Toast.makeText(this, "Conversation history cleared", Toast.LENGTH_SHORT).show()
                );
            }).start();
        });
    }

    private void saveSettings() {
        // Save API key
        String apiKey = apiKeyInput.getText().toString().trim();
        prefs.setGeminiApiKey(apiKey);

        // Save language
        int langPos = languageSpinner.getSelectedItemPosition();
        switch (langPos) {
            case 1: prefs.setLanguagePreference("en"); break;
            case 2: prefs.setLanguagePreference("bn"); break;
            default: prefs.setLanguagePreference("auto"); break;
        }

        // Save dark mode
        prefs.setDarkMode(darkModeSwitch.isChecked());

        Toast.makeText(this, "Settings saved! ✅", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void updateServiceStatuses() {
        // Check Accessibility Service
        boolean accessibilityEnabled = isAccessibilityServiceEnabled();
        accessibilityStatus.setText(accessibilityEnabled ? "✅ Enabled" : "❌ Disabled");
        accessibilityStatus.setTextColor(getColor(
                accessibilityEnabled ? android.R.color.holo_green_dark : android.R.color.holo_red_dark
        ));

        // Check Overlay permission
        boolean overlayEnabled = Settings.canDrawOverlays(this);
        overlayStatus.setText(overlayEnabled ? "✅ Enabled" : "❌ Disabled");
        overlayStatus.setTextColor(getColor(
                overlayEnabled ? android.R.color.holo_green_dark : android.R.color.holo_red_dark
        ));
    }

    private boolean isAccessibilityServiceEnabled() {
        AccessibilityManager am = (AccessibilityManager) getSystemService(Context.ACCESSIBILITY_SERVICE);
        List<AccessibilityServiceInfo> enabledServices =
                am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK);

        for (AccessibilityServiceInfo info : enabledServices) {
            if (info.getResolveInfo().serviceInfo.packageName.equals(getPackageName())) {
                return true;
            }
        }
        return false;
    }
}
