package com.kason.pos.admin.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.kason.pos.R;

public class AdapterInventoryList extends BaseAdapter {
    LayoutInflater layoutInflater;
    String[] ItemType;
    String[] ItemName;
    String[] ItemPrice;

    public  AdapterInventoryList (Context c, String[] t, String[] n, String[] p) {
        ItemType = t;
        ItemName = n;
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
        View v = layoutInflater.inflate(R.layout.adapter_inventorylist, null);
        try {
            TextView tvName = (TextView) v.findViewById(R.id.ivName);
            TextView tvPrice = (TextView) v.findViewById(R.id.ivGrandTotal);
            ImageView ivIcon = (ImageView) v.findViewById(R.id.ivIcon);
            if (ItemType[i].equals("stockvoid")) {
                tvName.setText(ItemName[i]);
                ivIcon.setImageResource(R.drawable.ic_box_delete_50);
                tvPrice.setText(ItemPrice[i]);
            }
            if (ItemType[i].equals("stockin")) {
                tvName.setText(ItemName[i]);
                ivIcon.setImageResource(R.drawable.ic_box);
                tvPrice.setText(ItemPrice[i]);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return v;
    }
}
