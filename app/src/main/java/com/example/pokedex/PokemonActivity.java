package com.example.pokedex;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class PokemonActivity extends AppCompatActivity {
    private TextView pokemonName, pokemonNumber, pokemonType1, pokemonType2;
    private String url;
    private Button backButton;
    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pokemon);

        requestQueue = Volley.newRequestQueue(getApplicationContext());

        backButton = findViewById(R.id.backButton);

        url = getIntent().getStringExtra("url");

        pokemonName = findViewById(R.id.pokemonName);
        pokemonNumber = findViewById(R.id.pokemonNumber);
        pokemonType1 = findViewById(R.id.pokemonType1);
        pokemonType2 = findViewById(R.id.pokemonType2);

        load();

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(PokemonActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    public void load() {
        pokemonType1.setText("");
        pokemonType2.setText("");
        final JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    pokemonName.setText(response.getString("name"));
                    pokemonNumber.setText(String.format("#%03d", response.getInt("id")));
                    JSONArray typeEntries = response.getJSONArray("types");

                    for (int i =0; i < typeEntries.length(); i++) {
                        JSONObject typeEntry = typeEntries.getJSONObject(i);
                        int slot = typeEntry.getInt("slot");
                        String type = typeEntry.getJSONObject("type").getString("name");

                        if (slot == 1) {
                            pokemonType1.setText(type);
                        }
                        else if (slot == 2) {
                            pokemonType2.setText(type);
                        }

                    }

                } catch (JSONException e) {
                    Log.e("pokemonLoading", "Pokemon json error", e);
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.e("pokemonLoading", "Pokemon details error");
            }
        });
        requestQueue.add(request);
    }
}