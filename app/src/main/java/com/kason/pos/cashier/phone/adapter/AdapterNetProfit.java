package com.kason.pos.cashier.phone.adapter;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.kason.pos.R;
import com.kason.pos.utility.KSFnc;

public class AdapterNetProfit extends BaseAdapter {
    LayoutInflater layoutInflater;
    String[] saDate;
    String[] saItemName;
    String[] saItemPrice;
    String[] saItemProfit;
    String[] saItemPurchase;

    public  AdapterNetProfit (
            Context c,
            String[] sDate,
            String[] sItemName,
            String[] sItemPrice,
            String[] sItemProfit,
            String[] sItemPurchase) {
        saDate = sDate;
        saItemName = sItemName;
        saItemPrice = sItemPrice;
        saItemProfit = sItemProfit;
        saItemPurchase = sItemPurchase;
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
            v = layoutInflater.inflate(R.layout.adapter_net_profit_list, null);

            TextView tvDateNP = (TextView) v.findViewById(R.id.tvDateSL);
            TextView tvItemNameNP = (TextView) v.findViewById(R.id.tvItemNameSL);
            TextView tvPriceNP = (TextView) v.findViewById(R.id.tvPriceSL);
            TextView tvProfitNP = (TextView) v.findViewById(R.id.tvTotalSL);
            TextView tvPurchaseNP = (TextView) v.findViewById(R.id.tvDiscTotalSL);
            KSFnc ksFnc = new KSFnc();

            tvDateNP.setText(saDate[i]);
            tvItemNameNP.setText(saItemName[i]);
            tvPriceNP.setText(saItemPrice[i]);
            tvProfitNP.setText(saItemProfit[i]);
            tvPurchaseNP.setText(saItemPurchase[i]);
            int iProfit = ksFnc.ConvertToInt(saItemProfit[i]);

            if (iProfit > 0) {
                tvProfitNP.setTextColor(Color.parseColor("#008744"));
            } else {
                tvProfitNP.setTextColor(Color.parseColor("#d62d20"));
            }
        } else {
            v = layoutInflater.inflate(R.layout.adapter_total, null);
            TextView tvTotal = (TextView) v.findViewById(R.id.tvTotal);
            TextView tvTotalRP = (TextView) v.findViewById(R.id.tvTotalRP);
            KSFnc ksFnc = new KSFnc();

            tvTotal.setText(saItemName[i]);
            tvTotalRP.setText(saItemPrice[i]);

            int iProfit = ksFnc.ConvertToInt(saItemPrice[i]);

            if (iProfit > 0) {
                tvTotalRP.setTextColor(Color.parseColor("#008744"));
            } else {
                tvTotalRP.setTextColor(Color.parseColor("#d62d20"));
            }
        }
        return v;
    }
}
