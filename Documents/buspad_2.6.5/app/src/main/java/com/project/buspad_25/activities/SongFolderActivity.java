package com.project.buspad_25.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import com.project.buspad_25.R;
import com.project.buspad_25.adapters.SongAdapter;
import com.project.buspad_25.models.Song;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class SongFolderActivity extends AppCompatActivity {

    TextView playerPosition, playerDuration, currentSongTitle;
    SeekBar seekBar;
    ImageView btRew, btPlay, btPause, btFf;
    MediaPlayer mediaPlayer;
    Handler handler = new Handler();
    Runnable runnable;
    ListView songListView;

    ArrayList<Song> songList = new ArrayList<>();
    SongAdapter songAdapter;
    int currentSongIndex = 0;
    String folderName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_song_folder);

        // Get folder name from intent
        folderName = getIntent().getStringExtra("folderName");

        playerPosition = findViewById(R.id.player_position);
        playerDuration = findViewById(R.id.player_duration);
        currentSongTitle = findViewById(R.id.current_song_title);
        seekBar = findViewById(R.id.seek_id);
        btRew = findViewById(R.id.bt_rew);
        btPlay = findViewById(R.id.bt_play);
        btPause = findViewById(R.id.bt_pause);
        btFf = findViewById(R.id.bt_ff);
        songListView = findViewById(R.id.song_list);

        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        mediaPlayer = new MediaPlayer();

        songAdapter = new SongAdapter(this, songList);
        songListView.setAdapter(songAdapter);

        new FetchSongsTask().execute();

        findViewById(R.id.back_main).setOnClickListener(v -> {
            startActivity(new Intent(SongFolderActivity.this, MusicActivity.class));
            finish();
        });

        songListView.setOnItemClickListener((parent, view, position, id) -> {
            currentSongIndex = position;
            playSong(songList.get(currentSongIndex));
            songAdapter.setSelectedPosition(position);
        });

        btPlay.setOnClickListener(v -> {
            if (isMediaPlayerReady()) {
                mediaPlayer.start();
                handler.postDelayed(runnable, 0);
                btPlay.setVisibility(View.GONE);
                btPause.setVisibility(View.VISIBLE);
            }
        });

        btPause.setOnClickListener(v -> {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                handler.removeCallbacks(runnable);
                btPause.setVisibility(View.GONE);
                btPlay.setVisibility(View.VISIBLE);
            }
        });

        btFf.setOnClickListener(v -> {
            if (currentSongIndex < songList.size() - 1) {
                currentSongIndex++;
            } else {
                currentSongIndex = 0;
            }
            playSong(songList.get(currentSongIndex));
            songAdapter.setSelectedPosition(currentSongIndex);
        });

        btRew.setOnClickListener(v -> {
            if (currentSongIndex > 0) {
                currentSongIndex--;
            } else {
                currentSongIndex = songList.size() - 1;
            }
            playSong(songList.get(currentSongIndex));
            songAdapter.setSelectedPosition(currentSongIndex);
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer.isPlaying()) {
                    mediaPlayer.seekTo(progress);
                }
                playerPosition.setText(convertFormat(mediaPlayer.getCurrentPosition()));
            }

            @Override
            public void onStartTrackingTouch(SeekBar sb) {
                if (mediaPlayer.isPlaying()) mediaPlayer.pause();
            }

            @Override
            public void onStopTrackingTouch(SeekBar sb) {
                if (!mediaPlayer.isPlaying()) {
                    mediaPlayer.start();
                    handler.postDelayed(runnable, 0);
                }
            }
        });

        mediaPlayer.setOnCompletionListener(mp -> {
            currentSongIndex = (currentSongIndex + 1) % songList.size(); // Loop to next song
            playSong(songList.get(currentSongIndex));
            songAdapter.setSelectedPosition(currentSongIndex);
        });

        runnable = new Runnable() {
            @Override
            public void run() {
                if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                    seekBar.setProgress(mediaPlayer.getCurrentPosition());
                    handler.postDelayed(this, 500);
                }
            }
        };
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    private class FetchSongsTask extends AsyncTask<Void, Void, List<Song>> {
        @Override
        protected List<Song> doInBackground(Void... voids) {
            List<Song> songs = new ArrayList<>();
            HttpURLConnection conn = null;
            try {
                String apiUrl = "http://192.168.8.222/managerfile/get_songs.php?folder="
                        + URLEncoder.encode(folderName, "UTF-8"); // Encode folder name
                URL url = new URL(apiUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(10000); // 10s timeout
                conn.setReadTimeout(10000);

                int responseCode = conn.getResponseCode();
                Log.d("FetchSongsTask", "HTTP response code: " + responseCode);

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(conn.getInputStream(), "UTF-8")
                    );
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) response.append(line);
                    reader.close();

                    Log.d("FetchSongsTask", "JSON response: " + response.toString());

                    JSONArray jsonArray = new JSONArray(response.toString());
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject obj = jsonArray.getJSONObject(i);
                        String name = obj.getString("name");
                        String urlPath = obj.getString("url");
                        songs.add(new Song(name, urlPath));
                    }
                } else {
                    Log.e("FetchSongsTask", "HTTP error: " + responseCode);
                }

            } catch (Exception e) {
                Log.e("FetchSongsTask", "Error fetching songs: " + e.getMessage());
            } finally {
                if (conn != null) conn.disconnect();
            }
            return songs;
        }

        @Override
        protected void onPostExecute(List<Song> result) {
            if (result.isEmpty()) {
                Toast.makeText(SongFolderActivity.this, "No songs found", Toast.LENGTH_SHORT).show();
            } else {
                songList.clear();
                songList.addAll(result);
                songAdapter.notifyDataSetChanged();
            }
        }
    }



    private void playSong(Song song) {
        if (song == null || song.getSongFilePath() == null) {
            Toast.makeText(this, "Invalid song data", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            if (mediaPlayer.isPlaying()) mediaPlayer.stop();
            mediaPlayer.reset();
            mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);

            // Only encode spaces and parentheses
            String url = song.getSongFilePath()
                    .replace(" ", "%20")
                    .replace("(", "%28")
                    .replace(")", "%29");

            mediaPlayer.setDataSource(url);
            mediaPlayer.setOnPreparedListener(mp -> {
                mp.start();
                currentSongTitle.setText(song.getSongName());
                currentSongTitle.setSelected(true);
                playerDuration.setText(convertFormat(mp.getDuration()));
                playerPosition.setText(convertFormat(0));
                seekBar.setMax(mp.getDuration());
                handler.postDelayed(runnable, 500);
                btPlay.setVisibility(View.GONE);
                btPause.setVisibility(View.VISIBLE);
            });
            mediaPlayer.prepareAsync();

        } catch (Exception e) {
            Log.e("SongFolderActivity", "Error playing song: " + e.getMessage());
            Toast.makeText(this, "Cannot play this song", Toast.LENGTH_SHORT).show();
        }
    }



    private boolean isMediaPlayerReady() {
        return mediaPlayer != null &&
                (mediaPlayer.getCurrentPosition() >= 0 || mediaPlayer.getDuration() > 0);
    }

    @SuppressLint("DefaultLocale")
    private String convertFormat(int duration) {
        return String.format("%02d:%02d",
                TimeUnit.MILLISECONDS.toMinutes(duration),
                TimeUnit.MILLISECONDS.toSeconds(duration) -
                        TimeUnit.MINUTES.toSeconds(TimeUnit.MILLISECONDS.toMinutes(duration)));
    }
}
