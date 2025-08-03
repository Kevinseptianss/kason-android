package com.kason.pos.cashier.phone.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.cashier.phone.adapter.AdapterBasketItem;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonDetails;
import com.kason.pos.json.JsonSetting;
import com.kason.pos.json.JsonTransaction;
import com.kason.pos.utility.KSFnc;
import com.kason.pos.utility.KSPrint;
import com.kason.pos.utility.MyListView;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Set;

public class HistoryDetailsActivity extends AppCompatActivity {
    String sIDOrder;
    String srpGrandTotal;
    String sTransaction;
    String sOrigin;

    ProgressDialog progressDialog;
    KSFnc ksFnc;
    Gson gson;
    int iTargetTrsc;

    @SuppressLint("ResourceAsColor")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history_details);

        final Bundle getItemName = getIntent().getExtras();
        sIDOrder = getItemName.getString("com.kason.pos:IDOrder");
        srpGrandTotal = getItemName.getString("com.kason.pos:sGrandTotal");
        sOrigin = getItemName.getString("com.kason.pos:sOrigin");

        ksFnc = new KSFnc();
        gson = new Gson();
        LinearLayout llHistoryButton = (LinearLayout) findViewById(R.id.llHistoryButton);
        Toolbar toolbar = findViewById(R.id.tbHistoryDetails);
        TextView tvPayment = (TextView) findViewById(R.id.tvDetailsPayment);
        TextView tvRN = (TextView) findViewById(R.id.tvDetailsRN);
        TextView tvID = (TextView) findViewById(R.id.tvDetailsID);
        TextView tvDate = (TextView) findViewById(R.id.tvDetailsDate);
        TextView tvTime = (TextView) findViewById(R.id.tvDetailsTime);
        TextView tvCust = (TextView) findViewById(R.id.tvDetailsCust);
        Button btnPrint = (Button) findViewById(R.id.btnDetailsReprint);
        Button btnRefund = (Button) findViewById(R.id.btnDetailsRefund);
        MyListView lvHistoryDetails = (MyListView) findViewById(R.id.lvHistoryDetails);

        setSupportActionBar(toolbar);
        View view = toolbar.getChildAt(1);
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        toolbar.setTitle(srpGrandTotal);
        //Toast.makeText(getApplicationContext(), sOrigin, Toast.LENGTH_LONG).show();
        ksFnc.SetLayoutHistory(
                getApplicationContext(),
                this,
                llHistoryButton,
                sOrigin,
                tvPayment,
                tvRN,
                tvID,
                tvDate,
                tvTime,
                tvCust,
                btnPrint,
                btnRefund,
                sIDOrder,
                srpGrandTotal,
                lvHistoryDetails
                );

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
        progressDialog.setMessage("Printing receipt!");
        progressDialog.show();
    }
}
