package com.kason.pos.cashier.phone.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Toast;

import com.google.gson.Gson;
import com.google.zxing.Result;

import com.kason.pos.admin.activiy.InventoryPurchaseAddItemActivity;
import com.kason.pos.cashier.phone.fragment.FragmentCashierListItem;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonItems;
import com.kason.pos.json.JsonReadGrandTotal;
import com.kason.pos.cashier.phone.ui.items.ItemsFragment;
import com.kason.pos.utility.KSFnc;

import java.io.File;

import me.dm7.barcodescanner.zxing.ZXingScannerView;

public class BarcodeScanner extends AppCompatActivity implements ZXingScannerView.ResultHandler{
    private ZXingScannerView mScannerView;
    String sState;
    KSFnc ksFnc;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        ksFnc = new KSFnc();
        mScannerView = new ZXingScannerView(this);
        setContentView(mScannerView);
        Bundle bundle = getIntent().getExtras();
        sState = bundle.getString("com.kason.pos:sState");
    }

    @Override
    public void onResume() {
        super.onResume();
        mScannerView.setResultHandler(this);
        mScannerView.startCamera();
    }

    @Override
    public void onPause() {
        super.onPause();
        mScannerView.stopCamera();
    }

    @Override
    public void handleResult(Result rawResult) {

        if (sState.equals("PurchaseAddItem")) {
            String sState = "0";
            String[] sLine = ksFnc.ReadFile(getApplicationContext(), "dat3.ks").split("\n");
            try {
                for (int i = 0; i < sLine.length; i++) {
                    Gson gson = new Gson();


                    JsonItems jsonItems = gson.fromJson(sLine[i], JsonItems.class);
                    if (jsonItems.barcode.equals(rawResult.getText())) {
                        sState = "1";
                        InventoryPurchaseAddItemActivity.btnSelectItem.setText(jsonItems.name);
                        onBackPressed();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (sState.equals("0")) {
                Toast.makeText(getApplicationContext(), "Barcode Not Found!", Toast.LENGTH_SHORT).show();
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        Intent intent = getIntent();
                        intent.putExtra("com.kason.pos:sState", "PurchaseAddItem");
                        finish();
                        startActivity(intent);
                    }
                },500);
            }
        }

        if (sState.equals("ItemEditActivity")) {
            ItemEditActivity.etBarcode.setText(rawResult.getText());
            onBackPressed();
        }

        if (sState.equals("ItemsAddNewActivity")) {
            ItemsAddNewActivity.etItemBarcode.setText(rawResult.getText());
            onBackPressed();
        }

        if (sState.equals("FragmentCashierListItem")) {
            FragmentCashierListItem.searchView.setQuery(rawResult.getText(), false);
            onBackPressed();
        }

        if (sState.equals("ItemsFragment")) {
            ItemsFragment.searchView.setQuery(rawResult.getText(), false);
            onBackPressed();
        }

        if (sState.equals("ModeScanner")) {
            String sItemName = "";
            try {

                Gson gson = new Gson();
                String sDataGT = "";
                File filee = getFileStreamPath("grandtotal.ks");

                String[] sReadDat3 = ksFnc.ReadFile(getApplicationContext(),"dat3.ks").split("\n");
                for (int i = 0; i < sReadDat3.length; i++) {
                    JsonItems jsonItems = gson.fromJson(sReadDat3[i], JsonItems.class);
                    if (jsonItems.showed.equals("yes")) {
                        if (!jsonItems.barcode.isEmpty()) {
                            if (jsonItems.barcode.equals(rawResult.getText())) {
                                sItemName = jsonItems.name;
                            }
                        }
                    }
                }
                if (sItemName.isEmpty()) {
                    Toast.makeText(getApplicationContext(), "Barcode Not Found!", Toast.LENGTH_SHORT).show();
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            Intent intent = getIntent();
                            intent.putExtra("com.kason.pos:sState", "ModeScanner");
                            finish();
                            startActivity(intent);
                        }
                    },500);
                } else {
                    if (filee.exists()) {
                        String[] sReadFile = ksFnc.ReadFile(getApplicationContext(),"grandtotal.ks").split("\n");
                        if (sReadFile.length <= 0) {
                            ksFnc.DeleteFile(getApplicationContext(), "grandtotal.ks");
                        } else {
                            int iState = 0;
                            for (int i = 0; i < sReadFile.length; i++) {
                                JsonReadGrandTotal jsonReadGrandTotal = gson.fromJson(sReadFile[i], JsonReadGrandTotal.class);
                                if (jsonReadGrandTotal.itemname.equals(sItemName)) {
                                    int iNewQty = jsonReadGrandTotal.qty + 1;
                                    JsonReadGrandTotal jsonReadGrandTotal1 = new JsonReadGrandTotal(
                                            jsonReadGrandTotal.itemid,
                                            jsonReadGrandTotal.itemname,
                                            iNewQty,
                                            jsonReadGrandTotal.itemnote,
                                            jsonReadGrandTotal.itemprice,
                                            jsonReadGrandTotal.itemdiscount,
                                            jsonReadGrandTotal.itemunit,
                                            jsonReadGrandTotal.itemsku,
                                            jsonReadGrandTotal.itemcategory
                                    );
                                    String JsonEnc = gson.toJson(jsonReadGrandTotal1);
                                    JsonEnc = JsonEnc.replace("\n", "").replace("\r", "");
                                    sDataGT += JsonEnc + "\n";
                                    iState = 1;
                                } else  {
                                    sDataGT += sReadFile[i] + "\n";
                                }
                            }

                            if (iState == 0) {
                                JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "items.ks"), JsonDataArray.class);
                                for (int ii = 0; ii < jsonDataArray.data.length; ii++) {
                                    JsonItems jsonItems = gson.fromJson(jsonDataArray.data[ii], JsonItems.class);
                                    if (jsonItems.name.equals(sItemName)) {
                                        JsonReadGrandTotal jsonReadGrandTotal1 = new JsonReadGrandTotal(
                                                jsonItems.id,
                                                jsonItems.name,
                                                1,
                                                "",
                                                jsonItems.price,
                                                0,
                                                jsonItems.unitmeasure,
                                                jsonItems.sku,
                                                jsonItems.category);
                                        String JsonEnc = gson.toJson(jsonReadGrandTotal1);
                                        JsonEnc = JsonEnc.replace("\n", "").replace("\r", "");
                                        sDataGT += JsonEnc + "\n";
                                    }
                                }
                            }
                            Toast.makeText(getApplicationContext(), sItemName, Toast.LENGTH_SHORT).show();
                            ksFnc.WriteFile(getApplicationContext(),"grandtotal.ks", sDataGT);
                        }
                    } else {
                        JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "items.ks"), JsonDataArray.class);
                        for (int ii = 0; ii < jsonDataArray.data.length; ii++) {
                            JsonItems jsonItems = gson.fromJson(jsonDataArray.data[ii], JsonItems.class);
                            if (jsonItems.name.equals(sItemName)) {
                                JsonReadGrandTotal jsonReadGrandTotal1 = new JsonReadGrandTotal(
                                        jsonItems.id,
                                        jsonItems.name,
                                        1,
                                        "",
                                        jsonItems.price,
                                        0,
                                        jsonItems.unitmeasure,
                                        jsonItems.sku,
                                        jsonItems.category);
                                String JsonEnc = gson.toJson(jsonReadGrandTotal1);
                                JsonEnc = JsonEnc.replace("\n", "").replace("\r", "");
                                sDataGT = JsonEnc + "\n";
                            }
                        }
                        Toast.makeText(getApplicationContext(), sItemName, Toast.LENGTH_SHORT).show();
                        if (!sDataGT.isEmpty()) {
                            ksFnc.WriteFile(getApplicationContext(),"grandtotal.ks", sDataGT);
                        }
                    }
                    new Handler().postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            Intent intent = getIntent();
                            intent.putExtra("com.kason.pos:sState", "ModeScanner");
                            finish();
                            startActivity(intent);
                        }
                    },500);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
