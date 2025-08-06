package com.Alinani.myapplication;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

public class ChatActivity extends AppCompatActivity {
    private static final int REQUEST_IMAGE_PICK = 2;
    private String chatId;
    private String senderPhone;
    private String receiverPhone;
    private EditText etMessage;
    private Button btnSend, btnSendImage;
    private ListView listView;
    private ChatAdapter chatAdapter;
    private final ArrayList<ChatMessage> messages = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        btnSendImage = findViewById(R.id.btnSendImage);
        listView = findViewById(R.id.listView);
        chatAdapter = new ChatAdapter(this, messages);
        listView.setAdapter(chatAdapter);

        chatId = getIntent().getStringExtra("chatId");
        senderPhone = getIntent().getStringExtra("senderPhone");
        receiverPhone = getIntent().getStringExtra("receiverPhone");

        btnSend.setOnClickListener(v -> sendMessage());
        btnSendImage.setOnClickListener(v -> pickImage());

        listenForMessages();
    }

    private void sendMessage() {
        String text = etMessage.getText().toString().trim();
        if (TextUtils.isEmpty(text)) return;
        HashMap<String, Object> msg = new HashMap<>();
        msg.put("sender", senderPhone);
        msg.put("receiver", receiverPhone);
        msg.put("text", text);
        msg.put("timestamp", System.currentTimeMillis());
        msg.put("imageUrl", "");
        FirebaseFirestore.getInstance().collection("chats").document(chatId)
                .collection("messages").add(msg);
        etMessage.setText("");
    }

    private void pickImage() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_IMAGE_PICK);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_PICK && resultCode == Activity.RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            uploadImage(imageUri);
        }
    }

    private void uploadImage(Uri imageUri) {
        try {
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), imageUri);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
            byte[] data = baos.toByteArray();
            String fileName = chatId + "_" + UUID.randomUUID() + ".jpg";
            StorageReference ref = FirebaseStorage.getInstance().getReference().child("chat_images/" + fileName);
            ref.putBytes(data)
                .addOnSuccessListener(taskSnapshot -> ref.getDownloadUrl().addOnSuccessListener(uri -> sendImageMessage(uri.toString())))
                .addOnFailureListener(e -> Toast.makeText(this, "Image upload failed", Toast.LENGTH_SHORT).show());
        } catch (Exception e) {
            Toast.makeText(this, "Failed to process image", Toast.LENGTH_SHORT).show();
        }
    }

    private void sendImageMessage(String imageUrl) {
        HashMap<String, Object> msg = new HashMap<>();
        msg.put("sender", senderPhone);
        msg.put("receiver", receiverPhone);
        msg.put("text", "");
        msg.put("timestamp", System.currentTimeMillis());
        msg.put("imageUrl", imageUrl);
        FirebaseFirestore.getInstance().collection("chats").document(chatId)
                .collection("messages").add(msg);
    }

    private void listenForMessages() {
        FirebaseFirestore.getInstance().collection("chats").document(chatId)
                .collection("messages").orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((snapshots, e) -> {
                    if (snapshots != null) {
                        for (DocumentChange dc : snapshots.getDocumentChanges()) {
                            if (dc.getType() == DocumentChange.Type.ADDED) {
                                ChatMessage msg = dc.getDocument().toObject(ChatMessage.class);
                                messages.add(msg);
                            }
                        }
                        chatAdapter.notifyDataSetChanged();
                        listView.setSelection(messages.size() - 1);
                    }
                });
    }
}
