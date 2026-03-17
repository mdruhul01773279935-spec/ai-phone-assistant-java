# 🤖 AI Phone Assistant (Java)

A personal AI assistant for **unrooted Android phones** written entirely in **Java**. Understands **English** and **বাংলা** (Bangla) voice commands and controls your phone using **Accessibility Services** — no root needed!

Uses **Google Gemini API** (completely FREE — 1500 requests/day).

## ✨ Features

### 🎤 Voice Control (English + বাংলা)
| Action | English | Bangla |
|--------|---------|--------|
| Open apps | "Open WhatsApp" | "হোয়াটসঅ্যাপ খোলো" |
| Make calls | "Call John" | "জনকে কল করো" |
| Send SMS | "Send message to Mom" | "আম্মাকে মেসেজ পাঠাও" |
| Web search | "Search for recipes" | "রেসিপি খুঁজো" |
| YouTube | "Play music on YouTube" | "ইউটিউবে গান চালাও" |
| Set alarm | "Set alarm for 7 AM" | "সকাল ৭টায় এলার্ম দাও" |
| Volume | "Turn volume up" | "ভলিউম বাড়াও" |
| Flashlight | "Turn on flashlight" | "টর্চ চালু করো" |
| Screenshot | "Take screenshot" | "স্ক্রিনশট নাও" |
| Navigate | "Go back" / "Go home" | "পিছনে যাও" |
| Battery | "Battery level?" | "ব্যাটারি কতটুকু?" |
| Media | "Next song" / "Pause" | "পরের গান" / "থামাও" |

### 📱 Phone Control (NO ROOT!)
- ✅ Open any app
- ✅ Tap buttons, type text on screen
- ✅ Swipe, scroll, navigate
- ✅ Make calls & send SMS
- ✅ WhatsApp, email, Telegram
- ✅ Set alarms & timers
- ✅ Control volume, brightness, flashlight
- ✅ Play/pause media, next/previous track
- ✅ Take screenshots
- ✅ Read screen content

### 💬 Chat Interface
- Beautiful Material 3 chat screen
- Text or voice input
- Conversation history saved locally

### 🫧 Floating Bubble
- Draggable bubble overlay (like Messenger)
- Tap to give voice commands from any app
- Long press to open full app

## 🆓 FREE AI — Google Gemini

This app uses **Google Gemini API** which is **completely free**:
- 15 requests per minute
- 1,500 requests per day
- No credit card needed!

### Get your free API key:
1. Go to 👉 **https://aistudio.google.com/apikey**
2. Sign in with your Google account
3. Click **"Create API Key"**
4. Copy the key (starts with `AIza...`)

## 📋 Requirements
- Android 8.0+ (API 26)
- Google account (for free Gemini API key)
- Internet connection

## 🔨 Building the App

### Option A: Android Studio (on PC)
1. Clone: `git clone https://github.com/YOUR_USERNAME/ai-phone-assistant-java.git`
2. Open in Android Studio
3. Wait for Gradle sync
4. Build → Build APK
5. Transfer APK to phone and install

### Option B: Termux (on phone)
```bash
# Install tools
pkg update -y && pkg install -y git openjdk-17 gradle

# Set Java
export JAVA_HOME=$PREFIX/lib/jvm/java-17-openjdk

# Clone and build
git clone https://github.com/YOUR_USERNAME/ai-phone-assistant-java.git
cd ai-phone-assistant-java
gradle assembleDebug

# Copy APK to Downloads
cp app/build/outputs/apk/debug/app-debug.apk /sdcard/Download/ai-assistant.apk
```
Then install from Downloads folder.

## ⚙️ First-Run Setup

The app guides you through setup on first launch:

### Step 1: Gemini API Key
- Paste your free API key from aistudio.google.com/apikey

### Step 2: Microphone Permission
- Tap Allow when asked

### Step 3: Accessibility Service ⭐ (IMPORTANT)
1. App opens Settings → Accessibility
2. Find **"AI Phone Assistant"**
3. Toggle **ON** → Confirm
4. This lets the AI tap, type, and navigate your phone

### Step 4: Overlay Permission
1. Toggle **"Allow display over other apps"** ON
2. This enables the floating bubble

## 📁 Project Structure (All Java!)
```
app/src/main/java/com/aiphoneassistant/
├── App.java                          # Application class
├── service/
│   ├── AssistantAccessibilityService.java  # Phone control engine
│   ├── FloatingBubbleService.java          # Floating bubble overlay
│   ├── AssistantForegroundService.java     # Keep-alive service
│   └── BootReceiver.java                   # Auto-start on boot
├── actions/
│   ├── ActionDispatcher.java         # Routes commands → actions
│   ├── PhoneActions.java             # Calls, SMS, alarms
│   ├── CommunicationActions.java     # WhatsApp, email, Telegram
│   ├── AppLauncher.java              # App launching (EN + BN)
│   ├── SystemController.java         # Volume, brightness, WiFi
│   └── MediaController.java          # Play/pause, next/prev
├── voice/
│   ├── VoiceRecognitionManager.java  # Android SpeechRecognizer
│   └── TextToSpeechManager.java      # Android TTS
├── ai/
│   ├── GeminiClient.java             # Gemini REST API client
│   ├── IntentClassifier.java         # Command understanding
│   └── PromptBuilder.java            # AI prompts (EN + BN)
├── data/
│   ├── AppDatabase.java              # Room database
│   ├── ConversationDao.java          # Chat history DAO
│   ├── ConversationEntity.java       # Chat message entity
│   └── PrefsManager.java             # SharedPreferences helper
├── model/
│   ├── IntentResult.java             # Parsed command result
│   ├── ChatMessage.java              # Chat message model
│   └── AppInfo.java                  # App info model
├── adapter/
│   └── ChatAdapter.java              # RecyclerView adapter
├── ui/
│   ├── MainActivity.java             # Main chat screen
│   ├── SettingsActivity.java         # Settings
│   └── OnboardingActivity.java       # First-run setup
└── util/
    ├── AppRegistry.java              # App name registry (EN + BN)
    └── Constants.java                # App constants
```

## 🔧 Customization

### Add Custom Apps
Edit `app/src/main/assets/app_registry.json`:
```json
{
  "my_app": {
    "package": "com.example.myapp",
    "aliases": ["my app", "আমার অ্যাপ"]
  }
}
```

## 🔒 Privacy
- Voice processed by Android's built-in SpeechRecognizer (on-device)
- Commands sent to Google Gemini API for understanding (HTTPS encrypted)
- Conversation history stored locally on your phone only
- No tracking, no ads, no data collection
- 100% open source

## ❓ Troubleshooting

**"App keeps stopping in background"**
- Settings → Battery → AI Phone Assistant → Don't optimize
- On Xiaomi/MIUI: Settings → Apps → AI Phone Assistant → Autostart → ON
- On Samsung: Settings → Battery → App power management → Never sleeping apps → Add

**"Accessibility Service turns off"**
- Some phones disable it after restart
- Enable "Auto-start" permission for the app
- The BootReceiver should restart services automatically

**"Voice not recognized"**
- Make sure Google app is installed (provides speech engine)
- Check microphone permission
- Try changing language in Settings

**"Gemini API error"**
- Check your API key is correct
- Make sure you have internet
- Free tier: max 15 requests/minute, 1500/day

## 📜 Tech Stack
| Component | Technology |
|-----------|-----------|
| Language | **Java** |
| UI | XML Layouts + Material 3 |
| AI | Google Gemini API (free) |
| HTTP | OkHttp |
| JSON | Gson |
| Database | Room |
| Voice In | Android SpeechRecognizer |
| Voice Out | Android TextToSpeech |
| Phone Control | Accessibility Service |

## 📄 License
MIT — use however you like.
