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
<<<<<<< HEAD

        // ЗАКОММЕНТИРОВАНО: Теперь приложение не будет входить автоматически
        // CheckSignInfo();
=======
        CheckSignInfo();
>>>>>>> c4bd580e14dfc65d2deafb784a77ce33482a0c05
    }

    private void Init() {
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

        LoginTextView = findViewById(R.id.LoginTextView);
        PasswordTextView = findViewById(R.id.PasswordTextView);
        NewLoginTextView = findViewById(R.id.NewLoginTextView);
        NewPasswordTextView = findViewById(R.id.NewPasswordTextView);
        NewAgeTextView = findViewById(R.id.NewAgeTextView);
        NewNameTextView = findViewById(R.id.NewNameTextView);
        NewStateTextView = findViewById(R.id.NewStateTextView);
    }

    private void CheckSignInfo() {
        SharedPreferences sp = getSharedPreferences(Transform.APP_PREFERENCES, Context.MODE_PRIVATE);
        String login = sp.getString(Transform.LOGIN, "");
        String password = sp.getString(Transform.PASSWORD, "");

        LoginTextView.setText(login);
        PasswordTextView.setText(password);

        if (!login.isEmpty() && !password.isEmpty()) {
            SignIn(); // Вызов без параметров
        }
    }

    private boolean EditTextNoNullWithAnimation(EditText animationTextView) {
        boolean NoNullText = !animationTextView.getText().toString().trim().isEmpty();
        Animation animation = AnimationUtils.loadAnimation(this, R.anim.error_edit);
        if (!NoNullText) {
            animationTextView.startAnimation(animation);
        }
        return NoNullText;
    }

    // Обработчик кнопки вызывает метод без параметров
    public void SignIn(View view) {
        SignIn();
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

    private void goNext(String profileId, String login, String password) {
        Transform.saveUser(getSharedPreferences(Transform.APP_PREFERENCES, Context.MODE_PRIVATE), login, password);
        UserStaticInfo.profileId = profileId;

        Intent intent = new Intent(SignActivity.this, LoadedUserDataActivity.class);
        startActivity(intent);
        finish();
    }

    private void CantSignIn() {
        Toast.makeText(this, "Неверный логин или пароль", Toast.LENGTH_SHORT).show();
    }


    private String getNewLogin() { return NewLoginTextView.getText().toString().trim(); }
    private String getNewPassword() { return NewPasswordTextView.getText().toString().trim(); }
    private String getNewName() { return NewNameTextView.getText().toString().trim(); }
    private String getNewState() { return NewStateTextView.getText().toString().trim(); }
    private int getNewAge() { return Transform.parseIntOrDefault(NewAgeTextView.getText().toString().trim(), 0); }

    public void SignUp(View view) {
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
                    if (!dataSnapshot.child(UserStaticInfo.PASSWORD).exists()) {
                        FirebaseDatabase database = FirebaseDatabase.getInstance();
                        String id = database.getReference(UserStaticInfo.USERS_PROFILE_INFO).push().getKey();

                        if (id != null) {
                            database.getReference(UserStaticInfo.USERS_SIGN_IN_INFO).child(newLogin).child(UserStaticInfo.PASSWORD).setValue(getNewPassword());
                            database.getReference(UserStaticInfo.USERS_SIGN_IN_INFO).child(newLogin).child(UserStaticInfo.PROFILE_ID).setValue(id);

                            database.getReference(UserStaticInfo.USERS_PROFILE_INFO).child(id).child(UserStaticInfo.AGE).setValue(getNewAge());
                            database.getReference(UserStaticInfo.USERS_PROFILE_INFO).child(id).child(UserStaticInfo.NAME).setValue(getNewName());
                            database.getReference(UserStaticInfo.USERS_PROFILE_INFO).child(id).child(UserStaticInfo.STATE).setValue(getNewState());

                            goNext(id, newLogin, getNewPassword());
                        }
                    } else {
                        Toast.makeText(SignActivity.this, R.string.UserExistMessage, Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) { }
            });
        }
    }
}