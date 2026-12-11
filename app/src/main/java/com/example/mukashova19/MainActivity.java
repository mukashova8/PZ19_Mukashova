package com.example.mukashova19;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

<<<<<<< HEAD
=======
import java.util.List;

>>>>>>> c4bd580e14dfc65d2deafb784a77ce33482a0c05
public class MainActivity extends AppCompatActivity {

    ListView listView;
    Context context;
    LayoutInflater layoutInflater;
    static UserListAdapter userListAdapter;
    int positionActiveUser; // Позиция активного пользователя для кнопки редактирования

    // Переменные панели пользователя (сделаны static для доступа из UserActivity)
<<<<<<< HEAD
    static FrameLayout UserPanel;
=======
    FrameLayout UserPanel;
>>>>>>> c4bd580e14dfc65d2deafb784a77ce33482a0c05
    static TextView NameTextView, StateTextView, AgeTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        new UserStaticInfo(); // Инициализация статического списка пользователей
        Init();
    }

    private void Init() {
        // Панель
        UserPanel = findViewById(R.id.userPanel);
        NameTextView = findViewById(R.id.NameTextView);
        StateTextView = findViewById(R.id.StateTextView);
        AgeTextView = findViewById(R.id.AgeTextView);

        // Список
        listView = findViewById(R.id.listView);
        context = this;
        layoutInflater = LayoutInflater.from(context);

        userListAdapter = new UserListAdapter();
        listView.setAdapter(userListAdapter);
    }

    // ================= СЛУШАТЕЛИ КНОПОК =================

    public void BackToList(View view) {
        UserVisibility(false);
    }

    public void EditUser(View view) {
        GoToUserProfile(positionActiveUser);
    }

    private void GoToUserProfile(int position) {
        Intent intent = new Intent(MainActivity.this, UserActivity.class);
        intent.putExtra("user_position", position);
        startActivity(intent);
    }

    // ================= ЛОГИКА ПАНЕЛИ =================

    private void UserVisibility(boolean visible) {
        if (visible) {
            UserPanel.setVisibility(View.VISIBLE);
        } else {
            UserPanel.setVisibility(View.GONE);
        }
    }

    private static void InitPanel(User item) {
<<<<<<< HEAD
        if (NameTextView != null && item != null) {
            NameTextView.setText(item.getName());
            StateTextView.setText(item.getState());
            AgeTextView.setText(String.valueOf(item.getAge()));
        }
=======
        NameTextView.setText(item.getName());
        StateTextView.setText(item.getState());
        AgeTextView.setText(String.valueOf(item.getAge()));
>>>>>>> c4bd580e14dfc65d2deafb784a77ce33482a0c05
    }

    // Обновление списка и панели (вызывается из UserActivity)
    public static void UpdateListAndUserPanel(User user) {
        if (userListAdapter != null) {
            userListAdapter.notifyDataSetChanged();
        }
        InitPanel(user);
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

        @SuppressLint("ViewHolder")
        @Override
        public View getView(final int position, View currentView, ViewGroup parent) {
            User currentUser = getItem(position);

            currentView = layoutInflater.inflate(R.layout.item_user, parent, false);

            TextView nameView = currentView.findViewById(R.id.NameTextView);
            TextView stateView = currentView.findViewById(R.id.StateTextView);
            FrameLayout stateRound = currentView.findViewById(R.id.StateRound);

            nameView.setText(currentUser.getName());
            stateView.setText(currentUser.getState());

            // Установка кружочка статуса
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

<<<<<<< HEAD
            // Обработка короткого клика по элементу списка (открытие панели)
=======
            // Обработка клика по элементу списка
>>>>>>> c4bd580e14dfc65d2deafb784a77ce33482a0c05
            currentView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    positionActiveUser = position; // Запоминаем позицию для редактирования
                    InitPanel(getItem(position));
                    UserVisibility(true);
                }
            });

<<<<<<< HEAD
            // Обработка ДЛИННОГО КЛИКА по пользователю (вход в чат)
            currentView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {
                    // Переходим в ChatActivity, передавая имя пользователя
                    Intent intent = new Intent(MainActivity.this, ChatActivity.class);
                    intent.putExtra("chat_name", currentUser.getName());
                    startActivity(intent);
                    return true; // Возвращаем true, чтобы обычный клик не сработал
                }
            });

=======
>>>>>>> c4bd580e14dfc65d2deafb784a77ce33482a0c05
            return currentView;
        }
    }
}