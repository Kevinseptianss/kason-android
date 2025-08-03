package com.kason.pos.cashier.phone.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.kason.pos.R;

public class AdapterSalesList extends BaseAdapter {
    LayoutInflater layoutInflater;
    String[] saDate;
    String[] saItemName;
    String[] saItemPrice;
    String[] saItemProfit;
    String[] saItemPurchase;
    String[] saItemDisc;

    public  AdapterSalesList (
            Context c,
            String[] sDate,
            String[] sItemName,
            String[] sItemPrice,
            String[] sItemProfit,
            String[] sItemPurchase,
            String[] sItemDisc) {
        saDate = sDate;
        saItemName = sItemName;
        saItemPrice = sItemPrice;
        saItemProfit = sItemProfit;
        saItemPurchase = sItemPurchase;
        saItemDisc = sItemDisc;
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
            v = layoutInflater.inflate(R.layout.adapter_sales_list, null);

            TextView tvDateNP = (TextView) v.findViewById(R.id.tvDateSL);
            TextView tvItemNameNP = (TextView) v.findViewById(R.id.tvItemNameSL);
            TextView tvPriceNP = (TextView) v.findViewById(R.id.tvPriceSL);
            TextView tvProfitNP = (TextView) v.findViewById(R.id.tvTotalSL);
            TextView tvPurchaseNP = (TextView) v.findViewById(R.id.tvDiscTotalSL);
            TextView tvDiscSL = (TextView) v.findViewById(R.id.tvDiscSL);

            tvDateNP.setText(saDate[i]);
            tvItemNameNP.setText(saItemName[i]);
            tvPriceNP.setText(saItemPrice[i]);
            tvProfitNP.setText(saItemProfit[i]);
            tvPurchaseNP.setText(saItemPurchase[i]);
            tvDiscSL.setText(saItemDisc[i]);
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
