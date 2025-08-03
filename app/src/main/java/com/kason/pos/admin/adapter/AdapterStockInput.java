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

public class AdapterStockInput extends BaseAdapter {
    LayoutInflater layoutInflater;
    String[] ItemName;
    String[] ItemPrice;
    String[] ItemQty;

    public  AdapterStockInput (Context c, String[] n, String[] p, String[] q) {
        ItemName = n;
        ItemPrice = p;
        ItemQty = q;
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
        View v = layoutInflater.inflate(R.layout.adapter_stocklist_input, null);
        TextView tvName = (TextView) v.findViewById(R.id.tvName);
        TextView tvPrice = (TextView) v.findViewById(R.id.tvPrice);
        TextView tvQty = (TextView) v.findViewById(R.id.tvQty);

        try {
            tvName.setText(ItemName[i]);
            tvPrice.setText(ItemPrice[i]);
            tvQty.setText(ItemQty[i]);
        } catch (Exception e){
            e.printStackTrace();
        }

        return v;
    }
}
