package com.example.a52300036_lab07;

import android.graphics.Bitmap;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MediaAdapter extends RecyclerView.Adapter<MediaAdapter.VH> {

    public interface Listener {
        void onSelectionChanged(int count);
    }

    private final List<MediaItem> data;
    private final Set<Long> selected = new HashSet<>();
    private final Listener listener;
    private boolean selectionMode = false;

    public MediaAdapter(List<MediaItem> data, Listener listener) {
        this.data = data;
        this.listener = listener;
    }

    public Set<Long> getSelected() { return selected; }

    public void clearSelection() {
        selected.clear();
        selectionMode = false;
        notifyDataSetChanged();
        listener.onSelectionChanged(0);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_media, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        MediaItem item = data.get(position);
        holder.tvName.setText(item.name);
        holder.tvType.setText(item.isVideo ? "Video" : "Ảnh");

        if (item.isVideo) {
            holder.img.setImageResource(android.R.drawable.ic_media_play);
        } else {
            Bitmap thumbnail = null;
            try {
                thumbnail = MediaStore.Images.Thumbnails.getThumbnail(
                        holder.itemView.getContext().getContentResolver(),
                        item.id, MediaStore.Images.Thumbnails.MINI_KIND, null);
            } catch (Exception e) { e.printStackTrace(); }

            if (thumbnail != null) holder.img.setImageBitmap(thumbnail);
            else holder.img.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        boolean isSelected = selected.contains(item.id);
        holder.itemView.setBackgroundColor(isSelected ? 0x33FF4081 : 0xFFFFFFFF);
        holder.imgCheck.setVisibility(isSelected ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> {
            if (selectionMode) toggleSelection(item);
        });

        holder.itemView.setOnLongClickListener(v -> {
            selectionMode = true;
            toggleSelection(item);
            return true;
        });
    }

    private void toggleSelection(MediaItem item) {
        if (selected.contains(item.id)) selected.remove(item.id);
        else selected.add(item.id);
        notifyDataSetChanged();
        listener.onSelectionChanged(selected.size());
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView img, imgCheck;
        TextView tvName, tvType;
        VH(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgMedia);
            imgCheck = itemView.findViewById(R.id.imgCheck);
            tvName = itemView.findViewById(R.id.tvName);
            tvType = itemView.findViewById(R.id.tvType);
        }
    }
}