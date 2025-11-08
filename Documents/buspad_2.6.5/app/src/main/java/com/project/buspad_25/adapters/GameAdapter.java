package com.project.buspad_25.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.project.buspad_25.models.GameItem;
import com.project.buspad_25.R;
import com.project.buspad_25.activities.GameActivity;

import java.util.List;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class GameAdapter extends RecyclerView.Adapter<GameAdapter.GameViewHolder> {

    private Context context;
    private List<GameItem> gameList;

    public GameAdapter(Context context, List<GameItem> gameList) {
        this.context = context;
        this.gameList = gameList;
    }

    @NonNull
    @Override
    public GameViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_game, parent, false);
        return new GameViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GameViewHolder holder, int position) {
        GameItem game = gameList.get(position);
        holder.title.setText(game.getName());

        // Load image from URL using Glide
        Glide.with(context)
                .load(game.getThumbnailUrl())
                .placeholder(R.drawable.game_default) // fallback image
                .into(holder.image);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, GameActivity.class);
            intent.putExtra("gamePath", game.getAssetPath());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return gameList.size();
    }

    public static class GameViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView title;

        public GameViewHolder(View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.game_image);
            title = itemView.findViewById(R.id.game_title);
        }
    }
}
