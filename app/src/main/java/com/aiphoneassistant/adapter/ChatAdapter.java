package com.aiphoneassistant.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.aiphoneassistant.R;
import com.aiphoneassistant.model.ChatMessage;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for chat messages in RecyclerView
 */
public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.MessageViewHolder> {
    
    private List<ChatMessage> messages;
    private SimpleDateFormat timeFormat;

    public ChatAdapter() {
        this.messages = new ArrayList<>();
        this.timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
    }

    @Override
    public int getItemViewType(int position) {
        ChatMessage message = messages.get(position);
        return message.getType();
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        
        View view;
        if (viewType == ChatMessage.TYPE_USER) {
            view = inflater.inflate(R.layout.item_chat_message_user, parent, false);
        } else {
            view = inflater.inflate(R.layout.item_chat_message_assistant, parent, false);
        }
        
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        ChatMessage message = messages.get(position);
        holder.bind(message);
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    /**
     * Add a new message to the chat
     * @param message Message to add
     */
    public void addMessage(ChatMessage message) {
        messages.add(message);
        notifyItemInserted(messages.size() - 1);
    }

    /**
     * Update the last message (useful for processing states)
     * @param message Updated message
     */
    public void updateLastMessage(ChatMessage message) {
        if (!messages.isEmpty()) {
            int lastIndex = messages.size() - 1;
            messages.set(lastIndex, message);
            notifyItemChanged(lastIndex);
        }
    }

    /**
     * Get the last message
     * @return Last message or null if no messages
     */
    public ChatMessage getLastMessage() {
        if (messages.isEmpty()) {
            return null;
        }
        return messages.get(messages.size() - 1);
    }

    /**
     * Clear all messages
     */
    public void clearMessages() {
        int size = messages.size();
        messages.clear();
        notifyItemRangeRemoved(0, size);
    }

    /**
     * Set all messages at once
     * @param newMessages List of messages
     */
    public void setMessages(List<ChatMessage> newMessages) {
        messages.clear();
        if (newMessages != null) {
            messages.addAll(newMessages);
        }
        notifyDataSetChanged();
    }

    /**
     * Get all messages
     * @return List of messages
     */
    public List<ChatMessage> getMessages() {
        return new ArrayList<>(messages);
    }

    /**
     * ViewHolder for chat messages
     */
    class MessageViewHolder extends RecyclerView.ViewHolder {
        private TextView messageText;
        private TextView timeText;
        private ProgressBar progressBar;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageText = itemView.findViewById(R.id.textMessage);
            timeText = itemView.findViewById(R.id.textTime);
            progressBar = itemView.findViewById(R.id.progressBar);
        }

        public void bind(ChatMessage message) {
            // Set message text
            if (message.getMessage() != null && !message.getMessage().isEmpty()) {
                messageText.setText(message.getMessage());
                messageText.setVisibility(View.VISIBLE);
            } else {
                messageText.setVisibility(View.GONE);
            }

            // Set timestamp
            String timeStr = timeFormat.format(new Date(message.getTimestamp()));
            timeText.setText(timeStr);

            // Handle processing state
            if (progressBar != null) {
                if (message.isProcessing()) {
                    progressBar.setVisibility(View.VISIBLE);
                    if (message.isAssistantMessage()) {
                        messageText.setText("Thinking...");
                        messageText.setVisibility(View.VISIBLE);
                    }
                } else {
                    progressBar.setVisibility(View.GONE);
                }
            }

            // Set accessibility content description
            String contentDesc = (message.isUserMessage() ? "Your message: " : "Assistant: ") + 
                                message.getMessage() + " at " + timeStr;
            itemView.setContentDescription(contentDesc);
        }
    }
}