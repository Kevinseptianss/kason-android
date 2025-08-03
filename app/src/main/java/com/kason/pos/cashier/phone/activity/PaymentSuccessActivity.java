package com.kason.pos.cashier.phone.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonDetails;
import com.kason.pos.json.JsonSetting;
import com.kason.pos.json.JsonTransaction;
import com.kason.pos.utility.KSFnc;
import com.kason.pos.utility.KSPrint;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.Set;

public class PaymentSuccessActivity extends AppCompatActivity {

    String sTransaction;
    String sTransactionGT;
    Boolean sLogo;

    ProgressDialog progressDialog;

    BluetoothAdapter bluetoothAdapter;
    BluetoothSocket bluetoothSocket;
    BluetoothDevice bluetoothDevice;

    OutputStream outputStream;
    InputStream inputStream;
    Thread thread;

    byte[] readBuffer;
    int readBufferPosition;
    volatile boolean stopWorker;

    Gson gson;
    KSFnc ksFnc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_success);

        final Bundle getItemName = getIntent().getExtras();
        sTransaction = getItemName.getString("com.kason.pos:sDataTransaction");
        sTransactionGT = getItemName.getString("com.kason.pos:sDataTransactionGT");

        ksFnc.setPaymentSuccess(getApplicationContext(), this, this.findViewById(android.R.id.content).getRootView(), null, sTransaction, sTransactionGT);
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    public void showPDialog() {
        this.progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);
        progressDialog.setTitle("Please Wait");
        progressDialog.setMessage("Printing receipt!");
        progressDialog.show();
    }


}
