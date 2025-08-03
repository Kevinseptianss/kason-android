package com.kason.pos.admin.activiy;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.json.JsonStockItem;
import com.kason.pos.utility.KSFnc;

public class InventoryPurchaseEditActivity extends AppCompatActivity {

    String sItemSelected;
    TextView tvItemName;
    EditText tvQty;
    EditText tvPrice;
    Button btnEdit;
    Button btnDelete;
    KSFnc ksFnc;
    Gson gson;
    ImageView ivBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory_purchase_edit);

        Bundle getItemName = getIntent().getExtras();
        sItemSelected = getItemName.getString("com.kason.pos:sSelectedItem");
        tvItemName = findViewById(R.id.tvItemName);
        tvPrice = findViewById(R.id.tvPrice);
        tvQty = findViewById(R.id.tvQty);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        ivBack = findViewById(R.id.ivBack);

        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        try {
            ksFnc = new KSFnc();
            gson = new Gson();

            String[] sLine = ksFnc.ReadFile(getApplicationContext(), "stockinput.ks").split("\n");
            for (int i = 0; i < sLine.length; i++) {
                JsonStockItem jsonStockItem = gson.fromJson(sLine[i], JsonStockItem.class);
                if (jsonStockItem.itemid.equals(sItemSelected)) {
                    tvItemName.setText(ksFnc.GetNameID(getApplicationContext(), jsonStockItem.itemid));
                    tvQty.setText(String.valueOf(jsonStockItem.itemqty));
                    tvPrice.setText(ksFnc.MakeIDR(jsonStockItem.itemprice));

                    btnEdit.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            EditItem(sItemSelected);
                        }
                    });

                    btnDelete.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            DeleteItem(sItemSelected);
                        }
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void EditItem(String sFileName) {
        try {
            String sData = "";
            String[] sLine = ksFnc.ReadFile(getApplicationContext(), "stockinput.ks").split("\n");
            for (int i = 0; i < sLine.length; i++) {
                JsonStockItem jsonStockItem = gson.fromJson(sLine[i], JsonStockItem.class);
                if (jsonStockItem.itemid.equals(sFileName)) {
                    jsonStockItem.itemqty = ksFnc.ConvertToInt(tvQty.getText().toString());
                    jsonStockItem.itemprice = ksFnc.ConvertToInt( tvPrice.getText().toString());
                    sData += gson.toJson(jsonStockItem) + "\n";
                } else {
                    sData += sLine[i] + "\n";
                }
            }
            ksFnc.WriteFile(getApplicationContext(), "stockinput.ks", sData);
            finish();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void DeleteItem(String sFilename) {
        try {
            String sData = "";
            String[] sLine = ksFnc.ReadFile(getApplicationContext(), "stockinput.ks").split("\n");
            for (int i = 0; i < sLine.length; i++) {
                JsonStockItem jsonStockItem = gson.fromJson(sLine[i], JsonStockItem.class);
                if (!jsonStockItem.itemid.equals(sFilename)) {
                    sData += sLine[i] + "\n";
                }
            }
            if (sData.isEmpty()) {
                ksFnc.DeleteFile(getApplicationContext(), "stockinput.ks");
                finish();
            } else {
                ksFnc.WriteFile(getApplicationContext(), "stockinput.ks", sData);
                finish();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}