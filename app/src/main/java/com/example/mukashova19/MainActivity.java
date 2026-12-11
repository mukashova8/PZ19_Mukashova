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

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {

    ListView listView;
    Context context;
    LayoutInflater layoutInflater;
    static UserListAdapter userListAdapter;
    int positionActiveUser;

    static FrameLayout UserPanel;
    static TextView NameTextView, StateTextView, AgeTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Init();

        // 1. Добавляем тестовых пользователей
        new UserStaticInfo();

        // 2. Загружаем реальных пользователей из Firebase
        LoadUsersFromFirebase();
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

    // Загрузка реальных пользователей из Firebase
    private void LoadUsersFromFirebase() {
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference(UserStaticInfo.USERS_PROFILE_INFO);
        usersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                UserStaticInfo.users.clear();

                // Заново добавляем тестовых пользователей
                UserStaticInfo.users.add(new User("Иван", "Я усталь", 19, 0));
                UserStaticInfo.users.add(new User("Петр", "Работаю", 25, 1));
                UserStaticInfo.users.add(new User("Анна", "Сплю", 21, 2));
                UserStaticInfo.users.add(new User("Мария", "Учись", 22, 1));

                // Проходимся по всем пользователям из базы
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    String userId = postSnapshot.getKey(); // Получаем ID профиля из базы
                    String name = postSnapshot.child(UserStaticInfo.NAME).getValue(String.class);
                    String state = postSnapshot.child(UserStaticInfo.STATE).getValue(String.class);
                    Integer age = postSnapshot.child(UserStaticInfo.AGE).getValue(Integer.class);

                    // ФИЛЬТР: Если ID этого профиля совпадает с моим, пропускаем его (не показываем себя)
                    if (UserStaticInfo.profileId != null && UserStaticInfo.profileId.equals(userId)) {
                        continue;
                    }

                    if (name != null) {
                        boolean isExist = false;
                        // Проверка на дубликаты с тестовыми пользователями
                        for (User u : UserStaticInfo.users) {
                            if (u.getName().equals(name)) {
                                isExist = true;
                                break;
                            }
                        }

                        if (!isExist) {
                            UserStaticInfo.users.add(new User(name, state != null ? state : "Нет статуса", age != null ? age : 0, 1));
                        }
                    }
                }

                if (userListAdapter != null) {
                    userListAdapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) { }
        });
    }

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

    private void UserVisibility(boolean visible) {
        if (visible) {
            UserPanel.setVisibility(View.VISIBLE);
        } else {
            UserPanel.setVisibility(View.GONE);
        }
    }

    private static void InitPanel(User item) {
        if (NameTextView != null && item != null) {
            NameTextView.setText(item.getName());
            StateTextView.setText(item.getState());
            AgeTextView.setText(String.valueOf(item.getAge()));
        }
    }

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

            switch (currentUser.getStateSignal()) {
                case 0: stateRound.setBackgroundResource(R.drawable.back_offline); break;
                case 1: stateRound.setBackgroundResource(R.drawable.back_online); break;
                case 2: stateRound.setBackgroundResource(R.drawable.back_departed); break;
            }

            // Короткий клик
            currentView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    positionActiveUser = position;
                    InitPanel(getItem(position));
                    UserVisibility(true);
                }
            });

            // Длинный клик
            currentView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {
                    Intent intent = new Intent(MainActivity.this, ChatActivity.class);
                    intent.putExtra("chat_name", currentUser.getName());
                    startActivity(intent);
                    return true;
                }
            });

            return currentView;
        }
    }
}