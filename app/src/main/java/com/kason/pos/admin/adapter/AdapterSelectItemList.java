package com.kason.pos.admin.adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.kason.pos.R;

public class AdapterSelectItemList extends BaseAdapter {
    LayoutInflater layoutInflater;
    String[] ItemName;

    public  AdapterSelectItemList (Context c, String[] n) {
        ItemName = n;
        layoutInflater = (LayoutInflater) c.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public int getCount() {
        return ItemName.length;
    }

    @Override
    public Object getItem(int i) {
        return ItemName[i];
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        View v = layoutInflater.inflate(R.layout.adapter_selectitemlist, null);
        TextView tvName = (TextView) v.findViewById(R.id.tvName);
        tvName.setText(ItemName[i]);
        return v;
    }
}
