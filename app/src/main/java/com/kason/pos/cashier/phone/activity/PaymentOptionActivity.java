package com.kason.pos.cashier.phone.activity;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.json.JsonCustomer;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonDetails;
import com.kason.pos.json.JsonPayMethod;
import com.kason.pos.json.JsonReadGrandTotal;
import com.kason.pos.json.JsonSaveList;
import com.kason.pos.json.JsonSetting;
import com.kason.pos.json.JsonTransaction;
import com.kason.pos.json.JsonTrscResult;
import com.kason.pos.utility.KSFnc;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class PaymentOptionActivity extends AppCompatActivity {

    String iGrandTotal;
    String sOrigin;
    String sOriginSource;
    String sSavelist;

    ProgressDialog progressDialog;

    KSFnc ksfnc;
    Gson gson;

    String sPayment;
    String sPaymentAmount;
    String sService;

    EditText etOOCash;
    EditText etOOCardName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_option);

        ksfnc = new KSFnc();
        gson = new Gson();

        etOOCash = findViewById(R.id.etOOCash);
        etOOCardName = findViewById(R.id.etOOCardName);

        Bundle getItemName = getIntent().getExtras();
        iGrandTotal = getItemName.getString("com.kason.pos:GrandTotal");
        sOrigin = getItemName.getString("com.kason.pos:sOrigin");
        sOriginSource = getItemName.getString("com.kason.pos:sOriginSource");
        sSavelist = getItemName.getString("com.kason.pos:sSavelistName");
        ksfnc.SetActivityPaymentOption(getApplicationContext(), this, this.findViewById(android.R.id.content).getRootView(), null, iGrandTotal, sOrigin, sOriginSource, sSavelist);

        sPayment = "";
        sPaymentAmount = "";
        sService = "";

        TextView tvPayOption = findViewById(R.id.tvPayOption);
        tvPayOption.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    showPDialog();
                    gson = new Gson();
                    if (ksfnc.CheckFile(getApplicationContext(), "paymethod.ks")) {
                        JsonPayMethod jsonPayMethod = gson.fromJson(ksfnc.ReadFile(getApplicationContext(), "paymethod.ks"), JsonPayMethod.class);
                        sPayment = jsonPayMethod.sPayment;
                        sPaymentAmount = jsonPayMethod.sPaymentAmount;
                        sService = jsonPayMethod.sService;
                    }
                    int sStateService = 0;
                    JsonSetting jsonSetting = gson.fromJson(ksfnc.ReadFile(getApplicationContext(),"setup.ks"), JsonSetting.class);
                    if (jsonSetting.setService.equals("yes")) {
                        if (sService.isEmpty()) {
                            sStateService = 1;
                        }
                    }
                    if (sStateService == 0) {
                        if (sPayment.equals("Cash")) {
                            etOOCash.setText(ksfnc.MakeIDR(ksfnc.ConvertToInt(etOOCash.getText().toString())));
                            sPaymentAmount = etOOCash.getText().toString();
                            int iCashNow = ksfnc.ConvertToInt(etOOCash.getText().toString());
                            int iGrandTotalint = ksfnc.ConvertToInt(iGrandTotal);
                            if (iCashNow >= iGrandTotalint) {
                                ksfnc.ProcessTransaction(getApplicationContext(), PaymentOptionActivity.this,ksfnc.GetTransaction(getApplicationContext(), sOriginSource, sSavelist), sOriginSource, sSavelist, iGrandTotal, progressDialog, null);
                            } else {
                                progressDialog.dismiss();
                                Toast.makeText(getApplicationContext(), "Cash must be greater than Grand Total", Toast.LENGTH_SHORT).show();
                            }
                        }

                        if (sPayment.equals("Card")) {
                            if (!etOOCardName.getText().toString().isEmpty()) {
                                sPaymentAmount = etOOCardName.getText().toString();
                                ksfnc.ProcessTransaction(getApplicationContext(), PaymentOptionActivity.this,ksfnc.GetTransaction(getApplicationContext(), sOriginSource, sSavelist), sOriginSource, sSavelist, iGrandTotal, progressDialog, null);
                            } else {
                                progressDialog.dismiss();
                                Toast.makeText(getApplicationContext(), "Please fill bank name!", Toast.LENGTH_SHORT).show();
                            }
                        }

                        if (sPayment.equals("GoFood")) {
                            ksfnc.ProcessTransaction(getApplicationContext(), PaymentOptionActivity.this,ksfnc.GetTransaction(getApplicationContext(), sOriginSource, sSavelist), sOriginSource, sSavelist, iGrandTotal, progressDialog, null);
                        }

                        if (sPayment.equals("GrabFood")) {
                            ksfnc.ProcessTransaction(getApplicationContext(), PaymentOptionActivity.this,ksfnc.GetTransaction(getApplicationContext(), sOriginSource, sSavelist), sOriginSource, sSavelist, iGrandTotal, progressDialog, null);
                        }

                        if (sPayment.equals("Online Payment")) {
                            ksfnc.ProcessTransaction(getApplicationContext(), PaymentOptionActivity.this,ksfnc.GetTransaction(getApplicationContext(), sOriginSource, sSavelist), sOriginSource, sSavelist, iGrandTotal, progressDialog, null);
                        }

                        if (sPayment.isEmpty()) {
                            progressDialog.dismiss();
                            Toast.makeText(getApplicationContext(), "Select payment type!", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        progressDialog.dismiss();
                        Toast.makeText(getApplicationContext(), "Select service type!", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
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

    public void showPDialog() {
        this.progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);
        progressDialog.setTitle("Please Wait");
        progressDialog.setMessage("Sending transaction!");
        progressDialog.show();
    }
}
