package com.example.mukashova19;

public class Message {
    private String text;
    private boolean forwarded;
    private String senderName;

    // Пустой конструктор ОБЯЗАТЕЛЕН для Firebase
    public Message() {
    }

    public Message(String text, boolean forwarded) {
        this.text = text;
        this.forwarded = forwarded;
        this.senderName = null;
    }

    public Message(String text, boolean forwarded, String senderName) {
        this.text = text;
        this.forwarded = forwarded;
        this.senderName = senderName;
    }

    public String getText() { return text; }
    public boolean isForwarded() { return forwarded; }
    public String getSenderName() { return senderName; }
}