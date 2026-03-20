package com.example.myapplication.controller;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.Adapter.RoomAdapter;
import com.example.myapplication.model.Room;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MainActivity extends AppCompatActivity
        implements RoomAdapter.OnItemClickListener {

    public static final int FILTER_ALL       = 0;
    public static final int FILTER_AVAILABLE = 1;
    public static final int FILTER_OCCUPIED  = 2;

    private RecyclerView  recyclerView;
    private RoomAdapter   adapter;
    private SearchView    searchView;
    private TextView      tvTotalRooms, tvAvailable, tvOccupied;
    private LinearLayout  layoutEmpty;
    private FloatingActionButton fabAdd;

    public static RoomController sharedController;
    private RoomController controller;

    private int    currentFilter  = FILTER_ALL;
    private String currentKeyword = "";
    private List<Room> currentList;

    // -------------------------------------------------------------------------
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (sharedController == null) sharedController = new RoomController();
        controller = sharedController;

        initViews();
        applyFilter();
    }

    @Override
    protected void onResume() {
        super.onResume();
        applyFilter();
    }

    // -------------------------------------------------------------------------
    private void initViews() {
        recyclerView  = findViewById(R.id.recyclerView);
        searchView    = findViewById(R.id.searchView);
        tvTotalRooms  = findViewById(R.id.tvTotalRooms);
        tvAvailable   = findViewById(R.id.tvAvailable);
        tvOccupied    = findViewById(R.id.tvOccupied);
        layoutEmpty   = findViewById(R.id.layoutEmpty);
        fabAdd        = findViewById(R.id.fabAdd);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Lọc nhanh theo tình trạng
        tvTotalRooms.setOnClickListener(v -> { currentFilter = FILTER_ALL;       applyFilter(); });
        tvAvailable .setOnClickListener(v -> { currentFilter = FILTER_AVAILABLE; applyFilter(); });
        tvOccupied  .setOnClickListener(v -> { currentFilter = FILTER_OCCUPIED;  applyFilter(); });

        // FAB thêm phòng
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditRoomActivity.class);
            intent.putExtra("MODE", "ADD");
            startActivity(intent);
        });

        // SearchView
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String q) {
                currentKeyword = q; applyFilter(); searchView.clearFocus(); return true;
            }
            @Override public boolean onQueryTextChange(String q) {
                currentKeyword = q; applyFilter(); return true;
            }
        });
    }

    // -------------------------------------------------------------------------
    private void applyFilter() {
        currentList = controller.filterRooms(currentFilter, currentKeyword);

        if (adapter == null) {
            adapter = new RoomAdapter(this, currentList, this);
            recyclerView.setAdapter(adapter);
        } else {
            adapter.updateList(currentList);
        }

        updateStats();
        showOrHideEmpty();
    }

    private void updateStats() {
        tvTotalRooms.setText("Tổng: "    + controller.getRoomCount());
        tvAvailable .setText("Trống: "   + controller.getAvailableCount());
        tvOccupied  .setText("Đã thuê: " + controller.getOccupiedCount());

        tvTotalRooms.setAlpha(0.6f); tvTotalRooms.setTypeface(null, Typeface.NORMAL);
        tvAvailable .setAlpha(0.6f); tvAvailable .setTypeface(null, Typeface.NORMAL);
        tvOccupied  .setAlpha(0.6f); tvOccupied  .setTypeface(null, Typeface.NORMAL);

        switch (currentFilter) {
            case FILTER_ALL:
                tvTotalRooms.setAlpha(1f); tvTotalRooms.setTypeface(null, Typeface.BOLD); break;
            case FILTER_AVAILABLE:
                tvAvailable .setAlpha(1f); tvAvailable .setTypeface(null, Typeface.BOLD); break;
            case FILTER_OCCUPIED:
                tvOccupied  .setAlpha(1f); tvOccupied  .setTypeface(null, Typeface.BOLD); break;
        }
    }

    private void showOrHideEmpty() {
        boolean empty = currentList == null || currentList.isEmpty();
        layoutEmpty  .setVisibility(empty ? View.VISIBLE : View.GONE);
        recyclerView .setVisibility(empty ? View.GONE    : View.VISIBLE);
    }

    // -------------------------------------------------------------------------
    // RoomAdapter.OnItemClickListener

    @Override
    public void onItemClick(int position) {
        Room room = currentList.get(position);
        Intent intent = new Intent(this, AddEditRoomActivity.class);
        intent.putExtra("MODE", "VIEW");
        intent.putExtra("POSITION", controller.getRealPosition(room));
        startActivity(intent);
    }

    @Override
    public void onEditClick(int position) {
        Room room = currentList.get(position);
        Intent intent = new Intent(this, AddEditRoomActivity.class);
        intent.putExtra("MODE", "EDIT");
        intent.putExtra("POSITION", controller.getRealPosition(room));
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(int position) {
        Room room = currentList.get(position);
        int realPos = controller.getRealPosition(room);

        new AlertDialog.Builder(this)
                .setTitle("⚠️ Xác nhận xóa")
                .setMessage("Bạn có chắc muốn xóa \"" + room.getRoomName()
                        + "\" không?\nHành động này không thể hoàn tác.")
                .setPositiveButton("Xóa", (d, w) -> {
                    controller.deleteRoom(realPos);
                    applyFilter();
                    Toast.makeText(this, "✅ Đã xóa " + room.getRoomName(),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }
}