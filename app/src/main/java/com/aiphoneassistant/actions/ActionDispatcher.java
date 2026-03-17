package com.aiphoneassistant.actions;

import android.content.Context;
import android.util.Log;

import com.aiphoneassistant.model.IntentResult;
import com.aiphoneassistant.util.Constants;
import com.aiphoneassistant.service.AssistantAccessibilityService;

/**
 * Dispatches actions based on classified intents
 */
public class ActionDispatcher {
    private static final String TAG = "ActionDispatcher";
    
    private final Context context;
    private final PhoneActions phoneActions;
    private final AppLauncher appLauncher;
    private final SystemController systemController;
    private final MediaController mediaController;
    private final CommunicationActions communicationActions;

    /**
     * Interface for action execution callbacks
     */
    public interface ActionCallback {
        void onActionCompleted(boolean success, String message);
        void onActionError(String error);
    }

    public ActionDispatcher(Context context) {
        this.context = context;
        this.phoneActions = new PhoneActions(context);
        this.appLauncher = new AppLauncher(context);
        this.systemController = new SystemController(context);
        this.mediaController = new MediaController(context);
        this.communicationActions = new CommunicationActions(context);
    }

    /**
     * Execute action based on intent result
     * @param intentResult Classified intent from AI
     * @param callback Result callback
     */
    public void executeAction(IntentResult intentResult, ActionCallback callback) {
        if (intentResult == null) {
            if (callback != null) {
                callback.onActionError("No intent to execute");
            }
            return;
        }

        String action = intentResult.getAction();
        Log.d(TAG, "Executing action: " + action);

        try {
            boolean success = false;
            String message = "";

            switch (action) {
                case Constants.ACTION_OPEN_APP:
                    success = executeOpenApp(intentResult);
                    message = success ? "App opened successfully" : "Failed to open app";
                    break;

                case Constants.ACTION_MAKE_CALL:
                    success = executeMakeCall(intentResult);
                    message = success ? "Call initiated" : "Failed to make call";
                    break;

                case Constants.ACTION_SEND_SMS:
                    success = executeSendSMS(intentResult);
                    message = success ? "SMS composer opened" : "Failed to open SMS";
                    break;

                case Constants.ACTION_SEND_EMAIL:
                    success = executeSendEmail(intentResult);
                    message = success ? "Email composer opened" : "Failed to open email";
                    break;

                case Constants.ACTION_SET_ALARM:
                    success = executeSetAlarm(intentResult);
                    message = success ? "Alarm set" : "Failed to set alarm";
                    break;

                case Constants.ACTION_SET_TIMER:
                    success = executeSetTimer(intentResult);
                    message = success ? "Timer set" : "Failed to set timer";
                    break;

                case Constants.ACTION_SEARCH_WEB:
                    success = executeSearchWeb(intentResult);
                    message = success ? "Web search opened" : "Failed to search web";
                    break;

                case Constants.ACTION_TAKE_SCREENSHOT:
                    success = executeTakeScreenshot(intentResult);
                    message = success ? "Screenshot taken" : "Failed to take screenshot";
                    break;

                case Constants.ACTION_TOGGLE_FLASHLIGHT:
                    success = executeToggleFlashlight(intentResult);
                    message = success ? "Flashlight toggled" : "Failed to toggle flashlight";
                    break;

                case Constants.ACTION_SET_BRIGHTNESS:
                    success = executeSetBrightness(intentResult);
                    message = success ? "Brightness set" : "Failed to set brightness";
                    break;

                case Constants.ACTION_SET_VOLUME:
                    success = executeSetVolume(intentResult);
                    message = success ? "Volume set" : "Failed to set volume";
                    break;

                case Constants.ACTION_MEDIA_CONTROL:
                    success = executeMediaControl(intentResult);
                    message = success ? "Media control executed" : "Failed to control media";
                    break;

                case Constants.ACTION_NAVIGATION:
                    success = executeNavigation(intentResult);
                    message = success ? "Navigation executed" : "Failed to navigate";
                    break;

                case Constants.ACTION_SYSTEM_SETTING:
                    success = executeSystemSetting(intentResult);
                    message = success ? "System setting changed" : "Failed to change setting";
                    break;

                case Constants.ACTION_GET_INFO:
                    success = executeGetInfo(intentResult, callback);
                    // Message is handled in executeGetInfo
                    return;

                case Constants.ACTION_UNKNOWN:
                default:
                    success = false;
                    message = "Unknown or unsupported action";
                    break;
            }

            if (callback != null) {
                if (success) {
                    callback.onActionCompleted(true, message);
                } else {
                    callback.onActionError(message);
                }
            }

        } catch (Exception e) {
            Log.e(TAG, "Error executing action: " + action, e);
            if (callback != null) {
                callback.onActionError("Action execution failed: " + e.getMessage());
            }
        }
    }

    /**
     * Execute open app action
     * @param intent Intent result
     * @return true if successful
     */
    private boolean executeOpenApp(IntentResult intent) {
        String appName = intent.getStringParam("app");
        if (appName == null || appName.trim().isEmpty()) {
            Log.w(TAG, "No app name specified");
            return false;
        }

        return appLauncher.openApp(appName);
    }

    /**
     * Execute make call action
     * @param intent Intent result
     * @return true if successful
     */
    private boolean executeMakeCall(IntentResult intent) {
        String number = intent.getStringParam("number");
        String contact = intent.getStringParam("contact");

        if (number != null && !number.trim().isEmpty()) {
            return phoneActions.makeCall(number);
        } else if (contact != null && !contact.trim().isEmpty()) {
            return communicationActions.callContact(contact);
        }

        Log.w(TAG, "No number or contact specified for call");
        return false;
    }

    /**
     * Execute send SMS action
     * @param intent Intent result
     * @return true if successful
     */
    private boolean executeSendSMS(IntentResult intent) {
        String number = intent.getStringParam("number");
        String contact = intent.getStringParam("contact");
        String message = intent.getStringParam("message");

        if (number != null && !number.trim().isEmpty()) {
            return phoneActions.sendSMS(number, message);
        } else if (contact != null && !contact.trim().isEmpty()) {
            return communicationActions.sendSMSToContact(contact, message);
        }

        Log.w(TAG, "No number or contact specified for SMS");
        return false;
    }

    /**
     * Execute send email action
     * @param intent Intent result
     * @return true if successful
     */
    private boolean executeSendEmail(IntentResult intent) {
        String to = intent.getStringParam("to");
        String subject = intent.getStringParam("subject");
        String body = intent.getStringParam("body");

        return phoneActions.sendEmail(to, subject, body);
    }

    /**
     * Execute set alarm action
     * @param intent Intent result
     * @return true if successful
     */
    private boolean executeSetAlarm(IntentResult intent) {
        int hour = intent.getIntParam("hour", -1);
        int minute = intent.getIntParam("minute", 0);
        String label = intent.getStringParam("label");

        if (hour < 0 || hour > 23) {
            Log.w(TAG, "Invalid hour for alarm: " + hour);
            return false;
        }

        return systemController.setAlarm(hour, minute, label);
    }

    /**
     * Execute set timer action
     * @param intent Intent result
     * @return true if successful
     */
    private boolean executeSetTimer(IntentResult intent) {
        int seconds = intent.getIntParam("seconds", -1);
        String label = intent.getStringParam("label");

        if (seconds <= 0) {
            Log.w(TAG, "Invalid duration for timer: " + seconds);
            return false;
        }

        return systemController.setTimer(seconds, label);
    }

    /**
     * Execute web search action
     * @param intent Intent result
     * @return true if successful
     */
    private boolean executeSearchWeb(IntentResult intent) {
        String query = intent.getStringParam("query");
        if (query == null || query.trim().isEmpty()) {
            Log.w(TAG, "No search query specified");
            return false;
        }

        return appLauncher.searchGoogle(query);
    }

    /**
     * Execute take screenshot action
     * @param intent Intent result
     * @return true if successful
     */
    private boolean executeTakeScreenshot(IntentResult intent) {
        // Check if accessibility service is available
        AssistantAccessibilityService service = AssistantAccessibilityService.getInstance();
        if (service != null) {
            // Try to use accessibility service for screenshot
            Log.w(TAG, "Screenshot via accessibility service not implemented yet");
            return false;
        } else {
            // Fallback - inform user about screenshot gesture
            Log.w(TAG, "Accessibility service not available for screenshot");
            return systemController.takeScreenshot();
        }
    }

    /**
     * Execute toggle flashlight action
     * @param intent Intent result
     * @return true if successful
     */
    private boolean executeToggleFlashlight(IntentResult intent) {
        return systemController.toggleFlashlight();
    }

    /**
     * Execute set brightness action
     * @param intent Intent result
     * @return true if successful
     */
    private boolean executeSetBrightness(IntentResult intent) {
        int level = intent.getIntParam("level", -1);
        if (level < 0 || level > 100) {
            Log.w(TAG, "Invalid brightness level: " + level);
            return false;
        }

        return systemController.setBrightness(level);
    }

    /**
     * Execute set volume action
     * @param intent Intent result
     * @return true if successful
     */
    private boolean executeSetVolume(IntentResult intent) {
        int level = intent.getIntParam("level", -1);
        if (level < 0 || level > 100) {
            Log.w(TAG, "Invalid volume level: " + level);
            return false;
        }

        return systemController.setVolume(level);
    }

    /**
     * Execute media control action
     * @param intent Intent result
     * @return true if successful
     */
    private boolean executeMediaControl(IntentResult intent) {
        String command = intent.getStringParam("command");
        if (command == null || command.trim().isEmpty()) {
            Log.w(TAG, "No media command specified");
            return false;
        }

        return mediaController.executeMediaControl(command);
    }

    /**
     * Execute navigation action
     * @param intent Intent result
     * @return true if successful
     */
    private boolean executeNavigation(IntentResult intent) {
        String direction = intent.getStringParam("direction");
        if (direction == null || direction.trim().isEmpty()) {
            Log.w(TAG, "No navigation direction specified");
            return false;
        }

        // This would require accessibility service
        AssistantAccessibilityService service = AssistantAccessibilityService.getInstance();
        if (service != null) {
            switch (direction.toLowerCase()) {
                case Constants.NAV_BACK:
                    service.pressBack();
                    return true;
                case Constants.NAV_HOME:
                    service.pressHome();
                    return true;
                case Constants.NAV_RECENTS:
                    service.pressRecents();
                    return true;
                case Constants.NAV_NOTIFICATIONS:
                    service.openNotifications();
                    return true;
                case Constants.NAV_QUICK_SETTINGS:
                    service.openQuickSettings();
                    return true;
                default:
                    Log.w(TAG, "Unknown navigation direction: " + direction);
                    return false;
            }
        } else {
            Log.w(TAG, "Accessibility service not available for navigation");
            return false;
        }
    }

    /**
     * Execute system setting action
     * @param intent Intent result
     * @return true if successful
     */
    private boolean executeSystemSetting(IntentResult intent) {
        String setting = intent.getStringParam("setting");
        String state = intent.getStringParam("state");

        if (setting == null || setting.trim().isEmpty()) {
            Log.w(TAG, "No setting specified");
            return false;
        }

        switch (setting.toLowerCase()) {
            case "wifi":
                return systemController.openWiFiSettings();
            case "bluetooth":
                return systemController.openBluetoothSettings();
            case "brightness":
                return systemController.openBrightnessSettings();
            default:
                return systemController.openSettings();
        }
    }

    /**
     * Execute get info action
     * @param intent Intent result
     * @param callback Action callback
     * @return true if successful
     */
    private boolean executeGetInfo(IntentResult intent, ActionCallback callback) {
        String type = intent.getStringParam("type");
        if (type == null || type.trim().isEmpty()) {
            if (callback != null) {
                callback.onActionError("No information type specified");
            }
            return false;
        }

        String info = "";
        boolean success = true;

        switch (type.toLowerCase()) {
            case "battery":
                int battery = systemController.getBatteryLevel();
                if (battery >= 0) {
                    info = "Battery level: " + battery + "%";
                    if (systemController.isCharging()) {
                        info += " (Charging)";
                    }
                } else {
                    success = false;
                    info = "Unable to get battery information";
                }
                break;

            case "time":
                info = "Current time: " + systemController.getCurrentTime();
                break;

            case "date":
                info = "Today's date: " + systemController.getCurrentDate();
                break;

            case "day":
                info = "Today is " + systemController.getCurrentDay();
                break;

            case "volume":
                int volume = systemController.getCurrentVolume();
                if (volume >= 0) {
                    info = "Current volume: " + volume + "%";
                } else {
                    success = false;
                    info = "Unable to get volume information";
                }
                break;

            case "system":
                info = systemController.getSystemInfo();
                break;

            default:
                success = false;
                info = "Unknown information type: " + type;
                break;
        }

        if (callback != null) {
            if (success) {
                callback.onActionCompleted(true, info);
            } else {
                callback.onActionError(info);
            }
        }

        return success;
    }

    /**
     * Check if action requires accessibility service
     * @param intentResult Intent result
     * @return true if accessibility service is required
     */
    public boolean requiresAccessibilityService(IntentResult intentResult) {
        if (intentResult == null) {
            return false;
        }

        // Check if explicitly marked as requiring accessibility
        if (intentResult.isRequiresAccessibility()) {
            return true;
        }

        // Check specific actions that need accessibility
        String action = intentResult.getAction();
        switch (action) {
            case Constants.ACTION_NAVIGATION:
            case Constants.ACTION_TAKE_SCREENSHOT:
                return true;
            default:
                return false;
        }
    }

    /**
     * Get human-readable action description
     * @param intentResult Intent result
     * @return Description string
     */
    public String getActionDescription(IntentResult intentResult) {
        if (intentResult == null) {
            return "Unknown action";
        }

        String action = intentResult.getAction();
        switch (action) {
            case Constants.ACTION_OPEN_APP:
                String app = intentResult.getStringParam("app");
                return "Open " + (app != null ? app : "app");
                
            case Constants.ACTION_MAKE_CALL:
                String contact = intentResult.getStringParam("contact");
                String number = intentResult.getStringParam("number");
                return "Call " + (contact != null ? contact : number != null ? number : "contact");
                
            case Constants.ACTION_SEND_SMS:
                return "Send SMS";
                
            case Constants.ACTION_SET_ALARM:
                int hour = intentResult.getIntParam("hour", -1);
                int minute = intentResult.getIntParam("minute", 0);
                if (hour >= 0) {
                    return String.format("Set alarm for %02d:%02d", hour, minute);
                }
                return "Set alarm";
                
            case Constants.ACTION_TOGGLE_FLASHLIGHT:
                return "Toggle flashlight";
                
            default:
                return action.replace("_", " ");
        }
    }
}