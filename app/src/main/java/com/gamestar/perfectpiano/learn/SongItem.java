package com.gamestar.perfectpiano.learn;

public class SongItem {
    private final String songPath;
    private final String imagePath;
    private final String songName;

    public SongItem(String songPath, String imagePath, String songName) {
        this.songPath = songPath;
        this.imagePath = imagePath;
        this.songName = songName;
    }

    public String getSongPath() {
        return songPath;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getSongName() {
        return songName;
    }
}
