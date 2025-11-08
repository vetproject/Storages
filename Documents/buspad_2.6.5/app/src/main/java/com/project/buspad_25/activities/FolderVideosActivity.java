
package com.project.buspad_25.activities;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import com.project.buspad_25.R;
import com.project.buspad_25.adapters.VideoAdapter;
import com.project.buspad_25.models.Video;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class FolderVideosActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private VideoAdapter adapter;
    private final List<Video> videoList = new ArrayList<>();
    private String folderName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_folder_videos);

        // Set up the back button
        ImageView backButton = findViewById(R.id.back_main);
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(FolderVideosActivity.this, VideosActivity.class);
            startActivity(intent);
            finish();
        });

        recyclerView = findViewById(R.id.recycler_videos);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new VideoAdapter(this, videoList);
        recyclerView.setAdapter(adapter);

        // Get selected folder name
        folderName = getIntent().getStringExtra("folderName");


        new FetchVideosTask().execute();
    }

    private class FetchVideosTask extends AsyncTask<Void, Void, List<Video>> {
        @Override
        protected List<Video> doInBackground(Void... voids) {
            List<Video> videos = new ArrayList<>();
            try {
                URL url = new URL("http://192.168.8.222/managerfile/getVideos.php?folder=" + folderName);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder builder = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    builder.append(line);
                }

                JSONArray array = new JSONArray(builder.toString());
                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);
                    String name = obj.getString("name");
                    String videoUrl = obj.getString("url");
                    String duration = obj.getString("duration");
                    videos.add(new Video(name, videoUrl, duration));
                }

                reader.close();
                conn.disconnect();
            } catch (Exception e) {
                Log.e("FetchVideosTask", "Error: " + e.getMessage());
            }

            return videos;
        }

        @Override
        protected void onPostExecute(List<Video> result) {
            if (result.isEmpty()) {
                Toast.makeText(FolderVideosActivity.this, "No videos found", Toast.LENGTH_SHORT).show();
            } else {
                videoList.clear();
                videoList.addAll(result);
                adapter.notifyDataSetChanged();
            }
        }
    }

}
