package com.kason.pos.cashier.phone.adapter;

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

public class AdapterItemMenu extends BaseAdapter {

    LayoutInflater layoutInflater;
    String[] image;
    String[] ItemName;
    String[] ItemPrice;
    String[] ItemStock;
    String[] StockStatus;

    public  AdapterItemMenu (Context c, String[] i, String[] n, String[] p, String[] s, String[] ss) {
        image = i;
        ItemName = n;
        ItemPrice = p;
        ItemStock = s;
        StockStatus = ss;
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
        try {
            v = layoutInflater.inflate(R.layout.adapter_itemlist, null);
            TextView tvName = (TextView) v.findViewById(R.id.tvNIName);
            TextView tvPrice = (TextView) v.findViewById(R.id.tvNIPrice);
            ImageView ivPicture = (ImageView) v.findViewById(R.id.ivProduct);
            TextView tvStock = (TextView) v.findViewById(R.id.tvNIStock);

            if (image[i].isEmpty()) {
                v = layoutInflater.inflate(R.layout.adapter_itemlist_noimage, null);
                TextView tvNIName = (TextView) v.findViewById(R.id.tvNIName);
                TextView tvNIrice = (TextView) v.findViewById(R.id.tvNIPrice);
                TextView tvNIProduct = (TextView) v.findViewById(R.id.tvNIProduct);
                TextView tvNIStock = (TextView) v.findViewById(R.id.tvNIStock);

                tvNIName.setText(ItemName[i]);
                tvNIrice.setText(ItemPrice[i]);
                tvNIProduct.setText(ItemName[i].substring(0,2));
                tvNIStock.setText(ItemStock[i]);
                if (ksFnc.ConvertToInt(ItemStock[i]) <= 0) {
                    tvNIStock.setTextColor(Color.parseColor("#d62d20"));
                } else {
                    tvNIStock.setTextColor(Color.parseColor("#008744"));
                }
                if (StockStatus[i].equals("")) {
                    tvNIStock.setVisibility(View.INVISIBLE);
                } else {
                    tvNIStock.setVisibility(View.VISIBLE);
                }
            } else {
                byte[] decodedString = Base64.decode(image[i], Base64.DEFAULT);
                Bitmap imgProduct = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                Drawable imgProduct2 = new BitmapDrawable(v.getResources(), imgProduct);
                ivPicture.setImageDrawable(imgProduct2);
                tvName.setText(ItemName[i]);
                tvPrice.setText(ItemPrice[i]);
                tvStock.setText(ItemStock[i]);
                if (ksFnc.ConvertToInt(ItemStock[i]) <= 0) {
                    tvStock.setTextColor(Color.parseColor("#d62d20"));
                } else {
                    tvStock.setTextColor(Color.parseColor("#008744"));
                }
                if (StockStatus[i].equals("")) {
                    tvStock.setVisibility(View.INVISIBLE);
                } else {
                    tvStock.setVisibility(View.VISIBLE);
                }
            }

        } catch(Exception e) {
            v = layoutInflater.inflate(R.layout.adapter_itemlist_noimage, null);
            TextView tvNIName = (TextView) v.findViewById(R.id.tvNIName);
            TextView tvNIrice = (TextView) v.findViewById(R.id.tvNIPrice);
            TextView tvNIProduct = (TextView) v.findViewById(R.id.tvNIProduct);
            TextView tvNIStock = (TextView) v.findViewById(R.id.tvNIStock);

            tvNIName.setText(ItemName[i]);
            tvNIrice.setText(ItemPrice[i]);
            tvNIProduct.setText(ItemName[i].substring(0,2));
            tvNIStock.setText(ItemStock[i]);
            if (ksFnc.ConvertToInt(ItemStock[i]) <= 0) {
                tvNIStock.setTextColor(Color.parseColor("#d62d20"));
            } else {
                tvNIStock.setTextColor(Color.parseColor("#008744"));
            }
            if (StockStatus[i].equals("no")) {
                tvNIStock.setVisibility(View.INVISIBLE);
            } else {
                tvNIStock.setVisibility(View.VISIBLE);
            }
        }
        return v;
    }
}
