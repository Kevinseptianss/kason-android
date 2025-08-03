package com.kason.pos.cashier.phone.activity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Switch;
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
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonItems;
import com.kason.pos.json.JsonReadData;
import com.kason.pos.json.JsonSetting;
import com.kason.pos.json.JsonDetails;
import com.kason.pos.utility.KSFnc;
import com.kason.pos.utility.KSPrint;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class ItemEditActivity extends AppCompatActivity {

    private static final int PICK_IMAGE = 2;
    private static final int PICK_CAMERA = 1;
    Uri imageUri;
    ImageView ivProduct;
    Switch swShowed;
    TextView tvID;
    EditText etName;
    EditText etCategory;
    EditText etUnitMeasure;
    EditText etPrice;
    EditText etSKU;
    public static EditText etBarcode;
    Button btnEditItem;
    Button btnDeleteItem;
    ImageView btnRandom;
    ImageView btnBarcode;
    ProgressDialog progressDialog;
    String sImage64;
    String sImage64Type;
    String sOrigin;
    String sData;

    KSFnc ksFnc;
    Gson gson;

    BluetoothAdapter bluetoothAdapter;
    BluetoothSocket bluetoothSocket;
    BluetoothDevice bluetoothDevice;

    OutputStream outputStream;
    InputStream inputStream;
    Thread thread;
    Spinner SpinPrintCopies;
    Spinner spinner;
    Spinner spinner2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_edit);
        try {
            ksFnc = new KSFnc();
            gson = new Gson();
        } catch (Exception e) {
            e.printStackTrace();
        }


        Bundle bundle = getIntent().getExtras();
        sData = bundle.getString("com.kason.pos:sData");
        sOrigin = bundle.getString("com.kason.pos:sOrigin");

        Toolbar toolbar = findViewById(R.id.tbItemEdit);
        setSupportActionBar(toolbar);
        View view = toolbar.getChildAt(1);
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        ivProduct = findViewById(R.id.ivProduct);
        swShowed = findViewById(R.id.swShowed);
        etName = findViewById(R.id.etItemName);
        etCategory = findViewById(R.id.etItemCategory);
        etUnitMeasure = findViewById(R.id.etItemUnitMeasure);
        etPrice = findViewById(R.id.etItemPrice);
        etSKU = findViewById(R.id.etItemSKU);
        etBarcode = findViewById(R.id.etItemBarcode);
        btnEditItem = findViewById(R.id.btnEditItem);
        btnDeleteItem = findViewById(R.id.btnDeleteItem);
        btnBarcode = findViewById(R.id.btnBarcode);
        btnRandom = findViewById(R.id.btnRandom);
        tvID = findViewById(R.id.tvID);

        SpinPrintCopies = findViewById(R.id.SpinPrintCopies);
        ArrayAdapter<CharSequence> SpintPrintCopiesAdapter = ArrayAdapter.createFromResource(getApplicationContext(), R.array.ResPrintCopies, android.R.layout.simple_spinner_item);
        SpintPrintCopiesAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        SpinPrintCopies.setAdapter(SpintPrintCopiesAdapter);
        spinner = findViewById(R.id.spCategory);
        spinner2 = findViewById(R.id.spUnitMeasure);


        sImage64 = "";
        sImage64Type = "png";



        btnBarcode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), BarcodeScanner.class);
                intent.putExtra("com.kason.pos:sState", "ItemEditActivity");
                startActivity(intent);
            }
        });

        btnRandom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                etBarcode.setText(ksFnc.getRnd(getApplicationContext()));
            }
        });

        ivProduct.setOnClickListener(new View.OnClickListener() {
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

                            case DialogInterface.BUTTON_NEGATIVE:
                                Intent galery = new Intent();
                                galery.setType("image/*");
                                galery.setAction(Intent.ACTION_GET_CONTENT);
                                startActivityForResult(Intent.createChooser(galery, "Select Picture"), PICK_IMAGE);
                                break;

                            case DialogInterface.BUTTON_NEUTRAL:
                                sImage64 = "";
                                sImage64Type = "";
                                ivProduct.setImageResource(R.drawable.ic_addphotos);
                                break;
                        }
                    }
                };

                AlertDialog.Builder builder = new AlertDialog.Builder(v.getContext());
                if (sImage64.isEmpty()) {
                    builder.setMessage("Where you want select your image?")
                            .setPositiveButton("Camera", dialogClickListener)
                            .setNegativeButton("Gallery", dialogClickListener).show();
                } else {
                    builder.setMessage("Where you want select your image?")
                            .setNeutralButton("Remove", dialogClickListener)
                            .setPositiveButton("Camera", dialogClickListener)
                            .setNegativeButton("Gallery", dialogClickListener).show();
                }
            }
        });

        JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "items.ks"), JsonDataArray.class);
        for (int i = 0; i < jsonDataArray.data.length; i++) {
            try {
                JsonItems jsonItems = gson.fromJson(jsonDataArray.data[i], JsonItems.class);
                if (jsonItems.id.equals(sData)) {
                    if (jsonItems.showed.equals("yes")) {
                        swShowed.setChecked(true);
                    } else {
                        swShowed.setChecked(false);
                    }
                    tvID.setText(jsonItems.id);
                    etName.setText(jsonItems.name);

                    ArrayList<String> sCategoryList = new ArrayList<String>();
                    ArrayList<String> sUnitMeasureList = new ArrayList<String>();
                    JsonDataArray jsonDataArray2 = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "items.ks"), JsonDataArray.class);
                    for (int ii = 0; ii < jsonDataArray2.data.length; ii++) {
                        JsonItems jsonItems2 = gson.fromJson(jsonDataArray.data[i], JsonItems.class);
                        if (!sCategoryList.contains(jsonItems2.category)) {
                            sCategoryList.add(jsonItems2.category);
                        }
                        if (!sUnitMeasureList.contains(jsonItems2.unitmeasure)) {
                            sUnitMeasureList.add(jsonItems2.unitmeasure);
                        }
                    }
                    Collections.sort(sCategoryList);
                    Collections.sort(sUnitMeasureList);
                    sCategoryList.add(0, "Add new category");
                    sUnitMeasureList.add(0, "Add new unit measure");
                    String[] msCategoryList = new String[sCategoryList.size()];
                    String[] msUnitMeasure = new String[sUnitMeasureList.size()];
                    msCategoryList = sCategoryList.toArray(msCategoryList);
                    msUnitMeasure = sUnitMeasureList.toArray(msUnitMeasure);
                    ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, sCategoryList);
                    ArrayAdapter<String> spinnerArrayAdapter2 = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, sUnitMeasureList);
                    spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerArrayAdapter2.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinner.setAdapter(spinnerArrayAdapter);
                    spinner2.setAdapter(spinnerArrayAdapter2);
                    spinner.setSelection(sCategoryList.indexOf(jsonItems.category));
                    spinner2.setSelection(sUnitMeasureList.indexOf(jsonItems.unitmeasure));
                    etCategory.setText(sCategoryList.get(sCategoryList.indexOf(jsonItems.category)));
                    etUnitMeasure.setText(sUnitMeasureList.get(sUnitMeasureList.indexOf(jsonItems.unitmeasure)));

                    final String[] finalMsCategoryList = msCategoryList;
                    spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            if (finalMsCategoryList[position].equals("Add new category")) {
                                etCategory.setVisibility(View.VISIBLE);
                                etCategory.setText("");
                            } else {
                                etCategory.setVisibility(View.GONE);
                                etCategory.setText(finalMsCategoryList[position]);
                            }
                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> parent) {

                        }
                    });

                    final String[] finalMsUnitMeasure = msUnitMeasure;
                    spinner2.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                            if (finalMsUnitMeasure[position].equals("Add new unit measure")) {
                                etUnitMeasure.setVisibility(View.VISIBLE);
                                etUnitMeasure.setText("");
                            } else {
                                etUnitMeasure.setVisibility(View.GONE);
                                etUnitMeasure.setText(finalMsUnitMeasure[position]);
                            }
                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> parent) {

                        }
                    });

                    etPrice.setText(String.valueOf(jsonItems.price));
                    if (!jsonItems.sku.isEmpty()) {
                        etSKU.setText(jsonItems.sku);
                    }
                    if (!jsonItems.barcode.isEmpty()) {
                        etBarcode.setText(jsonItems.barcode);
                    }
                    if (!jsonItems.image.isEmpty()) {
                        byte[] decodedString = Base64.decode(jsonItems.image, Base64.DEFAULT);
                        Bitmap imgProduct = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                        Drawable imgProduct2 = new BitmapDrawable(getResources(), imgProduct);
                        ivProduct.setImageDrawable(imgProduct2);
                        sImage64 = jsonItems.image;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        btnEditItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String sState = "0";
                if (etName.getText().toString().isEmpty()) {
                    sState = "1";
                }

                if (etCategory.getText().toString().isEmpty()) {
                    sState = "1";
                }

                if (etUnitMeasure.getText().toString().isEmpty()) {
                    sState = "1";
                }

                if (sState.equals("0")) {
                    showPDialog("Updating your item!");
                    String sShowed = "";

                    if (swShowed.isChecked()) {
                        sShowed = "yes";
                    } else {
                        sShowed = "no";
                    }

                    String sCategory = "";
                    TextView tvSpinner = (TextView)spinner.getSelectedView();
                    if (tvSpinner.getText().toString().equals("Add new category")) {
                        sCategory = etCategory.getText().toString();
                    } else {
                        sCategory = tvSpinner.getText().toString();
                    }


                    JsonItems jsonItems = new JsonItems(
                            sData,
                            etBarcode.getText().toString(),
                            sCategory,
                            sImage64,
                            "png",
                            etName.getText().toString(),
                            ksFnc.ConvertToInt(etPrice.getText().toString()),
                            sShowed,
                            etSKU.getText().toString(),
                            etUnitMeasure.getText().toString(),
                            ""
                    );
                    EditItem(gson.toJson(jsonItems));
                } else {
                    Toast.makeText(getApplicationContext(), "Please fill all marked form! *", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnDeleteItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switch (which){
                            case DialogInterface.BUTTON_POSITIVE:
                                showPDialog("Deleting your item!");
                                JsonItems jsonItems = new JsonItems(
                                        sData,
                                        "",
                                        "",
                                        "",
                                        "",
                                        "",
                                        0,
                                        "",
                                        "",
                                        "",
                                        ""
                                );
                                DeleteItem(gson.toJson(jsonItems));
                                break;

                            case DialogInterface.BUTTON_NEGATIVE:
                                break;
                        }
                    }
                };

                AlertDialog.Builder builder = new AlertDialog.Builder(v.getContext());
                builder.setMessage("Are you sure want delete this item?").setPositiveButton("Yes", dialogClickListener)
                        .setNegativeButton("No", dialogClickListener).show();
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
                ivProduct.setImageBitmap(bitmap);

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
                ivProduct.setImageBitmap(bitmap);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void EditItem(final String sDataWeb) {
        final JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "details.ks"), JsonDataArray.class);
        final JsonDetails jsonDetails = gson.fromJson(jsonDataArray.data[0], JsonDetails.class);
        StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            if (response.equals("success")) {
                                GetItemList();
                            } else {
                                progressDialog.dismiss();
                                Toast.makeText(getApplicationContext(), "No Internet Connection!", Toast.LENGTH_LONG).show();
                            }
                        } catch (Exception e) {
                            progressDialog.dismiss();
                            e.printStackTrace();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progressDialog.dismiss();
                Toast.makeText(getApplicationContext(), error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String,String> params = new HashMap<>();
                params.put("state", "edititems");
                params.put("email", jsonDetails.email);
                params.put("password", jsonDetails.password);
                params.put("data", sDataWeb);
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

    public void DeleteItem(final String sDataWeb) {
        final JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "details.ks"), JsonDataArray.class);
        final JsonDetails jsonDetails = gson.fromJson(jsonDataArray.data[0], JsonDetails.class);
        StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            if (response.equals("success")) {
                                GetItemList();
                            } else {
                                progressDialog.dismiss();
                                Toast.makeText(getApplicationContext(), "No Internet Connection!", Toast.LENGTH_LONG).show();
                            }
                        } catch (Exception e) {
                            progressDialog.dismiss();
                            e.printStackTrace();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                progressDialog.dismiss();
                Toast.makeText(getApplicationContext(), error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String,String> params = new HashMap<>();
                params.put("state", "deleteitems");
                params.put("email", jsonDetails.email);
                params.put("password", jsonDetails.password);
                params.put("data", sDataWeb);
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

    public void GetItemList() {
        JsonDataArray jsonDataArrayy = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "details.ks"), JsonDataArray.class);
        final JsonDetails jsonDetails = gson.fromJson(jsonDataArrayy.data[0], JsonDetails.class);
        StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        JsonReadData jsonReadData = gson.fromJson(response, JsonReadData.class);
                        JsonDataArray jsonDataArray = new JsonDataArray(jsonReadData.items);
                        ksFnc.WriteFile(getApplicationContext(),"items.ks", gson.toJson(jsonDataArray));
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
                params.put("state", "getdataitems");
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

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater menuInflater = getMenuInflater();
        menuInflater.inflate(R.menu.menu_itemedit, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.btnPrintLabel) {
            JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "items.ks"), JsonDataArray.class);
            for (int i = 0; i < jsonDataArray.data.length; i++) {
                try {
                    final JsonItems jsonItems = gson.fromJson(jsonDataArray.data[i], JsonItems.class);
                    String sID = jsonItems.id;
                    if (sID.equals(sData)) {
                        if (jsonItems.barcode.isEmpty()) {
                            Toast.makeText(getApplicationContext(), "Please input barcode first!", Toast.LENGTH_LONG).show();
                        } else {
                            final int iPrintCopies = Integer.valueOf(SpinPrintCopies.getSelectedItem().toString());

                            JsonSetting jsonSetting = gson.fromJson(ksFnc.ReadFile(getApplicationContext(),"setup.ks"), JsonSetting.class);
                            BluetoothAdapter btAdapter = BluetoothAdapter.getDefaultAdapter();
                            BluetoothDevice mBtDevice = null;
                            Set<BluetoothDevice> pairedDevice = btAdapter.getBondedDevices();
                            if (pairedDevice.size() > 0) {
                                for (BluetoothDevice pairedDev:pairedDevice) {
                                    if (pairedDev.getName().equals(jsonSetting.setPrinter)) {
                                        mBtDevice=pairedDev;
                                        break;
                                    }
                                }
                            }
                            final KSPrint mPrinter = new KSPrint(mBtDevice);
                            mPrinter.connectPrinter(new KSPrint.PrinterConnectListener() {
                                @Override public void onConnected() {
                                    for (int ii = 0; ii < iPrintCopies; ii++) {
                                        mPrinter.printImage(ksFnc.createQR(jsonItems.barcode, jsonItems.name, ksFnc.MakeIDR(jsonItems.price)));
                                    }
                                    mPrinter.finish();
                                }
                                @Override
                                public void onFailed() {
                                    Toast.makeText(getApplicationContext(), "Bluetooth Connection Failed", Toast.LENGTH_LONG).show();
                                }
                            });



                            Toast.makeText(getApplicationContext(), "Finish Printing Label", Toast.LENGTH_LONG).show();
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void showPDialog(String sMessage) {
        this.progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);
        progressDialog.setTitle("Please Wait");
        progressDialog.setMessage(sMessage);
        progressDialog.show();
    }
}
