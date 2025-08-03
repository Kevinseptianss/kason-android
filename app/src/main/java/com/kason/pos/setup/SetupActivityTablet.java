package com.kason.pos.setup;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.cashier.NavigationActivity;
import com.kason.pos.json.JsonSetting;
import com.kason.pos.utility.KSFnc;

public class SetupActivityTablet extends AppCompatActivity {

    TextView tvTitle;
    Button btnPhoneYes;
    Button btnPhoneNo;

    String sQueue = "";
    String sService = "";
    String sCash = "";
    String sCard = "";
    String sDelivery = "";
    String sOnline = "";

    KSFnc ksFnc;
    int iNo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setup_tablet);

        tvTitle = findViewById(R.id.tvTitle);
        btnPhoneYes = findViewById(R.id.btnPhoneYes);
        btnPhoneNo = findViewById(R.id.btnPhoneNo);

        ksFnc = new KSFnc();

        btnPhoneYes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (tvTitle.getText().toString().equals("Do you need cash payment?"))  {
                    sCash = "yes";
                    tvTitle.setText("Do you need card payment?");
                    return;
                }
                if (tvTitle.getText().toString().equals("Do you need card payment?"))  {
                    sCard = "yes";
                    tvTitle.setText("Does your business support online delivery? \n ex:Grab Food, Go Foood");
                    return;
                }
                if (tvTitle.getText().toString().equals("Does your business support online delivery? \n ex:Grab Food, Go Foood"))  {
                    sDelivery = "yes";
                    tvTitle.setText("Does your business support online payment? \n ex:Gopay, OVO, DANA");
                    return;
                }
                if (tvTitle.getText().toString().equals("Does your business support online payment? \n ex:Gopay, OVO, DANA"))  {
                    sOnline = "yes";
                    tvTitle.setText("Do you need queue number?");
                    return;
                }
                if (tvTitle.getText().toString().equals("Do you need queue number?"))  {
                    sQueue = "yes";
                    tvTitle.setText("Do you need serving method printed on receipt?");
                    return;
                }
                if (tvTitle.getText().toString().equals("Do you need serving method printed on receipt?"))  {
                    sService = "yes";
                    SaveSetting();
                }
            }
        });

        btnPhoneNo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (tvTitle.getText().toString().equals("Do you need cash payment?"))  {
                    sCash = "no";
                    iNo += 1;
                    tvTitle.setText("Do you need card payment?");
                    return;
                }
                if (tvTitle.getText().toString().equals("Do you need card payment?"))  {
                    sCard = "no";
                    iNo += 1;
                    tvTitle.setText("Does your business support online delivery? \n ex:Grab Food, Go Foood");
                    return;
                }
                if (tvTitle.getText().toString().equals("Does your business support online delivery? \n ex:Grab Food, Go Foood"))  {
                    sDelivery = "no";
                    iNo += 1;
                    tvTitle.setText("Does your business support online payment? \n ex:Gopay, OVO, DANA");
                    return;
                }
                if (tvTitle.getText().toString().equals("Does your business support online payment? \n ex:Gopay, OVO, DANA"))  {
                    sOnline = "no";
                    iNo += 1;
                    tvTitle.setText("Do you need queue number?");
                    return;
                }
                if (tvTitle.getText().toString().equals("Do you need queue number?"))  {
                    sQueue = "no";
                    iNo += 1;
                    tvTitle.setText("Do you need serving method printed on receipt?");
                    return;
                }
                if (tvTitle.getText().toString().equals("Do you need serving method printed on receipt?"))  {
                    sService = "no";
                    iNo += 1;
                    SaveSetting();
                }
            }
        });
    }

    private void SaveSetting() {
        if (sCash.equals("no")) {
            if (sCard.equals("no")) {
                if (sDelivery.equals("no")) {
                    if (sOnline.equals("no")) {
                        Toast.makeText(getApplicationContext(), "Please select at least 1 payment method!", Toast.LENGTH_LONG).show();
                        tvTitle.setText("Do you need cash payment?");
                        return;
                    }
                }
            }
        }

        try {
            Gson gson = new Gson();

            JsonSetting jsonSetting = new JsonSetting("cashier", sQueue, sService, sCash, sCard, sDelivery, sOnline, "tablet", "");
            String JsonEnc = gson.toJson(jsonSetting);
            ksFnc.WriteFile(getApplicationContext(), "setup.ks", JsonEnc);
            Intent intent = new Intent(SetupActivityTablet.this, NavigationActivity.class);
            startActivity(intent);
            finish();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}