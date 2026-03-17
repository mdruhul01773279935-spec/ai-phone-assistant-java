package com.aiphoneassistant.service;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.Bundle;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * Accessibility service for controlling the phone without root access
 */
public class AssistantAccessibilityService extends AccessibilityService {
    private static final String TAG = "AccessibilityService";
    
    private static AssistantAccessibilityService instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        Log.d(TAG, "Accessibility service created");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        instance = null;
        Log.d(TAG, "Accessibility service destroyed");
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // Handle accessibility events if needed
        // For now, we don't need to process events
    }

    @Override
    public void onInterrupt() {
        Log.w(TAG, "Accessibility service interrupted");
    }

    /**
     * Get singleton instance of the accessibility service
     * @return Service instance or null if not running
     */
    public static AssistantAccessibilityService getInstance() {
        return instance;
    }

    /**
     * Check if accessibility service is running
     * @return true if service is active
     */
    public static boolean isServiceRunning() {
        return instance != null;
    }

    /**
     * Get all text content visible on screen
     * @return Concatenated text content
     */
    public String getScreenContent() {
        try {
            AccessibilityNodeInfo rootNode = getRootInActiveWindow();
            if (rootNode == null) {
                Log.w(TAG, "No root node available");
                return "";
            }

            StringBuilder content = new StringBuilder();
            extractTextFromNode(rootNode, content);
            rootNode.recycle();
            
            return content.toString();
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting screen content", e);
            return "";
        }
    }

    /**
     * Find and click on an element containing specific text
     * @param text Text to search for
     * @return true if element was found and clicked
     */
    public boolean findAndClick(String text) {
        if (text == null || text.trim().isEmpty()) {
            Log.w(TAG, "Invalid text for click search");
            return false;
        }

        try {
            AccessibilityNodeInfo rootNode = getRootInActiveWindow();
            if (rootNode == null) {
                Log.w(TAG, "No root node available for click");
                return false;
            }

            List<AccessibilityNodeInfo> nodes = findNodesByText(rootNode, text.trim());
            boolean clicked = false;
            
            for (AccessibilityNodeInfo node : nodes) {
                if (node.isClickable()) {
                    clicked = node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                    Log.d(TAG, "Clicked on element: " + text + " (success: " + clicked + ")");
                    break;
                } else {
                    // Try to find clickable parent
                    AccessibilityNodeInfo parent = node.getParent();
                    while (parent != null) {
                        if (parent.isClickable()) {
                            clicked = parent.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                            Log.d(TAG, "Clicked on parent of: " + text + " (success: " + clicked + ")");
                            break;
                        }
                        AccessibilityNodeInfo temp = parent;
                        parent = parent.getParent();
                        temp.recycle();
                    }
                    if (clicked) break;
                }
            }

            // Cleanup
            for (AccessibilityNodeInfo node : nodes) {
                node.recycle();
            }
            rootNode.recycle();
            
            return clicked;
            
        } catch (Exception e) {
            Log.e(TAG, "Error finding and clicking element", e);
            return false;
        }
    }

    /**
     * Tap at specific screen coordinates
     * @param x X coordinate
     * @param y Y coordinate
     * @return true if tap was performed
     */
    public boolean tapAtPosition(int x, int y) {
        try {
            Path path = new Path();
            path.moveTo(x, y);
            
            GestureDescription.StrokeDescription stroke = 
                new GestureDescription.StrokeDescription(path, 0, 50);
            
            GestureDescription gesture = new GestureDescription.Builder()
                .addStroke(stroke)
                .build();
            
            boolean result = dispatchGesture(gesture, null, null);
            Log.d(TAG, "Tapped at (" + x + ", " + y + ") - success: " + result);
            return result;
            
        } catch (Exception e) {
            Log.e(TAG, "Error tapping at position", e);
            return false;
        }
    }

    /**
     * Type text in the currently focused field
     * @param text Text to type
     * @return true if text was typed
     */
    public boolean typeText(String text) {
        if (text == null) {
            return false;
        }

        try {
            AccessibilityNodeInfo rootNode = getRootInActiveWindow();
            if (rootNode == null) {
                return false;
            }

            AccessibilityNodeInfo focusedNode = rootNode.findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
            boolean success = false;
            
            if (focusedNode != null && focusedNode.isEditable()) {
                Bundle args = new Bundle();
                args.putString(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text);
                success = focusedNode.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args);
                focusedNode.recycle();
            }
            
            rootNode.recycle();
            Log.d(TAG, "Typed text: " + text + " (success: " + success + ")");
            return success;
            
        } catch (Exception e) {
            Log.e(TAG, "Error typing text", e);
            return false;
        }
    }

    /**
     * Perform swipe gesture
     * @param startX Start X coordinate
     * @param startY Start Y coordinate
     * @param endX End X coordinate
     * @param endY End Y coordinate
     * @return true if swipe was performed
     */
    public boolean performSwipe(int startX, int startY, int endX, int endY) {
        try {
            Path path = new Path();
            path.moveTo(startX, startY);
            path.lineTo(endX, endY);
            
            GestureDescription.StrokeDescription stroke = 
                new GestureDescription.StrokeDescription(path, 0, 300);
            
            GestureDescription gesture = new GestureDescription.Builder()
                .addStroke(stroke)
                .build();
            
            boolean result = dispatchGesture(gesture, null, null);
            Log.d(TAG, "Swiped from (" + startX + ", " + startY + ") to (" + endX + ", " + endY + ") - success: " + result);
            return result;
            
        } catch (Exception e) {
            Log.e(TAG, "Error performing swipe", e);
            return false;
        }
    }

    /**
     * Press back button
     * @return true if successful
     */
    public boolean pressBack() {
        try {
            boolean result = performGlobalAction(GLOBAL_ACTION_BACK);
            Log.d(TAG, "Pressed back button - success: " + result);
            return result;
        } catch (Exception e) {
            Log.e(TAG, "Error pressing back", e);
            return false;
        }
    }

    /**
     * Press home button
     * @return true if successful
     */
    public boolean pressHome() {
        try {
            boolean result = performGlobalAction(GLOBAL_ACTION_HOME);
            Log.d(TAG, "Pressed home button - success: " + result);
            return result;
        } catch (Exception e) {
            Log.e(TAG, "Error pressing home", e);
            return false;
        }
    }

    /**
     * Open recent apps
     * @return true if successful
     */
    public boolean pressRecents() {
        try {
            boolean result = performGlobalAction(GLOBAL_ACTION_RECENTS);
            Log.d(TAG, "Opened recents - success: " + result);
            return result;
        } catch (Exception e) {
            Log.e(TAG, "Error opening recents", e);
            return false;
        }
    }

    /**
     * Open notifications panel
     * @return true if successful
     */
    public boolean openNotifications() {
        try {
            boolean result = performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS);
            Log.d(TAG, "Opened notifications - success: " + result);
            return result;
        } catch (Exception e) {
            Log.e(TAG, "Error opening notifications", e);
            return false;
        }
    }

    /**
     * Open quick settings
     * @return true if successful
     */
    public boolean openQuickSettings() {
        try {
            boolean result = performGlobalAction(GLOBAL_ACTION_QUICK_SETTINGS);
            Log.d(TAG, "Opened quick settings - success: " + result);
            return result;
        } catch (Exception e) {
            Log.e(TAG, "Error opening quick settings", e);
            return false;
        }
    }

    /**
     * Scroll down on current screen
     * @return true if successful
     */
    public boolean scrollDown() {
        try {
            AccessibilityNodeInfo rootNode = getRootInActiveWindow();
            if (rootNode == null) {
                return false;
            }

            boolean success = rootNode.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD);
            rootNode.recycle();
            
            Log.d(TAG, "Scrolled down - success: " + success);
            return success;
            
        } catch (Exception e) {
            Log.e(TAG, "Error scrolling down", e);
            return false;
        }
    }

    /**
     * Scroll up on current screen
     * @return true if successful
     */
    public boolean scrollUp() {
        try {
            AccessibilityNodeInfo rootNode = getRootInActiveWindow();
            if (rootNode == null) {
                return false;
            }

            boolean success = rootNode.performAction(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD);
            rootNode.recycle();
            
            Log.d(TAG, "Scrolled up - success: " + success);
            return success;
            
        } catch (Exception e) {
            Log.e(TAG, "Error scrolling up", e);
            return false;
        }
    }

    /**
     * Extract text content from accessibility node
     * @param node Node to extract text from
     * @param content StringBuilder to append text to
     */
    private void extractTextFromNode(AccessibilityNodeInfo node, StringBuilder content) {
        if (node == null) {
            return;
        }

        // Get text content
        CharSequence text = node.getText();
        if (text != null && text.length() > 0) {
            content.append(text.toString()).append(" ");
        }

        // Get content description
        CharSequence contentDesc = node.getContentDescription();
        if (contentDesc != null && contentDesc.length() > 0) {
            content.append(contentDesc.toString()).append(" ");
        }

        // Process child nodes
        int childCount = node.getChildCount();
        for (int i = 0; i < childCount; i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                extractTextFromNode(child, content);
                child.recycle();
            }
        }
    }

    /**
     * Find nodes containing specific text
     * @param rootNode Root node to search from
     * @param text Text to search for
     * @return List of matching nodes
     */
    private List<AccessibilityNodeInfo> findNodesByText(AccessibilityNodeInfo rootNode, String text) {
        List<AccessibilityNodeInfo> results = new ArrayList<>();
        
        if (rootNode == null || text == null || text.trim().isEmpty()) {
            return results;
        }

        // Search by text content
        List<AccessibilityNodeInfo> textNodes = rootNode.findAccessibilityNodeInfosByText(text);
        if (textNodes != null) {
            results.addAll(textNodes);
        }

        return results;
    }

    /**
     * Get bounds of the screen
     * @return Screen bounds or null if unavailable
     */
    public Rect getScreenBounds() {
        try {
            AccessibilityNodeInfo rootNode = getRootInActiveWindow();
            if (rootNode == null) {
                return null;
            }

            Rect bounds = new Rect();
            rootNode.getBoundsInScreen(bounds);
            rootNode.recycle();
            
            return bounds;
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting screen bounds", e);
            return null;
        }
    }

    /**
     * Check if a specific app is in foreground
     * @param packageName Package name to check
     * @return true if app is in foreground
     */
    public boolean isAppInForeground(String packageName) {
        try {
            AccessibilityNodeInfo rootNode = getRootInActiveWindow();
            if (rootNode == null) {
                return false;
            }

            boolean inForeground = packageName.equals(rootNode.getPackageName());
            rootNode.recycle();
            
            return inForeground;
            
        } catch (Exception e) {
            Log.e(TAG, "Error checking app foreground status", e);
            return false;
        }
    }
}