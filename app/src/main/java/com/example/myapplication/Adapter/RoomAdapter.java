package com.example.myapplication.Adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.Room;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    private static final int[] ROOM_IMAGES = {
            R.drawable.img_2,  R.drawable.img,  R.drawable.img_3,
            R.drawable.img_1, R.drawable.img_4, R.drawable.img_5, R.drawable.img_6
    };

    private List<Room> roomList;
    private final Context context;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(int position);
        void onEditClick(int position);
        void onDeleteClick(int position);
    }

    public RoomAdapter(Context context, List<Room> roomList, OnItemClickListener listener) {
        this.context  = context;
        this.roomList = roomList;
        this.listener = listener;
    }

    @NonNull @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_room, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = roomList.get(position);

        // Ảnh bên trái
        int idx = room.getImageIndex() % ROOM_IMAGES.length;
        holder.imgRoom.setImageResource(ROOM_IMAGES[idx]);

        // Thông tin
        holder.tvRoomName.setText(room.getRoomName());
        holder.tvRoomId.setText("Mã: " + room.getRoomId());

        NumberFormat fmt = NumberFormat.getInstance(new Locale("vi", "VN"));
        holder.tvPrice.setText("💰 " + fmt.format(room.getPrice()) + " VNĐ/tháng");

        // Badge + màu card (xanh = còn trống, đỏ = đã thuê)
        if (room.isOccupied()) {
            holder.tvStatus.setText("Đã thuê");
            holder.tvStatus.setTextColor(Color.WHITE);
            holder.tvStatus.setBackgroundColor(Color.parseColor("#F44336"));
            holder.cardView.setCardBackgroundColor(Color.parseColor("#FFEBEE"));
            holder.tvTenantInfo.setVisibility(View.VISIBLE);
            holder.tvTenantInfo.setText("👤 " + room.getTenantName()
                    + "   📞 " + room.getPhoneNumber());
        } else {
            holder.tvStatus.setText("Còn trống");
            holder.tvStatus.setTextColor(Color.WHITE);
            holder.tvStatus.setBackgroundColor(Color.parseColor("#4CAF50"));
            holder.cardView.setCardBackgroundColor(Color.parseColor("#E8F5E9"));
            holder.tvTenantInfo.setVisibility(View.GONE);
        }

        // Click events
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(holder.getAdapterPosition());
        });
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEditClick(holder.getAdapterPosition());
        });
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(holder.getAdapterPosition());
        });
    }

    @Override
    public int getItemCount() { return roomList != null ? roomList.size() : 0; }

    public void updateList(List<Room> newList) {
        this.roomList = newList;
        notifyDataSetChanged();
    }

    public static class RoomViewHolder extends RecyclerView.ViewHolder {
        CardView    cardView;
        ImageView   imgRoom;
        TextView    tvRoomName, tvRoomId, tvPrice, tvStatus, tvTenantInfo;
        ImageButton btnEdit, btnDelete;

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView     = itemView.findViewById(R.id.cardView);
            imgRoom      = itemView.findViewById(R.id.imgRoom);
            tvRoomName   = itemView.findViewById(R.id.tvRoomName);
            tvRoomId     = itemView.findViewById(R.id.tvRoomId);
            tvPrice      = itemView.findViewById(R.id.tvPrice);
            tvStatus     = itemView.findViewById(R.id.tvStatus);
            tvTenantInfo = itemView.findViewById(R.id.tvTenantInfo);
            btnEdit      = itemView.findViewById(R.id.btnEdit);
            btnDelete    = itemView.findViewById(R.id.btnDelete);
        }
    }
}