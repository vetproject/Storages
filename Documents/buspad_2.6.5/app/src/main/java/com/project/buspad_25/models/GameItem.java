package com.project.buspad_25.models;

public class GameItem {
    private String name;
    private String assetPath;
    private String thumbnailUrl; // <-- use URL instead of drawable

    public GameItem(String name, String assetPath, String thumbnailUrl) {
        this.name = name;
        this.assetPath = assetPath;
        this.thumbnailUrl = thumbnailUrl;
    }

    public String getName() { return name; }
    public String getAssetPath() { return assetPath; }
    public String getThumbnailUrl() { return thumbnailUrl; }
}
