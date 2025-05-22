package com.gamestar.perfectpiano.learn;

public class SongItem {
    private String songPath;
    private String imagePath;
    private String songName; // New field

    public SongItem(String songPath, String imagePath, String songName) {
        this.songPath = songPath;
        this.imagePath = imagePath;
        this.songName = songName; // Assign artist
    }

    public String getSongPath() {
        return songPath;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getSongName() {
        return songName;
    } // Getter for artist
}
