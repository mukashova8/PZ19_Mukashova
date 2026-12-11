package com.example.mukashova19;

<<<<<<< HEAD
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
=======
import android.media.MediaPlayer;
import android.os.Bundle;
>>>>>>> c4bd580e14dfc65d2deafb784a77ce33482a0c05

import androidx.appcompat.app.AppCompatActivity;

public class LoadedUserDataActivity extends AppCompatActivity {

    MediaPlayer mPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_loaded_user_data);
        Init();
<<<<<<< HEAD

        // Запускаем таймер на 2.5 секунды (2500 мс)
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                // Переходим на MainActivity
                Intent intent = new Intent(LoadedUserDataActivity.this, MainActivity.class);
                startActivity(intent);
                finish(); // Закрываем экран загрузки, чтобы нельзя было вернуться назад
            }
        }, 2500);
=======
>>>>>>> c4bd580e14dfc65d2deafb784a77ce33482a0c05
    }

    private void Init() {
        mPlayer = MediaPlayer.create(this, R.raw.noise);
        if (mPlayer != null) {
            mPlayer.setVolume(0.2f, 0.2f);
            mPlayer.setLooping(true);
            mPlayer.start();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (mPlayer != null) {
            mPlayer.start();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mPlayer != null && mPlayer.isPlaying()) {
            mPlayer.pause();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mPlayer != null) {
            if (mPlayer.isPlaying()) {
                mPlayer.stop();
            }
            mPlayer.release();
            mPlayer = null;
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        if (mPlayer != null && mPlayer.isPlaying()) {
            mPlayer.stop();
        }
    }
}