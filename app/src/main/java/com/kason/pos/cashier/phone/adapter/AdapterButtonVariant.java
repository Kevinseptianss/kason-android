package com.kason.pos.cashier.phone.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.kason.pos.R;
import com.kason.pos.utility.KSFnc;

public class AdapterButtonVariant extends BaseAdapter {
    LayoutInflater layoutInflater;
    String[] ItemName;
    int[] ItemPrice;
    String[] ItemSelect;

    public  AdapterButtonVariant (Context c, String[] name, int[] price, String[] selected) {
        ItemName = name;
        ItemPrice = price;
        ItemSelect = selected;
        layoutInflater = (LayoutInflater) c.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public int getCount() {
        return ItemName.length;
    }

    @Override
    public Object getItem(int i) { return ItemName[i]; }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {

        View v = layoutInflater.inflate(R.layout.adapter_button_variant, null);

        if (ItemSelect[i].equals("1")) {
            v = layoutInflater.inflate(R.layout.adapter_button_variant_dark, null);
        }

        KSFnc ksFnc = new KSFnc();
        TextView tvName = (TextView) v.findViewById(R.id.tvVarItemName);
        TextView tvPrice = (TextView) v.findViewById(R.id.tvVarPrice);

        String item = ItemName[i];
        String price = ksFnc.MakeIDR(ItemPrice[i]);

        tvName.setText(item);
        tvPrice.setText(price);

        return v;
    }
}
