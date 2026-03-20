package com.example.myapplication.controller;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.example.myapplication.R;
import com.example.myapplication.model.Room;

public class AddEditRoomActivity extends AppCompatActivity {


    private static final int[] ROOM_IMAGES = {
            R.drawable.img_1,  R.drawable.img,  R.drawable.img_3,
            R.drawable.img_2
    };

    // Views
    private EditText    etRoomId, etRoomName, etPrice, etTenantName, etPhone;
    private RadioGroup  rgStatus;
    private RadioButton rbAvailable, rbOccupied;
    private Button      btnSave, btnCancel, btnPrevImage, btnNextImage;
    private TextView    tvTitle, tvImageLabel;
    private ImageView   imgPreview;
    private CardView    cardTenantInfo, cardImagePicker;

    private RoomController controller;
    private String mode;
    private int    position   = -1;
    private int    imageIndex = 0; // ảnh đang chọn

    // -------------------------------------------------------------------------
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_room);

        controller = MainActivity.sharedController;
        mode       = getIntent().getStringExtra("MODE");
        position   = getIntent().getIntExtra("POSITION", -1);

        initViews();
        setupMode();
    }

    // -------------------------------------------------------------------------
    private void initViews() {
        tvTitle         = findViewById(R.id.tvTitle);
        etRoomId        = findViewById(R.id.etRoomId);
        etRoomName      = findViewById(R.id.etRoomName);
        etPrice         = findViewById(R.id.etPrice);
        etTenantName    = findViewById(R.id.etTenantName);
        etPhone         = findViewById(R.id.etPhone);
        rgStatus        = findViewById(R.id.rgStatus);
        rbAvailable     = findViewById(R.id.rbAvailable);
        rbOccupied      = findViewById(R.id.rbOccupied);
        btnSave         = findViewById(R.id.btnSave);
        btnCancel       = findViewById(R.id.btnCancel);
        btnPrevImage    = findViewById(R.id.btnPrevImage);
        btnNextImage    = findViewById(R.id.btnNextImage);
        imgPreview      = findViewById(R.id.imgPreview);
        tvImageLabel    = findViewById(R.id.tvImageLabel);
        cardTenantInfo  = findViewById(R.id.cardTenantInfo);
        cardImagePicker = findViewById(R.id.cardImagePicker);

        // Hiện/ẩn card người thuê khi chọn tình trạng
        rgStatus.setOnCheckedChangeListener((g, id) ->
                cardTenantInfo.setVisibility(
                        id == R.id.rbOccupied ? View.VISIBLE : View.GONE));

        // Nút chọn ảnh trước / sau
        btnPrevImage.setOnClickListener(v -> {
            imageIndex = (imageIndex - 1 + ROOM_IMAGES.length) % ROOM_IMAGES.length;
            refreshImagePreview();
        });
        btnNextImage.setOnClickListener(v -> {
            imageIndex = (imageIndex + 1) % ROOM_IMAGES.length;
            refreshImagePreview();
        });

        btnCancel.setOnClickListener(v -> finish());
    }

    // -------------------------------------------------------------------------
    private void setupMode() {
        switch (mode) {
            case "ADD":
                tvTitle.setText("Thêm Phòng Mới");
                btnSave.setText("Thêm Phòng");
                rbAvailable.setChecked(true);
                imageIndex = 0;
                refreshImagePreview();
                btnSave.setOnClickListener(v -> addRoom());
                break;

            case "EDIT":
                tvTitle.setText("Sửa Thông Tin Phòng");
                btnSave.setText("Lưu Thay Đổi");
                loadRoomData();
                btnSave.setOnClickListener(v -> updateRoom());
                break;

            case "VIEW":
                tvTitle.setText("Chi Tiết Phòng");
                loadRoomData();
                setViewMode();   // ← dùng riêng, không dùng setEnabled(false)
                break;
        }
    }

    // -------------------------------------------------------------------------
    private void loadRoomData() {
        if (position < 0) return;
        Room room = controller.getRoomByPosition(position);
        if (room == null) return;

        etRoomId.setText(room.getRoomId());
        etRoomName.setText(room.getRoomName());
        etPrice.setText(String.valueOf((long) room.getPrice()));
        etTenantName.setText(room.getTenantName());
        etPhone.setText(room.getPhoneNumber());

        imageIndex = room.getImageIndex();
        refreshImagePreview();

        if (room.isOccupied()) {
            rbOccupied.setChecked(true);
            cardTenantInfo.setVisibility(View.VISIBLE);
        } else {
            rbAvailable.setChecked(true);
            cardTenantInfo.setVisibility(View.GONE);
        }
    }

    // -------------------------------------------------------------------------
    /**
     * Chế độ XEM CHI TIẾT:
     * - Ẩn nút Lưu, đổi Hủy → Đóng
     * - Ẩn card chọn ảnh (không cần chọn khi xem)
     * - Tắt input nhưng GIỮ màu chữ rõ ràng bằng cách set textColor trực tiếp
     * - Tắt RadioButton nhưng không làm mờ label
     */
    private void setViewMode() {
        btnSave.setVisibility(View.GONE);
        btnCancel.setText("Đóng");
        cardImagePicker.setVisibility(View.GONE); // xem chi tiết thì ẩn bộ chọn ảnh

        // Tắt chỉnh sửa nhưng giữ màu chữ đậm, rõ
        setEditTextReadOnly(etRoomId);
        setEditTextReadOnly(etRoomName);
        setEditTextReadOnly(etPrice);
        setEditTextReadOnly(etTenantName);
        setEditTextReadOnly(etPhone);

        // RadioButton: không cho bấm nhưng không mờ
        rbAvailable.setEnabled(false);
        rbOccupied.setEnabled(false);
        rbAvailable.setAlpha(1f);
        rbOccupied.setAlpha(1f);
    }

    /**
     * Đặt EditText sang chỉ đọc mà vẫn hiển thị chữ rõ (không bị mờ).
     * Dùng setFocusable(false) thay vì setEnabled(false) để tránh làm nhạt màu chữ.
     */
    private void setEditTextReadOnly(EditText et) {
        et.setFocusable(false);
        et.setFocusableInTouchMode(false);
        et.setCursorVisible(false);
        et.setTextColor(0xFF212121); // đen đậm, luôn rõ
        et.setBackground(null);      // bỏ viền để trông như label
    }

    // -------------------------------------------------------------------------
    private void refreshImagePreview() {
        imgPreview.setImageResource(ROOM_IMAGES[imageIndex]);
        tvImageLabel.setText("Ảnh " + (imageIndex + 1) + " / " + ROOM_IMAGES.length);
    }

    // -------------------------------------------------------------------------
    private void addRoom() {
        if (!validateInput()) return;
        Room room = buildRoomFromInput();
        if (!controller.addRoom(room)) {
            etRoomId.setError("Mã phòng đã tồn tại!");
            etRoomId.requestFocus();
            return;
        }
        Toast.makeText(this, "✅ Thêm phòng thành công!", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void updateRoom() {
        if (!validateInput()) return;
        controller.updateRoom(position, buildRoomFromInput());
        Toast.makeText(this, "✅ Cập nhật thành công!", Toast.LENGTH_SHORT).show();
        finish();
    }

    private Room buildRoomFromInput() {
        return new Room(
                etRoomId.getText().toString().trim(),
                etRoomName.getText().toString().trim(),
                Double.parseDouble(etPrice.getText().toString().trim()),
                rbOccupied.isChecked(),
                etTenantName.getText().toString().trim(),
                etPhone.getText().toString().trim(),
                imageIndex   // ← ảnh đang chọn
        );
    }

    // -------------------------------------------------------------------------
    private boolean validateInput() {
        String roomId   = etRoomId.getText().toString().trim();
        String roomName = etRoomName.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();

        // Mã phòng
        if (roomId.isEmpty()) {
            etRoomId.setError("❌ Vui lòng nhập mã phòng!"); etRoomId.requestFocus(); return false; }
        if (roomId.length() < 2 || roomId.length() > 10) {
            etRoomId.setError("❌ Mã phòng phải từ 2–10 ký tự!"); etRoomId.requestFocus(); return false; }
        if (!roomId.matches("^[a-zA-Z0-9]+$")) {
            etRoomId.setError("❌ Mã phòng chỉ chứa chữ và số!"); etRoomId.requestFocus(); return false; }
        if (mode.equals("ADD") && controller.isRoomIdExists(roomId)) {
            etRoomId.setError("❌ Mã phòng đã tồn tại!"); etRoomId.requestFocus(); return false; }
        if (mode.equals("EDIT")) {
            Room cur = controller.getRoomByPosition(position);
            if (cur != null && controller.isRoomIdExistsExcept(roomId, cur.getRoomId())) {
                etRoomId.setError("❌ Mã phòng đã tồn tại!"); etRoomId.requestFocus(); return false; }
        }

        // Tên phòng
        if (roomName.isEmpty()) {
            etRoomName.setError("❌ Vui lòng nhập tên phòng!"); etRoomName.requestFocus(); return false; }
        if (roomName.length() < 2 || roomName.length() > 50) {
            etRoomName.setError("❌ Tên phòng phải từ 2–50 ký tự!"); etRoomName.requestFocus(); return false; }

        // Giá thuê
        if (priceStr.isEmpty()) {
            etPrice.setError("❌ Vui lòng nhập giá thuê!"); etPrice.requestFocus(); return false; }
        double price;
        try { price = Double.parseDouble(priceStr); }
        catch (NumberFormatException e) {
            etPrice.setError("❌ Giá thuê không hợp lệ!"); etPrice.requestFocus(); return false; }
        if (price <= 0) {
            etPrice.setError("❌ Giá thuê phải lớn hơn 0!"); etPrice.requestFocus(); return false; }
        if (price > 100_000_000) {
            etPrice.setError("❌ Không vượt quá 100,000,000 VNĐ!"); etPrice.requestFocus(); return false; }

        // Thông tin người thuê (chỉ khi chọn Đã thuê)
        if (rbOccupied.isChecked()) {
            String name  = etTenantName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            if (name.isEmpty()) {
                etTenantName.setError("❌ Vui lòng nhập tên người thuê!"); etTenantName.requestFocus(); return false; }
            if (name.length() < 2 || name.length() > 50) {
                etTenantName.setError("❌ Tên phải từ 2–50 ký tự!"); etTenantName.requestFocus(); return false; }
            if (name.matches(".*\\d.*")) {
                etTenantName.setError("❌ Tên không được chứa số!"); etTenantName.requestFocus(); return false; }
            if (phone.isEmpty()) {
                etPhone.setError("❌ Vui lòng nhập số điện thoại!"); etPhone.requestFocus(); return false; }
            if (!phone.matches("^(0|\\+84)[0-9]{9}$")) {
                etPhone.setError("❌ SĐT không hợp lệ! VD: 0901234567"); etPhone.requestFocus(); return false; }
        }
        return true;
    }
}