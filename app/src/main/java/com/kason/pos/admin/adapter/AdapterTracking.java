package com.kason.pos.admin.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.kason.pos.R;

public class AdapterTracking extends BaseAdapter {
    LayoutInflater layoutInflater;
    String[] ItemType;
    String[] ItemName;
    String[] ItemStock;
    String[] ItemPrice;
    String[] ItemSold;

    public  AdapterTracking (Context c, String[] t, String[] n, String[] s, String[] p) {
        ItemType = t;
        ItemName = n;
        ItemStock = s;
        ItemPrice = p;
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
        View v = layoutInflater.inflate(R.layout.adapter_tracking_sales, null);
        try {
            if (ItemType[i].equals("sales")) {
                v = layoutInflater.inflate(R.layout.adapter_tracking_sales, null);
                TextView tvName = (TextView) v.findViewById(R.id.ivName);
                TextView tvStock = (TextView) v.findViewById(R.id.ivStock);
                ImageView ivIcon = (ImageView) v.findViewById(R.id.ivIcon);
                tvName.setText(ItemName[i]);
                tvStock.setText(ItemStock[i]);
                ivIcon.setImageResource(R.drawable.ic_receipt_red_50);
            }
            if (ItemType[i].equals("purchase")) {
                v = layoutInflater.inflate(R.layout.adapter_tracking_purchase, null);
                TextView tvName = (TextView) v.findViewById(R.id.ivName);
                TextView tvStock = (TextView) v.findViewById(R.id.ivStock);
                TextView tvPrice = (TextView) v.findViewById(R.id.ivPrice);
                ImageView ivIcon = (ImageView) v.findViewById(R.id.ivIcon);
                tvName.setText(ItemName[i]);
                tvStock.setText(ItemStock[i]);
                tvPrice.setText(ItemPrice[i]);
                ivIcon.setImageResource(R.drawable.ic_box_green);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return v;
    }
}
