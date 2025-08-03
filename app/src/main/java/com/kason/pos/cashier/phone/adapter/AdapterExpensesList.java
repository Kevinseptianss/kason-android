package com.kason.pos.cashier.phone.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.kason.pos.R;

public class AdapterExpensesList extends BaseAdapter {
    LayoutInflater layoutInflater;
    String[] saDate;
    String[] saStatus;
    String[] saItemName;
    String[] saItemPrice;
    String[] saItemNote;

    public  AdapterExpensesList (
            Context c,
            String[] sDate,
            String[] sStatus,
            String[] sItemName,
            String[] sPrice,
            String[] sNote) {
        saDate = sDate;
        saStatus = sStatus;
        saItemName = sItemName;
        saItemPrice = sPrice;
        saItemNote = sNote;
        layoutInflater = (LayoutInflater) c.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public int getCount() {
        return saItemName.length;
    }

    @Override
    public Object getItem(int i) {
        return saItemName[i];
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        View v = null;

        if (!saDate[i].equals("text")) {
            v = layoutInflater.inflate(R.layout.adapter_expenses_list, null);

            TextView tvDateEX = (TextView) v.findViewById(R.id.tvDateEX);
            TextView tvStatusEX = (TextView) v.findViewById(R.id.tvStatusEX);
            TextView tvNameEX = (TextView) v.findViewById(R.id.tvNameEX);
            TextView tvPriceEX = (TextView) v.findViewById(R.id.tvPriceEX);
            TextView tvNoteEX = (TextView) v.findViewById(R.id.tvNoteEX);

            tvDateEX.setText(saDate[i]);
            tvStatusEX.setText(saStatus[i]);
            tvNameEX.setText(saItemName[i]);
            tvPriceEX.setText(saItemPrice[i]);
            tvNoteEX.setText(saItemNote[i]);
        } else {
            v = layoutInflater.inflate(R.layout.adapter_total, null);
            TextView tvTotal = (TextView) v.findViewById(R.id.tvTotal);
            TextView tvTotalRP = (TextView) v.findViewById(R.id.tvTotalRP);

            tvTotal.setText(saItemName[i]);
            tvTotalRP.setText(saItemPrice[i]);
        }

        return v;
    }
}
