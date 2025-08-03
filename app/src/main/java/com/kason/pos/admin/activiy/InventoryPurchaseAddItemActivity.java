package com.kason.pos.admin.activiy;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.cashier.phone.activity.BarcodeScanner;
import com.kason.pos.json.JsonStockItem;
import com.kason.pos.utility.KSFnc;

import java.io.File;

public class InventoryPurchaseAddItemActivity extends AppCompatActivity {

    Button btnAddItem;
    public static Button btnSelectItem;
    TextView tvQty;
    TextView tvPrice;
    ImageView ivBack;
    ImageView btnBarcode;
    String sItemSelectedID;
    KSFnc ksFnc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory_purchase_add_item);

        btnSelectItem = findViewById(R.id.button31);

        btnAddItem = findViewById(R.id.btnEdit);
        tvQty = findViewById(R.id.tvQty);
        tvPrice = findViewById(R.id.tvPrice);
        ivBack = findViewById(R.id.ivBack);
        btnBarcode = findViewById(R.id.btnBarcode);

        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        ksFnc = new KSFnc();

        try {
            Bundle getItemName = getIntent().getExtras();
            sItemSelectedID = getItemName.getString("com.kason.pos:sSelectedItemID");
            btnSelectItem.setText(ksFnc.GetNameID(getApplicationContext(), sItemSelectedID));
        } catch (Exception e) {
            btnSelectItem.setText("Select Item");
        }

        btnSelectItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), InventoryPurchaseAddItemListActivity.class);
                if (!btnSelectItem.getText().toString().equals("Select Item")) {
                    intent.putExtra("com.kason.pos:sSelectedItem", btnSelectItem.getText().toString());
                }
                startActivity(intent);
                finish();
            }
        });

        btnBarcode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), BarcodeScanner.class);
                intent.putExtra("com.kason.pos:sState", "PurchaseAddItem");
                startActivity(intent);
            }
        });

        tvPrice.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (!hasFocus) {
                    tvPrice.setText(ksFnc.MakeIDR(ksFnc.ConvertToInt(tvPrice.getText().toString())));
                    int iTotalItem = ksFnc.ConvertToInt(tvPrice.getText().toString()) * ksFnc.ConvertToInt(tvQty.getText().toString());
                    btnAddItem.setText("Add " + ksFnc.MakeIDR(iTotalItem));
                }
            }
        });

        tvQty.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (!hasFocus) {
                    tvPrice.setText(ksFnc.MakeIDR(ksFnc.ConvertToInt(tvPrice.getText().toString())));
                    int iTotalItem = ksFnc.ConvertToInt(tvPrice.getText().toString()) * ksFnc.ConvertToInt(tvQty.getText().toString());
                    btnAddItem.setText("Add " + ksFnc.MakeIDR(iTotalItem));
                }
            }
        });

        btnAddItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tvPrice.setText(ksFnc.MakeIDR(ksFnc.ConvertToInt(tvPrice.getText().toString())));
                int iTotalItem = ksFnc.ConvertToInt(tvPrice.getText().toString()) * ksFnc.ConvertToInt(tvQty.getText().toString());
                btnAddItem.setText("Add " + ksFnc.MakeIDR(iTotalItem));
                try {
                    File filee = getFileStreamPath("stockinput.ks");
                    if (filee.exists()) {
                        String[] sReadFile = ksFnc.ReadFile(getApplicationContext(), "stockinput.ks").split("\n");
                        Gson gson = new Gson();

                        String sDataSI = "";

                        JsonStockItem jsonStockItem = new JsonStockItem(sItemSelectedID, ksFnc.ConvertToInt(tvQty.getText().toString()), ksFnc.ConvertToInt(tvPrice.getText().toString()), ksFnc.GetUnitMeasure(getApplicationContext(), sItemSelectedID));
                        String JsonEnc = gson.toJson(jsonStockItem);
                        sDataSI += JsonEnc + "\n";

                        for (int i = 0; i < sReadFile.length; i++) {
                            sDataSI += sReadFile[i] + "\n";
                        }
                        ksFnc.WriteFile(getApplicationContext(), "stockinput.ks", sDataSI);
                    } else {
                        String[] sReadFile = ksFnc.ReadFile(getApplicationContext(),"stockinput.ks").split("\n");
                        Gson gson = new Gson();

                        String sDataSI = "";

                        JsonStockItem jsonStockItem = new JsonStockItem(sItemSelectedID, ksFnc.ConvertToInt(tvQty.getText().toString()), ksFnc.ConvertToInt(tvPrice.getText().toString()), ksFnc.GetUnitMeasure(getApplicationContext(), sItemSelectedID));
                        String JsonEnc = gson.toJson(jsonStockItem);
                        sDataSI += JsonEnc + "\n";
                        ksFnc.WriteFile(getApplicationContext(), "stockinput.ks", sDataSI);
                    }
                } catch (Exception e) {

                }

                finish();
            }
        });
    }
}