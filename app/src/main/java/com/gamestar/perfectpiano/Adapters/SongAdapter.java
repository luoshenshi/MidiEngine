package com.gamestar.perfectpiano.Adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.gamestar.perfectpiano.R;
import com.gamestar.perfectpiano.learn.SongItem;

import java.util.ArrayList;

public class SongAdapter extends RecyclerView.Adapter<SongAdapter.ViewHolder> {
    private ArrayList<SongItem> songList;
    private Context context;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(String songName);
    }

    public SongAdapter(ArrayList<SongItem> songList, Context context, OnItemClickListener listener) {
        this.songList = songList;
        this.context = context;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.song_list_item_layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SongItem song = songList.get(position);
        holder.songName.setText(song.getSongName() != null ? song.getSongName().split("-").length > 1 ? song.getSongName().split("-")[0] : song.getSongName() : "Unknown Song");
        holder.artistName.setText(song.getSongName() != null ? song.getSongName().split("-").length > 1 ? song.getSongName().split("-")[1] : "" : "");

        // Load image using Glide
        try {
            Glide.with(context)
                    .load("file:///android_asset/" + song.getImagePath())
                    .into(holder.albumCover);
        } catch (Exception e) {
            e.printStackTrace();
        }

        holder.itemView.setOnClickListener(v -> listener.onItemClick(song.getSongPath()));
    }

    @Override
    public int getItemCount() {
        return songList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView songName;
        ImageView albumCover;
        TextView artistName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            songName = itemView.findViewById(R.id.title);
            albumCover = itemView.findViewById(R.id.album_art);
            artistName = itemView.findViewById(R.id.artist);

        }
    }
}
