package com.example.pokearena;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;

import io.socket.client.Socket;

public class MainActivity extends AppCompatActivity {

    Socket socket;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        socket = SocketManager.getSocket();

        Button btn = findViewById(R.id.connectBtn);

        btn.setOnClickListener(v -> {

            socket.connect();

            Intent i = new Intent(this, PokemonSelectActivity.class);
            startActivity(i);

        });

    }
}