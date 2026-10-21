package com.example.a52300036_lab07;

import android.net.Uri;

public class MediaItem {
    public final long id;
    public final Uri uri;
    public final String name;
    public final long dateModified;
    public final boolean isVideo;

    public MediaItem(long id, Uri uri, String name, long dateModified, boolean isVideo) {
        this.id = id;
        this.uri = uri;
        this.name = name;
        this.dateModified = dateModified;
        this.isVideo = isVideo;
    }
}