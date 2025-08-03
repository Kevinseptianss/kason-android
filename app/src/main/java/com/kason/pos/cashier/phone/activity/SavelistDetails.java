package com.kason.pos.cashier.phone.activity;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.KeyEvent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.cashier.phone.adapter.AdapterBasketItem;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonDetails;
import com.kason.pos.json.JsonItems;
import com.kason.pos.json.JsonSaveList;
import com.kason.pos.json.JsonSetting;
import com.kason.pos.utility.KSFnc;
import com.kason.pos.utility.KSPrint;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.Set;

public class SavelistDetails extends AppCompatActivity {
    String sDataName;
    KSFnc ksFnc;
    Gson gson;
    ImageView ivBackSavelist, ivAddItems, ivDeleteSavelist;
    ImageButton btnPrintSavelist;
    TextView tvSavelistName, tvSelectTransaction;
    Button btnPayBasket;
    ListView lvSavelist;
    ListView lvSavelistDetails;
    AutoCompleteTextView etBarcode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_savelist_details);
        Bundle getItemName = getIntent().getExtras();
        sDataName = getItemName.getString("com.kason.pos:sData");


//        jsonSaveList = gson.fromJson(sDataGson, JsonSaveList.class);
        ksFnc = new KSFnc();
        gson = new Gson();
        ivBackSavelist = findViewById(R.id.ivBackSavelist);
        ivAddItems = findViewById(R.id.ivAddItems);
        tvSavelistName = findViewById(R.id.tvSaveListName);
        tvSelectTransaction = findViewById(R.id.tvSelectTransaction);
        ivDeleteSavelist = findViewById(R.id.ivDeleteSavelist);
        btnPrintSavelist = findViewById(R.id.btnPrintSavelist);
        etBarcode = findViewById(R.id.etBarcode);
        btnPayBasket = findViewById(R.id.btnPaySavelist);
        lvSavelistDetails = findViewById(R.id.lvBasketItem);
        lvSavelist = findViewById(R.id.lvListHistory);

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
                                sItemNameBarcode = jsonItems.id;
                                break;
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                   ksFnc.InputSL(getApplicationContext(), sItemNameBarcode, sDataName);
                    etBarcode.setText("");
                    etBarcode.requestFocus();
                    return true;
                } else {
                    return false;
                }
            }
        });
        ivBackSavelist.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        ksFnc.SetAdapterSavelistDetails(getApplicationContext(),this,lvSavelist,lvSavelistDetails,tvSavelistName,tvSelectTransaction,ivAddItems,ivDeleteSavelist,btnPrintSavelist,btnPayBasket, sDataName,false);
    }

    @Override
    protected void onResume() {
        super.onResume();
        ksFnc.SetAdapterSavelistDetails(getApplicationContext(),this,lvSavelist,lvSavelistDetails,tvSavelistName,tvSelectTransaction,ivAddItems,ivDeleteSavelist,btnPrintSavelist,btnPayBasket, sDataName, false);
    }

}