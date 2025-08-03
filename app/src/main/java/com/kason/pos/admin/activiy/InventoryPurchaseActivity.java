package com.kason.pos.admin.activiy;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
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
import com.kason.pos.admin.adapter.AdapterStockInput;
import com.kason.pos.json.JsonAutoSave;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonItems;
import com.kason.pos.json.JsonReadData;
import com.kason.pos.json.JsonStockInResult;
import com.kason.pos.json.JsonStockItem;
import com.kason.pos.json.JsonDetails;
import com.kason.pos.json.JsonStocks;
import com.kason.pos.utility.KSFnc;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class InventoryPurchaseActivity extends AppCompatActivity {

    private static final int PICK_IMAGE = 1;
    private static final int PICK_CAMERA = 2;
    Uri imageUri;
    String sImage64;
    String sImage64Type;
    Calendar c;
    DatePickerDialog dpd;
    ListView lvStockInput;
    ImageView ivBack;
    ImageView ivReceipt;
    EditText etNote;
    EditText etSupplier;
    EditText etBarcode;
    Button btnDate;
    ProgressDialog progressDialog;
    KSFnc ksFnc;
    Gson gson;

    @Override
    protected void onCreate(final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory_purchase);

        ksFnc = new KSFnc();
        gson = new Gson();
        lvStockInput = findViewById(R.id.lvListItemPurchase);
        etNote = findViewById(R.id.etNotes);
        etSupplier = findViewById(R.id.etSupplier);
        btnDate = findViewById(R.id.btnDate);
        etBarcode = findViewById(R.id.etBarcodePurchase);

        ivBack = findViewById(R.id.imageView13);
        ivReceipt = findViewById(R.id.imageView12);
        sImage64Type = "png";
        sImage64 = "";

        ivReceipt.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switch (which){
                            case DialogInterface.BUTTON_POSITIVE:
                                Intent iCamera = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                                if (iCamera.resolveActivity(getPackageManager()) != null) {
                                    startActivityForResult(iCamera, PICK_CAMERA);
                                }
                                break;

                            case DialogInterface.BUTTON_NEUTRAL:
                                sImage64 = "";
                                sImage64Type = "";
                                ivReceipt.setImageResource(R.drawable.ic_receipt);
                                File filee = getFileStreamPath("sImage64Temp.ks");
                                if (filee.exists()) {
                                    File dir = getFilesDir();
                                    File file = new File(dir, "sImage64Temp.ks");
                                    boolean deleted = file.delete();
                                }
                                break;
                        }
                    }
                };

                AlertDialog.Builder builder = new AlertDialog.Builder(v.getContext());
                if (sImage64.isEmpty()) {
                    Intent iCamera = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    if (iCamera.resolveActivity(getPackageManager()) != null) {
                        startActivityForResult(iCamera, PICK_CAMERA);
                    }
                } else {
                    builder.setMessage("Where you want select your image?")
                            .setNeutralButton("Remove", dialogClickListener)
                            .setPositiveButton("Camera", dialogClickListener).show();
                }
            }
        });

        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AutoSaveData();
                finish();
            }
        });

        etBarcode.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if ((event.getAction() == KeyEvent.ACTION_DOWN) && (keyCode == KeyEvent.KEYCODE_ENTER)) {
                    if (!etBarcode.getText().toString().isEmpty()) {
                        try {

                            Gson gson = new Gson();
                            String sIDItem = "";
                            String sIDUnitMeasure = "";
                            JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "items.ks"), JsonDataArray.class);

                            for (int i = 0; i < jsonDataArray.data.length; i++) {
                                JsonItems jsonItems = gson.fromJson(jsonDataArray.data[i], JsonItems.class);
                                String sID = jsonItems.id;
                                if (jsonItems.barcode.equals(etBarcode.getText().toString())) {
                                    sIDItem = sID;
                                    sIDUnitMeasure = jsonItems.unitmeasure;
                                    break;
                                }
                            }
                            if (!sIDItem.equals("")) {
                                File filee = getFileStreamPath("stockinput.ks");
                                if (filee.exists()) {
                                    String[] sReadFile = ksFnc.ReadFile(getApplicationContext(),"stockinput.ks").split("\n");
                                    String sDataSI = "";
                                    String sState = "0";
                                    for (int i = 0; i < sReadFile.length; i++) {
                                        JsonStockItem jsonStockItem = gson.fromJson(sReadFile[i], JsonStockItem.class);
                                        if (jsonStockItem.itemid.equals(sIDItem)) {
                                            jsonStockItem.itemqty = jsonStockItem.itemqty + 1;
                                            sDataSI += gson.toJson(jsonStockItem) + "\n";
                                            sState = "1";
                                        } else {
                                            sDataSI += sReadFile[i] + "\n";
                                        }
                                    }

                                    if (sState.equals("0")) {
                                        JsonStockItem jsonStockItem = new JsonStockItem(sIDItem, 1, 0, sIDUnitMeasure);
                                        sDataSI += gson.toJson(jsonStockItem) + "\n";
                                    }
                                    ksFnc.WriteFile(getApplicationContext(), "stockinput.ks", sDataSI);
                                } else {
                                    JsonStockItem jsonStockItem = new JsonStockItem(sIDItem, 1, 0, sIDUnitMeasure);
                                    ksFnc.WriteFile(getApplicationContext(), "stockinput.ks", gson.toJson(jsonStockItem) + "\n");
                                }
                            }
                        } catch (Exception e) {

                        }
                        etBarcode.setText("");
                        etBarcode.requestFocus();
                        RefreshList();
                    }
                    return  true;
                } else {
                    return false;
                }
            }
        });

        c = Calendar.getInstance();
        final int iDay = c.get(Calendar.DAY_OF_MONTH);
        final int iMonth = c.get(Calendar.MONTH);
        final int iYear = c.get(Calendar.YEAR);

        btnDate = findViewById(R.id.btnDate);

        btnDate.setText(iYear + "-" + (iMonth + 1) + "-" + iDay);

        btnDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                dpd = new DatePickerDialog(InventoryPurchaseActivity.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        btnDate.setText(year + "-" + (month + 1) + "-" + dayOfMonth);
                    }
                }, iYear, iMonth, iDay);
                dpd.show();
                AutoSaveData();
            }
        });

        RefreshList();

        Button btnAddItem = findViewById(R.id.button32);
        btnAddItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AutoSaveData();
                Intent intent = new Intent(getApplicationContext(), InventoryPurchaseAddItemActivity.class);
                startActivity(intent);
            }
        });

        try {
            File filee = getFileStreamPath("sImage64Temp.ks");
            if (filee.exists()) {
                String sData = ksFnc.ReadFile(getApplicationContext(),"sImage64Temp.ks");
                byte[] decodedString = Base64.decode(sData, Base64.DEFAULT);
                Bitmap imgProduct = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                Drawable imgProduct2 = new BitmapDrawable(getResources(), imgProduct);
                ivReceipt.setImageDrawable(imgProduct2);
                sImage64 = sData;
            }
            filee = getFileStreamPath("PurchaseAutoSave.ks");
            if (filee.exists()) {
                Gson gson = new Gson();
                JsonAutoSave jsonAutoSave = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "PurchaseAutoSave.ks"), JsonAutoSave.class);
                btnDate.setText(jsonAutoSave.sdate);
                etSupplier.setText(jsonAutoSave.ssupplier);
                etNote.setText(jsonAutoSave.snotes);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        etNote.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                AutoSaveData();
            }
        });

        etSupplier.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                AutoSaveData();
            }
        });

        ImageView ivSave = findViewById(R.id.imageView14);
        ivSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideKeyboardFrom(InventoryPurchaseActivity.this);
                String sDate = "";
                String sSupplier = "";
                String sReceipt = "";
                String sNotes = "";
                String[] sItems;
                String sState = "0";


                try {
                    SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
                    Date date = format.parse(btnDate.getText().toString());
                    sDate = format.format(date);

                } catch (ParseException e) {
                    e.printStackTrace();
                }


                sSupplier = etSupplier.getText().toString();
                sReceipt = sImage64;
                sNotes = etNote.getText().toString();
                sItems = ksFnc.ReadFile(getApplicationContext(),"stockinput.ks").split("\n");

                ArrayList<String> itemid = new ArrayList<String>();
                ArrayList<Integer> itemqty = new ArrayList<Integer>();
                ArrayList<Integer> itemprice = new ArrayList<Integer>();
                ArrayList<String> itemunitmeasure = new ArrayList<String>();

                for (int i = 0; i < sItems.length; i++) {
                    JsonStockItem jsonStockItem = gson.fromJson(sItems[i], JsonStockItem.class);
                    itemid.add(jsonStockItem.itemid);
                    itemqty.add(jsonStockItem.itemqty);
                    itemprice.add(jsonStockItem.itemprice);
                    itemunitmeasure.add(jsonStockItem.itemunitmeasure);
                }

                String[] msitemid = new String[itemid.size()];
                Integer[] msitemqty = new Integer[itemqty.size()];
                Integer[] msitemprice = new Integer[itemprice.size()];
                String[] msitemunitmeasure = new String[itemunitmeasure.size()];
                msitemid = itemid.toArray(msitemid);
                msitemqty = itemqty.toArray(msitemqty);
                msitemprice = itemprice.toArray(msitemprice);
                msitemunitmeasure = itemunitmeasure.toArray(msitemunitmeasure);


                if (!sDate.isEmpty()) {
                    sState = "1";
                } else {
                    sState = "0";
                }
                if (!sSupplier.isEmpty()) {
                    sState = "1";
                } else {
                    sState = "0";
                }
                if (sItems.length > 0) {
                    sState = "1";
                } else {
                    sState = "0";
                }

                if (sState.equals("1")) {
                    final String finalSDate = sDate;
                    final String finalSSupplier = sSupplier;
                    final String finalSReceipt = sReceipt;
                    final String finalSNotes = sNotes;
                    final String[] finalMsitemid = msitemid;
                    final Integer[] finalMsitemqty = msitemqty;
                    final Integer[] finalMsitemprice = msitemprice;
                    final String[] finalMsitemunitmeasure = msitemunitmeasure;
                    DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            switch (which){
                                case DialogInterface.BUTTON_POSITIVE:
                                    showPDialog();
                                    try {
                                        Gson gson = new Gson();
                                        JsonStocks jsonStocks = new JsonStocks("", "stockin", finalSDate, finalSSupplier, finalSReceipt, finalSNotes, finalMsitemid, finalMsitemqty, finalMsitemprice, finalMsitemunitmeasure);
                                        InputStock(gson.toJson(jsonStocks));
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                    break;

                                case DialogInterface.BUTTON_NEGATIVE:
                                    //No button clicked
                                    break;
                            }
                        }
                    };

                    AlertDialog.Builder builder = new AlertDialog.Builder(InventoryPurchaseActivity.this);
                    builder.setMessage("Do you want save this purchase?").setPositiveButton("Yes", dialogClickListener)
                            .setNegativeButton("No", dialogClickListener).show();
                } else {
                    progressDialog.dismiss();
                    Toast.makeText(getApplicationContext(), "Please fill all field!", Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        RefreshList();
    }

    public static void hideKeyboardFrom(Activity activity) {
        try {
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Activity.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(activity.getCurrentFocus().getWindowToken(), 0);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void InputStock(final String sData){
        JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "details.ks"), JsonDataArray.class);
        final JsonDetails jsonDetails = gson.fromJson(jsonDataArray.data[0], JsonDetails.class);
        StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JsonStockInResult jsonStockInResult = gson.fromJson(response, JsonStockInResult.class);
                            if (jsonStockInResult.state.equals("success")) {
                                ksFnc.DeleteFile(getApplicationContext(), "stockinput.ks");
                                ksFnc.DeleteFile(getApplicationContext(), "purchaseAutoSave.ks");
                                GetDataAll();
                            } else {
                                Toast.makeText(getApplicationContext(), response, Toast.LENGTH_LONG).show();
                                progressDialog.dismiss();
                            }
                        } catch (Exception e) {
                            Toast.makeText(getApplicationContext(), "Internet Error!", Toast.LENGTH_LONG).show();
                            e.printStackTrace();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(getApplicationContext(), error.getMessage(), Toast.LENGTH_SHORT).show();
                progressDialog.dismiss();
            }
        }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String,String> params = new HashMap<>();
                params.put("state", "inputstocks");
                params.put("email", jsonDetails.email);
                params.put("password", jsonDetails.password);
                params.put("data", sData);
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
        Volley.newRequestQueue(this).add(request);
    }

    public void GetDataAll() {
        JsonDataArray jsonDataArrayy = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "details.ks"), JsonDataArray.class);
        final JsonDetails jsonDetails = gson.fromJson(jsonDataArrayy.data[0], JsonDetails.class);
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

    public void AutoSaveData() {
        Button btnDate = findViewById(R.id.btnDate);
        EditText etSupplier = findViewById(R.id.etSupplier);
        EditText etNotes = findViewById(R.id.etNotes);

        try {
            Gson gson = new Gson();
            JsonAutoSave jsonAutoSave = new JsonAutoSave(btnDate.getText().toString(), etSupplier.getText().toString(), etNotes.getText().toString());
            ksFnc.WriteFile(getApplicationContext(),"PurchaseAutoSave.ks", gson.toJson(jsonAutoSave));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void showPDialog() {
        this.progressDialog = new ProgressDialog(InventoryPurchaseActivity.this);
        progressDialog.setCancelable(false);
        progressDialog.setTitle("Please Wait");
        progressDialog.setMessage("Sending stock to server!");
        progressDialog.show();
    }

    public void RefreshList() {
        ArrayList<String> sID = new ArrayList<String>();
        ArrayList<String> sName = new ArrayList<String>();
        ArrayList<String> sPrice = new ArrayList<String>();
        ArrayList<String> sQty = new ArrayList<String>();
        int iGrandtotal = 0;
        int iTotalQty = 0;

        try {

            Gson gson = new Gson();
            String sFileDat3ks = ksFnc.ReadFile(getApplicationContext(),"stockinput.ks");
            String[] sLine = sFileDat3ks.split("\n");
            for (String s : sLine) {
                JsonStockItem jsonStockItem = gson.fromJson(s, JsonStockItem.class);
                sName.add(ksFnc.GetNameID(getApplicationContext(), jsonStockItem.itemid));
                sID.add(jsonStockItem.itemid);
                sPrice.add(ksFnc.MakeIDR(jsonStockItem.itemprice * jsonStockItem.itemqty));
                sQty.add(jsonStockItem.itemqty + jsonStockItem.itemunitmeasure + " x " + ksFnc.MakeIDR(jsonStockItem.itemprice));
                iGrandtotal += jsonStockItem.itemqty * jsonStockItem.itemprice;
                iTotalQty += jsonStockItem.itemqty;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        String[] msID = new String[sID.size()];
        String[] msName = new String[sName.size()];
        String[] msPrice = new String[sPrice.size()];
        String[] msQty = new String[sQty.size()];
        msID = sID.toArray(msID);
        msName = sName.toArray(msName);
        msPrice = sPrice.toArray(msPrice);
        msQty = sQty.toArray(msQty);

        AdapterStockInput adapterStockInput = new AdapterStockInput(getApplicationContext(), msName, msPrice, msQty);
        lvStockInput.setAdapter(adapterStockInput);

        TextView tvGrandTotalInv = findViewById(R.id.tvGrandTotalInv);
        TextView tvTotalQty = findViewById(R.id.tvTotalQty);
        tvGrandTotalInv.setText("Grand Total : " + ksFnc.MakeIDR(iGrandtotal));
        tvTotalQty.setText("Total Qty : " + iTotalQty);

        final String[] finalMsID = msID;
        lvStockInput.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(getApplicationContext(), InventoryPurchaseEditActivity.class);
                intent.putExtra("com.kason.pos:sSelectedItem", finalMsID[position]);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK) {
            imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream);
                byte[] byteArray = byteArrayOutputStream .toByteArray();
                sImage64 = Base64.encodeToString(byteArray, Base64.DEFAULT);
                ivReceipt.setImageBitmap(bitmap);
                ksFnc.WriteFile(getApplicationContext(), "sImage64Temp.ks", sImage64);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (requestCode == PICK_CAMERA && resultCode == RESULT_OK) {
            try {
                Bitmap bitmap = (Bitmap) data.getExtras().get("data");
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream);
                byte[] byteArray = byteArrayOutputStream .toByteArray();
                sImage64 = Base64.encodeToString(byteArray, Base64.DEFAULT);
                ivReceipt.setImageBitmap(bitmap);
                ksFnc.WriteFile(getApplicationContext(),"sImage64Temp.ks", sImage64);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}