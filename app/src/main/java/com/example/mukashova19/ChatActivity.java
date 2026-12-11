package com.example.mukashova19;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ChatActivity extends AppCompatActivity {

    private String chatName;
    private List<Message> messages;
    private ArrayAdapter<Message> adapter;
    private DatabaseReference chatRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        // Получаем имя собеседника
        chatName = getIntent().getStringExtra("chat_name");
        if (chatName == null) {
            finish();
            return;
        }

        TextView title = findViewById(R.id.chatTitle);
        title.setText("Чат с " + chatName);

        ListView listView = findViewById(R.id.messagesList);
        EditText input = findViewById(R.id.inputMessage);
        Button sendBtn = findViewById(R.id.sendButton);

        messages = new ArrayList<>();

        // Настраиваем адаптер для списка
        adapter = new ArrayAdapter<Message>(this, R.layout.item_message, messages) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                Message m = getItem(position);
                if (m != null) {
                    if (m.isForwarded()) {
                        String sender = m.getSenderName() != null ? m.getSenderName() : "неизвестно";
                        tv.setText("[Переслано от " + sender + "] " + m.getText());
                        tv.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
                    } else {
                        tv.setText(m.getText());
                        tv.setTextColor(getResources().getColor(android.R.color.black));
                    }
                }
                return tv;
            }
        };
        listView.setAdapter(adapter);

        // Ссылка на сообщения ЭТОГО чата в базе (например, Messages/Иван)
        chatRef = FirebaseDatabase.getInstance().getReference(MessageStore.USERS_MESSAGES).child(chatName);

        // Слушатель Firebase: автоматически обновляет список при изменении базы
        chatRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                messages.clear();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Message msg = postSnapshot.getValue(Message.class);
                    if (msg != null) {
                        messages.add(msg);
                    }
                }
                adapter.notifyDataSetChanged();
                listView.setSelection(messages.size() - 1); // Скролл вниз
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ChatActivity.this, "Ошибка загрузки", Toast.LENGTH_SHORT).show();
            }
        });

        // Обработка ДОЛГОГО НАЖАТИЯ (для пересылки)
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            Message selectedMessage = messages.get(position);
            showForwardDialog(selectedMessage);
            return true;
        });

        // Отправка нового сообщения в Firebase
        sendBtn.setOnClickListener(v -> {
            String text = input.getText().toString().trim();
            if (!text.isEmpty()) {
                // Создаем сообщение и отправляем в Firebase (ключ генерируется автоматически)
                Message newMessage = new Message(text, false);
                chatRef.push().setValue(newMessage);
                input.setText("");
            }
        });
    }

    // Диалог пересылки
    private void showForwardDialog(Message sourceMessage) {
        // Берем всех пользователей из общего списка
        int size = UserStaticInfo.users.size();
        String[] chatNames = new String[size];
        for (int i = 0; i < size; i++) {
            chatNames[i] = UserStaticInfo.users.get(i).getName();
        }

        new AlertDialog.Builder(this)
                .setTitle("Переслать сообщение кому?")
                .setItems(chatNames, (dialog, which) -> {
                    String targetChat = chatNames[which];

                    // Создаем копию с пометкой пересланного
                    Message forwardedCopy = new Message(sourceMessage.getText(), true, chatName);

                    // Отправляем копию в чат получателя в Firebase
                    FirebaseDatabase.getInstance().getReference(MessageStore.USERS_MESSAGES)
                            .child(targetChat).push().setValue(forwardedCopy);

                    Toast.makeText(this, "Переслано пользователю: " + targetChat, Toast.LENGTH_SHORT).show();
                })
                .show();
    }
}