package com.aiphoneassistant.actions;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.provider.ContactsContract;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles communication-related actions like contacts and messaging
 */
public class CommunicationActions {
    private static final String TAG = "CommunicationActions";
    
    private final Context context;
    private final PhoneActions phoneActions;
    private Map<String, String> contactsCache;

    public CommunicationActions(Context context) {
        this.context = context;
        this.phoneActions = new PhoneActions(context);
        this.contactsCache = new HashMap<>();
    }

    /**
     * Make call to contact by name
     * @param contactName Contact name or nickname
     * @return true if call was initiated
     */
    public boolean callContact(String contactName) {
        if (contactName == null || contactName.trim().isEmpty()) {
            Log.w(TAG, "Invalid contact name");
            return false;
        }

        String phoneNumber = findContactNumber(contactName.trim());
        if (phoneNumber != null) {
            return phoneActions.makeCall(phoneNumber);
        } else {
            Log.w(TAG, "Contact not found: " + contactName);
            return false;
        }
    }

    /**
     * Send SMS to contact by name
     * @param contactName Contact name
     * @param message Message text
     * @return true if SMS composer was opened
     */
    public boolean sendSMSToContact(String contactName, String message) {
        if (contactName == null || contactName.trim().isEmpty()) {
            Log.w(TAG, "Invalid contact name");
            return false;
        }

        String phoneNumber = findContactNumber(contactName.trim());
        if (phoneNumber != null) {
            return phoneActions.sendSMS(phoneNumber, message);
        } else {
            Log.w(TAG, "Contact not found: " + contactName);
            return false;
        }
    }

    /**
     * Send WhatsApp message to contact
     * @param contactName Contact name
     * @param message Message text
     * @return true if WhatsApp was opened
     */
    public boolean sendWhatsAppToContact(String contactName, String message) {
        if (contactName == null || contactName.trim().isEmpty()) {
            Log.w(TAG, "Invalid contact name");
            return false;
        }

        String phoneNumber = findContactNumber(contactName.trim());
        if (phoneNumber != null) {
            return phoneActions.openWhatsApp(phoneNumber, message);
        } else {
            Log.w(TAG, "Contact not found: " + contactName);
            return false;
        }
    }

    /**
     * Find contact phone number by name
     * @param contactName Contact name to search for
     * @return Phone number or null if not found
     */
    public String findContactNumber(String contactName) {
        if (contactName == null || contactName.trim().isEmpty()) {
            return null;
        }

        // Check cache first
        String cachedNumber = contactsCache.get(contactName.toLowerCase());
        if (cachedNumber != null) {
            return cachedNumber;
        }

        try {
            // Query contacts
            String[] projection = {
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            };
            
            String selection = ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " LIKE ?";
            String[] selectionArgs = {"%" + contactName.trim() + "%"};
            
            Cursor cursor = context.getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                null
            );

            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME);
                int numberIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
                
                do {
                    String name = cursor.getString(nameIndex);
                    String number = cursor.getString(numberIndex);
                    
                    if (name != null && number != null) {
                        // Cache the contact
                        contactsCache.put(name.toLowerCase(), number);
                        
                        // Check for exact or partial match
                        if (name.toLowerCase().contains(contactName.toLowerCase()) ||
                            contactName.toLowerCase().contains(name.toLowerCase())) {
                            cursor.close();
                            Log.d(TAG, "Found contact: " + name + " -> " + number);
                            return number;
                        }
                    }
                } while (cursor.moveToNext());
                
                cursor.close();
            }

        } catch (SecurityException e) {
            Log.e(TAG, "Permission denied for contacts access", e);
        } catch (Exception e) {
            Log.e(TAG, "Error searching contacts", e);
        }

        // Try common nicknames/relationships
        return findContactByRelationship(contactName);
    }

    /**
     * Find contact by relationship (mom, dad, wife, etc.)
     * @param relationship Relationship name
     * @return Phone number or null
     */
    private String findContactByRelationship(String relationship) {
        if (relationship == null) {
            return null;
        }

        String lowerRel = relationship.toLowerCase().trim();
        
        // Common relationship mappings (English and Bangla)
        String[] momVariants = {"mom", "mother", "maa", "ma", "আম্মু", "মা", "মাম্মি"};
        String[] dadVariants = {"dad", "father", "baba", "papa", "আব্বু", "বাবা", "পাপা"};
        String[] wifeVariants = {"wife", "bou", "স্ত্রী", "বউ"};
        String[] husbandVariants = {"husband", "swami", "স্বামী"};
        
        try {
            String[] projection = {
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            };
            
            Cursor cursor = context.getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                null
            );

            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME);
                int numberIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
                
                do {
                    String name = cursor.getString(nameIndex);
                    if (name != null) {
                        String lowerName = name.toLowerCase();
                        
                        // Check mom variants
                        if (containsAny(lowerRel, momVariants) && containsAny(lowerName, momVariants)) {
                            String number = cursor.getString(numberIndex);
                            cursor.close();
                            return number;
                        }
                        
                        // Check dad variants
                        if (containsAny(lowerRel, dadVariants) && containsAny(lowerName, dadVariants)) {
                            String number = cursor.getString(numberIndex);
                            cursor.close();
                            return number;
                        }
                        
                        // Check wife variants
                        if (containsAny(lowerRel, wifeVariants) && containsAny(lowerName, wifeVariants)) {
                            String number = cursor.getString(numberIndex);
                            cursor.close();
                            return number;
                        }
                        
                        // Check husband variants
                        if (containsAny(lowerRel, husbandVariants) && containsAny(lowerName, husbandVariants)) {
                            String number = cursor.getString(numberIndex);
                            cursor.close();
                            return number;
                        }
                    }
                } while (cursor.moveToNext());
                
                cursor.close();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error searching contacts by relationship", e);
        }

        return null;
    }

    /**
     * Check if text contains any of the given variants
     * @param text Text to search in
     * @param variants Variants to look for
     * @return true if any variant is found
     */
    private boolean containsAny(String text, String[] variants) {
        for (String variant : variants) {
            if (text.contains(variant.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get all contacts (for suggestions)
     * @return List of contact names
     */
    public List<String> getAllContacts() {
        List<String> contacts = new ArrayList<>();
        
        try {
            String[] projection = {ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME};
            
            Cursor cursor = context.getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
            );

            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME);
                
                do {
                    String name = cursor.getString(nameIndex);
                    if (name != null && !contacts.contains(name)) {
                        contacts.add(name);
                    }
                } while (cursor.moveToNext());
                
                cursor.close();
            }

        } catch (SecurityException e) {
            Log.e(TAG, "Permission denied for contacts access", e);
        } catch (Exception e) {
            Log.e(TAG, "Error getting contacts", e);
        }

        return contacts;
    }

    /**
     * Search contacts by name
     * @param query Search query
     * @return List of matching contact names
     */
    public List<String> searchContacts(String query) {
        List<String> matches = new ArrayList<>();
        
        if (query == null || query.trim().isEmpty()) {
            return matches;
        }

        try {
            String[] projection = {ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME};
            String selection = ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " LIKE ?";
            String[] selectionArgs = {"%" + query.trim() + "%"};
            
            Cursor cursor = context.getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
            );

            if (cursor != null && cursor.moveToFirst()) {
                int nameIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME);
                
                do {
                    String name = cursor.getString(nameIndex);
                    if (name != null && !matches.contains(name)) {
                        matches.add(name);
                    }
                } while (cursor.moveToNext());
                
                cursor.close();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error searching contacts", e);
        }

        return matches;
    }

    /**
     * Open contacts app
     * @return true if successful
     */
    public boolean openContacts() {
        try {
            Intent contactsIntent = new Intent(Intent.ACTION_VIEW, ContactsContract.Contacts.CONTENT_URI);
            contactsIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(contactsIntent);
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error opening contacts", e);
            return false;
        }
    }

    /**
     * Open specific contact
     * @param contactName Contact name to open
     * @return true if successful
     */
    public boolean openContact(String contactName) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            Uri uri = Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_FILTER_URI, 
                                         Uri.encode(contactName));
            intent.setData(uri);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error opening contact: " + contactName, e);
            return false;
        }
    }

    /**
     * Clear contacts cache
     */
    public void clearCache() {
        contactsCache.clear();
    }

    /**
     * Check if contacts permission is available
     * @return true if permission is granted
     */
    public boolean hasContactsPermission() {
        return context.checkSelfPermission(android.Manifest.permission.READ_CONTACTS) == 
               android.content.pm.PackageManager.PERMISSION_GRANTED;
    }
}