package com.kason.pos.cashier.phone.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonDetails;
import com.kason.pos.json.JsonReadData;
import com.kason.pos.utility.KSFnc;

import java.util.HashMap;
import java.util.Map;

public class PINActivity extends AppCompatActivity {

    Button btnPIN1;
    Button btnPIN2;
    Button btnPIN3;
    Button btnPIN4;
    Button btnPIN5;
    Button btnPIN6;
    Button btnPIN7;
    Button btnPIN8;
    Button btnPIN9;
    Button btnPIN10;
    Button btnPIN11;
    Button btnPIN12;

    EditText etPIN;

    String sTransaction;
    String sIDOrder;
    String srpGrandTotal;

    ProgressDialog progressDialog;

    Gson gson;
    KSFnc ksFnc;

    JsonDetails jsonDetails;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pin);

        Bundle getItemName = getIntent().getExtras();
        sTransaction = getItemName.getString("com.kason.pos:sTransaction");
        sIDOrder = getItemName.getString("com.kason.pos:IDOrder");
        srpGrandTotal = getItemName.getString("com.kason.pos:sGrandTotal");


        gson = new Gson();
        ksFnc = new KSFnc();

        JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "details.ks"), JsonDataArray.class);
        jsonDetails = gson.fromJson(jsonDataArray.data[0], JsonDetails.class);

        Toolbar toolbar = findViewById(R.id.tbPIN);
        setSupportActionBar(toolbar);
        View view = toolbar.getChildAt(1);
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), HistoryDetailsActivity.class);
                intent.putExtra("com.kason.pos:IDOrder", sIDOrder);
                intent.putExtra("com.kason.pos:sGrandTotal", srpGrandTotal);
                startActivity(intent);
                finish();
            }
        });

        btnPIN1 = (Button) findViewById(R.id.btnPIN1);
        btnPIN2 = (Button) findViewById(R.id.btnPIN2);
        btnPIN3 = (Button) findViewById(R.id.btnPIN3);
        btnPIN4 = (Button) findViewById(R.id.btnPIN4);
        btnPIN5 = (Button) findViewById(R.id.btnPIN5);
        btnPIN6 = (Button) findViewById(R.id.btnPIN6);
        btnPIN7 = (Button) findViewById(R.id.btnPIN7);
        btnPIN8 = (Button) findViewById(R.id.btnPIN8);
        btnPIN9 = (Button) findViewById(R.id.btnPIN9);
        btnPIN10 = (Button) findViewById(R.id.btnPIN10);
        btnPIN11 = (Button) findViewById(R.id.btnPIN11);
        btnPIN12 = (Button) findViewById(R.id.btnPIN12);

        etPIN = (EditText) findViewById(R.id.etPIN);

        btnPIN1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etPIN.setText(etPIN.getText().toString() + btnPIN1.getText().toString());
            }
        });

        btnPIN2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etPIN.setText(etPIN.getText().toString() + btnPIN2.getText().toString());
            }
        });

        btnPIN3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etPIN.setText(etPIN.getText().toString() + btnPIN3.getText().toString());
            }
        });

        btnPIN4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etPIN.setText(etPIN.getText().toString() + btnPIN4.getText().toString());
            }
        });

        btnPIN5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etPIN.setText(etPIN.getText().toString() + btnPIN5.getText().toString());
            }
        });

        btnPIN6.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etPIN.setText(etPIN.getText().toString() + btnPIN6.getText().toString());
            }
        });

        btnPIN7.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etPIN.setText(etPIN.getText().toString() + btnPIN7.getText().toString());
            }
        });

        btnPIN8.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etPIN.setText(etPIN.getText().toString() + btnPIN8.getText().toString());
            }
        });

        btnPIN9.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etPIN.setText(etPIN.getText().toString() + btnPIN9.getText().toString());
            }
        });

        btnPIN10.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etPIN.setText("");
            }
        });

        btnPIN11.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etPIN.setText(etPIN.getText().toString() + btnPIN11.getText().toString());
            }
        });

        btnPIN12.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    if (jsonDetails.pin.equals(etPIN.getText().toString())) {
                        showPDialog();
                        PostTransaction();
                    } else {
                        Toast.makeText(getApplicationContext(), "Wrong pin!", Toast.LENGTH_SHORT).show();
                        etPIN.setText("");
                    }
                } catch (Exception e){
                    e.printStackTrace();
                }
            }
        });

        etPIN.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                try {
                    if (jsonDetails.pin.equals(etPIN.getText().toString())) {
                        showPDialog();
                        PostTransaction();
                    }
                } catch (Exception e){
                    e.printStackTrace();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    public void PostTransaction() {
        StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        GetTransaction();
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(getApplicationContext(), error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }) {
            @Override
            protected Map<String, String> getParams()  {
                Map<String,String> params = new HashMap<>();
                params.put("state", "refundtransaction");
                params.put("email", jsonDetails.email);
                params.put("password", jsonDetails.password);
                params.put("orderid", sIDOrder);
                return params;
            }
        };
        request.setRetryPolicy(new RetryPolicy() {
            @Override
            public int getCurrentTimeout() {
                return 30000;
            }

            @Override
            public int getCurrentRetryCount() {
                return 30000;
            }

            @Override
            public void retry(VolleyError error) throws VolleyError {

            }
        });
        Volley.newRequestQueue(getApplicationContext()).add(request);
    }

    public void showPDialog() {
        this.progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);
        progressDialog.setTitle("Please Wait");
        progressDialog.setMessage("Refunding Transaction!");
        progressDialog.show();
    }

    public void GetTransaction() {
        StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        JsonReadData jsonReadData = gson.fromJson(response, JsonReadData.class);
                        JsonDataArray jsonDataArray = new JsonDataArray(jsonReadData.transactions);
                        ksFnc.WriteFile(getApplicationContext(),"transactions.ks", gson.toJson(jsonDataArray));
                        jsonDataArray = new JsonDataArray(jsonReadData.items);
                        ksFnc.WriteFile(getApplicationContext(),"items.ks", gson.toJson(jsonDataArray));
                        jsonDataArray = new JsonDataArray(jsonReadData.details);
                        ksFnc.WriteFile(getApplicationContext(),"details.ks", gson.toJson(jsonDataArray));
                        jsonDataArray = new JsonDataArray(jsonReadData.stocks);
                        ksFnc.WriteFile(getApplicationContext(),"stocks.ks", gson.toJson(jsonDataArray));
                        jsonDataArray = new JsonDataArray(jsonReadData.staffs);
                        ksFnc.WriteFile(getApplicationContext(),"staffs.ks", gson.toJson(jsonDataArray));
                        jsonDataArray = new JsonDataArray(jsonReadData.expenses);
                        ksFnc.WriteFile(getApplicationContext(),"expenses.ks", gson.toJson(jsonDataArray));
                        progressDialog.dismiss();
                        finish();
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(getApplicationContext(), error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }) {
            @Override
            protected Map<String, String> getParams()  {
                Map<String,String> params = new HashMap<>();
                params.put("state", "getdataall");
                params.put("email", jsonDetails.email);
                params.put("password", jsonDetails.password);
                return params;
            }
        };
        request.setRetryPolicy(new RetryPolicy() {
            @Override
            public int getCurrentTimeout() {
                return 30000;
            }

            @Override
            public int getCurrentRetryCount() {
                return 30000;
            }

            @Override
            public void retry(VolleyError error) throws VolleyError {

            }
        });
        Volley.newRequestQueue(getApplicationContext()).add(request);
    }
}
