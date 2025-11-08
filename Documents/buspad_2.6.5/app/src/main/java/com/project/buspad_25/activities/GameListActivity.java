package com.project.buspad_25.activities;

import android.Manifest;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.project.buspad_25.utils.PermissionHelper;
import com.project.buspad_25.R;
import com.project.buspad_25.adapters.GameAdapter;
import com.project.buspad_25.models.GameItem;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class GameListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private List<GameItem> gameItems;
    private GameAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game_list);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 4));

        gameItems = new ArrayList<>();
        adapter = new GameAdapter(this, gameItems);
        recyclerView.setAdapter(adapter);

        // Check storage permission before fetching games
        if (!PermissionHelper.checkAndRequest(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
            // Wait for user to grant permission in onRequestPermissionsResult
            return;
        }

        fetchGameList();

        ImageView backButton = findViewById(R.id.back_main);
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(GameListActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void fetchGameList() {
        String url = "http://192.168.8.222/managerfile/game.php";

        RequestQueue queue = Volley.newRequestQueue(getApplicationContext());

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        gameItems.clear();
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);

                            String name = obj.optString("name", "Unknown");
                            String path = obj.optString("url", "");
                            String thumbnail = obj.optString("thumbnail", "");

                            gameItems.add(new GameItem(name, path, thumbnail));
                        }
                        adapter.notifyDataSetChanged();
                    } catch (JSONException e) {
                        Toast.makeText(GameListActivity.this, "Data error", Toast.LENGTH_SHORT).show();
                        e.printStackTrace();
                    }
                },
                error -> {
                    Toast.makeText(GameListActivity.this, "Failed to load games", Toast.LENGTH_SHORT).show();
                    error.printStackTrace();
                });

        queue.add(request);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (PermissionHelper.handlePermissionResult(requestCode, permissions, grantResults)) {
            // Permission granted → fetch game list
            fetchGameList();
        } else {
            Toast.makeText(this, "Storage permission denied!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
