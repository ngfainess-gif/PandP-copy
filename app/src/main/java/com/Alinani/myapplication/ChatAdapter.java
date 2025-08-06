package com.Alinani.myapplication;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.squareup.picasso.Picasso;
import java.util.List;

public class ChatAdapter extends BaseAdapter {
    private final Context context;
    private final List<ChatMessage> messages;

    public ChatAdapter(Context context, List<ChatMessage> messages) {
        this.context = context;
        this.messages = messages;
    }

    @Override
    public int getCount() { return messages.size(); }
    @Override
    public Object getItem(int position) { return messages.get(position); }
    @Override
    public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ChatMessage msg = messages.get(position);
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_chat_message, parent, false);
        }
        TextView tvText = convertView.findViewById(R.id.tvText);
        ImageView ivImage = convertView.findViewById(R.id.ivImage);
        if (!TextUtils.isEmpty(msg.text)) {
            tvText.setText(msg.text);
            tvText.setVisibility(View.VISIBLE);
        } else {
            tvText.setVisibility(View.GONE);
        }
        if (!TextUtils.isEmpty(msg.imageUrl)) {
            ivImage.setVisibility(View.VISIBLE);
            Picasso.get().load(msg.imageUrl).into(ivImage);
        } else {
            ivImage.setVisibility(View.GONE);
        }
        return convertView;
    }
}
