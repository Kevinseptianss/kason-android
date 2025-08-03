package com.kason.pos.cashier.phone.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.kason.pos.R;

public class AdapterBasketItem extends BaseAdapter {
    LayoutInflater layoutInflater;
    String[] ItemName;
    String[] ItemQty;
    String[] ItemPrice;
    String[] ItemNotes;
    String[] ItemDiscount;

    public  AdapterBasketItem (Context c, String[] name, String[] qty, String[] price, String[] notes, String[] discount) {
        ItemName = name;
        ItemQty = qty;
        ItemPrice = price;
        ItemNotes = notes;
        ItemDiscount = discount;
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
        View v = layoutInflater.inflate(R.layout.adapter_basket_item, null);
        TextView tvName = (TextView) v.findViewById(R.id.tvItemName);
        TextView tvQty = (TextView) v.findViewById(R.id.tvItemQty);
        TextView tvPrice = (TextView) v.findViewById(R.id.tvItemPrice);
        TextView tvNotes = (TextView) v.findViewById(R.id.tvItemNotes);
        TextView tvDiscountValue = (TextView) v.findViewById(R.id.tvDiscountValue);
        TextView tvDiscountText = (TextView) v.findViewById(R.id.tvDiscountText);
        LinearLayout llDiscount = (LinearLayout) v.findViewById(R.id.llDiscount);

        String item = ItemName[i];
        String qty = ItemQty[i];
        String price = ItemPrice[i];
        String notes = ItemNotes[i];
        String discount = ItemDiscount[i];

        tvName.setText(item);
        tvQty.setText(qty);
        tvPrice.setText(price);
        tvNotes.setText(notes);

        String sDisc1 = getStringBefore(discount, ":");
        String sDisc2 = getStringAfter(discount, ":");
        tvDiscountValue.setText(sDisc2);
        tvDiscountText.setText("Discount(" + sDisc1 + ")");

        try {
            if (notes.isEmpty()) {
                tvNotes.getLayoutParams().height = 0;
            }

            if (discount.contains("0%:-Rp 0")) {
                llDiscount.setVisibility(View.GONE);
            }

            if (item.equals("Service")) {
                tvName.getLayoutParams().height = 0;
            }

            if (item.equals("Tax")) {
                tvName.getLayoutParams().height = 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }


        return v;
    }

    private String getStringAfter(String sString, String sCharacter) {
        int posA = sString.lastIndexOf(sCharacter);
        if (posA == -1) {
            return "";
        }
        int adjustedPosA = posA + sCharacter.length();
        if (adjustedPosA >= sString.length()) {
            return "";
        }
        return sString.substring(adjustedPosA);
    }

    private String getStringBefore(String sString, String sCharacter) {
        int posA = sString.indexOf(sCharacter);
        if (posA == -1) {
            return "";
        }
        return sString.substring(0, posA);
    }
}
