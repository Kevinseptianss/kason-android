package com.kason.pos.admin.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.kason.pos.R;

public class AdapterStaffs extends BaseAdapter {
    LayoutInflater layoutInflater;
    String[] StaffsName;
    String[] StaffsPosition;

    public  AdapterStaffs (
            Context c,
            String[] n,
            String[] p) {
        StaffsName = n;
        StaffsPosition = p;
        layoutInflater = (LayoutInflater) c.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public int getCount() {
        return StaffsName.length;
    }

    @Override
    public Object getItem(int i) {
        return StaffsName[i];
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        View v = layoutInflater.inflate(R.layout.adapter_staffs, null);
        ImageView imageView = v.findViewById(R.id.imageView);
        imageView.setImageResource(R.drawable.ic_customer);
        TextView tvName = (TextView) v.findViewById(R.id.tvNameStaffs);
        TextView tvPosition = (TextView) v.findViewById(R.id.tvPositionStaffs);
        tvName.setText(StaffsName[i]);
        tvPosition.setText(StaffsPosition[i]);
        return v;
    }
}
