package com.kason.pos.cashier.phone.activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.content.Context;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;

import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.json.JsonReadGrandTotal;
import com.kason.pos.json.JsonSaveList;
import com.kason.pos.utility.KSFnc;

import java.util.ArrayList;

public class EditItemActivity extends AppCompatActivity {

    String sItemNameSelected;
    String sOrigin;
    String sSavelistName;
    String sItemVariant;
    String sItemVarName;
    String sItemNotes;
    String sItemVarPrice;

    Button btnEIQty;
    Button btnEIMin;
    Button btnEIPlus;

    Button btnEIDisc1;
    Button btnEIDisc2;
    Button btnEIDisc3;
    Button btnEIDisc4;

    EditText etEINotes;
    EditText etEIDisc;

    KSFnc ksFnc;

    int sItemQty;
    int sItemDisc;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_item);

        ksFnc = new KSFnc();

        Bundle getItemName = getIntent().getExtras();
        sOrigin = getItemName.getString("com.kason.pos:Origin");
        sItemNameSelected = getItemName.getString("com.kason.pos:ItemName");
        sSavelistName = getItemName.getString("com.kason.pos:sSavelistName");


        Toolbar toolbar = findViewById(R.id.tbEditItem);
        setSupportActionBar(toolbar);
        View view = toolbar.getChildAt(1);
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        toolbar.setTitle(sItemNameSelected);

        if (sOrigin.equals("grandtotal")) {
            try {
                String[] sReadGT = ksFnc.ReadFile(getApplicationContext(),"grandtotal.ks").split("\n");
                for (int i = 0; i < sReadGT.length; i++) {
                    Gson gson = new Gson();
                    JsonReadGrandTotal jsonReadGrandTotal = gson.fromJson(sReadGT[i], JsonReadGrandTotal.class);
                    if (jsonReadGrandTotal.itemname.equals(sItemNameSelected)) {
                        sItemNotes = jsonReadGrandTotal.itemnote;
                        sItemQty = jsonReadGrandTotal.qty;
                        sItemDisc = jsonReadGrandTotal.itemdiscount;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (sOrigin.equals("savelist")) {
            try {
                String[] sReadGT = ksFnc.ReadFile(getApplicationContext(),"savelist.ks").split("\n");
                for (int i = 0; i < sReadGT.length; i++) {
                    Gson gson = new Gson();
                    JsonSaveList jsonSaveList = gson.fromJson(sReadGT[i], JsonSaveList.class);
                    if (jsonSaveList.savelistname.equals(sSavelistName)) {
                        for (int ii = 0; ii < jsonSaveList.itemid.length; ii++) {
                            if (jsonSaveList.itemname[ii].equals(sItemNameSelected)) {
                                sItemNotes = jsonSaveList.itemnote[ii];
                                sItemQty = jsonSaveList.qty[ii];
                                sItemDisc = jsonSaveList.itemdiscount[ii];
                            }
                        }
                    }

                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        btnEIQty = findViewById(R.id.btnEIQty);
        btnEIMin = findViewById(R.id.btnEIMin);
        btnEIPlus = findViewById(R.id.btnEIPlus);

        btnEIDisc1 = findViewById(R.id.btnEIDisc1);
        btnEIDisc2 = findViewById(R.id.btnEIDisc2);
        btnEIDisc3 = findViewById(R.id.btnEIDisc3);
        btnEIDisc4 = findViewById(R.id.btnEIDisc4);

        etEINotes = findViewById(R.id.etEINotes);
        etEIDisc = findViewById(R.id.etEIDisc);

        btnEIQty.setText(String.valueOf(sItemQty));
        if (sItemDisc < 100) {
            etEIDisc.setText(String.valueOf(sItemDisc) + "%");
        } else {
            etEIDisc.setText(ksFnc.MakeIDR(sItemDisc));
        }

        etEINotes.setText(sItemNotes);

        btnEIMin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (btnEIQty.getText().toString().equals("0")) {
                    btnEIQty.setText("0");
                } else {
                    btnEIQty.setText(String.valueOf(Integer.valueOf(btnEIQty.getText().toString()) - 1));
                }

            }
        });

        btnEIPlus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btnEIQty.setText(String.valueOf(Integer.valueOf(btnEIQty.getText().toString()) + 1));
            }
        });

        btnEIDisc1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etEIDisc.setText(btnEIDisc1.getText().toString());
            }
        });

        btnEIDisc2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etEIDisc.setText(btnEIDisc2.getText().toString());
            }
        });

        btnEIDisc3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etEIDisc.setText(btnEIDisc3.getText().toString());
            }
        });

        btnEIDisc4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etEIDisc.setText(btnEIDisc4.getText().toString());
            }
        });
        hideKeyboardFrom();
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideKeyboardFrom();
    }

    public void hideKeyboardFrom() {
        try {
            View view = this.getCurrentFocus();
            if (view != null) {
                InputMethodManager imm = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater menuInflater = getMenuInflater();
        menuInflater.inflate(R.menu.menu_edititem, menu);
        return true;
    }

    public int GetStringInteger(String sDat) {
        String sResult = "";
        for (int i = 0; i < sDat.length(); i++) {
            if (Character.isDigit(sDat.charAt(i))){
                sResult += sDat.charAt(i);
            }
        }
        return Integer.valueOf(sResult);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.btnSaveEdit) {
            if (etEIDisc.getText().toString().isEmpty()) {
                etEIDisc.setText("0");
            }
            try {
                if (sOrigin.equals("grandtotal")) {
                    String[] sReadFile = ksFnc.ReadFile(getApplicationContext(),"grandtotal.ks").split("\n");
                    Gson gson = new Gson();
                    String sDataGT = "";
                    for (int i = 0; i < sReadFile.length; i++) {
                        try {
                            JsonReadGrandTotal jsonReadGrandTotal = gson.fromJson(sReadFile[i], JsonReadGrandTotal.class);

                            if (jsonReadGrandTotal.itemname.equals(sItemNameSelected)) {
                                if (!btnEIQty.getText().toString().equals("0")) {
                                    JsonReadGrandTotal jsonReadGrandTotal1 = new JsonReadGrandTotal(
                                            jsonReadGrandTotal.itemid,
                                            jsonReadGrandTotal.itemname,
                                            ksFnc.ConvertToInt(btnEIQty.getText().toString()),
                                            etEINotes.getText().toString(),
                                            jsonReadGrandTotal.itemprice,
                                            GetStringInteger(etEIDisc.getText().toString()),
                                            jsonReadGrandTotal.itemunit,
                                            jsonReadGrandTotal.itemsku,
                                            jsonReadGrandTotal.itemcategory
                                    );
                                    String JsonEnc = gson.toJson(jsonReadGrandTotal1);
                                    JsonEnc = JsonEnc.replace("\n", "").replace("\r", "");
                                    sDataGT += JsonEnc + "\n";
                                }
                            } else  {
                                sDataGT += sReadFile[i] + "\n";
                            }


                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    if (sDataGT.isEmpty()) {
                        ksFnc.DeleteFile(getApplicationContext(), "grandtotal.ks");
                    } else {
                        ksFnc.WriteFile(getApplicationContext(),"grandtotal.ks", sDataGT);
                    }
                }

                if (sOrigin.equals("savelist")) {
                    String[] sReadFile = ksFnc.ReadFile(getApplicationContext(),"savelist.ks").split("\n");
                    Gson gson = new Gson();
                    String sDataGT = "";
                    for (int i = 0; i < sReadFile.length; i++) {
                        try {
                            JsonSaveList jsonSaveList = gson.fromJson(sReadFile[i], JsonSaveList.class);
                            if (jsonSaveList.savelistname.equals(sSavelistName)) {
                                ArrayList<String> sItemID = new ArrayList<String>();
                                ArrayList<String> sItemName = new ArrayList<String>();
                                ArrayList<Integer> sItemQty = new ArrayList<Integer>();
                                ArrayList<String> sItemNote = new ArrayList<String>();
                                ArrayList<Integer> sItemPrice = new ArrayList<Integer>();
                                ArrayList<Integer> sItemDiscount = new ArrayList<Integer>();
                                ArrayList<String> sItemUnit = new ArrayList<String>();
                                ArrayList<String> sItemSKU = new ArrayList<String>();
                                ArrayList<String> sItemCategory = new ArrayList<String>();

                                for (int ii = 0; ii < jsonSaveList.itemid.length; ii++) {
                                    if (jsonSaveList.itemname[ii].equals(sItemNameSelected)) {
                                        if (!btnEIQty.getText().toString().equals("0")) {
                                            sItemID.add(jsonSaveList.itemid[ii]);
                                            sItemName.add(jsonSaveList.itemname[ii]);
                                            sItemQty.add(ksFnc.ConvertToInt(btnEIQty.getText().toString()));
                                            sItemNote.add(etEINotes.getText().toString());
                                            sItemPrice.add(jsonSaveList.itemprice[ii]);
                                            sItemDiscount.add(GetStringInteger(etEIDisc.getText().toString()));
                                            sItemUnit.add(jsonSaveList.itemunit[ii]);
                                            sItemSKU.add(jsonSaveList.itemsku[ii]);
                                            sItemCategory.add(jsonSaveList.itemcategory[ii]);
                                        }
                                    } else  {
                                        sItemID.add(jsonSaveList.itemid[ii]);
                                        sItemName.add(jsonSaveList.itemname[ii]);
                                        sItemQty.add(jsonSaveList.qty[ii]);
                                        sItemNote.add(jsonSaveList.itemnote[ii]);
                                        sItemPrice.add(jsonSaveList.itemprice[ii]);
                                        sItemDiscount.add(jsonSaveList.itemdiscount[ii]);
                                        sItemUnit.add(jsonSaveList.itemunit[ii]);
                                        sItemSKU.add(jsonSaveList.itemsku[ii]);
                                        sItemCategory.add(jsonSaveList.itemcategory[ii]);
                                    }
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

                                JsonSaveList jsonSaveList2 = new JsonSaveList(
                                        sSavelistName,
                                        msItemID,
                                        msItemName,
                                        msItemQty,
                                        msItemNote,
                                        msItemPrice,
                                        msItemDiscount,
                                        msItemUnit,
                                        msItemSKU,
                                        msItemCategory);

                                sDataGT += gson.toJson(jsonSaveList2).replace("\n", "").replace("\r", "") + "\n";
                            } else {
                                sDataGT += sReadFile[i] + "\n";
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    if (sDataGT.isEmpty()) {
                        ksFnc.DeleteFile(getApplicationContext(), "savelist.ks");
                    } else {
                        ksFnc.WriteFile(getApplicationContext(),"savelist.ks", sDataGT);
                    }
                }

                finish();
                return true;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (id == R.id.btnDeleteEdit) {
            btnEIQty.setText("0");
            if (etEIDisc.getText().toString().isEmpty()) {
                etEIDisc.setText("0");
            }
            try {
                if (sOrigin.equals("grandtotal")) {
                    String[] sReadFile = ksFnc.ReadFile(getApplicationContext(),"grandtotal.ks").split("\n");
                    Gson gson = new Gson();
                    String sDataGT = "";
                    for (int i = 0; i < sReadFile.length; i++) {
                        try {
                            JsonReadGrandTotal jsonReadGrandTotal = gson.fromJson(sReadFile[i], JsonReadGrandTotal.class);

                            if (jsonReadGrandTotal.itemname.equals(sItemNameSelected)) {
                                if (!btnEIQty.getText().toString().equals("0")) {
                                    JsonReadGrandTotal jsonReadGrandTotal1 = new JsonReadGrandTotal(
                                            jsonReadGrandTotal.itemid,
                                            jsonReadGrandTotal.itemname,
                                            ksFnc.ConvertToInt(btnEIQty.getText().toString()),
                                            etEINotes.getText().toString(),
                                            jsonReadGrandTotal.itemprice,
                                            GetStringInteger(etEIDisc.getText().toString()),
                                            jsonReadGrandTotal.itemunit,
                                            jsonReadGrandTotal.itemsku,
                                            jsonReadGrandTotal.itemcategory
                                    );
                                    String JsonEnc = gson.toJson(jsonReadGrandTotal1);
                                    JsonEnc = JsonEnc.replace("\n", "").replace("\r", "");
                                    sDataGT += JsonEnc + "\n";
                                }
                            } else  {
                                sDataGT += sReadFile[i] + "\n";
                            }


                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    if (sDataGT.isEmpty()) {
                        ksFnc.DeleteFile(getApplicationContext(), "grandtotal.ks");
                    } else {
                        ksFnc.WriteFile(getApplicationContext(),"grandtotal.ks", sDataGT);
                    }
                }

                if (sOrigin.equals("savelist")) {
                    String[] sReadFile = ksFnc.ReadFile(getApplicationContext(),"savelist.ks").split("\n");
                    Gson gson = new Gson();
                    String sDataGT = "";
                    for (int i = 0; i < sReadFile.length; i++) {
                        try {
                            JsonSaveList jsonSaveList = gson.fromJson(sReadFile[i], JsonSaveList.class);
                            if (jsonSaveList.savelistname.equals(sSavelistName)) {
                                ArrayList<String> sItemID = new ArrayList<String>();
                                ArrayList<String> sItemName = new ArrayList<String>();
                                ArrayList<Integer> sItemQty = new ArrayList<Integer>();
                                ArrayList<String> sItemNote = new ArrayList<String>();
                                ArrayList<Integer> sItemPrice = new ArrayList<Integer>();
                                ArrayList<Integer> sItemDiscount = new ArrayList<Integer>();
                                ArrayList<String> sItemUnit = new ArrayList<String>();
                                ArrayList<String> sItemSKU = new ArrayList<String>();
                                ArrayList<String> sItemCategory = new ArrayList<String>();

                                for (int ii = 0; ii < jsonSaveList.itemid.length; ii++) {
                                    if (jsonSaveList.itemname[ii].equals(sItemNameSelected)) {
                                        if (!btnEIQty.getText().toString().equals("0")) {
                                            sItemID.add(jsonSaveList.itemid[ii]);
                                            sItemName.add(jsonSaveList.itemname[ii]);
                                            sItemQty.add(ksFnc.ConvertToInt(btnEIQty.getText().toString()));
                                            sItemNote.add(etEINotes.getText().toString());
                                            sItemPrice.add(jsonSaveList.itemprice[ii]);
                                            sItemDiscount.add(GetStringInteger(etEIDisc.getText().toString()));
                                            sItemUnit.add(jsonSaveList.itemunit[ii]);
                                            sItemSKU.add(jsonSaveList.itemsku[ii]);
                                            sItemCategory.add(jsonSaveList.itemcategory[ii]);
                                        }
                                    } else  {
                                        sItemID.add(jsonSaveList.itemid[ii]);
                                        sItemName.add(jsonSaveList.itemname[ii]);
                                        sItemQty.add(jsonSaveList.qty[ii]);
                                        sItemNote.add(jsonSaveList.itemnote[ii]);
                                        sItemPrice.add(jsonSaveList.itemprice[ii]);
                                        sItemDiscount.add(jsonSaveList.itemdiscount[ii]);
                                        sItemUnit.add(jsonSaveList.itemunit[ii]);
                                        sItemSKU.add(jsonSaveList.itemsku[ii]);
                                        sItemCategory.add(jsonSaveList.itemcategory[ii]);
                                    }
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

                                JsonSaveList jsonSaveList2 = new JsonSaveList(
                                        sSavelistName,
                                        msItemID,
                                        msItemName,
                                        msItemQty,
                                        msItemNote,
                                        msItemPrice,
                                        msItemDiscount,
                                        msItemUnit,
                                        msItemSKU,
                                        msItemCategory);

                                sDataGT += gson.toJson(jsonSaveList2).replace("\n", "").replace("\r", "") + "\n";
                            } else {
                                sDataGT += sReadFile[i] + "\n";
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    if (sDataGT.isEmpty()) {
                        ksFnc.DeleteFile(getApplicationContext(), "savelist.ks");
                    } else {
                        ksFnc.WriteFile(getApplicationContext(),"savelist.ks", sDataGT);
                    }
                }

                finish();
                return true;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return super.onOptionsItemSelected(item);
    }
}
