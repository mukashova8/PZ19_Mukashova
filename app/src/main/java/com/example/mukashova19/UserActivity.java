package com.example.mukashova19;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class UserActivity extends AppCompatActivity {

    private User activeUser;
    private EditText NameTextView, StateTextView, AgeTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);
        Init();
        setUserInfo();
    }

    private void Init() {
        NameTextView = findViewById(R.id.NameTextView);
        StateTextView = findViewById(R.id.StateTextView);
        AgeTextView = findViewById(R.id.AgeTextView);

        // Получаем позицию пользователя, переданную из MainActivity
        int position = getIntent().getIntExtra("user_position", -1);
        if (position != -1) {
            activeUser = UserStaticInfo.users.get(position);
        }
    }

    private void setUserInfo() {
        if (activeUser != null) {
            NameTextView.setText(activeUser.getName());
            StateTextView.setText(activeUser.getState());
            AgeTextView.setText(String.valueOf(activeUser.getAge()));
        }
    }

    // Нажатие на кнопку "Назад"
    public void Back(View view) {
        finish();
    }

    // Нажатие на кнопку "Сохранить"
    public void Save(View view) {
        if (activeUser != null) {
            // Меняем имя и статус
            activeUser.setName(NameTextView.getText().toString());
            activeUser.setState(StateTextView.getText().toString());

            // Безопасно меняем возраст
            String ageStr = AgeTextView.getText().toString();
            try {
                activeUser.setAge(Integer.parseInt(ageStr));
            } catch (NumberFormatException e) {
                // Если ввели не число, оставляем старый возраст
            }
        }

        // Обновляем список и панель в MainActivity
        MainActivity.UpdateListAndUserPanel(activeUser);

        // Закрываем экран
        finish();
    }
}
