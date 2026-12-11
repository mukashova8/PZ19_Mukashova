package com.example.mukashova19;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.TabHost;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class SignActivity extends AppCompatActivity {

    private EditText LoginTextView, PasswordTextView;
    private EditText NewLoginTextView, NewPasswordTextView, NewAgeTextView, NewNameTextView, NewStateTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign);
        Init();

        // АВТОВХОД ОТКЛЮЧЕН. Приложение всегда будет показывать этот экран при старте.
        // CheckSignInfo();
    }

    private void Init() {
        // Настройка вкладок
        TabHost tabHost = findViewById(R.id.tabHost);
        tabHost.setup();

        TabHost.TabSpec tabSpec = tabHost.newTabSpec("tag1");
        tabSpec.setContent(R.id.tabSignIn);
        tabSpec.setIndicator("Вход");
        tabHost.addTab(tabSpec);

        tabSpec = tabHost.newTabSpec("tag2");
        tabSpec.setContent(R.id.tabSignUp);
        tabSpec.setIndicator("Регистрация");
        tabHost.addTab(tabSpec);

        tabHost.setCurrentTab(0);

        // Привязка элементов по ID
        LoginTextView = findViewById(R.id.LoginTextView);
        PasswordTextView = findViewById(R.id.PasswordTextView);
        NewLoginTextView = findViewById(R.id.NewLoginTextView);
        NewPasswordTextView = findViewById(R.id.NewPasswordTextView);
        NewAgeTextView = findViewById(R.id.NewAgeTextView);
        NewNameTextView = findViewById(R.id.NewNameTextView);
        NewStateTextView = findViewById(R.id.NewStateTextView);
    }

    // Метод проверки пустоты полей с анимацией
    private boolean EditTextNoNullWithAnimation(EditText animationTextView) {
        boolean NoNullText = !animationTextView.getText().toString().trim().isEmpty();
        Animation animation = AnimationUtils.loadAnimation(this, R.anim.error_edit);
        if (!NoNullText) {
            animationTextView.startAnimation(animation);
        }
        return NoNullText;
    }

    // ================= ЛОГИКА ВХОДА =================

    // Вызывается из XML (android:onClick="SignIn")
    public void SignIn(View view) {
        SignIn(); // Вызов основного метода со скобками
    }

    public void SignIn() {
        if (EditTextNoNullWithAnimation(PasswordTextView) & EditTextNoNullWithAnimation(LoginTextView)) {
            String login = LoginTextView.getText().toString().trim();
            String password = PasswordTextView.getText().toString().trim();

            FirebaseDatabase database = FirebaseDatabase.getInstance();
            DatabaseReference myRef = database.getReference(UserStaticInfo.USERS_SIGN_IN_INFO);

            myRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    // Проверяем, есть ли такой логин и совпадает ли пароль
                    Object value = dataSnapshot.child(login).child(UserStaticInfo.PASSWORD).getValue();
                    if (value != null && value.toString().equals(password)) {
                        Object profileIdValue = dataSnapshot.child(login).child(UserStaticInfo.PROFILE_ID).getValue();
                        if (profileIdValue != null) {
                            goNext(profileIdValue.toString(), login, password);
                        } else {
                            CantSignIn();
                        }
                    } else {
                        CantSignIn();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(SignActivity.this, "Ошибка базы данных", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    // Переход на следующий экран после успешного входа
    private void goNext(String profileId, String login, String password) {
        // Сохраняем данные в память телефона (на случай, если захотите включить автовход)
        Transform.saveUser(getSharedPreferences(Transform.APP_PREFERENCES, Context.MODE_PRIVATE), login, password);

        // Запоминаем ID текущего пользователя глобально (для чатов)
        UserStaticInfo.profileId = profileId;

        Intent intent = new Intent(SignActivity.this, LoadedUserDataActivity.class);
        startActivity(intent);
        finish(); // Закрываем экран входа
    }

    private void CantSignIn() {
        Toast.makeText(this, "Неверный логин или пароль", Toast.LENGTH_SHORT).show();
    }

    // ================= ЛОГИКА РЕГИСТРАЦИИ =================

    private String getNewLogin() { return NewLoginTextView.getText().toString().trim(); }
    private String getNewPassword() { return NewPasswordTextView.getText().toString().trim(); }
    private String getNewName() { return NewNameTextView.getText().toString().trim(); }
    private String getNewState() { return NewStateTextView.getText().toString().trim(); }
    private int getNewAge() { return Transform.parseIntOrDefault(NewAgeTextView.getText().toString().trim(), 0); }

    // Вызывается из XML (android:onClick="SignUp")
    public void SignUp(View view) {
        // Проверяем, что поля не пустые
        if (EditTextNoNullWithAnimation(NewLoginTextView) &
                EditTextNoNullWithAnimation(NewPasswordTextView) &
                EditTextNoNullWithAnimation(NewNameTextView) &
                EditTextNoNullWithAnimation(NewStateTextView)) {

            String newLogin = getNewLogin();

            FirebaseDatabase database1 = FirebaseDatabase.getInstance();
            DatabaseReference myRef = database1.getReference(UserStaticInfo.USERS_SIGN_IN_INFO).child(newLogin);

            myRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    // Если пароля для этого логина нет, значит логин свободен
                    if (!dataSnapshot.child(UserStaticInfo.PASSWORD).exists()) {
                        FirebaseDatabase database = FirebaseDatabase.getInstance();
                        String id = database.getReference(UserStaticInfo.USERS_PROFILE_INFO).push().getKey();

                        if (id != null) {
                            // Сохраняем логин и пароль
                            database.getReference(UserStaticInfo.USERS_SIGN_IN_INFO).child(newLogin).child(UserStaticInfo.PASSWORD).setValue(getNewPassword());
                            database.getReference(UserStaticInfo.USERS_SIGN_IN_INFO).child(newLogin).child(UserStaticInfo.PROFILE_ID).setValue(id);

                            // Сохраняем профиль пользователя
                            database.getReference(UserStaticInfo.USERS_PROFILE_INFO).child(id).child(UserStaticInfo.AGE).setValue(getNewAge());
                            database.getReference(UserStaticInfo.USERS_PROFILE_INFO).child(id).child(UserStaticInfo.NAME).setValue(getNewName());
                            database.getReference(UserStaticInfo.USERS_PROFILE_INFO).child(id).child(UserStaticInfo.STATE).setValue(getNewState());

                            // Переходим на главный экран
                            goNext(id, newLogin, getNewPassword());
                        }
                    } else {
                        Toast.makeText(SignActivity.this, "Пользователь с таким логином уже существует", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) { }
            });
        }
    }
}