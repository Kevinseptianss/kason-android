package com.kason.pos.cashier.phone.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.kason.pos.R;

public class AdapterHistory extends BaseAdapter {
    LayoutInflater layoutInflater;
    String[] saPaymentType;
    String[] saGrandTotal;
    String[] saItemList;
    String[] saDate;
    String[] saTime;
    String[] saIDOrder;

    public  AdapterHistory (
            Context c,
            String[] sPaymentType,
            String[] sGrandTotal,
            String[] sItemList,
            String[] sDate,
            String[] sTime,
            String[] sIDOrder) {
        saPaymentType = sPaymentType;
        saGrandTotal = sGrandTotal;
        saItemList = sItemList;
        saDate = sDate;
        saTime = sTime;
        saIDOrder = sIDOrder;
        layoutInflater = (LayoutInflater) c.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public int getCount() {
        return saPaymentType.length;
    }

    @Override
    public Object getItem(int i) {
        return saPaymentType[i];
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        View v = layoutInflater.inflate(R.layout.adapter_history_list, null);
        ImageView ivHistoryIcon = (ImageView) v.findViewById(R.id.ivHistoryIcon);
        LinearLayout llHistoryDetails = (LinearLayout) v.findViewById(R.id.llHistoryDetails);

        TextView tvHistoryDate = (TextView) v.findViewById(R.id.tvHistoryDate);
        TextView tvHistoryGrandTotal = (TextView) v.findViewById(R.id.tvHistoryGrandTotal);
        TextView tvHistoryItemList = (TextView) v.findViewById(R.id.tvHistoryItemList);
        TextView tvHistoryTime = (TextView) v.findViewById(R.id.tvHistoryTime);

        if (saPaymentType[i].equals("sDate")) {
            llHistoryDetails.getLayoutParams().height = 0;
            tvHistoryDate.setText(saDate[i]);
        } else {
            tvHistoryDate.getLayoutParams().height = 0;
            tvHistoryGrandTotal.setText(saGrandTotal[i]);
            tvHistoryItemList.setText(saItemList[i]);
            tvHistoryTime.setText(saTime[i]);
            if (saPaymentType[i].equals("Cash")) {
                ivHistoryIcon.setImageResource(R.drawable.ic_cash);
            }
            if (saPaymentType[i].equals("Card")) {
                ivHistoryIcon.setImageResource(R.drawable.ic_card);
            }
            if (saPaymentType[i].equals("Online Payment")) {
                ivHistoryIcon.setImageResource(R.drawable.ic_onlinepayment);
            }
            if (saPaymentType[i].equals("GoFood")) {
                ivHistoryIcon.setImageResource(R.drawable.ic_deliveryonline);
            }
            if (saPaymentType[i].equals("GrabFood")) {
                ivHistoryIcon.setImageResource(R.drawable.ic_deliveryonline);
            }
            if (saPaymentType[i].equals("refund")) {
                ivHistoryIcon.setImageResource(R.drawable.ic_delete_black);
            }
        }
        return v;
    }

}
