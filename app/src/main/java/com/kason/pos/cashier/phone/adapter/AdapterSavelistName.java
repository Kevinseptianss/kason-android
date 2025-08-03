package com.kason.pos.cashier.phone.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.kason.pos.R;

public class AdapterSavelistName extends BaseAdapter {
    LayoutInflater layoutInflater;
    String[] saName;
    String[] saTotal;

    public  AdapterSavelistName (
            Context c,
            String[] sName,
            String[] sTotal) {
        saName = sName;
        saTotal = sTotal;
        layoutInflater = (LayoutInflater) c.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public int getCount() {
        return saName.length;
    }

    @Override
    public Object getItem(int i) {
        return saName[i];
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        View v = layoutInflater.inflate(R.layout.adapter_savelist_name, null);
        TextView tvSavelistName = v.findViewById(R.id.tvSavelistName);
        TextView tvSavelistTotal = (TextView) v.findViewById(R.id.tvSavelistTotal);

        tvSavelistName.setText(saName[i]);
        tvSavelistTotal.setText(saTotal[i]);
        return v;
    }
}
