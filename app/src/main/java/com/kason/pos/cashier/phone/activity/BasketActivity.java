package com.kason.pos.cashier.phone.activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.cashier.phone.adapter.AdapterBasketItem;
import com.kason.pos.json.JsonCustomer;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonItems;
import com.kason.pos.json.JsonReadGrandTotal;
import com.kason.pos.json.JsonSaveList;
import com.kason.pos.json.JsonShopInfo;
import com.kason.pos.utility.KSFnc;

import java.io.File;
import java.util.ArrayList;

public class BasketActivity extends AppCompatActivity {

    KSFnc ksFnc;
    Gson gson;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_basket);
        try {
            ksFnc = new KSFnc();
            gson = new Gson();
        } catch (Exception e) {
            e.printStackTrace();
        }
        Toolbar toolbar = findViewById(R.id.tbBasket);
        setSupportActionBar(toolbar);

        View view = toolbar.getChildAt(1);
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        ImageButton btnSaveList = findViewById(R.id.btnSaveList);

        final EditText etBarcode = findViewById(R.id.etBarcode);

        btnSaveList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!ksFnc.CheckFile(getApplicationContext(), "grandtotal.ks")) {
                    Toast.makeText(getApplicationContext(), "Please input some items first!", Toast.LENGTH_LONG).show();
                } else {
                    final AlertDialog.Builder builder = new AlertDialog.Builder(BasketActivity.this,R.style.Theme_AppCompat_Dialog_Alert);
                    final View cutomlayout = getLayoutInflater().inflate(R.layout.alertdialog_savelist_name, null);
                    builder.setView(cutomlayout);
                    builder.setTitle("Input Savelist Name");
                    builder.setPositiveButton("Save", null);
                    builder.setNegativeButton("Cancel", null);
                    final AlertDialog alert = builder.create();
                    alert.show();

                    Button positiveButton = alert.getButton(AlertDialog.BUTTON_POSITIVE);
                    positiveButton.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            EditText etSaveListName = cutomlayout.findViewById(R.id.etSavelistName);
                            if (etSaveListName.getText().toString().isEmpty()) {
                                Toast.makeText(getApplicationContext(), "Please input name for savelist!", Toast.LENGTH_LONG).show();
                            } else {
                                try {
                                    ArrayList<String> sItemID = new ArrayList<String>();
                                    ArrayList<String> sItemName = new ArrayList<String>();
                                    ArrayList<Integer> sItemQty = new ArrayList<Integer>();
                                    ArrayList<String> sItemNote = new ArrayList<String>();
                                    ArrayList<Integer> sItemPrice = new ArrayList<Integer>();
                                    ArrayList<Integer> sItemDiscount = new ArrayList<Integer>();
                                    ArrayList<String> sItemUnit = new ArrayList<String>();
                                    ArrayList<String> sItemSKU = new ArrayList<String>();
                                    ArrayList<String> sItemCategory = new ArrayList<String>();

                                    String[] sGT = ksFnc.ReadFile(getApplicationContext(), "grandtotal.ks").split("\n");
                                    for (int i = 0; i < sGT.length; i++) {
                                        JsonReadGrandTotal jsonReadGrandTotal = gson.fromJson(sGT[i], JsonReadGrandTotal.class);
                                        sItemID.add(jsonReadGrandTotal.itemid);
                                        sItemName.add(jsonReadGrandTotal.itemname);
                                        sItemQty.add(jsonReadGrandTotal.qty);
                                        sItemNote.add(jsonReadGrandTotal.itemnote);
                                        sItemPrice.add(jsonReadGrandTotal.itemprice);
                                        sItemDiscount.add(jsonReadGrandTotal.itemdiscount);
                                        sItemUnit.add(jsonReadGrandTotal.itemunit);
                                        sItemSKU.add(jsonReadGrandTotal.itemsku);
                                        sItemCategory.add(jsonReadGrandTotal.itemcategory);
                                    }
                                    String[] msItemID = new String[sItemID.size()];
                                    String[] msItemName = new String[sItemName.size()];
                                    Integer[] msItemQty = new Integer[sItemQty.size()];
                                    String[] msItemNote = new String[sItemNote.size()];
                                    Integer[] msItemPrice = new Integer[sItemPrice.size()];
                                    Integer[] msItemDiscount = new Integer[sItemDiscount.size()];
                                    String[] msItemUnit = new String[sItemUnit.size()];
                                    String[] msItemSKU = new String[sItemSKU.size()];
                                    String[] msItemCategory = new String[sItemCategory.size()];

                                    msItemID = sItemID.toArray(msItemID);
                                    msItemName = sItemName.toArray(msItemName);
                                    msItemQty = sItemQty.toArray(msItemQty);
                                    msItemNote = sItemNote.toArray(msItemNote);
                                    msItemPrice = sItemPrice.toArray(msItemPrice);
                                    msItemDiscount = sItemDiscount.toArray(msItemDiscount);
                                    msItemUnit = sItemUnit.toArray(msItemUnit);
                                    msItemSKU = sItemSKU.toArray(msItemSKU);
                                    msItemCategory = sItemCategory.toArray(msItemCategory);

                                    String sCustid = "";

                                    if (ksFnc.CheckFile(getApplicationContext(), "customer.ks")) {
                                        JsonCustomer jsonCustomer = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "customer.ks"), JsonCustomer.class);
                                        sCustid = jsonCustomer.idnumber;
                                    }
                                    JsonSaveList jsonSaveList = new JsonSaveList(
                                            etSaveListName.getText().toString(),
                                            msItemID,
                                            msItemName,
                                            msItemQty,
                                            msItemNote,
                                            msItemPrice,
                                            msItemDiscount,
                                            msItemUnit,
                                            msItemSKU,
                                            msItemCategory);
                                    if (ksFnc.CheckFile(getApplicationContext(), "savelist.ks")) {
                                        String sSL = ksFnc.ReadFile(getApplicationContext(), "savelist.ks");
                                        sSL += gson.toJson(jsonSaveList) + "\n";
                                        ksFnc.WriteFile(getApplicationContext(),"savelist.ks", sSL);
                                        ksFnc.DeleteFile(getApplicationContext(), "grandtotal.ks");
                                        GetGTList();
                                        GetButtonPay();
                                        alert.dismiss();
                                    } else {
                                        ksFnc.WriteFile(getApplicationContext(),"savelist.ks", gson.toJson(jsonSaveList) + "\n");
                                        ksFnc.DeleteFile(getApplicationContext(), "grandtotal.ks");
                                        GetGTList();
                                        GetButtonPay();
                                        alert.dismiss();
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                    });
                }
            }
        });

        etBarcode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideKeyboard();
            }
        });

        etBarcode.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if ((event.getAction() == KeyEvent.ACTION_DOWN) && (keyCode == KeyEvent.KEYCODE_ENTER)) {
                    String sItemNameBarcode = "";
                    String sItemBarcode = etBarcode.getText().toString();
                    try {
                        JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "items.ks"), JsonDataArray.class);
                        for (int i = 0; i < jsonDataArray.data.length; i++) {
                            JsonItems jsonItems = gson.fromJson(jsonDataArray.data[i], JsonItems.class);
                            if (jsonItems.barcode.equals(sItemBarcode)) {
                                sItemNameBarcode = jsonItems.name;
                                break;
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    File filee = getFileStreamPath("grandtotal.ks");
                    if (filee.exists()) {
                        String[] sReadFile = ksFnc.ReadFile(getApplicationContext(),"grandtotal.ks").split("\n");
                        String sDataGT = "";
                        int iState = 0;
                        for (int i = 0; i < sReadFile.length; i++) {
                            try {
                                JsonReadGrandTotal jsonReadGrandTotal = gson.fromJson(ksFnc.GetStringAfterChar(getApplicationContext(), sReadFile[i], "|"), JsonReadGrandTotal.class);
                                if (jsonReadGrandTotal.itemname.equals(sItemNameBarcode)) {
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
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }

                        if (iState == 0) {
                            try {
                                JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "items.ks"), JsonDataArray.class);
                                for (int ii = 0; ii < jsonDataArray.data.length; ii++) {
                                    JsonItems jsonItems = gson.fromJson(jsonDataArray.data[ii], JsonItems.class);
                                    if (jsonItems.name.equals(sItemNameBarcode)) {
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
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }

                        ksFnc.WriteFile(getApplicationContext(),"grandtotal.ks", sDataGT);
                    } else {
                        try {
                            String sDataGT = "";
                            JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "items.ks"), JsonDataArray.class);
                            for (int ii = 0; ii < jsonDataArray.data.length; ii++) {
                                JsonItems jsonItems = gson.fromJson(jsonDataArray.data[ii], JsonItems.class);
                                if (jsonItems.name.equals(sItemNameBarcode)) {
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
                            ksFnc.WriteFile(getApplicationContext(),"grandtotal.ks", sDataGT);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    GetButtonPay();
                    GetGTList();
                    etBarcode.setText("");
                    etBarcode.requestFocus();
                    hideKeyboard();
                    return true;
                } else {
                    return false;
                }
            }
        });


        GetGTList();
        GetButtonPay();
        etBarcode.setText("");
        etBarcode.requestFocus();
        hideKeyboard();
    }

    @Override
    protected void onResume() {
        super.onResume();
        GetButtonPay();
        GetGTList();
        hideKeyboard();
    }

    public void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) this.getSystemService(this.INPUT_METHOD_SERVICE);
        View view = this.getCurrentFocus();
        if (view == null) {
            view = new View(this);
        }
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    public void GetButtonPay() {
        Button btnPayBasket = (Button) findViewById(R.id.btnPaySavelist);
        btnPayBasket.setText("Pay " + ksFnc.GetGTTotal(getApplicationContext()));
        btnPayBasket.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ksFnc.ConvertToInt(ksFnc.GetGTTotal(getApplicationContext())) != 0) {
                    Intent intent = new Intent(getApplicationContext(), PaymentOptionActivity.class);
                    intent.putExtra("com.kason.pos:GrandTotal", ksFnc.GetGTTotal(getApplicationContext()));
                    intent.putExtra("com.kason.pos:sOrigin", "activityBasket");
                    intent.putExtra("com.kason.pos:sOriginSource", "grandtotal");
                    startActivity(intent);
                    finish();
                }

            }
        });
    }

    public void GetGTList() {
        ListView lvBasket = (ListView) findViewById(R.id.lvBasketItem);

        ArrayList<String> sName = new ArrayList<String>();
        ArrayList<String> sQty = new ArrayList<String>();
        ArrayList<String> sPrice = new ArrayList<String>();
        ArrayList<String> sNotes = new ArrayList<String>();
        ArrayList<String> sDiscount = new ArrayList<String>();
        final ArrayList<String> sItemName = new ArrayList<String>();

        int iGrandTotal = 0;
        int iService = 0;
        int iTax = 0;

        int iServiceValue = 0;
        int iTaxValue = 0;

        try {
            if (ksFnc.CheckFile(getApplicationContext(), "grandtotal.ks")) {
                String[] sReadGT = ksFnc.ReadFile(getApplicationContext(),"grandtotal.ks").split("\n");
                for (int i = 0; i < sReadGT.length; i++) {
                    JsonReadGrandTotal jsonReadGrandTotal = gson.fromJson(sReadGT[i], JsonReadGrandTotal.class);

                    sName.add(jsonReadGrandTotal.itemname);
                    sQty.add(ksFnc.MakeIDR(jsonReadGrandTotal.itemprice) +  " x " + jsonReadGrandTotal.qty + jsonReadGrandTotal.itemunit);
                    sPrice.add(ksFnc.MakeIDR(jsonReadGrandTotal.itemprice * jsonReadGrandTotal.qty));
                    sNotes.add(jsonReadGrandTotal.itemnote);

                    if (jsonReadGrandTotal.itemdiscount < 100) {
                        double d = (double) (jsonReadGrandTotal.itemprice * jsonReadGrandTotal.qty) * ((double) jsonReadGrandTotal.itemdiscount / 100.00);
                        int iDiscount = (int) d;
                        sDiscount.add(jsonReadGrandTotal.itemdiscount + "%:-" + ksFnc.MakeIDR(iDiscount));
                    } else {
                        sDiscount.add(ksFnc.MakeIDR(jsonReadGrandTotal.itemdiscount) + ":-" + ksFnc.MakeIDR(jsonReadGrandTotal.itemdiscount));
                    }

                    iGrandTotal += jsonReadGrandTotal.itemprice * jsonReadGrandTotal.qty;

                    sItemName.add(jsonReadGrandTotal.itemname);


                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "details.ks"), JsonDataArray.class);
            JsonShopInfo jsonShopInfo = gson.fromJson(jsonDataArray.data[0], JsonShopInfo.class);
            if (jsonShopInfo.shopservice != 0) {
                double d = (double) iGrandTotal * ((double) jsonShopInfo.shopservice / 100.00);
                int iServiceDouble = (int) d;
                iService = iServiceDouble;
            }
            if (jsonShopInfo.shoptax != 0) {
                double d = (double) (iGrandTotal + iService) * ((double) jsonShopInfo.shoptax / 100.00);
                int iTaxDouble = (int) d;
                iTax = iTaxDouble;
            }
            iServiceValue = jsonShopInfo.shopservice;
            iTaxValue = jsonShopInfo.shoptax;

        } catch (Exception e) {
            e.printStackTrace();
        }

//        if (iServiceValue != 0) {
//            sName.add("Service");
//            sQty.add("Service (" + iServiceValue + "%)");
//            sPrice.add("Rp " + String.format("%,d", Long.parseLong(String.valueOf(iService))));
//            sNotes.add("");
//            sDiscount.add("Rp 0");
//        }
//
//        if (iServiceValue != 0) {
//            sName.add("Tax");
//            sQty.add("Tax (" + iTaxValue + "%)");
//            sPrice.add("Rp " + String.format("%,d", Long.parseLong(String.valueOf(iTax))));
//            sNotes.add("");
//            sDiscount.add("Rp 0");
//        }

        String[] msName = new String[sName.size()];
        String[] msQty = new String[sQty.size()];
        String[] msPrice = new String[sPrice.size()];
        String[] msNotes = new String[sNotes.size()];
        String[] msDiscount = new String[sDiscount.size()];

        msName = sName.toArray(msName);
        msQty = sQty.toArray(msQty);
        msPrice = sPrice.toArray(msPrice);
        msNotes = sNotes.toArray(msNotes);
        msDiscount = sDiscount.toArray(msDiscount);


        AdapterBasketItem adapterBasketItem = new AdapterBasketItem(this, msName, msQty, msPrice, msNotes, msDiscount);
        lvBasket.setAdapter(adapterBasketItem);

        lvBasket.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(getApplicationContext(), EditItemActivity.class);
                intent.putExtra("com.kason.pos:Origin", "grandtotal");
                intent.putExtra("com.kason.pos:ItemName", sItemName.get(position));
                intent.putExtra("com.kason.pos:sSavelistName", "");
                startActivity(intent);
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater menuInflater = getMenuInflater();
        File filee = this.getFileStreamPath("customer.ks");
        if (filee.exists()) {
            menuInflater.inflate(R.menu.menu_basket_exsist, menu);
        } else {
            menuInflater.inflate(R.menu.menu_basket, menu);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.btnBasketBarcode) {
            Intent intent = new Intent(this, BarcodeScanner.class);
            intent.putExtra("com.kason.pos:sState", "ModeScanner");
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
