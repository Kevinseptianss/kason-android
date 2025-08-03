package com.kason.pos.admin.adapter;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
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
import com.kason.pos.utility.KSFnc;

public class AdapterStockList extends BaseAdapter {
    LayoutInflater layoutInflater;
    String[] image;
    String[] ItemName;
    String[] ItemPrice;
    String[] ItemStock;
    String[] ItemQty;

    public  AdapterStockList (Context c, String[] i, String[] n, String[] p, String[] s, String[] q) {
        image = i;
        ItemName = n;
        ItemPrice = p;
        ItemStock = s;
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
        View v;
        KSFnc ksFnc = new KSFnc();
        int iStock = ksFnc.ConvertToInt(ItemQty[i]);
        try {
            v = layoutInflater.inflate(R.layout.adapter_stocklist, null);
            TextView tvName = (TextView) v.findViewById(R.id.tvNIName);
            TextView tvPrice = (TextView) v.findViewById(R.id.tvNIPrice);
            TextView tvStock = (TextView) v.findViewById(R.id.tvNIStock);
            ImageView ivPicture = (ImageView) v.findViewById(R.id.ivProduct);

            if (image[i].isEmpty()) {
                v = layoutInflater.inflate(R.layout.adapter_stocklist_noimage, null);
                TextView tvNIName = (TextView) v.findViewById(R.id.tvNIName);
                TextView tvNIPrice = (TextView) v.findViewById(R.id.tvNIPrice);
                TextView tvNIStock = (TextView) v.findViewById(R.id.tvNIStock);
                TextView tvNIProduct = (TextView) v.findViewById(R.id.tvNIProduct);

                tvNIName.setText(ItemName[i]);
                tvNIPrice.setText(ItemPrice[i]);
                if (iStock <= 0) {
                    tvNIStock.setTextColor(Color.parseColor("#d62d20"));
                } else {
                    tvNIStock.setTextColor(Color.parseColor("#008744"));
                }
                tvNIStock.setText(ItemStock[i]);
                tvNIProduct.setText(ItemName[i].substring(0,2));
            } else {
                byte[] decodedString = Base64.decode(image[i], Base64.DEFAULT);
                Bitmap imgProduct = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                Drawable imgProduct2 = new BitmapDrawable(v.getResources(), imgProduct);
                ivPicture.setImageDrawable(imgProduct2);
                tvName.setText(ItemName[i]);
                tvPrice.setText(ItemPrice[i]);
                tvStock.setText(ItemStock[i]);
            }

        } catch(Exception e) {
            v = layoutInflater.inflate(R.layout.adapter_stocklist_noimage, null);
            TextView tvNIName = (TextView) v.findViewById(R.id.tvNIName);
            TextView tvNIrice = (TextView) v.findViewById(R.id.tvNIPrice);
            TextView tvNIStock = (TextView) v.findViewById(R.id.tvNIStock);
            TextView tvNIProduct = (TextView) v.findViewById(R.id.tvNIProduct);

            if (iStock <= 0) {
                tvNIStock.setTextColor(Color.parseColor("#d62d20"));
            } else {
                tvNIStock.setTextColor(Color.parseColor("#008744"));
            }

            tvNIName.setText(ItemName[i]);
            tvNIrice.setText(ItemPrice[i]);
            tvNIStock.setText(ItemStock[i]);
            tvNIProduct.setText(ItemName[i].substring(0,2));
        }
        return v;
    }
}
