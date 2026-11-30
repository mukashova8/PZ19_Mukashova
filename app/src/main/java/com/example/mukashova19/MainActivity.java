package com.example.mukashova19;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.annotation.SuppressLint;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    ListView listView;
    Context context;
    LayoutInflater layoutInflater;
    List<User> users = new ArrayList<>();
    static UserListAdapter userListAdapter;

    // Переменные для панели пользователя
    FrameLayout UserPanel;
    TextView NameTextView, StateTextView, AgeTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        new UserStaticInfo(); // Инициализируем статический список
        Init();
    }


    private void Init() {
        UserPanel = findViewById(R.id.userPanel);
        NameTextView = findViewById(R.id.NameTextView);
        StateTextView = findViewById(R.id.StateTextView);
        AgeTextView = findViewById(R.id.AgeTextView);

        listView = findViewById(R.id.listView);
        context = this;
        layoutInflater = LayoutInflater.from(context);

        userListAdapter = new UserListAdapter();
        listView.setAdapter(userListAdapter);
    }

    // Метод для кнопки "Назад"
    public static void UpdateList() {
        if (userListAdapter != null) {
            userListAdapter.notifyDataSetChanged();
        }
    }

    // Управление видимостью панели
    private void UserVisibility(boolean visible) {
        if (visible) {
            UserPanel.setVisibility(View.VISIBLE);
        } else {
            UserPanel.setVisibility(View.GONE);
        }
    }

    // Заполнение панели данными пользователя
    private void InitPanel(User item) {
        NameTextView.setText(item.getName());
        StateTextView.setText(item.getState());
        AgeTextView.setText(String.valueOf(item.getAge()));
    }

    private class UserListAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return UserStaticInfo.users.size();
        }

        @Override
        public User getItem(int position) {
            return UserStaticInfo.users.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        @SuppressLint("ViewHolder")
        public View getView(final int position, View currentView, ViewGroup parent) {
            User currentUser = getItem(position);
            currentView = layoutInflater.inflate(R.layout.item_user, parent, false);

            TextView nameView = currentView.findViewById(R.id.NameTextView);
            TextView stateView = currentView.findViewById(R.id.StateTextView);
            FrameLayout stateRound = currentView.findViewById(R.id.StateRound);

            nameView.setText(currentUser.getName());
            stateView.setText(currentUser.getState());

            // Устанавливаем фон кружочка в зависимости от статуса
            switch (currentUser.getStateSignal()) {
                case 0:
                    stateRound.setBackgroundResource(R.drawable.back_offline);
                    break;
                case 1:
                    stateRound.setBackgroundResource(R.drawable.back_online);
                    break;
                case 2:
                    stateRound.setBackgroundResource(R.drawable.back_departed);
                    break;
            }

            currentView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    InitPanel(getItem(position)); // Это для панели в MainActivity
                    UserVisibility(true);

                    // ПЕРЕХОД НА UserActivity
                    Intent intent = new Intent(MainActivity.this, UserActivity.class);
                    intent.putExtra("user_position", position); // Передаем позицию
                    startActivity(intent);
                }
            });

            return currentView;
        }
    }
}