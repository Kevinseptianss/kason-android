package com.kason.pos.admin.activiy;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ListView;

import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.admin.adapter.AdapterInventoryList;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonStockInID;
import com.kason.pos.json.JsonStockItem;
import com.kason.pos.json.JsonStocks;
import com.kason.pos.utility.KSFnc;

import java.util.ArrayList;

public class InventoryListActivity extends AppCompatActivity {
    ListView lvInventoryList;
    KSFnc ksFnc;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory_list);

        lvInventoryList = findViewById(R.id.lvInventoryList);
        ksFnc = new KSFnc();

        ImageView ivInventoryPurchase = findViewById(R.id.imageView11);
        ImageButton ivBack = findViewById(R.id.imageButton);
        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        ivInventoryPurchase.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), InventoryPurchaseActivity.class);
                startActivity(intent);
            }
        });

        RefreshList();
    }

    @Override
    protected void onResume() {
        super.onResume();
        RefreshList();
    }

    public void RefreshList() {
        KSFnc ksFileRW = new KSFnc();
        final ArrayList<String> sType = new ArrayList<String>();
        final ArrayList<String> sName = new ArrayList<String>();
        final ArrayList<String> sPrice = new ArrayList<String>();
        final ArrayList<String> sID = new ArrayList<String>();

        try {
            if (ksFnc.CheckFile(getApplicationContext(), "stocks.ks")) {
                final Gson gson = new Gson();
                JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "stocks.ks"), JsonDataArray.class);
                for (int i = jsonDataArray.data.length - 1; i >= 0; i--) {
                    JsonStocks jsonStocks = gson.fromJson(jsonDataArray.data[i], JsonStocks.class);
                    try {
                        sType.add(jsonStocks.type);
                        int iPriceAll = 0;
                        for (int ii = 0; ii < jsonStocks.itemid.length; ii++) {
                            iPriceAll += jsonStocks.itemqty[ii] * jsonStocks.itemprice[ii];
                        }
                        sID.add(jsonStocks.id);
                        sName.add(jsonStocks.date + " - " + jsonStocks.supplier);
                        sPrice.add(ksFnc.MakeIDR(iPriceAll));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        String[] msType = new String[sType.size()];
        String[] msName = new String[sName.size()];
        String[] msPrice = new String[sPrice.size()];
        String[] msID = new String[sID.size()];
        msType = sType.toArray(msType);
        msName = sName.toArray(msName);
        msPrice = sPrice.toArray(msPrice);
        msID = sID.toArray(msID);


        AdapterInventoryList adapterInventoryList = new AdapterInventoryList(getApplicationContext(), msType, msName, msPrice);
        lvInventoryList.setAdapter(adapterInventoryList);
        final String[] finalMsName = msName;
        final String[] finalMsID = msID;
        lvInventoryList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(getApplicationContext(), InventoryPurchaseViewActivity.class);
                intent.putExtra("com.kason.pos:sSelectedPurchase", finalMsID[position]);
                startActivity(intent);
            }
        });
    }
}