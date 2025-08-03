package com.kason.pos.cashier.phone.activity;

import androidx.appcompat.app.AppCompatActivity;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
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
import com.kason.pos.json.JsonQris;
import com.kason.pos.utility.KSFnc;

import java.util.HashMap;
import java.util.Map;

public class KASONPayActivity extends AppCompatActivity {

    String sGrandTotal;
    Gson gson;
    KSFnc ksFnc;
    ImageView ivQrQris;
    TextView tvTotalQris;
    TextView tvStatusQris;
    String sOrderRN;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kasonpay);

        final Bundle getItemName = getIntent().getExtras();
        sGrandTotal = getItemName.getString("com.kason.pos:sGrandTotal");

        ImageView ivBack = findViewById(R.id.ivBackPay);
        ivQrQris = findViewById(R.id.ivQrQris);
        tvTotalQris = findViewById(R.id.tvTotalQris);
        tvStatusQris = findViewById(R.id.tvStatusQris);
        gson = new Gson();
        ksFnc = new KSFnc();
        sOrderRN = "";

        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        createQR();

        final Handler h = new Handler();
        h.postDelayed(new Runnable()
        {
            private long time = 0;

            @Override
            public void run()
            {
                checkQR(sOrderRN);
            }
        }, 1000);

    }

    private void  checkQR(final String sOrderRN) {
        JsonDataArray jsonDataArrayy = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "details.ks"), JsonDataArray.class);
        final JsonDetails jsonDetails = gson.fromJson(jsonDataArrayy.data[0], JsonDetails.class);
        StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        tvStatusQris.setText(sOrderRN + " (" + response + ")");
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
                params.put("state", "checkqris");
                params.put("email", jsonDetails.email);
                params.put("password", jsonDetails.password);
                params.put("orderrn", sOrderRN);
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


    private void createQR() {
        JsonDataArray jsonDataArrayy = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "details.ks"), JsonDataArray.class);
        final JsonDetails jsonDetails = gson.fromJson(jsonDataArrayy.data[0], JsonDetails.class);
        StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        if (ksFnc.isJSONValid(response)) {
                            JsonQris jsonQris = gson.fromJson(response, JsonQris.class);
                            byte[] decodedString = Base64.decode(jsonQris.qrcode, Base64.DEFAULT);
                            Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                            ivQrQris.setImageBitmap(decodedByte);
                            tvStatusQris.setText(jsonQris.orderrn + " (pending)");
                            tvTotalQris.setText(ksFnc.MakeIDR(ksFnc.ConvertToInt(sGrandTotal)));
                            sOrderRN = jsonQris.orderrn;
                        }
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
                params.put("state", "createqris");
                params.put("email", jsonDetails.email);
                params.put("password", jsonDetails.password);
                params.put("grandtotal", sGrandTotal);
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