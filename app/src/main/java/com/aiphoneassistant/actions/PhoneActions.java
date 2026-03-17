package com.aiphoneassistant.actions;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

/**
 * Handles phone-related actions like calling and SMS
 */
public class PhoneActions {
    private static final String TAG = "PhoneActions";
    
    private final Context context;

    public PhoneActions(Context context) {
        this.context = context;
    }

    /**
     * Make a phone call
     * @param number Phone number to call
     * @return true if call intent was launched successfully
     */
    public boolean makeCall(String number) {
        if (number == null || number.trim().isEmpty()) {
            Log.w(TAG, "Invalid phone number for call");
            return false;
        }

        try {
            Intent callIntent = new Intent(Intent.ACTION_CALL);
            callIntent.setData(Uri.parse("tel:" + number.trim()));
            callIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            
            context.startActivity(callIntent);
            Log.d(TAG, "Call initiated to: " + number);
            return true;
            
        } catch (SecurityException e) {
            Log.e(TAG, "Permission denied for making call", e);
            // Try dial intent instead (doesn't require CALL_PHONE permission)
            return dialNumber(number);
        } catch (Exception e) {
            Log.e(TAG, "Error making call", e);
            return false;
        }
    }

    /**
     * Open dialer with number (fallback for call)
     * @param number Phone number
     * @return true if dial intent was launched successfully
     */
    public boolean dialNumber(String number) {
        if (number == null || number.trim().isEmpty()) {
            Log.w(TAG, "Invalid phone number for dial");
            return false;
        }

        try {
            Intent dialIntent = new Intent(Intent.ACTION_DIAL);
            dialIntent.setData(Uri.parse("tel:" + number.trim()));
            dialIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            
            context.startActivity(dialIntent);
            Log.d(TAG, "Dialer opened with: " + number);
            return true;
            
        } catch (Exception e) {
            Log.e(TAG, "Error opening dialer", e);
            return false;
        }
    }

    /**
     * Send SMS message
     * @param number Recipient phone number
     * @param message Message text
     * @return true if SMS intent was launched successfully
     */
    public boolean sendSMS(String number, String message) {
        if (number == null || number.trim().isEmpty()) {
            Log.w(TAG, "Invalid phone number for SMS");
            return false;
        }

        if (message == null || message.trim().isEmpty()) {
            Log.w(TAG, "Empty message for SMS");
            return false;
        }

        try {
            Intent smsIntent = new Intent(Intent.ACTION_SENDTO);
            smsIntent.setData(Uri.parse("smsto:" + number.trim()));
            smsIntent.putExtra("sms_body", message.trim());
            smsIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            
            context.startActivity(smsIntent);
            Log.d(TAG, "SMS composer opened for: " + number);
            return true;
            
        } catch (Exception e) {
            Log.e(TAG, "Error opening SMS composer", e);
            return false;
        }
    }

    /**
     * Send SMS using default messaging app
     * @param number Recipient number
     * @param message Message text
     * @return true if successful
     */
    public boolean sendSMSDirect(String number, String message) {
        if (number == null || number.trim().isEmpty() || 
            message == null || message.trim().isEmpty()) {
            return false;
        }

        try {
            Intent smsIntent = new Intent(Intent.ACTION_VIEW);
            smsIntent.setData(Uri.parse("sms:" + number.trim()));
            smsIntent.putExtra("sms_body", message.trim());
            smsIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            
            context.startActivity(smsIntent);
            return true;
            
        } catch (Exception e) {
            Log.e(TAG, "Error sending SMS direct", e);
            return sendSMS(number, message); // Fallback
        }
    }

    /**
     * Open WhatsApp with number and message
     * @param number Phone number (with country code)
     * @param message Pre-filled message
     * @return true if WhatsApp intent was launched successfully
     */
    public boolean openWhatsApp(String number, String message) {
        try {
            String url = "https://api.whatsapp.com/send";
            
            if (number != null && !number.trim().isEmpty()) {
                // Remove any formatting and add country code if missing
                String cleanNumber = number.replaceAll("[^\\d+]", "");
                if (!cleanNumber.startsWith("+")) {
                    cleanNumber = "+88" + cleanNumber; // Bangladesh country code
                }
                url += "?phone=" + cleanNumber;
            }
            
            if (message != null && !message.trim().isEmpty()) {
                url += (url.contains("?") ? "&" : "?") + "text=" + Uri.encode(message.trim());
            }
            
            Intent whatsappIntent = new Intent(Intent.ACTION_VIEW);
            whatsappIntent.setData(Uri.parse(url));
            whatsappIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            
            context.startActivity(whatsappIntent);
            Log.d(TAG, "WhatsApp opened with: " + number);
            return true;
            
        } catch (Exception e) {
            Log.e(TAG, "Error opening WhatsApp", e);
            // Try direct WhatsApp intent
            return openWhatsAppDirect(number, message);
        }
    }

    /**
     * Direct WhatsApp intent (fallback)
     * @param number Phone number
     * @param message Message
     * @return true if successful
     */
    private boolean openWhatsAppDirect(String number, String message) {
        try {
            Intent whatsappIntent = new Intent(Intent.ACTION_SEND);
            whatsappIntent.setType("text/plain");
            whatsappIntent.setPackage("com.whatsapp");
            
            if (message != null && !message.trim().isEmpty()) {
                whatsappIntent.putExtra(Intent.EXTRA_TEXT, message.trim());
            }
            
            whatsappIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(whatsappIntent);
            return true;
            
        } catch (Exception e) {
            Log.e(TAG, "Error with direct WhatsApp intent", e);
            return false;
        }
    }

    /**
     * Send email
     * @param to Recipient email address
     * @param subject Email subject
     * @param body Email body
     * @return true if email intent was launched successfully
     */
    public boolean sendEmail(String to, String subject, String body) {
        try {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:"));
            
            if (to != null && !to.trim().isEmpty()) {
                emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{to.trim()});
            }
            
            if (subject != null && !subject.trim().isEmpty()) {
                emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject.trim());
            }
            
            if (body != null && !body.trim().isEmpty()) {
                emailIntent.putExtra(Intent.EXTRA_TEXT, body.trim());
            }
            
            emailIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(emailIntent);
            Log.d(TAG, "Email composer opened");
            return true;
            
        } catch (Exception e) {
            Log.e(TAG, "Error opening email composer", e);
            return false;
        }
    }

    /**
     * Make call to emergency number
     * @param emergencyNumber Emergency number (e.g., "911", "999")
     * @return true if successful
     */
    public boolean callEmergency(String emergencyNumber) {
        if (emergencyNumber == null || emergencyNumber.trim().isEmpty()) {
            emergencyNumber = "999"; // Default emergency number for Bangladesh
        }
        
        Log.w(TAG, "Emergency call requested: " + emergencyNumber);
        return makeCall(emergencyNumber);
    }

    /**
     * Check if device can make phone calls
     * @return true if phone capability is available
     */
    public boolean canMakeCalls() {
        return context.getPackageManager().hasSystemFeature("android.hardware.telephony");
    }

    /**
     * Get formatted phone number
     * @param number Raw phone number
     * @return Formatted number
     */
    public String formatPhoneNumber(String number) {
        if (number == null || number.trim().isEmpty()) {
            return "";
        }
        
        // Remove all non-digit characters except +
        String cleaned = number.replaceAll("[^\\d+]", "");
        
        // Add Bangladesh country code if local number
        if (!cleaned.startsWith("+") && cleaned.length() == 11 && cleaned.startsWith("01")) {
            cleaned = "+88" + cleaned;
        }
        
        return cleaned;
    }
}