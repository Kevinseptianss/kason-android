package com.kason.pos.admin.activiy;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.admin.adapter.AdapterStockInput;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonStocks;
import com.kason.pos.utility.KSFnc;
import com.kason.pos.utility.MyListView;

import java.util.ArrayList;

public class InventoryPurchaseViewActivity extends AppCompatActivity {

    MyListView lvItemList;
    String sPurchaseSelected;
    TextView tvDate;
    TextView tvSupplier;
    TextView tvNotes;
    TextView tvGrandTotal;
    TextView tvStatus;
    ImageView ivReceipt;
    ImageView ivBack;
    ImageView ivDelete;
    KSFnc ksFnc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory_purchase_view);

        Bundle getItemName = getIntent().getExtras();
        sPurchaseSelected = getItemName.getString("com.kason.pos:sSelectedPurchase");
        ksFnc = new KSFnc();

        lvItemList = findViewById(R.id.lvListItemTab);
        tvDate = findViewById(R.id.tvDate);
        tvSupplier = findViewById(R.id.tvSupplier);
        tvNotes = findViewById(R.id.tvNotes);
        ivReceipt = findViewById(R.id.ivReceipt);
        ivBack = findViewById(R.id.imageView17);
        tvGrandTotal = findViewById(R.id.tvGrandTotal);
        ivDelete = findViewById(R.id.ivDelete);
        tvStatus = findViewById(R.id.tvStatus);
        RefreshList();

        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        ivDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), InventoryPurchaseDelete.class);
                intent.putExtra("com.kason.pos:sSelectedPurchase", sPurchaseSelected);
                startActivity(intent);
            }
        });
    }

    public void RefreshList() {
        ArrayList<String> sName = new ArrayList<String>();
        ArrayList<String> sPrice = new ArrayList<String>();
        ArrayList<String> sQty = new ArrayList<String>();

        try {

            Gson gson = new Gson();
            KSFnc ksFnc = new KSFnc();

            JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "stocks.ks"), JsonDataArray.class);
            int iGrandTotal = 0;
            for (int i = 0; i < jsonDataArray.data.length; i++) {
                final JsonStocks jsonStocks = gson.fromJson(jsonDataArray.data[i], JsonStocks.class);
                if (jsonStocks.id.equals(sPurchaseSelected)) {
                    if (jsonStocks.type.equals("stockin")) {
                        tvStatus.setText("Purchase Valid");
                        tvStatus.setTextColor(getResources().getColor(R.color.colorGoogleGreen));
                    }
                    if (jsonStocks.type.equals("stockvoid")) {
                        tvStatus.setText("Purchase Void");
                        tvStatus.setTextColor(getResources().getColor(R.color.colorGoogleRed));
                        ivDelete.setVisibility(View.INVISIBLE);
                    }
                    tvDate.setText(jsonStocks.date);
                    tvSupplier.setText(jsonStocks.supplier);
                    tvNotes.setText(jsonStocks.notes);
                    if (!jsonStocks.receipt.isEmpty()) {
                        byte[] decodedString = Base64.decode(jsonStocks.receipt, Base64.DEFAULT);
                        Bitmap imgProduct = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                        Drawable imgProduct2 = new BitmapDrawable(getResources(), imgProduct);
                        ivReceipt.setImageDrawable(imgProduct2);
                        ivReceipt.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                Intent intent = new Intent(getApplicationContext(), InventoryPurchaseViewImageActivity.class);
                                intent.putExtra("com.kason.pos:sSelectedPurchase", sPurchaseSelected);
                                startActivity(intent);
                            }
                        });
                    }

                    for (int ii = 0; ii < jsonStocks.itemid.length; ii++) {
                        sName.add(ksFnc.GetNameID(getApplicationContext(), jsonStocks.itemid[ii]));
                        sPrice.add(ksFnc.MakeIDR(jsonStocks.itemprice[ii] * jsonStocks.itemqty[ii]));
                        sQty.add(jsonStocks.itemqty[ii] + jsonStocks.itemunitmeasure[ii] + " x " + ksFnc.MakeIDR(jsonStocks.itemprice[ii]));
                        iGrandTotal += jsonStocks.itemqty[ii] * jsonStocks.itemprice[ii];
                    }

                }
            }
            tvGrandTotal.setText(ksFnc.MakeIDR(iGrandTotal));
        } catch (Exception e) {
            e.printStackTrace();
        }

        String[] msName = new String[sName.size()];
        String[] msPrice = new String[sPrice.size()];
        String[] msQty = new String[sQty.size()];
        msName = sName.toArray(msName);
        msPrice = sPrice.toArray(msPrice);
        msQty = sQty.toArray(msQty);

        AdapterStockInput adapterStockInput = new AdapterStockInput(getApplicationContext(), msName, msPrice, msQty);
        lvItemList.setAdapter(adapterStockInput);
    }
}