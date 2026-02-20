package com.example.eventapp;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (savedInstanceState == null) {
            open(new StartFragment(), false);
        }
    }

    public void open(Fragment f, boolean addToBackStack) {
        var tx = getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.container, f);

        if (addToBackStack) tx.addToBackStack(null);
        tx.commit();
    }
}