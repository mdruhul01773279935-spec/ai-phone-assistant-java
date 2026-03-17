package com.aiphoneassistant.ui;

import android.Manifest;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.accessibility.AccessibilityManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.aiphoneassistant.R;
import com.aiphoneassistant.data.PrefsManager;

import java.util.List;

/**
 * OnboardingActivity - Step-by-step first-run setup.
 * Guides user through:
 * 1. Welcome + API key
 * 2. Microphone permission
 * 3. Accessibility Service
 * 4. Overlay permission
 * 5. Ready to go!
 */
public class OnboardingActivity extends AppCompatActivity {

    private static final int MIC_PERMISSION_CODE = 100;

    private PrefsManager prefs;
    private int currentStep = 0;

    // Views for each step
    private TextView stepTitle;
    private TextView stepDescription;
    private EditText apiKeyInput;
    private Button actionButton;
    private Button skipButton;
    private TextView stepIndicator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        prefs = new PrefsManager(this);

        initViews();
        showStep(0);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh current step status (permissions might have changed)
        updateStepStatus();
    }

    private void initViews() {
        stepTitle = findViewById(R.id.onboarding_title);
        stepDescription = findViewById(R.id.onboarding_description);
        apiKeyInput = findViewById(R.id.onboarding_api_key_input);
        actionButton = findViewById(R.id.onboarding_action_btn);
        skipButton = findViewById(R.id.onboarding_skip_btn);
        stepIndicator = findViewById(R.id.step_indicator);

        skipButton.setOnClickListener(v -> nextStep());
    }

    private void showStep(int step) {
        currentStep = step;
        // Hide API key input by default
        apiKeyInput.setVisibility(android.view.View.GONE);
        skipButton.setVisibility(android.view.View.VISIBLE);

        stepIndicator.setText("Step " + (step + 1) + " of 5");

        switch (step) {
            case 0: // Welcome + API Key
                stepTitle.setText("Welcome! 👋");
                stepDescription.setText(
                        "Let's set up your AI assistant.\n\n" +
                        "First, you need a free Gemini API key.\n" +
                        "Get it from: aistudio.google.com/apikey\n\n" +
                        "Paste your API key below:"
                );
                apiKeyInput.setVisibility(android.view.View.VISIBLE);
                String existing = prefs.getGeminiApiKey();
                if (existing != null) apiKeyInput.setText(existing);
                actionButton.setText("Save & Continue");
                actionButton.setOnClickListener(v -> {
                    String key = apiKeyInput.getText().toString().trim();
                    if (key.isEmpty()) {
                        Toast.makeText(this, "Please enter your API key", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    prefs.setGeminiApiKey(key);
                    nextStep();
                });
                skipButton.setVisibility(android.view.View.GONE);
                break;

            case 1: // Microphone permission
                stepTitle.setText("Microphone 🎤");
                stepDescription.setText(
                        "The assistant needs microphone access to hear your voice commands.\n\n" +
                        "This is used ONLY for voice recognition — nothing is recorded or stored."
                );
                boolean micGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                        == PackageManager.PERMISSION_GRANTED;
                actionButton.setText(micGranted ? "✅ Already Enabled — Next" : "Allow Microphone");
                actionButton.setOnClickListener(v -> {
                    if (micGranted) {
                        nextStep();
                    } else {
                        ActivityCompat.requestPermissions(this,
                                new String[]{Manifest.permission.RECORD_AUDIO}, MIC_PERMISSION_CODE);
                    }
                });
                break;

            case 2: // Accessibility Service
                stepTitle.setText("Accessibility Service ⭐");
                stepDescription.setText(
                        "This is the KEY permission that lets the assistant control your phone.\n\n" +
                        "It allows the assistant to:\n" +
                        "• Read text on your screen\n" +
                        "• Tap buttons and type text\n" +
                        "• Navigate between apps\n" +
                        "• Take screenshots\n\n" +
                        "The assistant ONLY acts when you give a command."
                );
                boolean accEnabled = isAccessibilityServiceEnabled();
                actionButton.setText(accEnabled ? "✅ Already Enabled — Next" : "Enable Accessibility");
                actionButton.setOnClickListener(v -> {
                    if (accEnabled) {
                        nextStep();
                    } else {
                        Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
                        startActivity(intent);
                        Toast.makeText(this, "Find 'AI Phone Assistant' and turn it ON", Toast.LENGTH_LONG).show();
                    }
                });
                break;

            case 3: // Overlay permission
                stepTitle.setText("Floating Bubble 🫧");
                stepDescription.setText(
                        "This allows the assistant bubble to float on top of other apps.\n\n" +
                        "You can tap the bubble anytime to give a voice command, " +
                        "even when using other apps!"
                );
                boolean overlayEnabled = Settings.canDrawOverlays(this);
                actionButton.setText(overlayEnabled ? "✅ Already Enabled — Next" : "Enable Overlay");
                actionButton.setOnClickListener(v -> {
                    if (overlayEnabled) {
                        nextStep();
                    } else {
                        Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:" + getPackageName()));
                        startActivity(intent);
                    }
                });
                break;

            case 4: // Ready!
                stepTitle.setText("You're All Set! 🎉");
                stepDescription.setText(
                        "Your AI assistant is ready!\n\n" +
                        "Try saying:\n" +
                        "🇬🇧 \"Open WhatsApp\"\n" +
                        "🇧🇩 \"হোয়াটসঅ্যাপ খোলো\"\n\n" +
                        "Tap the floating bubble or use the chat to give commands."
                );
                actionButton.setText("Let's Go! 🚀");
                actionButton.setOnClickListener(v -> {
                    prefs.setOnboardingCompleted(true);
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                });
                skipButton.setVisibility(android.view.View.GONE);
                break;
        }
    }

    private void nextStep() {
        if (currentStep < 4) {
            showStep(currentStep + 1);
        }
    }

    private void updateStepStatus() {
        // Refresh the current step to update button text
        showStep(currentStep);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == MIC_PERMISSION_CODE) {
            if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Microphone enabled! ✅", Toast.LENGTH_SHORT).show();
                nextStep();
            } else {
                Toast.makeText(this, "Microphone permission is needed for voice commands", Toast.LENGTH_LONG).show();
            }
        }
    }

    private boolean isAccessibilityServiceEnabled() {
        AccessibilityManager am = (AccessibilityManager) getSystemService(Context.ACCESSIBILITY_SERVICE);
        List<AccessibilityServiceInfo> services =
                am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK);
        for (AccessibilityServiceInfo info : services) {
            if (info.getResolveInfo().serviceInfo.packageName.equals(getPackageName())) {
                return true;
            }
        }
        return false;
    }
}
