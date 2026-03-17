package com.aiphoneassistant.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.aiphoneassistant.App;
import com.aiphoneassistant.R;
import com.aiphoneassistant.actions.ActionDispatcher;
import com.aiphoneassistant.adapter.ChatAdapter;
import com.aiphoneassistant.ai.IntentClassifier;
import com.aiphoneassistant.data.ConversationDao;
import com.aiphoneassistant.data.ConversationEntity;
import com.aiphoneassistant.data.PrefsManager;
import com.aiphoneassistant.databinding.ActivityMainBinding;
import com.aiphoneassistant.model.ChatMessage;
import com.aiphoneassistant.model.IntentResult;
import com.aiphoneassistant.util.Constants;
import com.aiphoneassistant.voice.TextToSpeechManager;
import com.aiphoneassistant.voice.VoiceRecognitionManager;
import com.google.gson.Gson;

import java.util.List;

/**
 * Main activity with chat interface
 */
public class MainActivity extends AppCompatActivity {
    
    private ActivityMainBinding binding;
    private ChatAdapter chatAdapter;
    private PrefsManager prefsManager;
    private ConversationDao conversationDao;
    
    // Voice and AI components
    private VoiceRecognitionManager voiceManager;
    private TextToSpeechManager ttsManager;
    private IntentClassifier intentClassifier;
    private ActionDispatcher actionDispatcher;
    
    private boolean isListening = false;
    private boolean isProcessing = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize components
        initializeComponents();
        setupUI();
        loadConversationHistory();
        
        // Check first run
        if (prefsManager.isFirstRun()) {
            startOnboarding();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (voiceManager != null) {
            voiceManager.destroy();
        }
        if (ttsManager != null) {
            ttsManager.shutdown();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Initialize app components
     */
    private void initializeComponents() {
        prefsManager = App.getInstance().getPrefsManager();
        conversationDao = App.getInstance().getDatabase().conversationDao();
        
        // Initialize voice components
        voiceManager = new VoiceRecognitionManager(this);
        ttsManager = new TextToSpeechManager(this);
        
        // Initialize AI components
        intentClassifier = new IntentClassifier();
        actionDispatcher = new ActionDispatcher(this);
    }

    /**
     * Setup UI components and listeners
     */
    private void setupUI() {
        setSupportActionBar(binding.toolbar);
        
        // Setup RecyclerView
        chatAdapter = new ChatAdapter();
        binding.recyclerViewChat.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewChat.setAdapter(chatAdapter);
        
        // Setup input listeners
        setupInputListeners();
        
        // Setup voice button
        binding.buttonVoice.setOnClickListener(v -> {
            if (isListening) {
                stopVoiceInput();
            } else {
                startVoiceInput();
            }
        });
        
        // Setup send button
        binding.buttonSend.setOnClickListener(v -> sendTextMessage());
        
        // Setup floating bubble toggle
        binding.fabBubble.setOnClickListener(v -> toggleFloatingBubble());
        
        updateEmptyState();
    }

    /**
     * Setup input field listeners
     */
    private void setupInputListeners() {
        binding.editTextMessage.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.buttonSend.setEnabled(s.toString().trim().length() > 0);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
        
        binding.editTextMessage.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEND) {
                sendTextMessage();
                return true;
            }
            return false;
        });
    }

    /**
     * Load conversation history from database
     */
    private void loadConversationHistory() {
        new Thread(() -> {
            try {
                List<ConversationEntity> entities = conversationDao.getRecentConversations(20);
                
                // Convert to ChatMessages
                for (ConversationEntity entity : entities) {
                    ChatMessage message = new ChatMessage(entity.getMessage(), entity.getType(), entity.getTimestamp());
                    runOnUiThread(() -> chatAdapter.addMessage(message));
                }
                
                runOnUiThread(this::updateEmptyState);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    /**
     * Start voice input
     */
    private void startVoiceInput() {
        if (!checkMicrophonePermission()) {
            requestMicrophonePermission();
            return;
        }

        if (isProcessing) {
            Toast.makeText(this, "Please wait for current request to finish", Toast.LENGTH_SHORT).show();
            return;
        }

        String language = prefsManager.getLanguage();
        voiceManager.startListening(language, new VoiceRecognitionManager.VoiceRecognitionListener() {
            @Override
            public void onListeningStarted() {
                runOnUiThread(() -> {
                    isListening = true;
                    binding.buttonVoice.setIcon(ContextCompat.getDrawable(MainActivity.this, R.drawable.ic_mic));
                    binding.cardVoiceIndicator.setVisibility(View.VISIBLE);
                    binding.textVoiceStatus.setText(R.string.listening);
                });
            }

            @Override
            public void onVoiceDetected() {
                runOnUiThread(() -> {
                    binding.textVoiceStatus.setText("Voice detected...");
                });
            }

            @Override
            public void onSpeechRecognized(String text) {
                runOnUiThread(() -> {
                    isListening = false;
                    binding.cardVoiceIndicator.setVisibility(View.GONE);
                    binding.buttonVoice.setIcon(ContextCompat.getDrawable(MainActivity.this, R.drawable.ic_mic));
                    
                    if (text != null && !text.trim().isEmpty()) {
                        processUserMessage(text.trim());
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    isListening = false;
                    binding.cardVoiceIndicator.setVisibility(View.GONE);
                    binding.buttonVoice.setIcon(ContextCompat.getDrawable(MainActivity.this, R.drawable.ic_mic));
                    Toast.makeText(MainActivity.this, "Voice error: " + error, Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onListeningStopped() {
                runOnUiThread(() -> {
                    isListening = false;
                    binding.cardVoiceIndicator.setVisibility(View.GONE);
                    binding.buttonVoice.setIcon(ContextCompat.getDrawable(MainActivity.this, R.drawable.ic_mic));
                });
            }
        });
    }

    /**
     * Stop voice input
     */
    private void stopVoiceInput() {
        if (voiceManager != null) {
            voiceManager.stopListening();
        }
    }

    /**
     * Send text message
     */
    private void sendTextMessage() {
        String message = binding.editTextMessage.getText().toString().trim();
        if (message.isEmpty()) {
            return;
        }

        binding.editTextMessage.setText("");
        processUserMessage(message);
    }

    /**
     * Process user message (voice or text)
     * @param message User's message
     */
    private void processUserMessage(String message) {
        if (isProcessing) {
            return;
        }

        // Add user message to chat
        ChatMessage userMessage = new ChatMessage(message, ChatMessage.TYPE_USER);
        chatAdapter.addMessage(userMessage);
        scrollToBottom();
        updateEmptyState();

        // Save to database
        saveMessageToDatabase(message, ChatMessage.TYPE_USER, null, null);

        // Check API key
        if (!prefsManager.hasApiKey()) {
            showAssistantMessage(getString(R.string.error_api_key_required));
            return;
        }

        // Show processing indicator
        isProcessing = true;
        ChatMessage processingMessage = new ChatMessage("", ChatMessage.TYPE_ASSISTANT);
        processingMessage.setProcessing(true);
        chatAdapter.addMessage(processingMessage);
        scrollToBottom();

        // Classify intent
        classifyAndExecuteIntent(message);
    }

    /**
     * Classify user intent and execute action
     * @param userMessage User's message
     */
    private void classifyAndExecuteIntent(String userMessage) {
        new Thread(() -> {
            try {
                // Get conversation context
                List<ConversationEntity> context = conversationDao.getConversationsForContext(Constants.GEMINI_CONTEXT_MESSAGES);

                intentClassifier.classifyIntent(userMessage, prefsManager.getGeminiApiKey(), context,
                        new IntentClassifier.ClassificationCallback() {
                            @Override
                            public void onIntentClassified(IntentResult result) {
                                runOnUiThread(() -> {
                                    isProcessing = false;
                                    
                                    // Remove processing message
                                    if (chatAdapter.getLastMessage() != null && chatAdapter.getLastMessage().isProcessing()) {
                                        chatAdapter.updateLastMessage(new ChatMessage("", ChatMessage.TYPE_ASSISTANT));
                                    }

                                    // Get localized response
                                    boolean preferBangla = Constants.LANG_BANGLA.equals(prefsManager.getLanguage());
                                    String response = result.getLocalizedReply(preferBangla);
                                    
                                    // Show response
                                    if (response != null && !response.trim().isEmpty()) {
                                        showAssistantMessage(response);
                                        speakResponse(response, preferBangla);
                                    }

                                    // Execute action
                                    executeAction(result);
                                });
                            }

                            @Override
                            public void onError(String error) {
                                runOnUiThread(() -> {
                                    isProcessing = false;
                                    
                                    // Remove processing message
                                    if (chatAdapter.getLastMessage() != null && chatAdapter.getLastMessage().isProcessing()) {
                                        chatAdapter.updateLastMessage(new ChatMessage("", ChatMessage.TYPE_ASSISTANT));
                                    }
                                    
                                    showAssistantMessage("Sorry, I couldn't understand that. Please try again.");
                                    Toast.makeText(MainActivity.this, error, Toast.LENGTH_SHORT).show();
                                });
                            }
                        });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    isProcessing = false;
                    showAssistantMessage("Sorry, something went wrong. Please try again.");
                    e.printStackTrace();
                });
            }
        }).start();
    }

    /**
     * Execute classified action
     * @param intentResult Classified intent
     */
    private void executeAction(IntentResult intentResult) {
        if (intentResult == null || Constants.ACTION_UNKNOWN.equals(intentResult.getAction())) {
            return;
        }

        actionDispatcher.executeAction(intentResult, new ActionDispatcher.ActionCallback() {
            @Override
            public void onActionCompleted(boolean success, String message) {
                if (success && message != null && !message.trim().isEmpty()) {
                    // Action provided additional feedback
                    showAssistantMessage(message);
                }
            }

            @Override
            public void onActionError(String error) {
                showAssistantMessage("Sorry, I couldn't complete that action: " + error);
            }
        });
    }

    /**
     * Show assistant message in chat
     * @param message Message to show
     */
    private void showAssistantMessage(String message) {
        ChatMessage assistantMessage = new ChatMessage(message, ChatMessage.TYPE_ASSISTANT);
        chatAdapter.addMessage(assistantMessage);
        scrollToBottom();
        updateEmptyState();

        // Save to database
        saveMessageToDatabase(message, ChatMessage.TYPE_ASSISTANT, null, null);
    }

    /**
     * Speak response using TTS
     * @param text Text to speak
     * @param preferBangla Prefer Bangla language
     */
    private void speakResponse(String text, boolean preferBangla) {
        if (ttsManager != null && text != null && !text.trim().isEmpty()) {
            String language = preferBangla ? Constants.LANG_BANGLA : Constants.LANG_ENGLISH;
            ttsManager.speak(text, language);
        }
    }

    /**
     * Save message to database
     * @param message Message text
     * @param type Message type
     * @param action Action type (can be null)
     * @param params Action parameters (can be null)
     */
    private void saveMessageToDatabase(String message, int type, String action, String params) {
        new Thread(() -> {
            try {
                ConversationEntity entity = new ConversationEntity(message, type, System.currentTimeMillis(), action, params);
                conversationDao.insert(entity);
                
                // Clean up old conversations
                int count = conversationDao.getConversationCount();
                if (count > Constants.MAX_CONVERSATION_HISTORY) {
                    conversationDao.deleteOldConversations(Constants.MAX_CONVERSATION_HISTORY);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    /**
     * Scroll to bottom of chat
     */
    private void scrollToBottom() {
        if (chatAdapter.getItemCount() > 0) {
            binding.recyclerViewChat.smoothScrollToPosition(chatAdapter.getItemCount() - 1);
        }
    }

    /**
     * Update empty state visibility
     */
    private void updateEmptyState() {
        boolean isEmpty = chatAdapter.getItemCount() == 0;
        binding.layoutEmptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }

    /**
     * Toggle floating bubble
     */
    private void toggleFloatingBubble() {
        // TODO: Implement floating bubble service
        Toast.makeText(this, "Floating bubble feature coming soon!", Toast.LENGTH_SHORT).show();
    }

    /**
     * Start onboarding flow
     */
    private void startOnboarding() {
        Intent intent = new Intent(this, OnboardingActivity.class);
        startActivity(intent);
    }

    /**
     * Check microphone permission
     */
    private boolean checkMicrophonePermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) 
                == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Request microphone permission
     */
    private void requestMicrophonePermission() {
        ActivityCompat.requestPermissions(this, 
                new String[]{Manifest.permission.RECORD_AUDIO}, 
                Constants.REQUEST_MICROPHONE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == Constants.REQUEST_MICROPHONE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Microphone permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Microphone permission required for voice input", Toast.LENGTH_SHORT).show();
            }
        }
    }
}