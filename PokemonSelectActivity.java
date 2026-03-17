package com.example.pokearena;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.GridView;
import android.widget.Toast;
import android.content.Intent;

import com.example.pokearena.adapters.PokemonAdapter;

import org.json.JSONArray;

import java.util.ArrayList;

import io.socket.client.Socket;

public class PokemonSelectActivity extends AppCompatActivity {

    GridView grid;
    PokemonAdapter adapter;

    ArrayList<Integer> pokemons = new ArrayList<>();
    ArrayList<Integer> seleccionados = new ArrayList<>();

    Socket socket;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select);

        grid = findViewById(R.id.gridPokemon);

        adapter = new PokemonAdapter(this, pokemons);
        grid.setAdapter(adapter);

        socket = SocketManager.getSocket();

        // recibir pokemones del servidor
        socket.on("asignar_pokemones", args -> {

            runOnUiThread(() -> {

                JSONArray arr = (JSONArray) args[0];

                pokemons.clear();

                for (int i = 0; i < arr.length(); i++) {

                    pokemons.add(arr.optInt(i));

                }

                adapter.notifyDataSetChanged();

            });

        });

        // seleccionar pokemones
        grid.setOnItemClickListener((parent, view, position, id) -> {

            int pokemonId = pokemons.get(position);

            if (seleccionados.size() < 3) {

                seleccionados.add(pokemonId);

                Toast.makeText(this, "Elegido: " + pokemonId, Toast.LENGTH_SHORT).show();

            }

            if (seleccionados.size() == 3) {

                socket.emit("elegir_equipo", seleccionados);

                Toast.makeText(this, "Equipo enviado al servidor", Toast.LENGTH_LONG).show();

            }

        });

        // recibir resultado de batalla
        socket.on("resultado_batalla", args -> {

            runOnUiThread(() -> {

                Intent intent = new Intent(this, BattleActivity.class);
                startActivity(intent);

            });

        });

    }
}