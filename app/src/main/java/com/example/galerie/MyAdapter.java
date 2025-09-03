package com.example.galerie;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.VideoView;
import android.widget.SeekBar; // For SeekBar
import android.widget.ImageButton;
import android.media.MediaPlayer;

import java.io.IOException;

import com.bumptech.glide.Glide;

import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory;
//import com.google.android.exoplayer2.upstream.DefaultHttpDataSourceFactory;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.SimpleExoPlayer;
import com.google.android.exoplayer2.source.MediaSource;
import com.google.android.exoplayer2.source.ProgressiveMediaSource;
import com.google.android.exoplayer2.ui.PlayerView;
import com.google.android.exoplayer2.upstream.DataSource;
import com.google.android.exoplayer2.util.Util;
import com.google.android.exoplayer2.Player;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.wajahatkarim3.easyflipview.EasyFlipView;


import java.util.ArrayList;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

public class MyAdapter extends RecyclerView.Adapter<MyAdapter.MyViewHolder> {

    private ArrayList<DataClass> dataList;
    private Context context;

    public MyAdapter(Context context, ArrayList<DataClass> dataList) {

        this.context = context;
        this.dataList = dataList;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.recycler_item, parent, false);
        return new MyViewHolder(view);
    }


    private void updateSeekBar(MyViewHolder holder, MediaPlayer mediaPlayer) {
        Runnable updateSeekBarRunnable = new Runnable() {
            @Override
            public void run() {
                if (mediaPlayer != null) {
                    int currentPosition = mediaPlayer.getCurrentPosition();
                    holder.audioSeekBar.setProgress(currentPosition);
                    holder.audioSeekBar.postDelayed(this, 100);
                }
            }
        };
        holder.audioSeekBar.postDelayed(updateSeekBarRunnable, 100);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        DataClass data = dataList.get(position);

        if (data.getFileType().equals("photo")){

        Glide.with(context).load(dataList.get(position).getFileURL()).into(holder.recyclerImage);
            holder.recyclerImage.setVisibility(View.VISIBLE);
            holder.recyclerVideo.setVisibility(View.GONE);
            holder.playPauseButton.setVisibility(View.GONE);
            holder.audioSeekBar.setVisibility(View.GONE);
        } else if (data.getFileType().equals("video")) {

            holder.recyclerVideo.setVisibility(View.VISIBLE);
            holder.recyclerImage.setVisibility(View.GONE);
            // Initialize ExoPlayer
            SimpleExoPlayer player = new SimpleExoPlayer.Builder(context).build();
            holder.recyclerVideo.setPlayer(player);


            MediaSource mediaSource = buildMediaSource(Uri.parse(dataList.get(position).getFileURL()));


            player.setPlayWhenReady(false);
            player.setRepeatMode(Player.REPEAT_MODE_OFF);
            player.prepare(mediaSource);
        } else if (data.getFileType().equals("audio")){

            holder.recyclerImage.setVisibility(View.GONE);
            holder.recyclerCaption.setText(data.getCaption());
            holder.recyclerCaption.setVisibility(View.VISIBLE);
            holder.playPauseButton.setVisibility(View.VISIBLE);
            holder.audioSeekBar.setVisibility(View.VISIBLE);


            MediaPlayer mediaPlayer = new MediaPlayer();
            try {
                mediaPlayer.setDataSource(context, Uri.parse(data.getFileURL()));
                mediaPlayer.prepare();
            } catch (IOException e) {
                e.printStackTrace();
            }


            holder.audioSeekBar.setMax(mediaPlayer.getDuration());


            holder.playPauseButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (mediaPlayer.isPlaying()) {
                        mediaPlayer.pause();
                        holder.playPauseButton.setImageResource(R.drawable.play);
                    } else {
                        mediaPlayer.start();
                        holder.playPauseButton.setImageResource(R.drawable.pause);
                        updateSeekBar(holder, mediaPlayer);
                    }
                }
            });


            holder.audioSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        mediaPlayer.seekTo(progress);
                    }
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {}

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {}
            });


            holder.mediaPlayer = mediaPlayer;
        }
        holder.recyclerCaption.setText(dataList.get(position).getCaption());

    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }

    public MediaSource buildMediaSource(Uri uri) {
        DataSource.Factory dataSourceFactory = new DefaultDataSourceFactory(context, Util.getUserAgent(context, "Mosaic"));
        MediaItem mediaItem = MediaItem.fromUri(uri);
        return new ProgressiveMediaSource.Factory(dataSourceFactory)
                .createMediaSource(mediaItem);
    }

    @Override
    public void onViewRecycled(@NonNull MyViewHolder holder) {
        super.onViewRecycled(holder);
        if (holder.recyclerVideo != null) {
            holder.recyclerVideo.setPlayer(null);
            holder.recyclerVideo.setVisibility(View.GONE);
        }
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {

        ImageView recyclerImage;
        PlayerView recyclerVideo;
        TextView recyclerCaption; 

        PlayerView audioPlayerView;
        ImageButton playPauseButton;
        SeekBar audioSeekBar;
        MediaPlayer mediaPlayer;
        View touchAreaView;
        EasyFlipView easyFlipView;


        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            recyclerImage = itemView.findViewById(R.id.recyclerImage);
            recyclerCaption = itemView.findViewById(R.id.recyclerCaption);
            recyclerVideo = itemView.findViewById(R.id.exoplayer_view);
            touchAreaView = itemView.findViewById(R.id.touchAreaView);
            easyFlipView = itemView.findViewById(R.id.easyFlipView);


            //audioPlayerView = itemView.findViewById(R.id.audioPlayerView);
            playPauseButton = itemView.findViewById(R.id.playPauseButton);
            audioSeekBar = itemView.findViewById(R.id.audioSeekBar);
            mediaPlayer = new MediaPlayer();


            touchAreaView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    easyFlipView.flipTheView();
                }
            });

        }
    }
}
