package com.example.pokearena;

import android.os.Bundle;
import android.os.Handler;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONException;
import org.json.JSONObject;
import io.socket.client.Socket;
import io.socket.emitter.Emitter;

public class BattleActivity extends AppCompatActivity {

    private TextView resultText;
    private Socket socket;
    private boolean resultadoRecibido = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_battle);

        resultText = findViewById(R.id.resultText);
        socket = SocketManager.getSocket();

        // Verificar si el socket está conectado
        if (!socket.connected()) {
            socket.connect();
        }

        // Escuchar el resultado de la batalla
        socket.on("resultado_batalla", onBattleResult);

        // Timeout por si el servidor no responde
        new Handler().postDelayed(() -> {
            if (!resultadoRecibido) {
                runOnUiThread(() -> {
                    resultText.setText("⏰ Tiempo de espera agotado");
                    Toast.makeText(this, "No se recibió respuesta del servidor", Toast.LENGTH_LONG).show();
                });
            }
        }, 10000); // 10 segundos de timeout
    }

    private Emitter.Listener onBattleResult = new Emitter.Listener() {
        @Override
        public void call(Object... args) {
            resultadoRecibido = true;

            runOnUiThread(() -> {
                try {
                    if (args.length > 0 && args[0] instanceof JSONObject) {
                        JSONObject result = (JSONObject) args[0];

                        // Extraer datos del resultado
                        int wins1 = result.getInt("wins1");
                        int wins2 = result.getInt("wins2");
                        String winner = result.getString("winner");

                        // Determinar si ganó el jugador actual
                        boolean playerWon = determinarGanador(wins1, wins2);

                        // Actualizar UI según el resultado
                        actualizarUI(playerWon, wins1, wins2, winner);

                    } else if (args.length > 0 && args[0] instanceof String) {
                        // Si el resultado viene como String
                        String resultado = (String) args[0];
                        resultText.setText(resultado);

                    } else {
                        resultText.setText("¡Batalla finalizada!");
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                    resultText.setText("Error al procesar resultado");
                    Toast.makeText(BattleActivity.this, "Error en datos de batalla", Toast.LENGTH_SHORT).show();
                }
            });
        }
    };

    private boolean determinarGanador(int wins1, int wins2) {
        // Aquí deberías implementar la lógica para saber si el jugador actual ganó
        // Por ahora, asumimos que el jugador es el primero (wins1)
        // Puedes mejorar esto pasando el ID del jugador desde PokemonSelectActivity
        return wins1 > wins2;
    }

    private void actualizarUI(boolean playerWon, int wins1, int wins2, String winner) {
        String resultadoTexto;
        int colorTexto;

        if (playerWon) {
            resultadoTexto = "🏆 ¡VICTORIA! 🏆\n\n" +
                    "Has ganado la batalla";
            colorTexto = getResources().getColor(android.R.color.holo_green_dark);
        } else {
            resultadoTexto = "💔 DERROTA 💔\n\n" +
                    "Has perdido la batalla";
            colorTexto = getResources().getColor(android.R.color.holo_red_dark);
        }

        // Agregar detalles de la batalla
        resultadoTexto += String.format("\n\n📊 Resultado: %d - %d", wins1, wins2);

        if (winner != null && !winner.isEmpty()) {
            resultadoTexto += "\n🏅 Ganador: " + capitalizeFirstLetter(winner);
        }

        resultText.setText(resultadoTexto);
        resultText.setTextColor(colorTexto);

        // Programar regreso automático después de 5 segundos
        new Handler().postDelayed(() -> {
            runOnUiThread(() -> {
                // Volver a la pantalla de selección
                finish();
            });
        }, 5000);
    }

    private String capitalizeFirstLetter(String text) {
        if (text == null || text.isEmpty()) return text;
        return text.substring(0, 1).toUpperCase() + text.substring(1);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Limpiar listeners para evitar memory leaks
        socket.off("resultado_batalla", onBattleResult);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        // Si el usuario presiona back, limpiar el listener
        socket.off("resultado_batalla", onBattleResult);
    }
}
