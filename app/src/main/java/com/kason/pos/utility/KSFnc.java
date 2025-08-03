package com.kason.pos.utility;

import static android.content.Context.LAYOUT_INFLATER_SERVICE;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Parcelable;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.kason.pos.MainActivity;
import com.kason.pos.R;
import com.kason.pos.admin.activiy.InventoryPurchaseAddItemActivity;
import com.kason.pos.admin.activiy.InventoryPurchaseAddItemListActivity;
import com.kason.pos.admin.activiy.InventoryTrackingActivity;
import com.kason.pos.admin.adapter.AdapterTracking;
import com.kason.pos.admin.details.ExpenseViewActivity;
import com.kason.pos.cashier.phone.activity.BasketActivity;
import com.kason.pos.cashier.phone.activity.EditItemActivity;
import com.kason.pos.cashier.phone.activity.HistoryDetailsActivity;
import com.kason.pos.cashier.phone.activity.ItemEditActivity;
import com.kason.pos.cashier.phone.activity.KASONPayActivity;
import com.kason.pos.cashier.phone.activity.PINActivity;
import com.kason.pos.cashier.phone.activity.PaymentOptionActivity;
import com.kason.pos.cashier.phone.activity.PaymentSuccessActivity;
import com.kason.pos.cashier.phone.activity.SavelistAddItems;
import com.kason.pos.cashier.phone.activity.SavelistDetails;
import com.kason.pos.cashier.phone.adapter.AdapterBasketItem;
import com.kason.pos.cashier.phone.adapter.AdapterExpensesList;
import com.kason.pos.cashier.phone.adapter.AdapterHistory;
import com.kason.pos.cashier.phone.adapter.AdapterItemMenu;
import com.kason.pos.cashier.phone.adapter.AdapterNetProfit;
import com.kason.pos.cashier.phone.adapter.AdapterSalesList;
import com.kason.pos.cashier.phone.adapter.AdapterSavelistName;
import com.kason.pos.cashier.phone.fragment.FragmentCashierListItem;
import com.kason.pos.json.JsonCustomer;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonDetails;
import com.kason.pos.json.JsonExpenses;
import com.kason.pos.json.JsonItems;
import com.kason.pos.json.JsonPayMethod;
import com.kason.pos.json.JsonReadData;
import com.kason.pos.json.JsonReadGrandTotal;
import com.kason.pos.json.JsonSaveList;
import com.kason.pos.json.JsonSetting;
import com.kason.pos.json.JsonShopInfo;
import com.kason.pos.json.JsonStockInResult;
import com.kason.pos.json.JsonStockItem;
import com.kason.pos.json.JsonStocks;
import com.kason.pos.json.JsonTransaction;
import com.kason.pos.json.JsonTrscResult;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Text;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class KSFnc {
    public void WriteFile(Context c, String sFileName,String sData) {
        File filee = c.getFileStreamPath(sFileName);
        if (filee.exists()) {
            File dir = c.getFilesDir();
            File file = new File(dir, sFileName);
            boolean deleted = file.delete();
        }

        FileOutputStream fos = null;
        try {
            fos = c.openFileOutput(sFileName, Context.MODE_PRIVATE);
            fos.write(sData.getBytes());
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (fos != null) {
                try {
                    fos.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public String ReadFile(Context c, String sFileName) {
        FileInputStream fis = null;
        String sData = "";
        try {
            fis = c.openFileInput(sFileName);
            InputStreamReader isr = new InputStreamReader(fis);
            BufferedReader br = new BufferedReader(isr);
            StringBuilder sb = new StringBuilder();
            String text;

            while ((text = br.readLine()) != null) {
                sb.append(text).append("\n");
            }

            sData = sb.toString();
        } catch (FileNotFoundException e) {

        } catch (IOException e) {

        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return sData;
    }

    public String Base64Encode(String str) {
        byte[] data = new byte[0];
        try {
            data = str.getBytes("UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        String base64 = Base64.encodeToString(data, Base64.DEFAULT);
        return base64;
    }

    public String Base64Decode(String str) {
        byte[] data = Base64.decode(str, Base64.DEFAULT);
        String text = null;
        try {
            text = new String(data, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        return text;
    }

    public String GetStringAfterChar(Context c, String sString, String sChar) {
        return sString.substring(sString.indexOf(sChar) + 1);
    }
    public String GetStringBeforeChar(Context c, String sString, String sChar) {
        return sString.substring(0, sString.indexOf(sChar));
    }
    public void DeleteFile(Context c, String sFileName) {
        File filee = c.getFileStreamPath(sFileName);
        if (filee.exists()) {
            File dir = c.getFilesDir();
            File file = new File(dir, sFileName);
            boolean deleted = file.delete();
        }
    }
    public boolean CheckFile(Context c, String sFileName) {
        File filee = c.getFileStreamPath(sFileName);
        return filee.exists();
    }

    public int ConvertToInt(String sInt) {
        try {
            if (!sInt.isEmpty()) {
                String StringInteger = "";
                for (int i = 0; i < sInt.length(); i++) {
                    if (isInteger(String.valueOf(sInt.charAt(i)))) {
                        StringInteger += String.valueOf(sInt.charAt(i));
                    }
                }
                if (StringInteger.equals("")) {
                    return 0;
                } else {
                    if (sInt.contains("-")) {
                        return -Integer.parseInt(StringInteger);
                    } else {
                        return Integer.parseInt(StringInteger);
                    }
                }
            } else {
                return  0;
            }
        } catch (Exception e) {
            return 0;
        }
    }

    public String CalculateDate(String sPeriod, String sDateNow, int iAmount) throws ParseException {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM yyyy");
        if (sPeriod.equals("Daily")) {
            dateFormat = new SimpleDateFormat("dd MMMM yyyy");
        }
        if (sPeriod.equals("Monthly")) {
            dateFormat = new SimpleDateFormat("MMMM yyyy");
        }
        if (sPeriod.equals("Yearly")) {
            dateFormat = new SimpleDateFormat("yyyy");
        }
        Date d = dateFormat.parse(sDateNow);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(d);
        if (sPeriod.equals("Daily")) {
            calendar.add(Calendar.DATE, iAmount);
        }
        if (sPeriod.equals("Monthly")) {
            calendar.add(Calendar.MONTH, iAmount);
        }
        if (sPeriod.equals("Yearly")) {
            calendar.add(Calendar.YEAR, iAmount);
        }
        Date dd = calendar.getTime();
        return dateFormat.format(dd);
    }

    public void InputGT(Context c, String itemid) {
        try {
            Gson gson = new Gson();
            if (CheckFile(c,"grandtotal.ks")) {
                String[] sReadFile = ReadFile(c,"grandtotal.ks").split("\n");
                String sDataGT = "";
                int iState = 0;
                for (int i = 0; i < sReadFile.length; i++) {
                        JsonReadGrandTotal jsonReadGrandTotal = gson.fromJson(sReadFile[i], JsonReadGrandTotal.class);
                        if (jsonReadGrandTotal.itemid.equals(itemid)) {
                            int iNewQty = jsonReadGrandTotal.qty + 1;
                            JsonReadGrandTotal jsonReadGrandTotal1 = new JsonReadGrandTotal(
                                    jsonReadGrandTotal.itemid,
                                    jsonReadGrandTotal.itemname,
                                    iNewQty,
                                    jsonReadGrandTotal.itemnote,
                                    jsonReadGrandTotal.itemprice,
                                    jsonReadGrandTotal.itemdiscount,
                                    jsonReadGrandTotal.itemunit,
                                    jsonReadGrandTotal.itemsku,
                                    jsonReadGrandTotal.itemcategory
                            );
                            sDataGT += gson.toJson(jsonReadGrandTotal1) + "\n";
                            iState = 1;
                        } else  {
                            sDataGT += sReadFile[i] + "\n";
                        }
                }

                if (iState == 0) {
                    try {
                        JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "items.ks"), JsonDataArray.class);
                        for (int ii = 0; ii < jsonDataArray.data.length; ii++) {
                            JsonItems jsonItems = gson.fromJson(jsonDataArray.data[ii], JsonItems.class);
                            if (jsonItems.id.equals(itemid)) {
                                JsonReadGrandTotal jsonReadGrandTotal1 = new JsonReadGrandTotal(
                                        jsonItems.id,
                                        jsonItems.name,
                                        1,
                                        "",
                                        jsonItems.price,
                                        0,
                                        jsonItems.unitmeasure,
                                        jsonItems.sku,
                                        jsonItems.category);
                                sDataGT += gson.toJson(jsonReadGrandTotal1) + "\n";
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                WriteFile(c,"grandtotal.ks", sDataGT);
            } else {
                try {
                    String sDataGT = "";
                    JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "items.ks"), JsonDataArray.class);
                    for (int ii = 0; ii < jsonDataArray.data.length; ii++) {
                        JsonItems jsonItems = gson.fromJson(jsonDataArray.data[ii], JsonItems.class);
                        if (jsonItems.id.equals(itemid)) {
                            JsonReadGrandTotal jsonReadGrandTotal1 = new JsonReadGrandTotal(
                                    jsonItems.id,
                                    jsonItems.name,
                                    1,
                                    "",
                                    jsonItems.price,
                                    0,
                                    jsonItems.unitmeasure,
                                    jsonItems.sku,
                                    jsonItems.category);
                            sDataGT = gson.toJson(jsonReadGrandTotal1) + "\n";
                        }
                    }
                    WriteFile(c,"grandtotal.ks", sDataGT);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            FragmentCashierListItem.getInstance().GetButtonPay();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void InputSL(Context c, String itemid, String savelistname) {
        try {
            Gson gson = new Gson();
            if (CheckFile(c,"savelist.ks")) {
                String[] sReadFile = ReadFile(c,"savelist.ks").split("\n");
                String sDataSL = "";

                for (int i = 0; i < sReadFile.length; i++) {
                    JsonSaveList jsonSaveList = gson.fromJson(sReadFile[i], JsonSaveList.class);
                    if (jsonSaveList.savelistname.equals(savelistname)) {
                        int iState = 0;
                        for (int ii = 0; ii < jsonSaveList.itemid.length; ii++) {
                            if (jsonSaveList.itemid[ii].equals(itemid)) {
                                int iNewQty = jsonSaveList.qty[ii] + 1;
                                jsonSaveList.qty[ii] = iNewQty;
                                sDataSL += gson.toJson(jsonSaveList) + "\n";
                                iState = 1;
                            }
                        }
                        if (iState == 0) {
                            ArrayList<String> sitemid = new ArrayList<>();
                            ArrayList<String> sitemname = new ArrayList<>();
                            ArrayList<Integer> sqty = new ArrayList<>();
                            ArrayList<String> sitemnote = new ArrayList<>();
                            ArrayList<Integer> sitemprice = new ArrayList<>();
                            ArrayList<Integer> sitemdiscount = new ArrayList<>();
                            ArrayList<String> sitemunit = new ArrayList<>();
                            ArrayList<String> sitemsku = new ArrayList<>();
                            ArrayList<String> sitemcategory = new ArrayList<>();

                            for (int ii = 0; ii < jsonSaveList.itemid.length; ii++) {
                                sitemid.add(jsonSaveList.itemid[ii]);
                                sitemname.add(jsonSaveList.itemname[ii]);
                                sqty.add(jsonSaveList.qty[ii]);
                                sitemnote.add(jsonSaveList.itemnote[ii]);
                                sitemprice.add(jsonSaveList.itemprice[ii]);
                                sitemdiscount.add(jsonSaveList.itemdiscount[ii]);
                                sitemunit.add(jsonSaveList.itemunit[ii]);
                                sitemsku.add(jsonSaveList.itemsku[ii]);
                                sitemcategory.add(jsonSaveList.itemcategory[ii]);
                            }

                            JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "items.ks"), JsonDataArray.class);
                            for (int ii = 0; ii < jsonDataArray.data.length; ii++) {
                                JsonItems jsonItems = gson.fromJson(jsonDataArray.data[ii], JsonItems.class);
                                if (jsonItems.id.equals(itemid)) {
                                    sitemid.add(jsonItems.id);
                                    sitemname.add(jsonItems.name);
                                    sqty.add(1);
                                    sitemnote.add("");
                                    sitemprice.add(jsonItems.price);
                                    sitemdiscount.add(0);
                                    sitemunit.add(jsonItems.unitmeasure);
                                    sitemsku.add(jsonItems.sku);
                                    sitemcategory.add(jsonItems.category);
                                }
                            }

                            String[] msitemid = new String[sitemid.size()];
                            String[] msitemname = new String[sitemname.size()];
                            Integer[] msqty = new Integer[sqty.size()];
                            String[] msitemnote = new String[sitemnote.size()];
                            Integer[] msitemprice = new Integer[sitemprice.size()];
                            Integer[] msitemdiscount = new Integer[sitemdiscount.size()];
                            String[] msitemunit = new String[sitemunit.size()];
                            String[] msitemsku = new String[sitemsku.size()];
                            String[] msitemcategory = new String[sitemcategory.size()];
                            msitemid = sitemid.toArray(msitemid);
                            msitemname = sitemname.toArray(msitemname);
                            msqty = sqty.toArray(msqty);
                            msitemnote = sitemnote.toArray(msitemnote);
                            msitemprice = sitemprice.toArray(msitemprice);
                            msitemdiscount = sitemdiscount.toArray(msitemdiscount);
                            msitemunit = sitemunit.toArray(msitemunit);
                            msitemsku = sitemsku.toArray(msitemsku);
                            msitemcategory = sitemcategory.toArray(msitemcategory);

                            JsonSaveList jsonSaveList1 = new JsonSaveList(jsonSaveList.savelistname, msitemid, msitemname, msqty, msitemnote, msitemprice, msitemdiscount, msitemunit, msitemsku, msitemcategory);

                            sDataSL += gson.toJson(jsonSaveList1) + "\n";
                        }
                    } else {
                        sDataSL += sReadFile[i] + "\n";
                    }
                }

                WriteFile(c, "savelist.ks", sDataSL);

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void SetAdapterSavelist(
            Context c,
            Activity a,
            ListView lvSavelist,
            ListView lvSavelistDetails,
            TextView tvSavelistName,
            TextView tvSelectTransaction,
            ImageView ivAddItems,
            ImageView ivDeleteSavelist,
            ImageButton btnPrintSavelist,
            Button btnPayBasket,
            boolean isTablet) {
        try {
            Gson gson = new Gson();
            if (CheckFile(c, "savelist.ks")) {
                ArrayList<String> sDataGson = new ArrayList<String>();
                ArrayList<String> sName = new ArrayList<String>();
                ArrayList<String> sTotal = new ArrayList<String>();

                String[] sSL = ReadFile(c, "savelist.ks").split("\n");
                for (int i = 0; i < sSL.length; i++) {
                    String sDataGsonEnc = sSL[i];
                    JsonSaveList jsonSaveList = gson.fromJson(sSL[i], JsonSaveList.class);
                    sDataGson.add(sDataGsonEnc);
                    sName.add(jsonSaveList.savelistname);
                    int iTotal = 0;
                    for (int ii = 0; ii < jsonSaveList.itemid.length; ii++) {
                        if (jsonSaveList.itemdiscount[ii] > 100) {
                            iTotal += (jsonSaveList.itemprice[ii] * jsonSaveList.qty[ii]) - jsonSaveList.itemdiscount[ii];
                        } else {
                            int iDiscount = 0;
                            double d = (double) (jsonSaveList.itemprice[ii] * jsonSaveList.qty[ii]) * (jsonSaveList.itemdiscount[ii] / 100.00);
                            iDiscount = (int) d;
                            iTotal += (jsonSaveList.itemprice[ii] * jsonSaveList.qty[ii]) - iDiscount;
                        }
                    }
                    sTotal.add(MakeIDR(iTotal));
                }

                String[] msName = new String[sName.size()];
                String[] msTotal = new String[sTotal.size()];

                msName = sName.toArray(msName);
                msTotal = sTotal.toArray(msTotal);

                AdapterSavelistName adapterSavelistName = new AdapterSavelistName(c, msName, msTotal);
                lvSavelist.setAdapter(adapterSavelistName);
                final String[] finalMsName = msName;
                lvSavelist.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                    @Override
                    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                        if (isTablet) {
                            tvSelectTransaction.setVisibility(View.INVISIBLE);
                            SetAdapterSavelistDetails(c,a,lvSavelist,lvSavelistDetails,tvSavelistName,tvSelectTransaction,ivAddItems,ivDeleteSavelist,btnPrintSavelist,btnPayBasket,finalMsName[position],isTablet);
                        } else {
                            Intent intent = new Intent(c, SavelistDetails.class);
                            intent.putExtra("com.kason.pos:sData", finalMsName[position]);
                            a.startActivity(intent);
                        }

                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void SetAdapterSavelistDetails(
            Context c,
            Activity a,
            ListView lvSavelist,
            ListView lvSavelistDetails,
            TextView tvSavelistName,
            TextView tvSelectTransaction,
            ImageView ivAddItems,
            ImageView ivDeleteSavelist,
            ImageButton btnPrintSavelist,
            Button btnPayBasket,
            String sDataName,
            boolean isTablet
    ) {
        Gson gson = new Gson();
        ArrayList<String> sName = new ArrayList<String>();
        ArrayList<String> sQty = new ArrayList<String>();
        ArrayList<String> sPrice = new ArrayList<String>();
        ArrayList<String> sNotes = new ArrayList<String>();
        ArrayList<String> sDiscount = new ArrayList<String>();
        final ArrayList<String> sItemName = new ArrayList<String>();

        int iGrandTotal = 0;
        int iService = 0;
        int iTax = 0;

        int iServiceValue = 0;
        int iTaxValue = 0;

        JsonSaveList jsonSaveList = null;
        String[] sSL = ReadFile(c, "savelist.ks").split("\n");
        for (int i = 0; i < sSL.length; i++) {
            JsonSaveList jsonSaveList2 = gson.fromJson(sSL[i], JsonSaveList.class);
            if (jsonSaveList2.savelistname.equals(sDataName)) {
                jsonSaveList = gson.fromJson(sSL[i], JsonSaveList.class);
            }
        }

        tvSavelistName.setText(jsonSaveList.savelistname);
        for (int ii = 0; ii < jsonSaveList.itemid.length; ii++) {
            sName.add(jsonSaveList.itemname[ii]);
            sQty.add(MakeIDR(jsonSaveList.itemprice[ii]) +  " x " + jsonSaveList.qty[ii] + jsonSaveList.itemunit[ii]);
            sPrice.add(MakeIDR(jsonSaveList.itemprice[ii] * jsonSaveList.qty[ii]));
            sNotes.add(jsonSaveList.itemnote[ii]);

            if (jsonSaveList.itemdiscount[ii] < 100) {
                double d = (double) (jsonSaveList.itemprice[ii] * jsonSaveList.qty[ii]) * (Double.valueOf(jsonSaveList.itemdiscount[ii]) / 100.00);
                int iDiscount = (int) d;
                sDiscount.add(jsonSaveList.itemdiscount[ii] + "%:-" + MakeIDR(iDiscount));
            } else {
                sDiscount.add(MakeIDR(jsonSaveList.itemdiscount[ii]) + ":-" + MakeIDR(jsonSaveList.itemdiscount[ii]));
            }

            iGrandTotal += jsonSaveList.itemprice[ii] * jsonSaveList.qty[ii];

            sItemName.add(jsonSaveList.itemname[ii]);

        }

        try {
            JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "details.ks"), JsonDataArray.class);
            JsonDetails jsonDetails = gson.fromJson(jsonDataArray.data[0], JsonDetails.class);
            if (jsonDetails.shopservice != 0) {
                double d = Double.valueOf(iGrandTotal) * (Double.valueOf(jsonDetails.shopservice) / 100.00);
                int iServiceDouble = (int) d;
                iService = iServiceDouble;
            }
            if (jsonDetails.shoptax != 0) {
                double d = Double.valueOf(iGrandTotal + iService) * (Double.valueOf(jsonDetails.shoptax) / 100.00);
                int iTaxDouble = (int) d;
                iTax = iTaxDouble;
            }
            iServiceValue = jsonDetails.shopservice;
            iTaxValue = jsonDetails.shoptax;

        } catch (Exception e) {
            e.printStackTrace();
        }

        if (iServiceValue != 0) {
            sName.add("Service");
            sQty.add("Service (" + iServiceValue + "%)");
            sPrice.add(MakeIDR(iService));
            sNotes.add("");
            sDiscount.add("Rp 0");
        }

        if (iServiceValue != 0) {
            sName.add("Tax");
            sQty.add("Tax (" + iTaxValue + "%)");
            sPrice.add(MakeIDR(iTax));
            sNotes.add("");
            sDiscount.add("Rp 0");
        }

        String[] msName = new String[sName.size()];
        String[] msQty = new String[sQty.size()];
        String[] msPrice = new String[sPrice.size()];
        String[] msNotes = new String[sNotes.size()];
        String[] msDiscount = new String[sDiscount.size()];

        msName = sName.toArray(msName);
        msQty = sQty.toArray(msQty);
        msPrice = sPrice.toArray(msPrice);
        msNotes = sNotes.toArray(msNotes);
        msDiscount = sDiscount.toArray(msDiscount);


        AdapterBasketItem adapterBasketItem = new AdapterBasketItem(c, msName, msQty, msPrice, msNotes, msDiscount);
        lvSavelistDetails.setAdapter(adapterBasketItem);

        lvSavelistDetails.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(c, EditItemActivity.class);
                intent.putExtra("com.kason.pos:Origin", "savelist");
                intent.putExtra("com.kason.pos:ItemName", sItemName.get(position));
                intent.putExtra("com.kason.pos:sSavelistName", sDataName);
                a.startActivity(intent);
            }
        });

        ivAddItems.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(c, SavelistAddItems.class);
                intent.putExtra("com.kason.pos:sData", sDataName);
                a.startActivity(intent);
            }
        });

        ivDeleteSavelist.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switch (which){
                            case DialogInterface.BUTTON_POSITIVE:
                                DeleteSavelist(c, sDataName);
                                SetAdapterSavelist(c,a,lvSavelist,lvSavelistDetails,tvSavelistName,tvSelectTransaction,ivAddItems,ivDeleteSavelist,btnPrintSavelist,btnPayBasket,isTablet);
                                break;

                            case DialogInterface.BUTTON_NEGATIVE:
                                //No button clicked
                                break;
                        }
                    }
                };

                AlertDialog.Builder builder = new AlertDialog.Builder(c);
                builder.setMessage("Are you sure?").setPositiveButton("Yes", dialogClickListener).setNegativeButton("No", dialogClickListener).show();
            }
        });

        btnPrintSavelist.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "details.ks"), JsonDataArray.class);
                    final JsonDetails jsonDetails = gson.fromJson(jsonDataArray.data[0], JsonDetails.class);
                    final JsonSetting jsonSetting = gson.fromJson(ReadFile(c,"setup.ks"), JsonSetting.class);
                    JsonSaveList jsonSaveList = null;
                    String[] sSL = ReadFile(c, "savelist.ks").split("\n");
                    for (int i = 0; i < sSL.length; i++) {
                        JsonSaveList jsonSaveList2 = gson.fromJson(sSL[i], JsonSaveList.class);
                        if (jsonSaveList2.savelistname.equals(sDataName)) {
                            jsonSaveList = gson.fromJson(sSL[i], JsonSaveList.class);
                        }
                    }

                    Bitmap bmp = null;
                    Bitmap newbmp = null;

                    if (!jsonDetails.shoplogo.isEmpty()) {
                        byte[] decodedString = Base64.decode(jsonDetails.shoplogo, Base64.DEFAULT);
                        bmp = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                        newbmp = bmp.createScaledBitmap(bmp, 400, 140, false);
                    }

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
                    final Bitmap finalNewbmp = newbmp;
                    final JsonSaveList finalJsonSaveList = jsonSaveList;
                    mPrinter.connectPrinter(new KSPrint.PrinterConnectListener() {
                        @Override public void onConnected() {
                            int iStatePrint = 0;
                            int iGrandTotal = 0;
                            int iService = 0;
                            int iTax = 0;
                            int iTaxOnline = 0;
                            int iTotalQty = 0;

                            SimpleDateFormat sdfDate = new SimpleDateFormat("dd MMMM yyyy", Locale.getDefault());
                            SimpleDateFormat sdftime = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
                            String sDate = sdfDate.format(new Date());
                            String sTime = sdftime.format(new Date());

                            mPrinter.printImage(finalNewbmp);
                            mPrinter.setAlign(KSPrint.ALIGN_CENTER);
                            mPrinter.setBold(true);
                            mPrinter.printText(jsonDetails.shopname);
                            mPrinter.printText(jsonDetails.shopaddress + ", " + jsonDetails.shopcity + ", " + jsonDetails.shopprovince + ", " + jsonDetails.shopstate + ", " + jsonDetails.shopzipcode);
                            mPrinter.printText(jsonDetails.shopphone);
                            mPrinter.printLine();
                            mPrinter.printText(mPrinter.printLeftRight(sDate, sTime));
                            mPrinter.printText(mPrinter.printLeftRight("Cashier", jsonDetails.email));
                            mPrinter.printText("BUKAN BUKTI BAYAR");
                            mPrinter.printLine();


                            if (iStatePrint == 1) {
                                mPrinter.printLine();
                            }
                            for (int i = 0; i < finalJsonSaveList.itemname.length; i++) {
                                mPrinter.setAlign(KSPrint.ALIGN_LEFT);
                                mPrinter.printText(finalJsonSaveList.itemname[i]);
                                mPrinter.printText(mPrinter.printLeftRight(MakeIDR(finalJsonSaveList.itemprice[i]) + " x " + finalJsonSaveList.qty[i] + finalJsonSaveList.itemunit[i], MakeIDR(finalJsonSaveList.itemprice[i] * finalJsonSaveList.qty[i])));
                                if (!finalJsonSaveList.itemnote[i].isEmpty()) {
                                    mPrinter.printText(finalJsonSaveList.itemnote[i]);
                                }
                                iGrandTotal += finalJsonSaveList.itemprice[i] * finalJsonSaveList.qty[i];
                                int iDiscount = 0;
                                if (finalJsonSaveList.itemdiscount[i] < 100) {
                                    if (!finalJsonSaveList.itemdiscount[i].equals(0)) {
                                        double d = (double) (finalJsonSaveList.itemprice[i] * finalJsonSaveList.qty[i]) * (Double.valueOf(finalJsonSaveList.itemdiscount[i]) / 100.00);
                                        iDiscount = (int) d;
                                        mPrinter.printText(mPrinter.printLeftRight("Discount (" + finalJsonSaveList.itemdiscount[i] + "%)", "-" + MakeIDR(iDiscount)));
                                        iGrandTotal -= iDiscount;
                                    }
                                } else {
                                    iDiscount = finalJsonSaveList.itemdiscount[i];
                                    mPrinter.printText(mPrinter.printLeftRight("Discount ", "-" + MakeIDR(finalJsonSaveList.itemdiscount[i])));
                                    iGrandTotal -= iDiscount;
                                }
                                iTotalQty += finalJsonSaveList.qty[i];
                            }
                            mPrinter.printLine();
                            int iState = 0;
                            mPrinter.printText(mPrinter.printLeftRight("Total Qty", iTotalQty + " pcs"));
                            mPrinter.printText(mPrinter.printLeftRight("Total", MakeIDR(iGrandTotal)));
                            if (jsonDetails.shopservice != 0) {
                                double d = (double) iGrandTotal * ((double) jsonDetails.shopservice / 100.00);
                                iService = (int) d;
                                mPrinter.printText(mPrinter.printLeftRight("Service (" + jsonDetails.shopservice + "%)", MakeIDR(iService)));
                                iState = 1;
                            }
                            if (jsonDetails.shoptax != 0) {
                                double d = (double) (iGrandTotal + iService) * ((double) jsonDetails.shoptax / 100.00);
                                iTax = (int) d;
                                mPrinter.printText(mPrinter.printLeftRight("Tax (" + jsonDetails.shoptax + "%)", MakeIDR(iTax)));
                                iState = 1;
                            }
                            if (iState == 1) {
                                mPrinter.printText(mPrinter.printLeftRight("Grand Total", MakeIDR(iGrandTotal + iService + iTax + iTaxOnline)));
                                mPrinter.printLine();
                            }
                            mPrinter.addNewLine();
                            mPrinter.setAlign(KSPrint.ALIGN_CENTER);
                            mPrinter.printText(jsonDetails.shopnote);
                            mPrinter.addNewLines(2);
                            mPrinter.finish();
                        }

                        @Override
                        public void onFailed() {
                            Toast.makeText(c, "Bluetooth Connection Failed", Toast.LENGTH_LONG).show();
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        btnPayBasket.setText("Pay " + GetSLTotal(c, sDataName));
        btnPayBasket.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ConvertToInt(GetSLTotal(c, sDataName)) != 0) {
                    Intent intent = new Intent(c, PaymentOptionActivity.class);
                    intent.putExtra("com.kason.pos:GrandTotal", GetSLTotal(c, sDataName));
                    intent.putExtra("com.kason.pos:sOrigin", "activityDetails");
                    intent.putExtra("com.kason.pos:sOriginSource", "savelist");
                    intent.putExtra("com.kason.pos:sSavelistName", sDataName);
                    a.startActivity(intent);
                }

            }
        });
    }

    public void SetAdapterHistory(final Context c, ListView lvHistory, SwipeRefreshLayout srlHistory, String sDateFilter, String sDateType) {
        try {

            Gson gson = new Gson();

            ArrayList<String> paymenttype = new ArrayList<String>();
            ArrayList<String> grandtotal = new ArrayList<String>();
            ArrayList<String> itemlist = new ArrayList<String>();
            ArrayList<String> date = new ArrayList<String>();
            ArrayList<String> time = new ArrayList<String>();
            ArrayList<String> idorder = new ArrayList<String>();

            JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "transactions.ks"), JsonDataArray.class);
            String sDate = "";
            for (int i = jsonDataArray.data.length - 1; i >= 0; i--) {
                JsonTransaction jsonTransaction = gson.fromJson(jsonDataArray.data[i], JsonTransaction.class);
                SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
                SimpleDateFormat fmtEqualDaily = new SimpleDateFormat("dd MMMM yyyy");
                SimpleDateFormat fmtEqualMonthly = new SimpleDateFormat("MMMM yyyy");
                SimpleDateFormat fmtEqualYearly = new SimpleDateFormat("yyyy");
                Date datee = fmt.parse(jsonTransaction.date);
                SimpleDateFormat fmtOut = new SimpleDateFormat("dd MMMM yyyy, EEEE");

                String sDateFilterHistory = "";
                if (sDateType.equals("Daily")) {
                    sDateFilterHistory = fmtEqualDaily.format(datee);
                }
                if (sDateType.equals("Monthly")) {
                    sDateFilterHistory = fmtEqualMonthly.format(datee);
                }
                if (sDateType.equals("Yearly")) {
                    sDateFilterHistory = fmtEqualYearly.format(datee);
                }
                if (sDateFilterHistory.equals(sDateFilter) || sDateFilterHistory.isEmpty()) {
                    if (!sDate.equals(fmtOut.format(datee))) {
                        JsonDataArray jsonDataArray1 = gson.fromJson(ReadFile(c, "transactions.ks"), JsonDataArray.class);
                        int iTotalToday = 0;
                        for (int ii = 0; ii < jsonDataArray1.data.length; ii++) {
                            JsonTransaction jsonTransaction1 = gson.fromJson(jsonDataArray1.data[ii], JsonTransaction.class);
                            SimpleDateFormat fmtt = new SimpleDateFormat("yyyy-MM-dd");
                            Date dateee = fmtt.parse(jsonTransaction1.date);
                            if (dateee.equals(datee)) {
                                for (int iii = 0; iii < jsonTransaction1.itemid.length; iii++) {
                                    iTotalToday += (jsonTransaction1.itemqty[iii] * jsonTransaction1.itemprice[iii]);
                                    if (jsonTransaction1.itemdisc[iii] > 100) {
                                        iTotalToday -= jsonTransaction1.itemdisc[iii];
                                    } else {
                                        iTotalToday -= CalculateDisc(jsonTransaction1.itemdisc[iii], (jsonTransaction1.itemprice[iii] * jsonTransaction1.itemqty[iii]));
                                    }
                                }
                            }
                        }
                        paymenttype.add("sDate");
                        grandtotal.add("0");
                        itemlist.add("0");
                        date.add(fmtOut.format(datee) + " (" + MakeIDR(iTotalToday) + ")");
                        time.add("0");
                        idorder.add("0");
                        sDate = fmtOut.format(datee);

                    }
                    if (jsonTransaction.status.equals("refund")) {
                        paymenttype.add("refund");
                    } else {
                        paymenttype.add(jsonTransaction.paymenttype);
                    }

                    time.add(jsonTransaction.time);


                    date.add(fmtOut.format(datee));

                    idorder.add(jsonTransaction.orderid);
                    int iGrandTotal = 0;
                    String sItemList = "";
                    for (int ii = 0; ii < jsonTransaction.itemid.length; ii++) {
                        iGrandTotal += jsonTransaction.itemprice[ii] * jsonTransaction.itemqty[ii];
                        if (jsonTransaction.itemdisc[ii] > 100) {
                            iGrandTotal -= jsonTransaction.itemdisc[ii];
                        } else {
                            iGrandTotal -= CalculateDisc(jsonTransaction.itemdisc[ii], (jsonTransaction.itemprice[ii] * jsonTransaction.itemqty[ii]));
                        }

                        if (jsonTransaction.itemid.length - 1 == ii) {
                            try {
                                sItemList += jsonTransaction.itemname[ii];
                            } catch (Exception e) {
                                Toast.makeText(c, jsonTransaction.itemname.toString(), Toast.LENGTH_LONG).show();
                            }

                        } else {
                            sItemList += jsonTransaction.itemname[ii] + ", ";
                        }
                    }
                    grandtotal.add(MakeIDR(iGrandTotal));
                    itemlist.add(sItemList);
                }
            }

            String[] mspaymenttype = new String[paymenttype.size()];
            String[] msgrandtotal = new String[grandtotal.size()];
            String[] msitemlist = new String[itemlist.size()];
            String[] msdate = new String[date.size()];
            String[] mstime = new String[time.size()];
            String[] msidorder = new String[idorder.size()];
            mspaymenttype = paymenttype.toArray(mspaymenttype);
            msgrandtotal = grandtotal.toArray(msgrandtotal);
            msitemlist = itemlist.toArray(msitemlist);
            msdate = date.toArray(msdate);
            mstime = time.toArray(mstime);
            msidorder = idorder.toArray(msidorder);

            AdapterHistory adapterHistory = new AdapterHistory(c, mspaymenttype, msgrandtotal, msitemlist, msdate, mstime, msidorder);

            lvHistory.setAdapter(adapterHistory);

            final String[] finalMspaymenttype = mspaymenttype;
            final String[] finalMsidorder = msidorder;
            final String[] finalMsgrandtotal = msgrandtotal;
            lvHistory.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    if (!finalMspaymenttype[position].equals("sDate")) {
                        Intent intent = new Intent(c, HistoryDetailsActivity.class);
                        intent.putExtra("com.kason.pos:IDOrder", finalMsidorder[position]);
                        intent.putExtra("com.kason.pos:sGrandTotal", finalMsgrandtotal[position]);
                        intent.putExtra("com.kason.pos:sOrigin", "cashier");
                        c.startActivity(intent);
                    }
                }
            });

            srlHistory.setRefreshing(false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void SetLayoutHistory(
            Context c,
            Activity a,
            LinearLayout llHistoryButton,
            String sOrigin,
            TextView tvPayment,
            TextView tvRN,
            TextView tvID,
            TextView tvDate,
            TextView tvTime,
            TextView tvCust,
            Button btnPrint,
            Button btnRefund,
            String sIDOrder,
            String srpGrandTotal,
            MyListView lvHistoryDetails
            ) {
        if (!sOrigin.equals("cashier")) {
            llHistoryButton.getLayoutParams().height = 0;
        }

        Gson gson = new Gson();

        ArrayList<String> sName = new ArrayList<String>();
        ArrayList<String> sQty = new ArrayList<String>();
        ArrayList<String> sPrice = new ArrayList<String>();
        ArrayList<String> sNotes = new ArrayList<String>();
        ArrayList<String> sDiscount = new ArrayList<String>();
        final ArrayList<String> sItemName = new ArrayList<String>();
        final ArrayList<String> sItemVariant = new ArrayList<String>();
        final ArrayList<String> sItemVarName = new ArrayList<String>();
        final ArrayList<String> sItemVarPrice = new ArrayList<String>();

        int iGrandTotal = 0;
        int iService = 0;
        int iTax = 0;
        int iTaxOnline = 0;
        int iTargetTrsc = 0;


        JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "transactions.ks"), JsonDataArray.class);
        for (int i = 0; i < jsonDataArray.data.length; i++) {
            try {
                JsonTransaction jsonTransaction = gson.fromJson(jsonDataArray.data[i], JsonTransaction.class);
                if (jsonTransaction.orderid.equals(sIDOrder)) {
                    iTargetTrsc = i;
                    tvPayment.setText(jsonTransaction.paymenttype + " (" + jsonTransaction.paymentamount + ")");
                    tvRN.setText(jsonTransaction.orderrn);
                    tvID.setText(jsonTransaction.orderid);
                    tvDate.setText(jsonTransaction.date);
                    tvTime.setText(jsonTransaction.time);
                    tvCust.setText(jsonTransaction.custid);

                    if (jsonTransaction.status.equals("refund")) {
                        btnRefund.setTextColor(Color.WHITE);
                        btnRefund.setBackgroundResource(R.drawable.button_signout);
                        btnRefund.setEnabled(false);
                        btnPrint.setEnabled(false);
                    } else {
                        btnRefund.setTextColor(Color.parseColor("#1f2b6c"));
                        btnRefund.setBackgroundResource(R.drawable.edittext_login);
                        btnRefund.setEnabled(true);
                        btnPrint.setEnabled(true);
                    }

                    for (int ii = 0; ii < jsonTransaction.itemname.length; ii++) {
                        sName.add(jsonTransaction.itemname[ii]);
                        sQty.add(MakeIDR(jsonTransaction.itemprice[ii]) + " x " + jsonTransaction.itemqty[ii] + jsonTransaction.unitmeasure[ii]);
                        sPrice.add(MakeIDR(jsonTransaction.itemprice[ii] * jsonTransaction.itemqty[ii]));
                        sNotes.add(jsonTransaction.itemnote[ii]);
                        int iDiscount = 0;
                        if (jsonTransaction.itemdisc[ii] <= 100) {
                            double d = (double) (jsonTransaction.itemprice[ii] * jsonTransaction.itemqty[ii]) * (Double.valueOf(jsonTransaction.itemdisc[ii]) / 100.00);
                            iDiscount = (int) d;
                            sDiscount.add(jsonTransaction.itemdisc[ii] + "%:-" + MakeIDR(iDiscount));
                        } else {
                            iDiscount = jsonTransaction.itemdisc[ii];
                            sDiscount.add(MakeIDR(jsonTransaction.itemdisc[ii]) + ":-" + MakeIDR(jsonTransaction.itemdisc[ii]));
                        }

                        iGrandTotal += (jsonTransaction.itemprice[ii] * jsonTransaction.itemqty[ii]) - iDiscount;
                    }
                    if (jsonTransaction.storeservice > 0) {
                        double d;
                        d = (double) iGrandTotal * ((double) jsonTransaction.storeservice / 100.00);
                        iService = (int) d;
                    }

                    if (jsonTransaction.storetax > 0) {
                        double d;
                        d = (double) (iGrandTotal + iService) * ((double) jsonTransaction.storetax / 100.00);
                        iTax = (int) d;
                    }

//                    if (jsonTransaction.PaymentType.equals("GoFood")) {
//                        double d = Double.valueOf(iGrandTotal + iService + iTax) * (Double.valueOf(jsonTransaction.PaymentAmount) / 100.00);
//                        int iTaxDouble = (int) d;
//                        iTaxOnline = iTaxDouble;
//                    }
//
//                    if (jsonTransaction.PaymentType.equals("GrabFood")) {
//                        double d = Double.valueOf(iGrandTotal + iService + iTax) * (Double.valueOf(jsonTransaction.PaymentAmount) / 100.00);
//                        int iTaxDouble = (int) d;
//                        iTaxOnline = iTaxDouble;
//                    }

                    sName.add("Service");
                    sQty.add("Total");
                    sPrice.add(MakeIDR(iGrandTotal));
                    sNotes.add("");
                    sDiscount.add("0%:-Rp 0");

                    int iState = 0;
                    if (iService != 0) {
                        sName.add("Service");
                        sQty.add("Service (" + jsonTransaction.storeservice + "%)");
                        sPrice.add(MakeIDR(iService));
                        sNotes.add("");
                        sDiscount.add("0%:-Rp 0");
                        iState = 1;
                    }

                    if (iTax != 0) {
                        sName.add("Tax");
                        sQty.add("Tax (" + jsonTransaction.storetax + "%)");
                        sPrice.add(MakeIDR(iTax));
                        sNotes.add("");
                        sDiscount.add("0%:-Rp 0");
                        iState = 1;
                    }

                    if (iState > 0) {
                        sName.add("Tax");
                        sQty.add("Grand Total");
                        sPrice.add(MakeIDR(iGrandTotal + iService + iTax + iTaxOnline));
                        sNotes.add("");
                        sDiscount.add("0%:-Rp 0");
                    }

                    String[] msName = new String[sName.size()];
                    String[] msQty = new String[sQty.size()];
                    String[] msPrice = new String[sPrice.size()];
                    String[] msNotes = new String[sNotes.size()];
                    String[] msDiscount = new String[sDiscount.size()];

                    msName = sName.toArray(msName);
                    msQty = sQty.toArray(msQty);
                    msPrice = sPrice.toArray(msPrice);
                    msNotes = sNotes.toArray(msNotes);
                    msDiscount = sDiscount.toArray(msDiscount);

                    AdapterBasketItem adapterBasketItem = new AdapterBasketItem(a, msName, msQty, msPrice, msNotes, msDiscount);

                    lvHistoryDetails.setAdapter(adapterBasketItem);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        btnRefund.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(c, PINActivity.class);
                intent.putExtra("com.kason.pos:IDOrder", sIDOrder);
                intent.putExtra("com.kason.pos:sGrandTotal", srpGrandTotal);
                a.startActivity(intent);
                a.finish();
            }
        });

        int finalITargetTrsc = iTargetTrsc;
        btnPrint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "details.ks"), JsonDataArray.class);
                    JsonDataArray jsonDataArray2 = gson.fromJson(ReadFile(c, "transactions.ks"), JsonDataArray.class);
                    final JsonDetails jsonDetails = gson.fromJson(jsonDataArray.data[0], JsonDetails.class);
                    final JsonSetting jsonSetting = gson.fromJson(ReadFile(c, "setup.ks"), JsonSetting.class);
                    final JsonTransaction jsonTransaction = gson.fromJson(jsonDataArray2.data[finalITargetTrsc], JsonTransaction.class);

                    String sPrinted = "";

                    Bitmap bmp = null;
                    Bitmap newbmp = null;
                    Boolean sLogo = false;

                    if (!jsonDetails.shoplogo.isEmpty()) {
                        sLogo = true;
                        byte[] decodedString = Base64.decode(jsonDetails.shoplogo, Base64.DEFAULT);
                        bmp = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                        newbmp = bmp.createScaledBitmap(bmp, 400, 140, false);
                    }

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
                    final Bitmap finalNewbmp = newbmp;
                    Boolean finalSLogo = sLogo;
                    mPrinter.connectPrinter(new KSPrint.PrinterConnectListener() {
                        @Override public void onConnected() {
                            int iStatePrint = 0;
                            int iGrandTotal = 0;
                            int iService = 0;
                            int iTax = 0;
                            int iTaxOnline = 0;
                            int iTotalQty = 0;
                            if (finalSLogo) {
                                mPrinter.printImage(finalNewbmp);
                            }
                            mPrinter.setAlign(KSPrint.ALIGN_CENTER);
                            mPrinter.setBold(true);
                            mPrinter.printText(jsonDetails.shopname);
                            mPrinter.addNewLine();
                            mPrinter.printText(jsonDetails.shopaddress + ", " + jsonDetails.shopcity + ", " + jsonDetails.shopprovince + ", " + jsonDetails.shopstate + ", " + jsonDetails.shopzipcode);
                            mPrinter.addNewLine();
                            mPrinter.printText(jsonDetails.shopphone);
                            mPrinter.addNewLine();
                            mPrinter.printLine();
                            mPrinter.addNewLine();
                            mPrinter.printText(mPrinter.printLeftRight(jsonTransaction.date, jsonTransaction.time));
                            mPrinter.addNewLine();
                            mPrinter.printText(mPrinter.printLeftRight("Recipt Number", jsonTransaction.orderrn));
                            mPrinter.addNewLine();
                            mPrinter.printText(mPrinter.printLeftRight("ID Orderr", jsonTransaction.orderid));
                            mPrinter.addNewLine();
                            mPrinter.printText(mPrinter.printLeftRight("Cashier", jsonTransaction.cashier));
                            mPrinter.addNewLine();
                            mPrinter.printLine();
                            mPrinter.addNewLine();
                            mPrinter.printText("REPRINT");
                            mPrinter.addNewLine();

                            if (!jsonTransaction.custid.isEmpty()) {
                                mPrinter.printText("Customer : " + jsonTransaction.custid);
                                mPrinter.addNewLine();
                                iStatePrint = 1;
                            }
                            if (!jsonTransaction.service.isEmpty()) {
                                if (jsonSetting.setService.equals("yes")) {
                                    mPrinter.printText("Service : " + jsonTransaction.service);
                                    mPrinter.addNewLine();
                                    iStatePrint = 1;
                                }
                            }
                            if (jsonSetting.setQueue.equals("yes")) {
                                mPrinter.printText("Queue no : " + jsonTransaction.queue);
                                mPrinter.addNewLine();
                                iStatePrint = 1;
                            }
                            if (iStatePrint == 1) {
                                mPrinter.printLine();
                                mPrinter.addNewLine();
                            }
                            for (int i = 0; i < jsonTransaction.itemname.length; i++) {
                                mPrinter.setAlign(KSPrint.ALIGN_LEFT);
                                mPrinter.printText(jsonTransaction.itemname[i]);
                                mPrinter.addNewLine();
                                mPrinter.printText(mPrinter.printLeftRight(MakeIDR(jsonTransaction.itemprice[i]) + " x " + jsonTransaction.itemqty[i] + jsonTransaction.unitmeasure[i], "Rp " + MakeIDR(jsonTransaction.itemprice[i] * jsonTransaction.itemqty[i])));
                                mPrinter.addNewLine();
                                if (!jsonTransaction.itemnote[i].isEmpty()) {
                                    mPrinter.printText(jsonTransaction.itemnote[i]);
                                    mPrinter.addNewLine();
                                }
                                iGrandTotal += jsonTransaction.itemprice[i] * jsonTransaction.itemqty[i];
                                int iDiscount = 0;
                                if (jsonTransaction.itemdisc[i] < 100) {
                                    if (!jsonTransaction.itemdisc[i].equals(0)) {
                                        double d;
                                        d = (double) (jsonTransaction.itemprice[i] * jsonTransaction.itemqty[i]) * (Double.valueOf(jsonTransaction.itemdisc[i]) / 100.00);
                                        iDiscount = (int) d;
                                        mPrinter.printText(mPrinter.printLeftRight("Discount (" + jsonTransaction.itemdisc[i] + "%)", "-" + MakeIDR(iDiscount)));
                                        mPrinter.addNewLine();
                                        iGrandTotal -= iDiscount;
                                    }
                                } else {
                                    iDiscount = jsonTransaction.itemdisc[i];
                                    mPrinter.printText(mPrinter.printLeftRight("Discount ", "-" + MakeIDR(jsonTransaction.itemdisc[i])));
                                    mPrinter.addNewLine();
                                    iGrandTotal -= iDiscount;
                                }
                                iTotalQty += jsonTransaction.itemqty[i];
                            }
                            mPrinter.printLine();
                            mPrinter.addNewLine();
                            int iState = 0;
                            mPrinter.printText(mPrinter.printLeftRight("Total Qty", iTotalQty + " pcs"));
                            mPrinter.addNewLine();
                            mPrinter.printText(mPrinter.printLeftRight("Total", MakeIDR(iGrandTotal)));
                            mPrinter.addNewLine();
                            if (jsonTransaction.storeservice != 0) {
                                double d = (double) iGrandTotal * ((double) jsonTransaction.storeservice / 100.00);
                                iService = (int) d;
                                mPrinter.printText(mPrinter.printLeftRight("Service (" + jsonTransaction.storeservice + "%)", MakeIDR(iService)));
                                mPrinter.addNewLine();
                                iState = 1;
                            }
                            if (jsonTransaction.storetax != 0) {
                                double d = (double) (iGrandTotal + iService) * ((double) jsonTransaction.storetax / 100.00);
                                iTax = (int) d;
                                mPrinter.printText(mPrinter.printLeftRight("Tax (" + jsonTransaction.storetax + "%)", MakeIDR(iTax)));
                                mPrinter.addNewLine();
                                iState = 1;
                            }
                            if (jsonTransaction.paymenttype.equals("GoFood")) {
                                double d = (double) (iGrandTotal + iService + iTax) * (Double.parseDouble(jsonTransaction.paymentamount) / 100.00);
                                iTaxOnline = (int) d;
                                mPrinter.printText(mPrinter.printLeftRight("Go-Food Tax (" + jsonTransaction.paymentamount + "%)", MakeIDR(iTaxOnline)));
                                mPrinter.addNewLine();
                                iState = 1;
                            }
                            if (jsonTransaction.paymenttype.equals("GrabFood")) {
                                double d = (double) (iGrandTotal + iService + iTax) * (Double.parseDouble(jsonTransaction.paymentamount) / 100.00);
                                iTaxOnline = (int) d;
                                mPrinter.printText(mPrinter.printLeftRight("Grab Food Tax (" + jsonTransaction.paymentamount + "%)", MakeIDR(iTaxOnline)));
                                mPrinter.addNewLine();
                                iState = 1;
                            }
                            if (iState == 1) {
                                mPrinter.printText(mPrinter.printLeftRight("Grand Total", MakeIDR(iGrandTotal + iService + iTax + iTaxOnline)));
                                mPrinter.addNewLine();
                                mPrinter.printLine();
                                mPrinter.addNewLine();
                            }

                            if (jsonTransaction.paymenttype.equals("Cash")) {
                                mPrinter.printText(mPrinter.printLeftRight("Cash", jsonTransaction.paymentamount));
                                int iPaymentAmount = ConvertToInt(jsonTransaction.paymentamount);
                                if (iPaymentAmount > iGrandTotal) {
                                    int iChange = iPaymentAmount - (iGrandTotal + iService + iTax + iTaxOnline);
                                    mPrinter.printText(mPrinter.printLeftRight("Change", MakeIDR(iChange)));
                                    mPrinter.addNewLine();
                                }
                            }

                            if (jsonTransaction.paymenttype.equals("Card")) {
                                mPrinter.printText(mPrinter.printLeftRight("Card", jsonTransaction.paymentamount));
                                mPrinter.addNewLine();
                            }

                            if (jsonTransaction.paymenttype.equals("GoFood")) {
                                mPrinter.printText(mPrinter.printLeftRight("Online Delivery", "Go-Food"));
                                mPrinter.addNewLine();
                            }

                            if (jsonTransaction.paymenttype.equals("GrabFood")) {
                                mPrinter.printText(mPrinter.printLeftRight("Online Delivery", "Grab Food"));
                                mPrinter.addNewLine();
                            }

                            if (jsonTransaction.paymenttype.equals("Online Payment")) {
                                mPrinter.printText(mPrinter.printLeftRight("Online Payment", jsonTransaction.paymentamount));
                                mPrinter.addNewLine();
                            }
                            mPrinter.addNewLines(2);
                            mPrinter.setAlign(KSPrint.ALIGN_CENTER);
                            mPrinter.printText(jsonDetails.shopnote);
                            mPrinter.addNewLines(3);
                            mPrinter.finish();
                        }

                        @Override
                        public void onFailed() {
                            Toast.makeText(c, "Bluetooth Connection Failed", Toast.LENGTH_LONG).show();
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public void SetAdapterHistoryTablet(
            final Context c,
            Activity a,
            ListView lvHistory,
            SwipeRefreshLayout srlHistory,
            String sDateFilter,
            String sDateType,
            LinearLayout llHistoryButton,
            TextView tvPayment,
            TextView tvRN,
            TextView tvID,
            TextView tvDate,
            TextView tvTime,
            TextView tvCust,
            Button btnPrint,
            Button btnRefund,
            MyListView lvHistoryDetails,
            TextView tvSelectTransaction,
            int iCount
    ) {
        try {

            Gson gson = new Gson();

            int iCountBegining = 0;

            ArrayList<String> paymenttype = new ArrayList<String>();
            ArrayList<String> grandtotal = new ArrayList<String>();
            ArrayList<String> itemlist = new ArrayList<String>();
            ArrayList<String> date = new ArrayList<String>();
            ArrayList<String> time = new ArrayList<String>();
            ArrayList<String> idorder = new ArrayList<String>();

            JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "transactions.ks"), JsonDataArray.class);
            String sDate = "";
            for (int i = jsonDataArray.data.length - 1; i >= 0; i--) {
                JsonTransaction jsonTransaction = gson.fromJson(jsonDataArray.data[i], JsonTransaction.class);
                SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
                SimpleDateFormat fmtEqualDaily = new SimpleDateFormat("dd MMMM yyyy");
                SimpleDateFormat fmtEqualMonthly = new SimpleDateFormat("MMMM yyyy");
                SimpleDateFormat fmtEqualYearly = new SimpleDateFormat("yyyy");
                Date datee = fmt.parse(jsonTransaction.date);
                SimpleDateFormat fmtOut = new SimpleDateFormat("dd MMMM yyyy, EEEE");

                String sDateFilterHistory = "";
                if (sDateType.equals("Daily")) {
                    sDateFilterHistory = fmtEqualDaily.format(datee);
                }
                if (sDateType.equals("Monthly")) {
                    sDateFilterHistory = fmtEqualMonthly.format(datee);
                }
                if (sDateType.equals("Yearly")) {
                    sDateFilterHistory = fmtEqualYearly.format(datee);
                }
                if (sDateFilterHistory.equals(sDateFilter) || sDateFilterHistory.isEmpty()) {
                    if (iCountBegining < iCount) {
                        iCountBegining += 1;
                        if (!sDate.equals(fmtOut.format(datee))) {
                            JsonDataArray jsonDataArray1 = gson.fromJson(ReadFile(c, "transactions.ks"), JsonDataArray.class);
                            int iTotalToday = 0;
                            for (int ii = 0; ii < jsonDataArray1.data.length; ii++) {
                                JsonTransaction jsonTransaction1 = gson.fromJson(jsonDataArray1.data[ii], JsonTransaction.class);
                                SimpleDateFormat fmtt = new SimpleDateFormat("yyyy-MM-dd");
                                Date dateee = fmtt.parse(jsonTransaction1.date);
                                if (dateee.equals(datee)) {
                                    for (int iii = 0; iii < jsonTransaction1.itemid.length; iii++) {
                                        iTotalToday += (jsonTransaction1.itemqty[iii] * jsonTransaction1.itemprice[iii]);
                                        if (jsonTransaction1.itemdisc[iii] > 100) {
                                            iTotalToday -= jsonTransaction1.itemdisc[iii];
                                        } else {
                                            iTotalToday -= CalculateDisc(jsonTransaction1.itemdisc[iii], (jsonTransaction1.itemprice[iii] * jsonTransaction1.itemqty[iii]));
                                        }
                                    }
                                }
                            }
                            paymenttype.add("sDate");
                            grandtotal.add("0");
                            itemlist.add("0");
                            date.add(fmtOut.format(datee) + " (" + MakeIDR(iTotalToday) + ")");
                            time.add("0");
                            idorder.add("0");
                            sDate = fmtOut.format(datee);
                        }
                        if (jsonTransaction.status.equals("refund")) {
                            paymenttype.add("refund");
                        } else {
                            paymenttype.add(jsonTransaction.paymenttype);
                        }

                        time.add(jsonTransaction.time);


                        date.add(fmtOut.format(datee));

                        idorder.add(jsonTransaction.orderid);
                        int iGrandTotal = 0;
                        String sItemList = "";
                        for (int ii = 0; ii < jsonTransaction.itemid.length; ii++) {
                            iGrandTotal += jsonTransaction.itemprice[ii] * jsonTransaction.itemqty[ii];
                            if (jsonTransaction.itemdisc[ii] > 100) {
                                iGrandTotal -= jsonTransaction.itemdisc[ii];
                            } else {
                                iGrandTotal -= CalculateDisc(jsonTransaction.itemdisc[ii], (jsonTransaction.itemprice[ii] * jsonTransaction.itemqty[ii]));
                            }

                            if (jsonTransaction.itemid.length - 1 == ii) {
                                try {
                                    sItemList += jsonTransaction.itemname[ii];
                                } catch (Exception e) {
                                    Toast.makeText(c, jsonTransaction.itemname.toString(), Toast.LENGTH_LONG).show();
                                }

                            } else {
                                sItemList += jsonTransaction.itemname[ii] + ", ";
                            }
                        }
                        grandtotal.add(MakeIDR(iGrandTotal));
                        itemlist.add(sItemList);
                    }
                }
            }

            String[] mspaymenttype = new String[paymenttype.size()];
            String[] msgrandtotal = new String[grandtotal.size()];
            String[] msitemlist = new String[itemlist.size()];
            String[] msdate = new String[date.size()];
            String[] mstime = new String[time.size()];
            String[] msidorder = new String[idorder.size()];
            mspaymenttype = paymenttype.toArray(mspaymenttype);
            msgrandtotal = grandtotal.toArray(msgrandtotal);
            msitemlist = itemlist.toArray(msitemlist);
            msdate = date.toArray(msdate);
            mstime = time.toArray(mstime);
            msidorder = idorder.toArray(msidorder);

            Parcelable state = lvHistory.onSaveInstanceState();
            AdapterHistory adapterHistory = new AdapterHistory(c, mspaymenttype, msgrandtotal, msitemlist, msdate, mstime, msidorder);

            lvHistory.setAdapter(adapterHistory);

            final String[] finalMspaymenttype = mspaymenttype;
            final String[] finalMsidorder = msidorder;
            final String[] finalMsgrandtotal = msgrandtotal;
            lvHistory.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    if (!finalMspaymenttype[position].equals("sDate")) {
                        tvSelectTransaction.setVisibility(View.INVISIBLE);
                        SetLayoutHistory(
                                c,
                                a,
                                llHistoryButton,
                                "admin",
                                tvPayment,
                                tvRN,
                                tvID,
                                tvDate,
                                tvTime,
                                tvCust,
                                btnPrint,
                                btnRefund,
                                finalMsidorder[position],
                                finalMsgrandtotal[position],
                                lvHistoryDetails
                        );

//                        Intent intent = new Intent(c, HistoryDetailsActivity.class);
//                        intent.putExtra("com.kason.pos:IDOrder", finalMsidorder[position]);
//                        intent.putExtra("com.kason.pos:sGrandTotal", finalMsgrandtotal[position]);
//                        intent.putExtra("com.kason.pos:sOrigin", "cashier");
//                        c.startActivity(intent);
                    }
                }
            });
            lvHistory.onRestoreInstanceState(state);

            srlHistory.setRefreshing(false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void SetAdapterNetProfit(final Context c, final Activity a, ListView lvHistory, String SDate, String sDateType) {
        try {

            Gson gson = new Gson();

            ArrayList<String> sDate = new ArrayList<String>();
            ArrayList<String> sItemName = new ArrayList<String>();
            ArrayList<String> sItemPrice = new ArrayList<String>();
            ArrayList<String> sItemProfit = new ArrayList<String>();
            ArrayList<String> sItemPurchase = new ArrayList<String>();
            ArrayList<String> sIDOrder = new ArrayList<String>();
            ArrayList<String> sItemID = new ArrayList<String>();
            ArrayList<String> sItemQty = new ArrayList<String>();

            JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "transactions.ks"), JsonDataArray.class);
            int iTotal = 0;
            int iProfit = 0;
            int iExpense = 0;
            int iBase = 0;

            for (int i = jsonDataArray.data.length - 1; i >= 0; i--) {
                JsonTransaction jsonTransaction = gson.fromJson(jsonDataArray.data[i], JsonTransaction.class);

                SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
                SimpleDateFormat fmtEqualDaily = new SimpleDateFormat("dd MMMM yyyy");
                SimpleDateFormat fmtEqualMonthly = new SimpleDateFormat("MMMM yyyy");
                SimpleDateFormat fmtEqualYearly = new SimpleDateFormat("yyyy");
                Date datee = fmt.parse(jsonTransaction.date);
                SimpleDateFormat fmtOut = new SimpleDateFormat("dd MMMM yyyy, EEEE");

                String sDateFilterHistory = "";
                if (sDateType.equals("Daily")) {
                    sDateFilterHistory = fmtEqualDaily.format(datee);
                }
                if (sDateType.equals("Monthly")) {
                    sDateFilterHistory = fmtEqualMonthly.format(datee);
                }
                if (sDateType.equals("Yearly")) {
                    sDateFilterHistory = fmtEqualYearly.format(datee);
                }

                if (sDateFilterHistory.equals(SDate)) {
                    if (jsonTransaction.status.equals("paid")) {
                        for (int ii = 0; ii < jsonTransaction.itemid.length; ii++) {
                            int iBaseProfit = GetBasePrice(c, jsonTransaction.itemid[ii], GetTimesTransaction(c, jsonTransaction.itemid[ii])) * jsonTransaction.itemqty[ii];
                            int iSales = jsonTransaction.itemprice[ii] * jsonTransaction.itemqty[ii];
                            int iDisc = 0;
                            if (jsonTransaction.itemdisc[ii] > 100) {
                                iDisc = jsonTransaction.itemdisc[ii];
                                iSales -= iDisc;
                            } else {
                                iDisc = CalculateDisc(jsonTransaction.itemdisc[ii], (jsonTransaction.itemprice[ii] * jsonTransaction.itemqty[ii]));
                                iSales -= iDisc;
                            }
                            sDate.add(sDateFilterHistory + ", " + jsonTransaction.orderid + ", " + jsonTransaction.orderrn);
                            sItemName.add(jsonTransaction.itemname[ii] + " x " + jsonTransaction.itemqty[ii] + jsonTransaction.unitmeasure[ii]);
                            sItemPrice.add(MakeIDR(iSales));
                            sItemProfit.add("+" +MakeIDR(iSales - iBaseProfit));
                            sItemPurchase.add("-" + MakeIDR(iBaseProfit));
                            if (jsonTransaction.itemid[ii].equals("OPENORDER")) {
                                sItemID.add(jsonTransaction.itemid[ii] + ":" + jsonTransaction.orderid);
                            } else {
                                sItemID.add(jsonTransaction.itemid[ii]);
                            }
                            sItemQty.add(String.valueOf(jsonTransaction.itemqty[ii]));
                            iTotal += iSales;
                            iProfit += (iSales - iBaseProfit);
                            iBase += iBaseProfit;
                        }
                        sIDOrder.add(jsonTransaction.orderid);
                    }
                }
            }

            jsonDataArray = gson.fromJson(ReadFile(c, "expenses.ks"), JsonDataArray.class);
            for (int i = jsonDataArray.data.length - 1; i >= 0; i--) {
                JsonExpenses jsonExpenses = gson.fromJson(jsonDataArray.data[i], JsonExpenses.class);

                SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
                SimpleDateFormat fmtEqualDaily = new SimpleDateFormat("dd MMMM yyyy");
                SimpleDateFormat fmtEqualMonthly = new SimpleDateFormat("MMMM yyyy");
                SimpleDateFormat fmtEqualYearly = new SimpleDateFormat("yyyy");
                Date datee = fmt.parse(jsonExpenses.date);
                SimpleDateFormat fmtOut = new SimpleDateFormat("dd MMMM yyyy, EEEE");

                String sDateFilterHistory = "";
                if (sDateType.equals("Daily")) {
                    sDateFilterHistory = fmtEqualDaily.format(datee);
                }
                if (sDateType.equals("Monthly")) {
                    sDateFilterHistory = fmtEqualMonthly.format(datee);
                }
                if (sDateType.equals("Yearly")) {
                    sDateFilterHistory = fmtEqualYearly.format(datee);
                }

                if (sDateFilterHistory.equals(SDate)) {
                    iExpense += jsonExpenses.price;
                }
            }

            sDate.add("text");
            sItemName.add("Sales");
            sItemPrice.add("+" + MakeIDR(iTotal));
            sItemProfit.add("");
            sItemPurchase.add("");

            sDate.add("text");
            sItemName.add("Purchase");
            sItemPrice.add("-" + MakeIDR(iBase));
            sItemProfit.add("");
            sItemPurchase.add("");

            sDate.add("text");
            sItemName.add("Gross Profit");
            sItemPrice.add(MakeIDR(iProfit));
            sItemProfit.add("");
            sItemPurchase.add("");

            sDate.add("text");
            sItemName.add("Expense");
            sItemPrice.add("-" + MakeIDR(iExpense));
            sItemProfit.add("");
            sItemPurchase.add("");

            sDate.add("text");
            sItemName.add("Net Profit");
            sItemPrice.add(MakeIDR(iProfit - iExpense));
            sItemProfit.add("");
            sItemPurchase.add("");

            String[] msDate = new String[sDate.size()];
            String[] msItemName = new String[sItemName.size()];
            String[] msItemPrice = new String[sItemPrice.size()];
            String[] msItemProfit = new String[sItemProfit.size()];
            String[] msItemPurchase = new String[sItemPurchase.size()];
            String[] msOrderID = new String[sIDOrder.size()];
            String[] msItemID = new String[sItemID.size()];
            String[] msItemQty = new String[sItemQty.size()];
            msDate = sDate.toArray(msDate);
            msItemName = sItemName.toArray(msItemName);
            msItemPrice = sItemPrice.toArray(msItemPrice);
            msItemProfit = sItemProfit.toArray(msItemProfit);
            msItemPurchase = sItemPurchase.toArray(msItemPurchase);
            msOrderID = sIDOrder.toArray(msOrderID);
            msItemID = sItemID.toArray(msItemID);
            msItemQty = sItemQty.toArray(msItemQty);

            AdapterNetProfit adapterNetProfit = new AdapterNetProfit(c, msDate, msItemName, msItemPrice, msItemProfit, msItemPurchase);

            lvHistory.setAdapter(adapterNetProfit);

            final String[] finalMsOrderID = msOrderID;
            final String[] finalMsItemPrice = msItemPrice;
            final String[] finalMsDate = msDate;
            String[] finalMsItemID = msItemID;
            String[] finalMsItemQty = msItemQty;
            lvHistory.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    if (!finalMsDate[position].equals("text")) {
                        DialogForm(c, a, finalMsItemID[position], finalMsItemQty[position]);
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void DialogForm(Context c, Activity a, String sItemID, String sItemQty) {
        AlertDialog.Builder dialog;
        LayoutInflater inflater;
        View dialogView;

        dialog = new AlertDialog.Builder(a);
        inflater = (LayoutInflater) c.getSystemService(LAYOUT_INFLATER_SERVICE);
        dialogView = inflater.inflate(R.layout.dialog_purchase, null);
        dialog.setView(dialogView);
        dialog.setCancelable(true);

        TextView tvGetPurchase = dialogView.findViewById(R.id.etGetPurchase);
        tvGetPurchase.setText("");

        dialog.setPositiveButton("SUBMIT", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Calendar cal = Calendar.getInstance();
                final int iDay = cal.get(Calendar.DAY_OF_MONTH);
                final int iMonth = cal.get(Calendar.MONTH);
                final int iYear = cal.get(Calendar.YEAR);
                SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
                Date date = null;
                try {
                    date = format.parse((iYear + "-" + (iMonth + 1) + "-" + iDay));
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                String sDate = format.format(date);

                ArrayList<String> itemid = new ArrayList<String>();
                ArrayList<Integer> itemqty = new ArrayList<Integer>();
                ArrayList<Integer> itemprice = new ArrayList<Integer>();
                ArrayList<String> itemunitmeasure = new ArrayList<String>();

                itemid.add(sItemID);
                itemqty.add(ConvertToInt(sItemQty));
                itemprice.add(ConvertToInt(tvGetPurchase.getText().toString()));
                itemunitmeasure.add("");


                String[] msitemid = new String[itemid.size()];
                Integer[] msitemqty = new Integer[itemqty.size()];
                Integer[] msitemprice = new Integer[itemprice.size()];
                String[] msitemunitmeasure = new String[itemunitmeasure.size()];
                msitemid = itemid.toArray(msitemid);
                msitemqty = itemqty.toArray(msitemqty);
                msitemprice = itemprice.toArray(msitemprice);
                msitemunitmeasure = itemunitmeasure.toArray(msitemunitmeasure);

                JsonStocks jsonStocks = new JsonStocks("", "stockin", sDate, "QuickInputStock", "", "", msitemid, msitemqty, msitemprice, msitemunitmeasure);
                Gson gson = new Gson();
                InputStock(c, gson.toJson(jsonStocks));
                dialog.dismiss();
            }
        });

        dialog.setNegativeButton("CANCEL", new DialogInterface.OnClickListener() {

            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    public void InputStock(Context c, final String sData){
        Gson gson = new Gson();
        JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "details.ks"), JsonDataArray.class);
        final JsonDetails jsonDetails = gson.fromJson(jsonDataArray.data[0], JsonDetails.class);
        StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JsonStockInResult jsonStockInResult = gson.fromJson(response, JsonStockInResult.class);
                            if (jsonStockInResult.state.equals("success")) {
                                DeleteFile(c, "stockinput.ks");
                                GetDataAll(c);
                            } else {
                                Toast.makeText(c, response, Toast.LENGTH_LONG).show();
                                progressDialog.dismiss();
                            }
                        } catch (Exception e) {
                            Toast.makeText(c, "Internet Error!", Toast.LENGTH_LONG).show();
                            e.printStackTrace();
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(c, error.getMessage(), Toast.LENGTH_SHORT).show();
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
        Volley.newRequestQueue(c).add(request);
    }

    public void GetDataAll(Context c) {
        Gson gson = new Gson();
        JsonDataArray jsonDataArrayy = gson.fromJson(ReadFile(c, "details.ks"), JsonDataArray.class);
        final JsonDetails jsonDetails = gson.fromJson(jsonDataArrayy.data[0], JsonDetails.class);
        StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        JsonReadData jsonReadData = gson.fromJson(response, JsonReadData.class);
                        JsonDataArray jsonDataArray = new JsonDataArray(jsonReadData.transactions);
                        WriteFile(c,"transactions.ks", gson.toJson(jsonDataArray));
                        jsonDataArray = new JsonDataArray(jsonReadData.items);
                        WriteFile(c,"items.ks", gson.toJson(jsonDataArray));
                        jsonDataArray = new JsonDataArray(jsonReadData.details);
                        WriteFile(c,"details.ks", gson.toJson(jsonDataArray));
                        jsonDataArray = new JsonDataArray(jsonReadData.stocks);
                        WriteFile(c,"stocks.ks", gson.toJson(jsonDataArray));
                        jsonDataArray = new JsonDataArray(jsonReadData.staffs);
                        WriteFile(c,"staffs.ks", gson.toJson(jsonDataArray));
                        jsonDataArray = new JsonDataArray(jsonReadData.expenses);
                        WriteFile(c,"expenses.ks", gson.toJson(jsonDataArray));
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(c, error.getMessage(), Toast.LENGTH_SHORT).show();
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
        Volley.newRequestQueue(c).add(request);
    }

    public void SetAdapterSalesList(final Context c, final Activity a, ListView listView, String SDate, String sDateType) {
        try {

            Gson gson = new Gson();

            final ArrayList<String> sDate = new ArrayList<String>();
            ArrayList<String> sItemName = new ArrayList<String>();
            ArrayList<String> sItemPrice = new ArrayList<String>();
            ArrayList<String> sItemDisc = new ArrayList<String>();
            ArrayList<String> sItemDiscTotal = new ArrayList<String>();
            ArrayList<String> sItemTotal = new ArrayList<String>();
            ArrayList<String> sIDOrder = new ArrayList<String>();

            JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "transactions.ks"), JsonDataArray.class);
            int iTotal = 0;
            for (int i = jsonDataArray.data.length - 1; i >= 0; i--) {
                JsonTransaction jsonTransaction = gson.fromJson(jsonDataArray.data[i], JsonTransaction.class);

                SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
                SimpleDateFormat fmtEqualDaily = new SimpleDateFormat("dd MMMM yyyy");
                SimpleDateFormat fmtEqualMonthly = new SimpleDateFormat("MMMM yyyy");
                SimpleDateFormat fmtEqualYearly = new SimpleDateFormat("yyyy");
                Date datee = fmt.parse(jsonTransaction.date);
                SimpleDateFormat fmtOut = new SimpleDateFormat("dd MMMM yyyy, EEEE");

                String sDateFilterHistory = "";
                if (sDateType.equals("Daily")) {
                    sDateFilterHistory = fmtEqualDaily.format(datee);
                }
                if (sDateType.equals("Monthly")) {
                    sDateFilterHistory = fmtEqualMonthly.format(datee);
                }
                if (sDateType.equals("Yearly")) {
                    sDateFilterHistory = fmtEqualYearly.format(datee);
                }


                if (sDateFilterHistory.equals(SDate)) {
                    if (jsonTransaction.status.equals("paid")) {
                        for (int ii = 0; ii < jsonTransaction.itemid.length; ii++) {
                            int iSales = jsonTransaction.itemprice[ii] * jsonTransaction.itemqty[ii];
                            int iDisc = 0;
                            String sDisc = "";
                            if (jsonTransaction.itemdisc[ii] > 100) {
                                iDisc = jsonTransaction.itemdisc[ii];
                                iSales -= iDisc;
                                sDisc = MakeIDR(iDisc);
                            } else {
                                iDisc = CalculateDisc(jsonTransaction.itemdisc[ii], (jsonTransaction.itemprice[ii] * jsonTransaction.itemqty[ii]));
                                iSales -= iDisc;
                                sDisc = "%" + jsonTransaction.itemdisc[ii];
                            }
                            sDate.add(sDateFilterHistory + ", " + jsonTransaction.orderid + ", " + jsonTransaction.orderrn);
                            sItemName.add(jsonTransaction.itemname[ii] + " x " + jsonTransaction.itemqty[ii] + jsonTransaction.unitmeasure[ii]);
                            sItemPrice.add(MakeIDR(jsonTransaction.itemprice[ii] * jsonTransaction.itemqty[ii]));
                            sItemDisc.add("Discount (" + sDisc + ") ");
                            sItemDiscTotal.add(MakeIDR(iDisc));
                            sItemTotal.add(MakeIDR(iSales));
                            iTotal += iSales;
                        }
                    }
                }
            }

            sDate.add("text");
            sItemName.add("Total Sales");
            sItemPrice.add(MakeIDR(iTotal));
            sItemDisc.add("");
            sItemDiscTotal.add("");
            sItemTotal.add("");

            String[] msDate = new String[sDate.size()];
            String[] msItemName = new String[sItemName.size()];
            String[] msItemPrice = new String[sItemPrice.size()];
            String[] msItemDisc = new String[sItemDisc.size()];
            String[] msItemDiscTotal = new String[sItemDiscTotal.size()];
            String[] msItemTotal = new String[sItemTotal.size()];
            String[] msOrderID = new String[sIDOrder.size()];
            msDate = sDate.toArray(msDate);
            msItemName = sItemName.toArray(msItemName);
            msItemPrice = sItemPrice.toArray(msItemPrice);
            msItemDisc = sItemDisc.toArray(msItemDisc);
            msItemDiscTotal = sItemDiscTotal.toArray(msItemDiscTotal);
            msItemTotal = sItemTotal.toArray(msItemTotal);
            msOrderID = sIDOrder.toArray(msOrderID);

            AdapterSalesList adapterSalesList = new AdapterSalesList(c, msDate, msItemName, msItemPrice, msItemTotal, msItemDiscTotal, msItemDisc);

            listView.setAdapter(adapterSalesList);

            final String[] finalMsDate = msDate;
            final String[] finalMsOrderID = msOrderID;
            final String[] finalMsItemPrice = msItemPrice;
            listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    if (!finalMsDate[position].equals("text")) {
                        Intent intent = new Intent(c, HistoryDetailsActivity.class);
                        intent.putExtra("com.kason.pos:IDOrder", finalMsOrderID[position]);
                        intent.putExtra("com.kason.pos:sGrandTotal", finalMsItemPrice[position]);
                        intent.putExtra("com.kason.pos:sOrigin", "admin");
                        a.startActivity(intent);
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void SetAdapterExpensesList(final Context c, final Activity a, ListView listView, String SDate, String sDateType) {
        try {

            Gson gson = new Gson();

            ArrayList<String> sID = new ArrayList<String>();
            ArrayList<String> sStatus = new ArrayList<String>();
            ArrayList<String> sDate = new ArrayList<String>();
            ArrayList<String> sName = new ArrayList<String>();
            ArrayList<String> sPrice = new ArrayList<String>();
            ArrayList<String> sNotes = new ArrayList<String>();

            JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "expenses.ks"), JsonDataArray.class);
            int iTotal = 0;
            for (int i = jsonDataArray.data.length - 1; i >= 0; i--) {
                JsonExpenses jsonExpenses = gson.fromJson(jsonDataArray.data[i], JsonExpenses.class);

                SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
                SimpleDateFormat fmtEqualDaily = new SimpleDateFormat("dd MMMM yyyy");
                SimpleDateFormat fmtEqualMonthly = new SimpleDateFormat("MMMM yyyy");
                SimpleDateFormat fmtEqualYearly = new SimpleDateFormat("yyyy");
                Date datee = fmt.parse(jsonExpenses.date);
                SimpleDateFormat fmtOut = new SimpleDateFormat("dd MMMM yyyy, EEEE");

                String sDateFilterHistory = "";
                if (sDateType.equals("Daily")) {
                    sDateFilterHistory = fmtEqualDaily.format(datee);
                }
                if (sDateType.equals("Monthly")) {
                    sDateFilterHistory = fmtEqualMonthly.format(datee);
                }
                if (sDateType.equals("Yearly")) {
                    sDateFilterHistory = fmtEqualYearly.format(datee);
                }


                if (sDateFilterHistory.equals(SDate)) {
                    sID.add(jsonExpenses.id);
                    sStatus.add(jsonExpenses.status);
                    sDate.add(jsonExpenses.date);
                    sName.add(jsonExpenses.name);
                    sPrice.add("-" + MakeIDR(jsonExpenses.price));
                    sNotes.add(jsonExpenses.notes);
                    iTotal += jsonExpenses.price;
                }
            }

            sID.add("");
            sName.add("Total Expense");
            sPrice.add(MakeIDR(iTotal));
            sStatus.add("");
            sDate.add("text");
            sNotes.add("");

            String[] msID = new String[sID.size()];
            String[] msStatus = new String[sStatus.size()];
            String[] msDate = new String[sDate.size()];
            String[] msName = new String[sName.size()];
            String[] msPrice = new String[sPrice.size()];
            String[] msNotes = new String[sNotes.size()];
            msID = sID.toArray(msID);
            msStatus = sStatus.toArray(msStatus);
            msDate = sDate.toArray(msDate);
            msName = sName.toArray(msName);
            msPrice = sPrice.toArray(msPrice);
            msNotes = sNotes.toArray(msNotes);

            AdapterExpensesList adapterExpensesList = new AdapterExpensesList(c, msDate, msStatus, msName, msPrice, msNotes);

            listView.setAdapter(adapterExpensesList);

            final String[] finalMsDate = msDate;
            final String[] finalMsID = msID;
            listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    if (!finalMsDate[position].equals("text")) {
                        Intent intent = new Intent(c, ExpenseViewActivity.class);
                        intent.putExtra("com.kason.pos:sID", finalMsID[position]);
                        a.startActivity(intent);
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void InputSI(Context c, String sItemID, int iPrice, int iQty) {
        try {
            Gson gson = new Gson();
            if (CheckFile(c, "stockinput.ks")) {
                String[] sReadFile = ReadFile(c, "stockinput.ks").split("\n");
                String sDataSI = "";
                JsonStockItem jsonStockItem = new JsonStockItem(sItemID, iPrice, iQty, GetUnitMeasure(c, sItemID));
                String JsonEnc = gson.toJson(jsonStockItem);
                sDataSI += JsonEnc + "\n";
                for (int i = 0; i < sReadFile.length; i++) {
                    sDataSI += sReadFile[i] + "\n";
                }
                WriteFile(c, "stockinput.ks", sDataSI);
            } else {
                String sDataSI = "";
                JsonStockItem jsonStockItem = new JsonStockItem(sItemID, iPrice, iQty, GetUnitMeasure(c, sItemID));
                String JsonEnc = gson.toJson(jsonStockItem);
                sDataSI = JsonEnc + "\n";
                WriteFile(c, "stockinput.ks", sDataSI);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void DeleteSavelist(Context c, String savelistname) {
        try {
            Gson gson = new Gson();
            if (CheckFile(c,"savelist.ks")) {
                String[] sReadFile = ReadFile(c,"savelist.ks").split("\n");
                String sDataSL = "";

                for (int i = 0; i < sReadFile.length; i++) {
                    JsonSaveList jsonSaveList = gson.fromJson(sReadFile[i], JsonSaveList.class);
                    if (!jsonSaveList.savelistname.equals(savelistname)) {
                        sDataSL += sReadFile[i] + "\n";
                    }
                }
                WriteFile(c, "savelist.ks", sDataSL);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String GetGTTotal(Context c) {
        int iGrandTotal = 0;
        int iTax = 0;
        int iService = 0;
        try {
            Gson gson = new Gson();
            if (CheckFile(c, "grandtotal.ks")) {
                String[] sReadGT = ReadFile(c,"grandtotal.ks").split("\n");
                for (int i = 0; i < sReadGT.length; i++) {
                    JsonReadGrandTotal jsonReadGrandTotal = gson.fromJson(sReadGT[i], JsonReadGrandTotal.class);
                    if (jsonReadGrandTotal.itemdiscount > 0) {
                        int iDiscount = 0;
                        if (jsonReadGrandTotal.itemdiscount < 100) {
                            double d = Double.valueOf(jsonReadGrandTotal.itemprice * jsonReadGrandTotal.qty) * (Double.valueOf(jsonReadGrandTotal.itemdiscount) / 100.00);
                            iDiscount = (int) d;
                        } else {
                            iDiscount = jsonReadGrandTotal.itemdiscount;
                        }
                        iGrandTotal += (jsonReadGrandTotal.itemprice * jsonReadGrandTotal.qty);
                        iGrandTotal -= iDiscount;
                    } else {
                        iGrandTotal += (jsonReadGrandTotal.itemprice * jsonReadGrandTotal.qty);
                    }
                }

                JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "details.ks"), JsonDataArray.class);
                JsonDetails jsonDetails = gson.fromJson(jsonDataArray.data[0], JsonDetails.class);
                if (jsonDetails.shopservice != 0) {
                    double d = Double.valueOf(iGrandTotal) * (Double.valueOf(jsonDetails.shopservice) / 100.00);
                    int iServiceDouble = (int) d;
                    iService = iServiceDouble;
                }
                if (jsonDetails.shoptax != 0) {
                    double d = Double.valueOf(iGrandTotal + iService) * (Double.valueOf(jsonDetails.shoptax)  / 100.00);
                    int iTaxDouble = (int) d;
                    iTax = iTaxDouble;
                }
                iGrandTotal = iGrandTotal + iService + iTax;

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MakeIDR(iGrandTotal);
    }

    public String GetSLTotal(Context c, String savelistname) {
        int iGrandTotal = 0;
        int iTax = 0;
        int iService = 0;
        try {
            Gson gson = new Gson();

            if (CheckFile(c, "savelist.ks")) {
                String[] sReadSL = ReadFile(c,"savelist.ks").split("\n");
                for (int i = 0; i < sReadSL.length; i++) {
                    JsonSaveList jsonSaveList = gson.fromJson(sReadSL[i], JsonSaveList.class);
                    for (int ii = 0; ii < jsonSaveList.itemid.length; ii++) {
                        if (jsonSaveList.itemdiscount[ii] > 0) {
                            int iDiscount = 0;
                            if (jsonSaveList.itemdiscount[ii] < 100) {
                                double d = Double.valueOf(jsonSaveList.itemprice[ii] * jsonSaveList.qty[ii]) * (Double.valueOf(jsonSaveList.itemdiscount[ii]) / 100.00);
                                iDiscount = (int) d;
                            } else {
                                iDiscount = jsonSaveList.itemdiscount[ii];
                            }
                            iGrandTotal += (jsonSaveList.itemprice[ii] * jsonSaveList.qty[ii]);
                            iGrandTotal -= iDiscount;
                        } else {
                            iGrandTotal += (jsonSaveList.itemprice[ii] * jsonSaveList.qty[ii]);
                        }
                    }
                }

                JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "details.ks"), JsonDataArray.class);
                JsonDetails jsonDetails = gson.fromJson(jsonDataArray.data[0], JsonDetails.class);
                if (jsonDetails.shopservice != 0) {
                    double d = Double.valueOf(iGrandTotal) * (Double.valueOf(jsonDetails.shopservice) / 100.00);
                    int iServiceDouble = (int) d;
                    iService = iServiceDouble;
                }
                if (jsonDetails.shoptax != 0) {
                    double d = Double.valueOf(iGrandTotal + iService) * (Double.valueOf(jsonDetails.shoptax)  / 100.00);
                    int iTaxDouble = (int) d;
                    iTax = iTaxDouble;
                }
                iGrandTotal = iGrandTotal + iService + iTax;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MakeIDR(iGrandTotal);
    }

    public void SetAdapterBasketItem(Context c, ListView lv, Activity a, Button btnPay) {
        Gson gson = new Gson();
        ArrayList<String> sName = new ArrayList<String>();
        ArrayList<String> sQty = new ArrayList<String>();
        ArrayList<String> sPrice = new ArrayList<String>();
        ArrayList<String> sNotes = new ArrayList<String>();
        ArrayList<String> sDiscount = new ArrayList<String>();
        final ArrayList<String> sItemName = new ArrayList<String>();

        int iGrandTotal = 0;
        int iService = 0;
        int iTax = 0;

        int iServiceValue = 0;
        int iTaxValue = 0;

        try {
            if (CheckFile(c, "grandtotal.ks")) {
                String[] sReadGT = ReadFile(c,"grandtotal.ks").split("\n");
                for (int i = 0; i < sReadGT.length; i++) {
                    JsonReadGrandTotal jsonReadGrandTotal = gson.fromJson(sReadGT[i], JsonReadGrandTotal.class);

                    sName.add(jsonReadGrandTotal.itemname);
                    sQty.add(MakeIDR(jsonReadGrandTotal.itemprice) +  " x " + jsonReadGrandTotal.qty + jsonReadGrandTotal.itemunit);
                    sPrice.add(MakeIDR(jsonReadGrandTotal.itemprice * jsonReadGrandTotal.qty));
                    sNotes.add(jsonReadGrandTotal.itemnote);

                    if (jsonReadGrandTotal.itemdiscount < 100) {
                        double d = (double) (jsonReadGrandTotal.itemprice * jsonReadGrandTotal.qty) * ((double) jsonReadGrandTotal.itemdiscount / 100.00);
                        int iDiscount = (int) d;
                        sDiscount.add(jsonReadGrandTotal.itemdiscount + "%:-" + MakeIDR(iDiscount));
                    } else {
                        sDiscount.add(MakeIDR(jsonReadGrandTotal.itemdiscount) + ":-" + MakeIDR(jsonReadGrandTotal.itemdiscount));
                    }

                    iGrandTotal += jsonReadGrandTotal.itemprice * jsonReadGrandTotal.qty;

                    sItemName.add(jsonReadGrandTotal.itemname);


                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "details.ks"), JsonDataArray.class);
            JsonShopInfo jsonShopInfo = gson.fromJson(jsonDataArray.data[0], JsonShopInfo.class);
            if (jsonShopInfo.shopservice != 0) {
                double d = (double) iGrandTotal * ((double) jsonShopInfo.shopservice / 100.00);
                int iServiceDouble = (int) d;
                iService = iServiceDouble;
            }
            if (jsonShopInfo.shoptax != 0) {
                double d = (double) (iGrandTotal + iService) * ((double) jsonShopInfo.shoptax / 100.00);
                int iTaxDouble = (int) d;
                iTax = iTaxDouble;
            }
            iServiceValue = jsonShopInfo.shopservice;
            iTaxValue = jsonShopInfo.shoptax;

        } catch (Exception e) {
            e.printStackTrace();
        }

//        if (iServiceValue != 0) {
//            sName.add("Service");
//            sQty.add("Service (" + iServiceValue + "%)");
//            sPrice.add("Rp " + String.format("%,d", Long.parseLong(String.valueOf(iService))));
//            sNotes.add("");
//            sDiscount.add("Rp 0");
//        }
//
//        if (iServiceValue != 0) {
//            sName.add("Tax");
//            sQty.add("Tax (" + iTaxValue + "%)");
//            sPrice.add("Rp " + String.format("%,d", Long.parseLong(String.valueOf(iTax))));
//            sNotes.add("");
//            sDiscount.add("Rp 0");
//        }

        String[] msName = new String[sName.size()];
        String[] msQty = new String[sQty.size()];
        String[] msPrice = new String[sPrice.size()];
        String[] msNotes = new String[sNotes.size()];
        String[] msDiscount = new String[sDiscount.size()];

        msName = sName.toArray(msName);
        msQty = sQty.toArray(msQty);
        msPrice = sPrice.toArray(msPrice);
        msNotes = sNotes.toArray(msNotes);
        msDiscount = sDiscount.toArray(msDiscount);

        AdapterBasketItem adapterBasketItem = new AdapterBasketItem(c, msName, msQty, msPrice, msNotes, msDiscount);
        lv.setAdapter(adapterBasketItem);

        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(c, EditItemActivity.class);
                intent.putExtra("com.kason.pos:Origin", "grandtotal");
                intent.putExtra("com.kason.pos:ItemName", sItemName.get(position));
                intent.putExtra("com.kason.pos:sSavelistName", "");
                a.startActivity(intent);
            }
        });
        GetButtonPayTablet(c, a, btnPay);
    }

    public void GetButtonPayTablet(Context c, Activity a, Button btnPay) {
        btnPay.setText("Pay " + GetGTTotal(c));
        btnPay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (ConvertToInt(GetGTTotal(c)) != 0) {
                    LayoutInflater inflater = (LayoutInflater) c.getSystemService(LAYOUT_INFLATER_SERVICE);
                    View popupView = inflater.inflate(R.layout.activity_payment_option, null);
                    int width = LinearLayout.LayoutParams.WRAP_CONTENT;
                    int height = LinearLayout.LayoutParams.WRAP_CONTENT;
                    boolean focusable = true;
                    final PopupWindow popupWindow = new PopupWindow(popupView, width, height, focusable);
                    popupWindow.setBackgroundDrawable(new ColorDrawable(Color.WHITE));
                    popupWindow.showAtLocation(view, Gravity.CENTER, 0, 0);
                    popupView.setOnTouchListener(new View.OnTouchListener() {
                        @Override
                        public boolean onTouch(View v, MotionEvent event) {
                            popupWindow.dismiss();
                            return true;
                        }
                    });
                    dimBehind(popupWindow);
                    SetActivityPaymentOption(c, a, popupView, popupWindow, GetGTTotal(c), "tablet", "tablet", "");

                    TextView tvPayOption = popupView.findViewById(R.id.tvPayOption);
                    EditText etOOCash = popupView.findViewById(R.id.etOOCash);
                    EditText etOOCardName = popupView.findViewById(R.id.etOOCardName);
                    tvPayOption.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            String sPayment = "";
                            String sPaymentAmount = "";
                            String sService = "";
                            try {
                                showPDialog(c, "Memproses data mu harap tunggu!");
                                Gson gson = new Gson();
                                if (CheckFile(c, "paymethod.ks")) {
                                    JsonPayMethod jsonPayMethod = gson.fromJson(ReadFile(c, "paymethod.ks"), JsonPayMethod.class);
                                    sPayment = jsonPayMethod.sPayment;
                                    sPaymentAmount = jsonPayMethod.sPaymentAmount;
                                    sService = jsonPayMethod.sService;
                                }
                                int sStateService = 0;
                                JsonSetting jsonSetting = gson.fromJson(ReadFile(c,"setup.ks"), JsonSetting.class);
                                if (jsonSetting.setService.equals("yes")) {
                                    if (sService.isEmpty()) {
                                        sStateService = 1;
                                    }
                                }
                                if (sStateService == 0) {
                                    if (sPayment.equals("Cash")) {
                                        etOOCash.setText(MakeIDR(ConvertToInt(etOOCash.getText().toString())));
                                        AddPayMethod(c, sPayment, etOOCash.getText().toString(), sService);
                                        int iCashNow = ConvertToInt(etOOCash.getText().toString());
                                        int iGrandTotalint = ConvertToInt(GetGTTotal(c));
                                        if (iCashNow >= iGrandTotalint) {
                                            ProcessTransaction(c, a,GetTransaction(c, "grandtotal", ""), "grandtotal", "", GetGTTotal(c), progressDialog, popupWindow);
                                        } else {
                                            progressDialog.dismiss();
                                            Toast.makeText(c, "Cash must be greater than Grand Total", Toast.LENGTH_SHORT).show();
                                        }
                                    }

                                    if (sPayment.equals("Card")) {
                                        if (!etOOCardName.getText().toString().isEmpty()) {
                                            AddPayMethod(c, sPayment, etOOCardName.getText().toString(), sService);
                                            ProcessTransaction(c, a,GetTransaction(c, "grandtotal", ""), "grandtotal", "", GetGTTotal(c), progressDialog, popupWindow);
                                        } else {
                                            progressDialog.dismiss();
                                            Toast.makeText(c, "Please fill bank name!", Toast.LENGTH_SHORT).show();
                                        }
                                    }

                                    if (sPayment.equals("GoFood")) {
                                        ProcessTransaction(c, a,GetTransaction(c, "grandtotal", ""), "grandtotal", "", GetGTTotal(c), progressDialog, popupWindow);
                                    }

                                    if (sPayment.equals("GrabFood")) {
                                        ProcessTransaction(c, a,GetTransaction(c, "grandtotal", ""), "grandtotal", "", GetGTTotal(c), progressDialog, popupWindow);
                                    }

                                    if (sPayment.equals("Online Payment")) {
                                        ProcessTransaction(c, a,GetTransaction(c, "grandtotal", ""), "grandtotal", "", GetGTTotal(c), progressDialog, popupWindow);
                                    }

                                    if (sPayment.isEmpty()) {
                                        progressDialog.dismiss();
                                        Toast.makeText(c, "Select payment type!", Toast.LENGTH_SHORT).show();
                                    }
                                } else {
                                    progressDialog.dismiss();
                                    Toast.makeText(c, "Select service type!", Toast.LENGTH_SHORT).show();
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    });
                }
            }
        });
    }

    public static void dimBehind(PopupWindow popupWindow) {
        View container;
        if (popupWindow.getBackground() == null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M){
                container = (View) popupWindow.getContentView().getParent();
            } else {
                container = popupWindow.getContentView();
            }
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                container = (View) popupWindow.getContentView().getParent().getParent();
            } else {
                container = (View) popupWindow.getContentView().getParent();
            }
        }
        Context context = popupWindow.getContentView().getContext();
        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        WindowManager.LayoutParams p = (WindowManager.LayoutParams) container.getLayoutParams();
        p.flags = WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        p.dimAmount = 0.5f;
        wm.updateViewLayout(container, p);
    }

    public void SetActivityPaymentOption(Context c, Activity a, View v, PopupWindow popupWindow, String iGrandTotall, String sOriginn, String sOriginSourcee, String sSaveListt) {
        String iGrandTotal = iGrandTotall;
        String sOrigin = sOriginn;
        String sOriginSource = sOriginSourcee;
        String sSavelist = sSaveListt;

        EditText etOOCash;
        EditText etOOCardName;

        Button btnService1;
        Button btnService2;
        Button btnOOCash1;
        Button btnOOCash2;
        Button btnOOCard1;
        Button btnOOCard2;
        Button btnOOCard3;
        Button btnOOCard4;
        Button btnOOODGoFood;
        Button btnOOODGrabFood;
        Button btnOOOPKASONPay;
        Button btnOOOPOVO;
        Button btnOOOPGoPay;
        Button btnOOOPDana;

        ProgressDialog progressDialog;

        int iOnlineTax = 0;

        etOOCash = (EditText) v.findViewById(R.id.etOOCash);
        etOOCardName = (EditText) v.findViewById(R.id.etOOCardName);

        btnService1 = (Button) v.findViewById(R.id.btnService1);
        btnService2 = (Button) v.findViewById(R.id.btnService2);
        btnOOCash1 = (Button) v.findViewById(R.id.btnCash1);
        btnOOCash2 = (Button) v.findViewById(R.id.btnCash2);
        btnOOCard1 = (Button) v.findViewById(R.id.btnCard1);
        btnOOCard2 = (Button) v.findViewById(R.id.btnCard2);
        btnOOCard3 = (Button) v.findViewById(R.id.btnCard3);
        btnOOCard4 = (Button) v.findViewById(R.id.btnCard4);
        btnOOODGoFood = (Button) v.findViewById(R.id.btnOOODGofood);
        btnOOODGrabFood = (Button) v.findViewById(R.id.btnOOODGrabFood);
        btnOOOPKASONPay = (Button) v.findViewById(R.id.btnOOOPKASONPay);
        btnOOOPOVO = (Button) v.findViewById(R.id.btnOOOPOVO);
        btnOOOPGoPay = (Button) v.findViewById(R.id.btnOOOPGoPay);
        btnOOOPDana = (Button) v.findViewById(R.id.btnOOOPDana);

        ImageView ivBackOption = v.findViewById(R.id.ivBackOption);
        TextView tvGTOption = v.findViewById(R.id.tvGTOption);
        TextView tvPayOption = v.findViewById(R.id.tvPayOption);

        ivBackOption.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (sOrigin.equals("tablet")) {
                    popupWindow.dismiss();
                }
                if (sOrigin.equals("activityNav")  || sOrigin.equals("activityTablet")) {
                    ((AppCompatActivity) c.getApplicationContext()).finish();
                }
                if (sOrigin.equals("activityBasket")) {
                    Intent intent = new Intent(c.getApplicationContext(), BasketActivity.class);
                    a.startActivity(intent);
                    ((AppCompatActivity) a.getApplicationContext()).finish();
                }
                if (sOrigin.equals("activityDetails")) {
                    Intent intent = new Intent(c.getApplicationContext(), SavelistDetails.class);
                    intent.putExtra("com.kason.pos:sData", sSavelist);
                    a.startActivity(intent);
                    a.finish();
                }
            }
        });

        tvGTOption.setText(iGrandTotal);
        etOOCash.setHint(iGrandTotal);

        Gson gson = new Gson();
        JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c.getApplicationContext(), "details.ks"), JsonDataArray.class);
        JsonDetails jsonDetails = gson.fromJson(jsonDataArray.data[0], JsonDetails.class);

        GetButtonCash(iGrandTotal, btnOOCash1, btnOOCash2);

        try {

            btnOOODGoFood.setText("GO-FOOD (+" + jsonDetails.shoptaxonline + "%)");
            btnOOODGrabFood.setText("GRAB FOOD (+" + jsonDetails.shoptaxonline + "%)");
            iOnlineTax = jsonDetails.shoptaxonline;
        } catch (Exception e) {
            e.printStackTrace();
        }

        etOOCash.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                AddPayMethod(c, "Cash", "", "");
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                AddPayMethod(c, "Cash", "", "");
            }

            @Override
            public void afterTextChanged(Editable s) {
                AddPayMethod(c, "Cash", "", "");
            }
        });

        etOOCardName.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                AddPayMethod(c, "Card", "", "");
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                AddPayMethod(c, "Card", "", "");
            }

            @Override
            public void afterTextChanged(Editable s) {
                AddPayMethod(c, "Card", "", "");
            }
        });

        etOOCardName.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (hasFocus) {
                    AddPayMethod(c, "Card", "", "");
                } else {
                    AddPayMethod(c, "", "", "");
                }
            }
        });

        etOOCash.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (!hasFocus) {
                    if (!etOOCash.getText().toString().isEmpty()) {
                        AddPayMethod(c, "Cash", "", "");
                    }
                    etOOCash.setText(MakeIDR(ConvertToInt(etOOCash.getText().toString())));
                } else {
                    AddPayMethod(c, "Cash", "", "");
                }

            }
        });
        AddPayMethod(c, "", "", "");
        JsonPayMethod jsonPayMethod = gson.fromJson(ReadFile(c, "paymethod.ks"), JsonPayMethod.class);

        btnService1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ResetForm(jsonPayMethod.sService,btnService1,btnService2,etOOCash,btnOOCash1,btnOOCash2,etOOCardName,btnOOCard1,btnOOCard2,btnOOCard3,btnOOCard4,btnOOODGoFood,btnOOODGrabFood,btnOOOPKASONPay,btnOOOPOVO,btnOOOPGoPay,btnOOOPDana);
                btnService1.setBackgroundResource(R.drawable.button_login);
                btnService1.setTextColor(Color.WHITE);
                AddPayMethod(c, "", "", "Dine In");
            }
        });

        btnService2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ResetForm(jsonPayMethod.sService,btnService1,btnService2,etOOCash,btnOOCash1,btnOOCash2,etOOCardName,btnOOCard1,btnOOCard2,btnOOCard3,btnOOCard4,btnOOODGoFood,btnOOODGrabFood,btnOOOPKASONPay,btnOOOPOVO,btnOOOPGoPay,btnOOOPDana);
                btnService2.setBackgroundResource(R.drawable.button_login);
                btnService2.setTextColor(Color.WHITE);
                AddPayMethod(c, "", "", "Dine In");
            }
        });

        btnOOCash1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ResetForm( jsonPayMethod.sService,btnService1,btnService2,etOOCash,btnOOCash1,btnOOCash2,etOOCardName,btnOOCard1,btnOOCard2,btnOOCard3,btnOOCard4,btnOOODGoFood,btnOOODGrabFood,btnOOOPKASONPay,btnOOOPOVO,btnOOOPGoPay,btnOOOPDana);
                btnOOCash1.setBackgroundResource(R.drawable.button_login);
                btnOOCash1.setTextColor(Color.WHITE);
                etOOCash.setText(btnOOCash1.getText().toString());
                AddPayMethod(c, "Cash", btnOOCash1.getText().toString(), "");
            }
        });

        btnOOCash2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ResetForm( jsonPayMethod.sService,btnService1,btnService2,etOOCash,btnOOCash1,btnOOCash2,etOOCardName,btnOOCard1,btnOOCard2,btnOOCard3,btnOOCard4,btnOOODGoFood,btnOOODGrabFood,btnOOOPKASONPay,btnOOOPOVO,btnOOOPGoPay,btnOOOPDana);
                btnOOCash2.setBackgroundResource(R.drawable.button_login);
                btnOOCash2.setTextColor(Color.WHITE);
                etOOCash.setText(btnOOCash2.getText().toString());
                AddPayMethod(c, "Cash", btnOOCash2.getText().toString(), "");
            }
        });

        btnOOCard1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ResetForm( jsonPayMethod.sService,btnService1,btnService2,etOOCash,btnOOCash1,btnOOCash2,etOOCardName,btnOOCard1,btnOOCard2,btnOOCard3,btnOOCard4,btnOOODGoFood,btnOOODGrabFood,btnOOOPKASONPay,btnOOOPOVO,btnOOOPGoPay,btnOOOPDana);
                btnOOCard1.setBackgroundResource(R.drawable.button_login);
                btnOOCard1.setTextColor(Color.WHITE);
                AddPayMethod(c, "Card", btnOOCard1.getText().toString(), "");
            }
        });

        btnOOCard2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ResetForm( jsonPayMethod.sService,btnService1,btnService2,etOOCash,btnOOCash1,btnOOCash2,etOOCardName,btnOOCard1,btnOOCard2,btnOOCard3,btnOOCard4,btnOOODGoFood,btnOOODGrabFood,btnOOOPKASONPay,btnOOOPOVO,btnOOOPGoPay,btnOOOPDana);
                btnOOCard2.setBackgroundResource(R.drawable.button_login);
                btnOOCard2.setTextColor(Color.WHITE);
                AddPayMethod(c, "Card", btnOOCard2.getText().toString(), "");
            }
        });

        btnOOCard3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ResetForm( jsonPayMethod.sService,btnService1,btnService2,etOOCash,btnOOCash1,btnOOCash2,etOOCardName,btnOOCard1,btnOOCard2,btnOOCard3,btnOOCard4,btnOOODGoFood,btnOOODGrabFood,btnOOOPKASONPay,btnOOOPOVO,btnOOOPGoPay,btnOOOPDana);
                btnOOCard3.setBackgroundResource(R.drawable.button_login);
                btnOOCard3.setTextColor(Color.WHITE);
                AddPayMethod(c, "Card", btnOOCard3.getText().toString(), "");
            }
        });

        btnOOCard4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ResetForm( jsonPayMethod.sService,btnService1,btnService2,etOOCash,btnOOCash1,btnOOCash2,etOOCardName,btnOOCard1,btnOOCard2,btnOOCard3,btnOOCard4,btnOOODGoFood,btnOOODGrabFood,btnOOOPKASONPay,btnOOOPOVO,btnOOOPGoPay,btnOOOPDana);
                btnOOCard4.setBackgroundResource(R.drawable.button_login);
                btnOOCard4.setTextColor(Color.WHITE);
                AddPayMethod(c, "Card", btnOOCard4.getText().toString(), "");
            }
        });

        int finalIOnlineTax = iOnlineTax;
        btnOOODGoFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ResetForm( jsonPayMethod.sService,btnService1,btnService2,etOOCash,btnOOCash1,btnOOCash2,etOOCardName,btnOOCard1,btnOOCard2,btnOOCard3,btnOOCard4,btnOOODGoFood,btnOOODGrabFood,btnOOOPKASONPay,btnOOOPOVO,btnOOOPGoPay,btnOOOPDana);
                btnOOODGoFood.setBackgroundResource(R.drawable.button_login);
                btnOOODGoFood.setTextColor(Color.WHITE);
                AddPayMethod(c, "GoFood", String.valueOf(finalIOnlineTax), "");
            }
        });

        int finalIOnlineTax1 = iOnlineTax;
        btnOOODGrabFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ResetForm( jsonPayMethod.sService,btnService1,btnService2,etOOCash,btnOOCash1,btnOOCash2,etOOCardName,btnOOCard1,btnOOCard2,btnOOCard3,btnOOCard4,btnOOODGoFood,btnOOODGrabFood,btnOOOPKASONPay,btnOOOPOVO,btnOOOPGoPay,btnOOOPDana);
                btnOOODGrabFood.setBackgroundResource(R.drawable.button_login);
                btnOOODGrabFood.setTextColor(Color.WHITE);
                AddPayMethod(c, "GrabFood", String.valueOf(finalIOnlineTax), "");
            }
        });

        btnOOOPKASONPay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ResetForm( jsonPayMethod.sService,btnService1,btnService2,etOOCash,btnOOCash1,btnOOCash2,etOOCardName,btnOOCard1,btnOOCard2,btnOOCard3,btnOOCard4,btnOOODGoFood,btnOOODGrabFood,btnOOOPKASONPay,btnOOOPOVO,btnOOOPGoPay,btnOOOPDana);
                btnOOOPKASONPay.setBackgroundResource(R.drawable.button_login);
                btnOOOPKASONPay.setTextColor(Color.WHITE);
                AddPayMethod(c, "Online Payment", "KASON Pay", "");
                Intent intent = new Intent(c.getApplicationContext(), KASONPayActivity.class);
                intent.putExtra("com.kason.pos:sGrandTotal", String.valueOf(ConvertToInt(iGrandTotal)));
                c.getApplicationContext().startActivity(intent);
            }
        });

        btnOOOPOVO.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ResetForm( jsonPayMethod.sService,btnService1,btnService2,etOOCash,btnOOCash1,btnOOCash2,etOOCardName,btnOOCard1,btnOOCard2,btnOOCard3,btnOOCard4,btnOOODGoFood,btnOOODGrabFood,btnOOOPKASONPay,btnOOOPOVO,btnOOOPGoPay,btnOOOPDana);
                btnOOOPOVO.setBackgroundResource(R.drawable.button_login);
                btnOOOPOVO.setTextColor(Color.WHITE);
                AddPayMethod(c, "Online Payment", "OVO", "");
            }
        });

        btnOOOPGoPay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ResetForm( jsonPayMethod.sService,btnService1,btnService2,etOOCash,btnOOCash1,btnOOCash2,etOOCardName,btnOOCard1,btnOOCard2,btnOOCard3,btnOOCard4,btnOOODGoFood,btnOOODGrabFood,btnOOOPKASONPay,btnOOOPOVO,btnOOOPGoPay,btnOOOPDana);
                btnOOOPGoPay.setBackgroundResource(R.drawable.button_login);
                btnOOOPGoPay.setTextColor(Color.WHITE);
                AddPayMethod(c, "Online Payment", "GoPay", "");
            }
        });

        btnOOOPDana.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ResetForm( jsonPayMethod.sService,btnService1,btnService2,etOOCash,btnOOCash1,btnOOCash2,etOOCardName,btnOOCard1,btnOOCard2,btnOOCard3,btnOOCard4,btnOOODGoFood,btnOOODGrabFood,btnOOOPKASONPay,btnOOOPOVO,btnOOOPGoPay,btnOOOPDana);
                btnOOOPDana.setBackgroundResource(R.drawable.button_login);
                btnOOOPDana.setTextColor(Color.WHITE);
                AddPayMethod(c, "Online Payment", "Dana", "");
            }
        });

        LinearLayout llService = (LinearLayout) v.findViewById(R.id.llOptService);
        LinearLayout llCash = (LinearLayout) v.findViewById(R.id.llOptCash);
        LinearLayout llCard = (LinearLayout) v.findViewById(R.id.llOptCard);
        LinearLayout llDelivery = (LinearLayout) v.findViewById(R.id.llOptDelivery);
        LinearLayout llOnline = (LinearLayout) v.findViewById(R.id.llOptOnline);

        try {

            gson = new Gson();
            JsonSetting jsonSetting = gson.fromJson(ReadFile(c.getApplicationContext(),"setup.ks"), JsonSetting.class);
            if (jsonSetting.setService.equals("no")) {
                llService.getLayoutParams().height = 0;
            }
            if (jsonSetting.setCash.equals("no")) {
                llCash.getLayoutParams().height = 0;
            }
            if (jsonSetting.setCard.equals("no")) {
                llCard.getLayoutParams().height = 0;
            }
            if (jsonSetting.setDelivery.equals("no")) {
                llDelivery.getLayoutParams().height = 0;
            }
            if (jsonSetting.setOnline.equals("no")) {
                llOnline.getLayoutParams().height = 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String GetTransaction(Context c, String sOriginSource, String sSavelist) {
        Gson gson = new Gson();
        JsonPayMethod jsonPayMethod = gson.fromJson(ReadFile(c, "paymethod.ks"), JsonPayMethod.class);
        JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "details.ks"), JsonDataArray.class);
        JsonDetails jsonDetails = gson.fromJson(jsonDataArray.data[0], JsonDetails.class);
        JsonTransaction jsonTransaction = null;
        if (sOriginSource.equals("grandtotal")) {
            String[] ReadGT = ReadFile(c,"grandtotal.ks").split("\n");
            ArrayList<String> salMenuID = new ArrayList<String>();
            ArrayList<String> salMenuName = new ArrayList<String>();
            ArrayList<Integer> salMenuQty = new ArrayList<Integer>();
            ArrayList<String> salMenuNote = new ArrayList<String>();
            ArrayList<Integer> salMenuPrice = new ArrayList<Integer>();
            ArrayList<Integer> salMenuDiscount = new ArrayList<Integer>();
            ArrayList<String> salMenuUnit = new ArrayList<String>();
            ArrayList<String> salMenuSKU = new ArrayList<String>();
            ArrayList<String> salMenuCategory = new ArrayList<String>();
            for (String s : ReadGT) {
                JsonReadGrandTotal jsonReadGrandTotal = gson.fromJson(s, JsonReadGrandTotal.class);
                salMenuID.add(jsonReadGrandTotal.itemid);
                salMenuName.add(jsonReadGrandTotal.itemname);
                salMenuQty.add(jsonReadGrandTotal.qty);
                salMenuNote.add(jsonReadGrandTotal.itemnote);
                salMenuPrice.add(jsonReadGrandTotal.itemprice);
                salMenuDiscount.add(jsonReadGrandTotal.itemdiscount);
                salMenuUnit.add(jsonReadGrandTotal.itemunit);
                salMenuSKU.add(jsonReadGrandTotal.itemsku);
                salMenuCategory.add(jsonReadGrandTotal.itemcategory);
            }
            String[] saMenuID = new String[salMenuID.size()];
            String[] saMenuName = new String[salMenuName.size()];
            Integer[] saMenuQty = new Integer[salMenuQty.size()];
            String[] saMenuNote = new String[salMenuNote.size()];
            Integer[] saMenuPrice = new Integer[salMenuPrice.size()];
            Integer[] saMenuDiscount = new Integer[salMenuDiscount.size()];
            String[] saMenuUnit = new String[salMenuUnit.size()];
            String[] saMenuSKU = new String[salMenuSKU.size()];
            String[] saMenuCategory = new String[salMenuCategory.size()];

            saMenuID = salMenuID.toArray(saMenuID);
            saMenuName = salMenuName.toArray(saMenuName);
            saMenuQty = salMenuQty.toArray(saMenuQty);
            saMenuNote = salMenuNote.toArray(saMenuNote);
            saMenuPrice = salMenuPrice.toArray(saMenuPrice);
            saMenuDiscount = salMenuDiscount.toArray(saMenuDiscount);
            saMenuUnit = salMenuUnit.toArray(saMenuUnit);
            saMenuCategory = salMenuCategory.toArray(saMenuCategory);
            saMenuSKU = salMenuSKU.toArray(saMenuSKU);

            String sCustID = "";

            if (CheckFile(c, "customer.ks")) {
                JsonCustomer jsonCustomer = gson.fromJson(ReadFile(c,"customer.ks"), JsonCustomer.class);
                sCustID = jsonCustomer.idnumber;
            }

            jsonTransaction = new JsonTransaction(
                    "",
                    "",
                    "",
                    "",
                    jsonDetails.email,
                    jsonPayMethod.sService,
                    0,
                    "paid",
                    sCustID,
                    saMenuID,
                    saMenuName,
                    saMenuQty,
                    saMenuNote,
                    saMenuPrice,
                    saMenuDiscount,
                    saMenuUnit,
                    saMenuSKU,
                    saMenuCategory,
                    jsonPayMethod.sPayment,
                    jsonPayMethod.sPaymentAmount,
                    jsonDetails.shoptax,
                    jsonDetails.shopservice);
        }

        if (sOriginSource.equals("savelist")) {
            String[] ReadGT = ReadFile(c,"savelist.ks").split("\n");
            ArrayList<String> salMenuID = new ArrayList<String>();
            ArrayList<String> salMenuName = new ArrayList<String>();
            ArrayList<Integer> salMenuQty = new ArrayList<Integer>();
            ArrayList<String> salMenuNote = new ArrayList<String>();
            ArrayList<Integer> salMenuPrice = new ArrayList<Integer>();
            ArrayList<Integer> salMenuDiscount = new ArrayList<Integer>();
            ArrayList<String> salMenuUnit = new ArrayList<String>();
            ArrayList<String> salMenuSKU = new ArrayList<String>();
            ArrayList<String> salMenuCategory = new ArrayList<String>();
            for (int i = 0; i < ReadGT.length; i++) {
                JsonSaveList jsonSaveList = gson.fromJson(ReadGT[i], JsonSaveList.class);
                if (jsonSaveList.savelistname.equals(sSavelist)) {
                    for (int ii = 0; ii < jsonSaveList.itemid.length; ii++) {
                        salMenuID.add(jsonSaveList.itemid[ii]);
                        salMenuName.add(jsonSaveList.itemname[ii]);
                        salMenuQty.add(jsonSaveList.qty[ii]);
                        salMenuNote.add(jsonSaveList.itemnote[ii]);
                        salMenuPrice.add(jsonSaveList.itemprice[ii]);
                        salMenuDiscount.add(jsonSaveList.itemdiscount[ii]);
                        salMenuUnit.add(jsonSaveList.itemunit[ii]);
                        salMenuSKU.add(jsonSaveList.itemsku[ii]);
                        salMenuCategory.add(jsonSaveList.itemcategory[ii]);
                    }
                }
            }
            String[] saMenuID = new String[salMenuID.size()];
            String[] saMenuName = new String[salMenuName.size()];
            Integer[] saMenuQty = new Integer[salMenuQty.size()];
            String[] saMenuNote = new String[salMenuNote.size()];
            Integer[] saMenuPrice = new Integer[salMenuPrice.size()];
            Integer[] saMenuDiscount = new Integer[salMenuDiscount.size()];
            String[] saMenuUnit = new String[salMenuUnit.size()];
            String[] saMenuSKU = new String[salMenuSKU.size()];
            String[] saMenuCategory = new String[salMenuCategory.size()];

            saMenuID = salMenuID.toArray(saMenuID);
            saMenuName = salMenuName.toArray(saMenuName);
            saMenuQty = salMenuQty.toArray(saMenuQty);
            saMenuNote = salMenuNote.toArray(saMenuNote);
            saMenuPrice = salMenuPrice.toArray(saMenuPrice);
            saMenuDiscount = salMenuDiscount.toArray(saMenuDiscount);
            saMenuUnit = salMenuUnit.toArray(saMenuUnit);
            saMenuCategory = salMenuCategory.toArray(saMenuCategory);

            String sCustID = "";

            if (CheckFile(c,"customer.ks")) {
                JsonCustomer jsonCustomer = gson.fromJson(ReadFile(c,"customer.ks"), JsonCustomer.class);
                sCustID = jsonCustomer.idnumber;
            }

            jsonTransaction = new JsonTransaction(
                    "",
                    "",
                    "",
                    "",
                    jsonDetails.email,
                    jsonPayMethod.sService,
                    0,
                    "paid",
                    sCustID,
                    saMenuID,
                    saMenuName,
                    saMenuQty,
                    saMenuNote,
                    saMenuPrice,
                    saMenuDiscount,
                    saMenuUnit,
                    saMenuSKU,
                    saMenuCategory,
                    jsonPayMethod.sPayment,
                    jsonPayMethod.sPaymentAmount,
                    jsonDetails.shoptax,
                    jsonDetails.shopservice);
        }

        return gson.toJson(jsonTransaction);
    }

    public void ProcessTransaction(Context c, Activity a, final String data, String sOriginSource, String sSavelist, String iGrandTotal, ProgressDialog dialogOption, PopupWindow popupWindow) {
        Gson gson = new Gson();
        JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "details.ks"), JsonDataArray.class);
        JsonDetails jsonDetails = gson.fromJson(jsonDataArray.data[0], JsonDetails.class);
        StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JsonTrscResult jsonTrscResult = gson.fromJson(response, JsonTrscResult.class);
                            JsonTransaction jsonTransaction = gson.fromJson(data, JsonTransaction.class);
                            JsonSetting jsonSetting = gson.fromJson(ReadFile(c, "setup.ks"), JsonSetting.class);
                            jsonTransaction.date = jsonTrscResult.date;
                            jsonTransaction.time = jsonTrscResult.time;
                            jsonTransaction.orderid = jsonTrscResult.orderid;
                            jsonTransaction.orderrn = jsonTrscResult.orderrn;

                            if (jsonTrscResult.state.equals("success")) {
                                if (sOriginSource.equals("grandtotal")) {
                                    if (CheckFile(c, "grandtotal.ks")) {
                                        DeleteFile(c, "grandtotal.ks");
                                        DeleteFile(c, "customer.ks");
                                    }
                                }

                                if (sOriginSource.equals("savelist")) {
                                    DeleteSavelist(c, sSavelist);
                                }


                                JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "transactions.ks"), JsonDataArray.class);
                                ArrayList<String> dataList = new ArrayList<String>();
                                for (int i = 0; i < jsonDataArray.data.length; i++) {
                                    dataList.add(jsonDataArray.data[i]);
                                }
                                dataList.add(gson.toJson(jsonTransaction));
                                String[] datalistarray = new String[dataList.size()];
                                datalistarray = dataList.toArray(datalistarray);
                                jsonDataArray = new JsonDataArray(datalistarray);

                                WriteFile(c,"transactions.ks", gson.toJson(jsonDataArray));

                                dialogOption.dismiss();
                                if (jsonSetting.setDeviceType.equals("phone")) {
                                    Intent intent = new Intent(c, PaymentSuccessActivity.class);
                                    intent.putExtra("com.kason.pos:sDataTransaction", gson.toJson(jsonTransaction));
                                    intent.putExtra("com.kason.pos:sDataTransactionGT", iGrandTotal);
                                    a.startActivity(intent);
                                    a.finish();
                                } else {
                                    popupWindow.dismiss();
                                    ListView lvBasket = a.findViewById(R.id.lvBasketItem);
                                    Button btnPay = a.findViewById(R.id.btnPay);
                                    SetAdapterBasketItem(c,lvBasket, a, btnPay);
                                    LayoutInflater inflater = (LayoutInflater) c.getSystemService(LAYOUT_INFLATER_SERVICE);
                                    View popupView = inflater.inflate(R.layout.activity_payment_success, null);
                                    int width = LinearLayout.LayoutParams.WRAP_CONTENT;
                                    int height = LinearLayout.LayoutParams.WRAP_CONTENT;
                                    boolean focusable = true;
                                    final PopupWindow popupWindow = new PopupWindow(popupView, width, height, focusable);
                                    popupWindow.setBackgroundDrawable(new ColorDrawable(Color.WHITE));
                                    popupWindow.showAtLocation(a.findViewById(android.R.id.content).getRootView(), Gravity.CENTER, 0, 0);
                                    popupView.setOnTouchListener(new View.OnTouchListener() {
                                        @Override
                                        public boolean onTouch(View v, MotionEvent event) {
                                            popupWindow.dismiss();
                                            return true;
                                        }
                                    });
                                    dimBehind(popupWindow);
                                    setPaymentSuccess(c,a,popupView,popupWindow,gson.toJson(jsonTransaction),iGrandTotal);
                                }

                            } else {
                                Toast.makeText(c, response, Toast.LENGTH_LONG).show();
                                dialogOption.setMessage(response);
                            }
                        } catch (Exception e) {
                            Toast.makeText(c, response, Toast.LENGTH_LONG).show();
                            e.printStackTrace();
                            dialogOption.setMessage(response);
                        }
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(c, "Tidak ada koneksi internet", Toast.LENGTH_LONG).show();
                dialogOption.dismiss();

            }
        }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String,String> params = new HashMap<>();
                params.put("state", "inputtransaction");
                params.put("email", jsonDetails.email);
                params.put("password", jsonDetails.password);
                params.put("data", data);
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
        Volley.newRequestQueue(c).add(request);
    }

    public void AddPayMethod(Context c,String sPayment, String sPaymentAmount, String sService) {
        Gson gson = new Gson();
        if (CheckFile(c, "paymethod.ks")) {
            JsonPayMethod jsonPayMethod = gson.fromJson(ReadFile(c, "paymethod.ks"), JsonPayMethod.class);
            if (!sPayment.isEmpty()) {
                jsonPayMethod.sPayment = sPayment;
            }
            if (!sPaymentAmount.isEmpty()) {
                jsonPayMethod.sPaymentAmount = sPaymentAmount;
            }
            if (!sService.isEmpty()) {
                jsonPayMethod.sService = sService;
            }
            WriteFile(c, "paymethod.ks", gson.toJson(jsonPayMethod));
        } else {
            JsonPayMethod jsonPayMethod = new JsonPayMethod(sPayment, sPaymentAmount, sService);
            WriteFile(c, "paymethod.ks", gson.toJson(jsonPayMethod));
        }
    }

    public void setPaymentSuccess(Context c, Activity a, View v, PopupWindow popupWindow, String sTransaction, String sTransactionGT) {
        try {
            Gson gson = new Gson();
            JsonTransaction jsonTransaction = gson.fromJson(sTransaction, JsonTransaction.class);

            TextView etChange = (TextView) v.findViewById(R.id.tvPaymentChange);
            TextView etGrandTotal = (TextView) v.findViewById(R.id.tvPaymentGT);

            if (jsonTransaction.paymenttype.equals("Cash")) {
                int iPayCash = ConvertToInt(jsonTransaction.paymentamount);
                int iPayChange = iPayCash - ConvertToInt(sTransactionGT);
                if (iPayChange > 0) {
                    etChange.setText(MakeIDR(iPayChange));
                } else {
                    etChange.setText("No Change");
                }
                etGrandTotal.setText("Grand Total " + sTransactionGT);
            }

            if (jsonTransaction.paymenttype.equals("Card")) {
                etChange.setText("Paid by " + jsonTransaction.paymentamount);
                etGrandTotal.setText("Grand Total " + sTransactionGT);
            }

            if (jsonTransaction.paymenttype.equals("Online Payment")) {
                etChange.setText("Paid by " + jsonTransaction.paymentamount);
                etGrandTotal.setText("Grand Total " + sTransactionGT);
            }

            if (jsonTransaction.paymenttype.equals("GoFood")) {
                int iGrandTotalint = ConvertToInt(sTransactionGT);
                int iTaxOnline = 0;
                double d = (double) (iGrandTotalint) * (Double.parseDouble(jsonTransaction.paymentamount) / 100.00);
                iTaxOnline = (int) d;
                iGrandTotalint += iTaxOnline;
                etChange.setText("Paid by Go-Food");
                etGrandTotal.setText("Grand Total " + MakeIDR(iGrandTotalint));
            }

            if (jsonTransaction.paymenttype.equals("GrabFood")) {
                int iGrandTotalint = ConvertToInt(sTransactionGT);
                int iTaxOnline = 0;
                double d = (double) (iGrandTotalint) * (Double.parseDouble(jsonTransaction.paymentamount) / 100.00);
                iTaxOnline = (int) d;
                iGrandTotalint += iTaxOnline;
                etChange.setText("Paid by Grab Food");
                etGrandTotal.setText("Grand Total " + MakeIDR(iGrandTotalint));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        Button btnPrint = (Button) v.findViewById(R.id.btnPrint);
        Button btnNext = (Button) v.findViewById(R.id.btnNext);

        btnNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                popupWindow.dismiss();
            }
        });

        btnPrint.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    Gson gson = new Gson();
                    Boolean sLogo;
                    JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "details.ks"), JsonDataArray.class);
                    final JsonDetails jsonDetails = gson.fromJson(jsonDataArray.data[0], JsonDetails.class);
                    final JsonSetting jsonSetting = gson.fromJson(ReadFile(c, "setup.ks"), JsonSetting.class);
                    final JsonTransaction jsonTransaction = gson.fromJson(sTransaction, JsonTransaction.class);
                    if (jsonSetting.setPrinter.isEmpty()) {
                        Toast.makeText(c, "Printer bluetooth belum di pilih, silahkan pilih di setting!", Toast.LENGTH_LONG).show();
                    } else {
                        Bitmap bmp = null;
                        Bitmap newbmp = null;
                        sLogo = false;

                        if (!jsonDetails.shoplogo.isEmpty()) {
                            sLogo = true;
                            byte[] decodedString = Base64.decode(jsonDetails.shoplogo, Base64.DEFAULT);
                            bmp = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                            newbmp = bmp.createScaledBitmap(bmp, 400, 140, false);
                        }

                        BluetoothAdapter btAdapter = BluetoothAdapter.getDefaultAdapter();
                        BluetoothDevice mBtDevice = null;
                        Set<BluetoothDevice> pairedDevice = btAdapter.getBondedDevices();
                        if (pairedDevice.size() > 0) {
                            for (BluetoothDevice pairedDev : pairedDevice) {
                                if (pairedDev.getName().equals(jsonSetting.setPrinter)) {
                                    mBtDevice = pairedDev;
                                    break;
                                }
                            }
                        }
                        final KSPrint mPrinter = new KSPrint(mBtDevice);
                        final Bitmap finalNewbmp = newbmp;
                        Boolean finalSLogo = sLogo;
                        mPrinter.connectPrinter(new KSPrint.PrinterConnectListener() {
                            @Override
                            public void onConnected() {
                                int iStatePrint = 0;
                                int iGrandTotal = 0;
                                int iService = 0;
                                int iTax = 0;
                                int iTaxOnline = 0;
                                int iTotalQty = 0;

                                if (finalSLogo) {
                                    mPrinter.printImage(finalNewbmp);
                                }
                                mPrinter.setAlign(KSPrint.ALIGN_CENTER);
                                mPrinter.printText(jsonDetails.shopname);
                                mPrinter.addNewLine();
                                mPrinter.printText(jsonDetails.shopaddress + ", " + jsonDetails.shopcity + ", " + jsonDetails.shopprovince + ", " + jsonDetails.shopstate + ", " + jsonDetails.shopzipcode);
                                mPrinter.addNewLine();
                                mPrinter.printText(jsonDetails.shopphone);
                                mPrinter.addNewLine();
                                mPrinter.printLine();
                                mPrinter.addNewLine();
                                mPrinter.printText(mPrinter.printLeftRight(jsonTransaction.date, jsonTransaction.time));
                                mPrinter.addNewLine();
                                mPrinter.printText(mPrinter.printLeftRight("Recipt Number", jsonTransaction.orderrn));
                                mPrinter.addNewLine();
                                mPrinter.printText(mPrinter.printLeftRight("ID Order", jsonTransaction.orderid));
                                mPrinter.addNewLine();
                                mPrinter.printText(mPrinter.printLeftRight("Cashier", jsonTransaction.cashier));
                                mPrinter.addNewLine();
                                mPrinter.printLine();
                                mPrinter.addNewLine();

                                if (!jsonTransaction.custid.isEmpty()) {
                                    mPrinter.printText("Customer : " + jsonTransaction.custid);
                                    mPrinter.addNewLine();
                                    iStatePrint = 1;
                                }
                                if (!jsonTransaction.service.isEmpty()) {
                                    if (jsonSetting.setService.equals("yes")) {
                                        mPrinter.printText("Service : " + jsonTransaction.service);
                                        mPrinter.addNewLine();
                                        iStatePrint = 1;
                                    }
                                }
                                if (jsonSetting.setQueue.equals("yes")) {
                                    mPrinter.printText("Queue no : " + jsonTransaction.queue);
                                    mPrinter.addNewLine();
                                    iStatePrint = 1;
                                }
                                if (iStatePrint == 1) {
                                    mPrinter.printLine();
                                    mPrinter.addNewLine();
                                }
                                for (int i = 0; i < jsonTransaction.itemname.length; i++) {
                                    mPrinter.setAlign(KSPrint.ALIGN_LEFT);
                                    mPrinter.printText(jsonTransaction.itemname[i]);
                                    mPrinter.addNewLine();
                                    mPrinter.printText(mPrinter.printLeftRight(MakeIDR(jsonTransaction.itemprice[i]) + " x " + jsonTransaction.itemqty[i] + jsonTransaction.unitmeasure[i], MakeIDR(jsonTransaction.itemprice[i] * jsonTransaction.itemqty[i])));
                                    mPrinter.addNewLine();
                                    if (!jsonTransaction.itemnote[i].isEmpty()) {
                                        mPrinter.printText(jsonTransaction.itemnote[i]);
                                        mPrinter.addNewLine();
                                    }
                                    iGrandTotal += jsonTransaction.itemprice[i] * jsonTransaction.itemqty[i];
                                    int iDiscount = 0;
                                    if (jsonTransaction.itemdisc[i] < 100) {
                                        if (!jsonTransaction.itemdisc[i].equals(0)) {
                                            double d = (double) (jsonTransaction.itemprice[i] * jsonTransaction.itemqty[i]) * (Double.valueOf(jsonTransaction.itemdisc[i]) / 100.00);
                                            iDiscount = (int) d;
                                            mPrinter.printText(mPrinter.printLeftRight("Discount (" + jsonTransaction.itemdisc[i] + "%)", "-" + MakeIDR(iDiscount)));
                                            mPrinter.addNewLine();
                                            iGrandTotal -= iDiscount;
                                        }
                                    } else {
                                        iDiscount = jsonTransaction.itemdisc[i];
                                        mPrinter.printText(mPrinter.printLeftRight("Discount ", "-" + MakeIDR(jsonTransaction.itemdisc[i])));
                                        mPrinter.addNewLine();
                                        iGrandTotal -= iDiscount;
                                    }
                                    iTotalQty += jsonTransaction.itemqty[i];
                                }
                                mPrinter.printLine();
                                mPrinter.addNewLine();
                                int iState = 0;
                                mPrinter.printText(mPrinter.printLeftRight("Total Qty", iTotalQty + " pcs"));
                                mPrinter.addNewLine();
                                mPrinter.printText(mPrinter.printLeftRight("Total", MakeIDR(iGrandTotal)));
                                mPrinter.addNewLine();
                                if (jsonTransaction.storeservice != 0) {
                                    double d = (double) iGrandTotal * ((double) jsonTransaction.storeservice / 100.00);
                                    iService = (int) d;
                                    mPrinter.printText(mPrinter.printLeftRight("Service (" + jsonTransaction.storeservice + "%)", MakeIDR(iService)));
                                    mPrinter.addNewLine();
                                    iState = 1;
                                }
                                if (jsonTransaction.storetax != 0) {
                                    double d = (double) (iGrandTotal + iService) * ((double) jsonTransaction.storetax / 100.00);
                                    iTax = (int) d;
                                    mPrinter.printText(mPrinter.printLeftRight("Tax (" + jsonTransaction.storetax + "%)", MakeIDR(iTax)));
                                    mPrinter.addNewLine();
                                    iState = 1;
                                }
                                if (jsonTransaction.paymenttype.equals("GoFood")) {
                                    double d = (double) (iGrandTotal + iService + iTax) * (Double.parseDouble(jsonTransaction.paymentamount) / 100.00);
                                    iTaxOnline = (int) d;
                                    mPrinter.printText(mPrinter.printLeftRight("Go-Food Tax (" + jsonTransaction.paymentamount + "%)", MakeIDR(iTaxOnline)));
                                    mPrinter.addNewLine();
                                    iState = 1;
                                }
                                if (jsonTransaction.paymenttype.equals("GrabFood")) {
                                    double d = (double) (iGrandTotal + iService + iTax) * (Double.parseDouble(jsonTransaction.paymentamount) / 100.00);
                                    iTaxOnline = (int) d;
                                    mPrinter.printText(mPrinter.printLeftRight("Grab Food Tax (" + jsonTransaction.paymentamount + "%)", MakeIDR(iTaxOnline)));
                                    mPrinter.addNewLine();
                                    iState = 1;
                                }
                                if (iState == 1) {
                                    mPrinter.printText(mPrinter.printLeftRight("Grand Total", MakeIDR(iGrandTotal + iService + iTax + iTaxOnline)));
                                    mPrinter.addNewLine();
                                    mPrinter.printLine();
                                    mPrinter.addNewLine();
                                }

                                if (jsonTransaction.paymenttype.equals("Cash")) {
                                    mPrinter.printText(mPrinter.printLeftRight("Cash", MakeIDR(ConvertToInt(jsonTransaction.paymentamount))));
                                    mPrinter.addNewLine();
                                    int iPaymentAmount = ConvertToInt(jsonTransaction.paymentamount);
                                    if (iPaymentAmount > iGrandTotal) {
                                        int iChange = iPaymentAmount - (iGrandTotal + iService + iTax + iTaxOnline);
                                        mPrinter.printText(mPrinter.printLeftRight("Change", MakeIDR(iChange)));
                                        mPrinter.addNewLine();
                                    }
                                }

                                if (jsonTransaction.paymenttype.equals("Card")) {
                                    mPrinter.printText(mPrinter.printLeftRight("Card", jsonTransaction.paymentamount));
                                    mPrinter.addNewLine();
                                }

                                if (jsonTransaction.paymenttype.equals("GoFood")) {
                                    mPrinter.printText(mPrinter.printLeftRight("Online Delivery", "Go-Food"));
                                    mPrinter.addNewLine();
                                }

                                if (jsonTransaction.paymenttype.equals("GrabFood")) {
                                    mPrinter.printText(mPrinter.printLeftRight("Online Delivery", "Grab Food"));
                                    mPrinter.addNewLine();
                                }

                                if (jsonTransaction.paymenttype.equals("Online Payment")) {
                                    mPrinter.printText(mPrinter.printLeftRight("Online Payment", jsonTransaction.paymentamount));
                                    mPrinter.addNewLine();
                                }
                                mPrinter.addNewLines(2);
                                mPrinter.setAlign(KSPrint.ALIGN_CENTER);
                                mPrinter.printText(jsonDetails.shopnote);
                                mPrinter.addNewLines(3);
                                mPrinter.finish();
                            }

                            @Override
                            public void onFailed() {
                                Toast.makeText(c, "Gagal koneksi ke bluetooth printer", Toast.LENGTH_LONG).show();
                            }
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                popupWindow.dismiss();
            }
        });
    }

    public void ResetForm(
            String sService,
            Button btnService1,
            Button btnService2,
            EditText etOOCash,
            Button btnOOCash1,
            Button btnOOCash2,
            EditText etOOCardName,
            Button btnOOCard1,
            Button btnOOCard2,
            Button btnOOCard3,
            Button btnOOCard4,
            Button btnOOODGoFood,
            Button btnOOODGrabFood,
            Button btnOOOPKASONPay,
            Button btnOOOPOVO,
            Button btnOOOPGoPay,
            Button btnOOOPDana
    ) {
        if (sService.isEmpty()) {
            btnService1.setTextColor(Color.BLACK);
            btnService2.setTextColor(Color.BLACK);
            btnService1.setBackgroundResource(R.drawable.button_disc2);
            btnService2.setBackgroundResource(R.drawable.button_disc2);
        }

        etOOCash.setText("");
        btnOOCash1.setBackgroundResource(R.drawable.button_disc2);
        btnOOCash2.setBackgroundResource(R.drawable.button_disc4);
        etOOCardName.setText("");
        btnOOCard1.setBackgroundResource(R.drawable.button_disc2);
        btnOOCard2.setBackgroundResource(R.drawable.button_disc3);
        btnOOCard3.setBackgroundResource(R.drawable.button_disc3);
        btnOOCard4.setBackgroundResource(R.drawable.button_disc4);
        btnOOODGoFood.setBackgroundResource(R.drawable.button_qty1);
        btnOOODGrabFood.setBackgroundResource(R.drawable.button_qty3);
        btnOOOPKASONPay.setBackgroundResource(R.drawable.button_qty1);
        btnOOOPOVO.setBackgroundResource(R.drawable.button_qty2);
        btnOOOPGoPay.setBackgroundResource(R.drawable.button_qty2);
        btnOOOPDana.setBackgroundResource(R.drawable.button_qty3);

        btnOOCash1.setTextColor(Color.BLACK);
        btnOOCash2.setTextColor(Color.BLACK);
        btnOOCard1.setTextColor(Color.BLACK);
        btnOOCard2.setTextColor(Color.BLACK);
        btnOOCard3.setTextColor(Color.BLACK);
        btnOOCard4.setTextColor(Color.BLACK);
        btnOOODGoFood.setTextColor(Color.BLACK);
        btnOOODGrabFood.setTextColor(Color.BLACK);
        btnOOOPKASONPay.setTextColor(Color.BLACK);
        btnOOOPOVO.setTextColor(Color.BLACK);
        btnOOOPGoPay.setTextColor(Color.BLACK);
        btnOOOPDana.setTextColor(Color.BLACK);
    }

    public void ResetFormService(
            String sPayment,
            String sService,
            Button btnService1,
            Button btnService2,
            EditText etOOCash,
            Button btnOOCash1,
            Button btnOOCash2,
            EditText etOOCardName,
            Button btnOOCard1,
            Button btnOOCard2,
            Button btnOOCard3,
            Button btnOOCard4,
            Button btnOOODGoFood,
            Button btnOOODGrabFood,
            Button btnOOOPKASONPay,
            Button btnOOOPOVO,
            Button btnOOOPGoPay,
            Button btnOOOPDana
            ) {
        if (sPayment.isEmpty()) {
            if (sService.isEmpty()) {
                btnService1.setTextColor(Color.BLACK);
                btnService2.setTextColor(Color.BLACK);
                btnService1.setBackgroundResource(R.drawable.button_disc2);
                btnService2.setBackgroundResource(R.drawable.button_disc2);
            }

            etOOCash.setText("");
            btnOOCash1.setBackgroundResource(R.drawable.button_disc2);
            btnOOCash2.setBackgroundResource(R.drawable.button_disc4);
            etOOCardName.setText("");
            btnOOCard1.setBackgroundResource(R.drawable.button_disc2);
            btnOOCard2.setBackgroundResource(R.drawable.button_disc3);
            btnOOCard3.setBackgroundResource(R.drawable.button_disc3);
            btnOOCard4.setBackgroundResource(R.drawable.button_disc4);
            btnOOODGoFood.setBackgroundResource(R.drawable.button_qty1);
            btnOOODGrabFood.setBackgroundResource(R.drawable.button_qty3);
            btnOOOPKASONPay.setBackgroundResource(R.drawable.button_qty1);
            btnOOOPOVO.setBackgroundResource(R.drawable.button_qty2);
            btnOOOPGoPay.setBackgroundResource(R.drawable.button_qty2);
            btnOOOPDana.setBackgroundResource(R.drawable.button_qty3);

            btnOOCash1.setTextColor(Color.BLACK);
            btnOOCash2.setTextColor(Color.BLACK);
            btnOOCard1.setTextColor(Color.BLACK);
            btnOOCard2.setTextColor(Color.BLACK);
            btnOOCard3.setTextColor(Color.BLACK);
            btnOOCard4.setTextColor(Color.BLACK);
            btnOOODGoFood.setTextColor(Color.BLACK);
            btnOOODGrabFood.setTextColor(Color.BLACK);
            btnOOOPKASONPay.setTextColor(Color.BLACK);
            btnOOOPOVO.setTextColor(Color.BLACK);
            btnOOOPGoPay.setTextColor(Color.BLACK);
            btnOOOPDana.setTextColor(Color.BLACK);
        } else {
            btnService1.setTextColor(Color.BLACK);
            btnService2.setTextColor(Color.BLACK);
            btnService1.setBackgroundResource(R.drawable.button_disc2);
            btnService2.setBackgroundResource(R.drawable.button_disc2);
        }
    }

    public void GetButtonCash(String iPrice, Button btnOOCash1, Button btnOOCash2) {
        btnOOCash1.setText(iPrice);
        if (ConvertToInt(iPrice) <= 5000) {
            btnOOCash2.setText("Rp 5.000");
            return;
        }
        if (ConvertToInt(iPrice) <= 10000) {
            btnOOCash2.setText("Rp 10.000");
            return;
        }
        if (ConvertToInt(iPrice) <= 20000) {
            btnOOCash2.setText("Rp 20.000");
            return;
        }
        if (ConvertToInt(iPrice) <= 30000) {
            btnOOCash2.setText("Rp 30.000");
            return;
        }
        if (ConvertToInt(iPrice) <= 40000) {
            btnOOCash2.setText("Rp 40.000");
            return;
        }
        if (ConvertToInt(iPrice) <= 50000) {
            btnOOCash2.setText("Rp 50.000");
            return;
        }
        if (ConvertToInt(iPrice) <= 60000) {
            btnOOCash2.setText("Rp 60.000");
            return;
        }
        if (ConvertToInt(iPrice) <= 70000) {
            btnOOCash2.setText("Rp 70.000");
            return;
        }
        if (ConvertToInt(iPrice) <= 80000) {
            btnOOCash2.setText("Rp 80.000");
            return;
        }
        if (ConvertToInt(iPrice) <= 90000) {
            btnOOCash2.setText("Rp 90.000");
            return;
        }
        if (ConvertToInt(iPrice) <= 100000) {
            btnOOCash2.setText("Rp 100.000");
            return;
        }
        if (ConvertToInt(iPrice) <= 150000) {
            btnOOCash2.setText("Rp 150.000");
            return;
        }
        if (ConvertToInt(iPrice) <= 200000) {
            btnOOCash2.setText("Rp 200.000");
            return;
        }
        if (ConvertToInt(iPrice) <= 300000) {
            btnOOCash2.setText("Rp 300.000");
            return;
        }
        if (ConvertToInt(iPrice) <= 400000) {
            btnOOCash2.setText("Rp 400.000");
            return;
        }
        if (ConvertToInt(iPrice) <= 500000) {
            btnOOCash2.setText("Rp 500.000");
            return;
        }
        if (ConvertToInt(iPrice) <= 600000) {
            btnOOCash2.setText("Rp 600.000");
            return;
        }
        if (ConvertToInt(iPrice) <= 700000) {
            btnOOCash2.setText("Rp 700.000");
            return;
        }
        if (ConvertToInt(iPrice) <= 800000) {
            btnOOCash2.setText("Rp 800.000");
            return;
        }
        if (ConvertToInt(iPrice) <= 900000) {
            btnOOCash2.setText("Rp 900.000");
            return;
        }
        if (ConvertToInt(iPrice) <= 1000000) {
            btnOOCash2.setText("Rp 1.000.000");
            return;
        }

        if (ConvertToInt(iPrice) <= 2000000) {
            btnOOCash2.setText("Rp 2.000.000");
            return;
        }

        if (ConvertToInt(iPrice) <= 3000000) {
            btnOOCash2.setText("Rp 3.000.000");
            return;
        }

        if (ConvertToInt(iPrice) <= 4000000) {
            btnOOCash2.setText("Rp 4.000.000");
            return;
        }

        if (ConvertToInt(iPrice) <= 5000000) {
            btnOOCash2.setText("Rp 5.000.000");
            return;
        }

        if (ConvertToInt(iPrice) <= 6000000) {
            btnOOCash2.setText("Rp 6.000.000");
            return;
        }

        if (ConvertToInt(iPrice) <= 7000000) {
            btnOOCash2.setText("Rp 7.000.000");
            return;
        }

        if (ConvertToInt(iPrice) <= 8000000) {
            btnOOCash2.setText("Rp 8.000.000");
            return;
        }

        if (ConvertToInt(iPrice) <= 9000000) {
            btnOOCash2.setText("Rp 9.000.000");
            return;
        }

        if (ConvertToInt(iPrice) <= 10000000) {
            btnOOCash2.setText("Rp 10.000.000");
            return;
        }
    }

    public void SetAdapterItemMenu(final Context c, ListView lv, int iCount, String sCategory, String sFind, final boolean sGT, final boolean sSL, final String sSLName) {
        Gson gson = new Gson();
        KSFnc ksFnc = new KSFnc();

        JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(c, "items.ks"), JsonDataArray.class);
        ArrayList<String> sID = new ArrayList<String>();
        ArrayList<String> sName = new ArrayList<String>();
        ArrayList<String> sPrice = new ArrayList<String>();
        ArrayList<String> sImage = new ArrayList<String>();
        ArrayList<String> sStock = new ArrayList<String>();
        ArrayList<String> sSKU = new ArrayList<>();

        int iMax = 0;
        for (int i = 0; i < jsonDataArray.data.length; i++) {
            JsonItems jsonItems = gson.fromJson(jsonDataArray.data[i], JsonItems.class);
            if (jsonItems.showed.equals("yes")) {
                if (iMax < iCount) {
                    int iState = 0;
                    if (!sFind.isEmpty()) {
                        if (jsonItems.name.toLowerCase().contains(sFind.toLowerCase())) {
                            sID.add(jsonItems.id);
                            sName.add(jsonItems.name);
                            sPrice.add(ksFnc.MakeIDR(jsonItems.price));
                            sImage.add(jsonItems.image);
                            sStock.add(jsonItems.stocks + " " + jsonItems.unitmeasure);
                            sSKU.add(jsonItems.sku);
                            iMax += 1;
                        }
                        if (jsonItems.barcode.equals(sFind)) {
                            sID.add(jsonItems.id);
                            sName.add(jsonItems.name);
                            sPrice.add(ksFnc.MakeIDR(jsonItems.price));
                            sImage.add(jsonItems.image);
                            sStock.add(jsonItems.stocks + " " + jsonItems.unitmeasure);
                            sSKU.add(jsonItems.sku);
                            iMax += 1;
                        }
                        iState = 1;
                    } else {
                        if (!sCategory.isEmpty()) {
                            if (!sCategory.equals("All category")) {
                                if (jsonItems.category.equals(sCategory)) {
                                    sID.add(jsonItems.id);
                                    sName.add(jsonItems.name);
                                    sPrice.add(ksFnc.MakeIDR(jsonItems.price));
                                    sImage.add(jsonItems.image);
                                    sStock.add(jsonItems.stocks + " " + jsonItems.unitmeasure);
                                    sSKU.add(jsonItems.sku);
                                    iMax += 1;
                                }
                                iState = 1;
                            }
                        }
                    }

                    if (iState == 0) {
                        sID.add(jsonItems.id);
                        sName.add(jsonItems.name);
                        sPrice.add(MakeIDR(jsonItems.price));
                        sImage.add(jsonItems.image);
                        sStock.add(jsonItems.stocks + " " + jsonItems.unitmeasure);
                        sSKU.add(jsonItems.sku);
                        iMax += 1;
                    }
                }
            }
        }

        String[] msID = new String[sID.size()];
        String[] msName = new String[sName.size()];
        String[] msPrice = new String[sPrice.size()];
        String[] msImage = new String[sImage.size()];
        String[] msStock = new String[sStock.size()];
        String[] msSKU = new String[sSKU.size()];
        msID = sID.toArray(msID);
        msName = sName.toArray(msName);
        msPrice = sPrice.toArray(msPrice);
        msImage = sImage.toArray(msImage);
        msStock = sStock.toArray(msStock);
        msSKU = sSKU.toArray(msSKU);

        Parcelable state = lv.onSaveInstanceState();
        AdapterItemMenu adapterItemMenu = new AdapterItemMenu(c, msImage, msName, msPrice, msStock, msSKU);
        lv.setAdapter(adapterItemMenu);

        final String[] finalMsID = msID;
        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (sGT) {
                    InputGT(c, finalMsID[position]);
                }
                if (sSL) {
                    InputSL(c, finalMsID[position], sSLName);
                }
            }
        });
        lv.onRestoreInstanceState(state);
    }

    public void SetAdapterItemTablet(final Context c, Activity a, ListView lvItem, ListView lvBasket, Button btnPay, int iCount, String sCategory, String sFind) {
        Gson gson = new Gson();
        KSFnc ksFnc = new KSFnc();

        SetAdapterBasketItem(c, lvBasket, a, btnPay);
        JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(c, "items.ks"), JsonDataArray.class);
        ArrayList<String> sID = new ArrayList<String>();
        ArrayList<String> sName = new ArrayList<String>();
        ArrayList<String> sPrice = new ArrayList<String>();
        ArrayList<String> sImage = new ArrayList<String>();
        ArrayList<String> sStock = new ArrayList<String>();
        ArrayList<String> sSKU = new ArrayList<>();

        int iMax = 0;
        for (int i = 0; i < jsonDataArray.data.length; i++) {
            JsonItems jsonItems = gson.fromJson(jsonDataArray.data[i], JsonItems.class);
            if (jsonItems.showed.equals("yes")) {
                if (iMax < iCount) {
                    int iState = 0;
                    if (!sFind.isEmpty()) {
                        if (jsonItems.name.toLowerCase().contains(sFind.toLowerCase())) {
                            sID.add(jsonItems.id);
                            sName.add(jsonItems.name);
                            sPrice.add(ksFnc.MakeIDR(jsonItems.price));
                            sImage.add(jsonItems.image);
                            sStock.add(jsonItems.stocks + " " + jsonItems.unitmeasure);
                            sSKU.add(jsonItems.sku);
                            iMax += 1;
                        }
                        if (jsonItems.barcode.equals(sFind)) {
                            sID.add(jsonItems.id);
                            sName.add(jsonItems.name);
                            sPrice.add(ksFnc.MakeIDR(jsonItems.price));
                            sImage.add(jsonItems.image);
                            sStock.add(jsonItems.stocks + " " + jsonItems.unitmeasure);
                            sSKU.add(jsonItems.sku);
                            iMax += 1;
                        }
                        iState = 1;
                    } else {
                        if (!sCategory.isEmpty()) {
                            if (!sCategory.equals("All category")) {
                                if (jsonItems.category.equals(sCategory)) {
                                    sID.add(jsonItems.id);
                                    sName.add(jsonItems.name);
                                    sPrice.add(ksFnc.MakeIDR(jsonItems.price));
                                    sImage.add(jsonItems.image);
                                    sStock.add(jsonItems.stocks + " " + jsonItems.unitmeasure);
                                    sSKU.add(jsonItems.sku);
                                    iMax += 1;
                                }
                                iState = 1;
                            }
                        }
                    }

                    if (iState == 0) {
                        sID.add(jsonItems.id);
                        sName.add(jsonItems.name);
                        sPrice.add(MakeIDR(jsonItems.price));
                        sImage.add(jsonItems.image);
                        sStock.add(jsonItems.stocks + " " + jsonItems.unitmeasure);
                        sSKU.add(jsonItems.sku);
                        iMax += 1;
                    }
                }
            }
        }

        String[] msID = new String[sID.size()];
        String[] msName = new String[sName.size()];
        String[] msPrice = new String[sPrice.size()];
        String[] msImage = new String[sImage.size()];
        String[] msStock = new String[sStock.size()];
        String[] msSKU = new String[sSKU.size()];
        msID = sID.toArray(msID);
        msName = sName.toArray(msName);
        msPrice = sPrice.toArray(msPrice);
        msImage = sImage.toArray(msImage);
        msStock = sStock.toArray(msStock);
        msSKU = sSKU.toArray(msSKU);

        Parcelable state = lvItem.onSaveInstanceState();
        AdapterItemMenu adapterItemMenu = new AdapterItemMenu(c, msImage, msName, msPrice, msStock, msSKU);
        lvItem.setAdapter(adapterItemMenu);

        final String[] finalMsID = msID;
        lvItem.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                InputGT(c, finalMsID[position]);
                SetAdapterBasketItem(c, lvBasket, a, btnPay);
            }
        });
        lvItem.onRestoreInstanceState(state);
    }

    public void SetAdapterItemInv(final Context c, final Activity a, ListView lv, int iCount, String sCategory, String sFind) {
        Gson gson = new Gson();
        KSFnc ksFnc = new KSFnc();

        JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(c, "items.ks"), JsonDataArray.class);
        ArrayList<String> sID = new ArrayList<String>();
        ArrayList<String> sName = new ArrayList<String>();
        ArrayList<String> sPrice = new ArrayList<String>();
        ArrayList<String> sImage = new ArrayList<String>();
        ArrayList<String> sStock = new ArrayList<String>();
        ArrayList<String> sSKU = new ArrayList<>();

        int iMax = 0;
        for (int i = 0; i < jsonDataArray.data.length; i++) {
            JsonItems jsonItems = gson.fromJson(jsonDataArray.data[i], JsonItems.class);
            if (jsonItems.showed.equals("yes")) {
                if (iMax < iCount) {
                    int iState = 0;
                    if (!sFind.isEmpty()) {
                        if (jsonItems.name.toLowerCase().contains(sFind.toLowerCase())) {
                            sID.add(jsonItems.id);
                            sName.add(jsonItems.name);
                            sPrice.add(ksFnc.MakeIDR(jsonItems.price));
                            sImage.add(jsonItems.image);
                            sStock.add(jsonItems.stocks + " " + jsonItems.unitmeasure);
                            sSKU.add(jsonItems.sku);
                            iMax += 1;
                        }
                        if (jsonItems.barcode.equals(sFind)) {
                            sID.add(jsonItems.id);
                            sName.add(jsonItems.name);
                            sPrice.add(ksFnc.MakeIDR(jsonItems.price));
                            sImage.add(jsonItems.image);
                            sStock.add(jsonItems.stocks + " " + jsonItems.unitmeasure);
                            sSKU.add(jsonItems.sku);
                            iMax += 1;
                        }
                        iState = 1;
                    } else {
                        if (!sCategory.isEmpty()) {
                            if (!sCategory.equals("All category")) {
                                if (jsonItems.category.equals(sCategory)) {
                                    sID.add(jsonItems.id);
                                    sName.add(jsonItems.name);
                                    sPrice.add(ksFnc.MakeIDR(jsonItems.price));
                                    sImage.add(jsonItems.image);
                                    sStock.add(jsonItems.stocks + " " + jsonItems.unitmeasure);
                                    sSKU.add(jsonItems.sku);
                                    iMax += 1;
                                }
                                iState = 1;
                            }
                        }
                    }

                    if (iState == 0) {
                        sID.add(jsonItems.id);
                        sName.add(jsonItems.name);
                        sPrice.add(MakeIDR(jsonItems.price));
                        sImage.add(jsonItems.image);
                        sStock.add(jsonItems.stocks + " " + jsonItems.unitmeasure);
                        sSKU.add(jsonItems.sku);
                        iMax += 1;
                    }
                }
            }
        }

        String[] msID = new String[sID.size()];
        String[] msName = new String[sName.size()];
        String[] msPrice = new String[sPrice.size()];
        String[] msImage = new String[sImage.size()];
        String[] msStock = new String[sStock.size()];
        String[] msSKU = new String[sSKU.size()];
        msID = sID.toArray(msID);
        msName = sName.toArray(msName);
        msPrice = sPrice.toArray(msPrice);
        msImage = sImage.toArray(msImage);
        msStock = sStock.toArray(msStock);
        msSKU = sSKU.toArray(msSKU);

        Parcelable state = lv.onSaveInstanceState();
        AdapterItemMenu adapterItemMenu = new AdapterItemMenu(c, msImage, msName, msPrice, msStock, msSKU);
        lv.setAdapter(adapterItemMenu);
        final String[] finalMsID = msID;
        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(a, InventoryPurchaseAddItemActivity.class);
                intent.putExtra("com.kason.pos:sSelectedItemID", finalMsID[position]);
                a.startActivity(intent);
                a.finish();
            }
        });
        lv.onRestoreInstanceState(state);
    }

    public int CalculateDisc(int iDisc, int iTotal) {
        double d = Double.valueOf(iTotal) * (Double.valueOf(iDisc) / 100.00);
        int iDiscount = (int) d;
        return iDiscount;
    }

    public void SetAdapterInvDash(final Context c, ListView lv, int iCount, String sCategory, String sFind) {
        Gson gson = new Gson();
        KSFnc ksFnc = new KSFnc();

        JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(c, "items.ks"), JsonDataArray.class);
        ArrayList<String> sID = new ArrayList<String>();
        ArrayList<String> sName = new ArrayList<String>();
        ArrayList<String> sPrice = new ArrayList<String>();
        ArrayList<String> sImage = new ArrayList<String>();
        ArrayList<String> sStock = new ArrayList<String>();
        ArrayList<String> sSKU = new ArrayList<>();

        int iMax = 0;
        for (int i = 0; i < jsonDataArray.data.length; i++) {
            JsonItems jsonItems = gson.fromJson(jsonDataArray.data[i], JsonItems.class);
            if (jsonItems.showed.equals("yes")) {
                if (iMax < iCount) {
                    int iState = 0;
                    if (!sFind.isEmpty()) {
                        if (jsonItems.name.toLowerCase().contains(sFind.toLowerCase())) {
                            sID.add(jsonItems.id);
                            sName.add(jsonItems.name);
                            sPrice.add(ksFnc.MakeIDR(jsonItems.price));
                            sImage.add(jsonItems.image);
                            sStock.add(jsonItems.stocks + " " + jsonItems.unitmeasure);
                            sSKU.add(jsonItems.sku);
                            iMax += 1;
                        }
                        if (jsonItems.barcode.equals(sFind)) {
                            sID.add(jsonItems.id);
                            sName.add(jsonItems.name);
                            sPrice.add(ksFnc.MakeIDR(jsonItems.price));
                            sImage.add(jsonItems.image);
                            sStock.add(jsonItems.stocks + " " + jsonItems.unitmeasure);
                            sSKU.add(jsonItems.sku);
                            iMax += 1;
                        }
                        iState = 1;
                    } else {
                        if (!sCategory.isEmpty()) {
                            if (!sCategory.equals("All category")) {
                                if (jsonItems.category.equals(sCategory)) {
                                    sID.add(jsonItems.id);
                                    sName.add(jsonItems.name);
                                    sPrice.add(ksFnc.MakeIDR(jsonItems.price));
                                    sImage.add(jsonItems.image);
                                    sStock.add(jsonItems.stocks + " " + jsonItems.unitmeasure);
                                    sSKU.add(jsonItems.sku);
                                    iMax += 1;
                                }
                                iState = 1;
                            }
                        }
                    }

                    if (iState == 0) {
                        sID.add(jsonItems.id);
                        sName.add(jsonItems.name);
                        sPrice.add(MakeIDR(jsonItems.price));
                        sImage.add(jsonItems.image);
                        sStock.add(jsonItems.stocks + " " + jsonItems.unitmeasure);
                        sSKU.add(jsonItems.sku);
                        iMax += 1;
                    }
                }
            }
        }

        String[] msID = new String[sID.size()];
        String[] msName = new String[sName.size()];
        String[] msPrice = new String[sPrice.size()];
        String[] msImage = new String[sImage.size()];
        String[] msStock = new String[sStock.size()];
        String[] msSKU = new String[sSKU.size()];
        msID = sID.toArray(msID);
        msName = sName.toArray(msName);
        msPrice = sPrice.toArray(msPrice);
        msImage = sImage.toArray(msImage);
        msStock = sStock.toArray(msStock);
        msSKU = sSKU.toArray(msSKU);

        Parcelable state = lv.onSaveInstanceState();
        AdapterItemMenu adapterItemMenu = new AdapterItemMenu(c, msImage, msName, msPrice, msStock, msSKU);
        lv.setAdapter(adapterItemMenu);
        final String[] finalMsID = msID;
        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(c, InventoryTrackingActivity.class);
                intent.putExtra("com.kason.pos:sIDItem", finalMsID[position]);
                c.startActivity(intent);
            }
        });
        lv.onRestoreInstanceState(state);
    }

    public void SetAdapterTracking(final Context c, Activity a, ListView lv, String sID) {
        Gson gson = new Gson();
        KSFnc ksFnc = new KSFnc();


        ArrayList<String> sName = new ArrayList<String>();
        ArrayList<String> sType = new ArrayList<String>();
        ArrayList<String> sQty = new ArrayList<String>();
        ArrayList<String> sPrice = new ArrayList<String>();
        ArrayList<String> sOrderID = new ArrayList<String>();

        JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(c, "transactions.ks"), JsonDataArray.class);
        for (int i = 0; i < jsonDataArray.data.length; i++) {
            JsonTransaction jsonTransaction = gson.fromJson(jsonDataArray.data[i], JsonTransaction.class);
            for (int ii = 0; ii < jsonTransaction.itemid.length; ii++) {
                if (jsonTransaction.itemid[ii].equals(sID)) {
                    sName.add(jsonTransaction.date + " - " + jsonTransaction.orderid + " - " + ksFnc.MakeIDR(jsonTransaction.itemprice[ii]));
                    sType.add("sales");
                    sQty.add(String.valueOf(jsonTransaction.itemqty[ii]) + " " + ksFnc.GetUnitMeasure(c, jsonTransaction.itemid[ii]));
                    sPrice.add(ksFnc.MakeIDR(jsonTransaction.itemprice[ii]));
                    sOrderID.add(jsonTransaction.orderid);
                }
            }
        }

        jsonDataArray = gson.fromJson(ksFnc.ReadFile(c, "stocks.ks"), JsonDataArray.class);
        for (int i = 0; i < jsonDataArray.data.length; i++) {
            JsonStocks jsonStocks = gson.fromJson(jsonDataArray.data[i], JsonStocks.class);
            for (int ii = 0; ii < jsonStocks.itemid.length; ii++) {
                if (jsonStocks.itemid[ii].equals(sID)) {
                    sName.add(jsonStocks.date + " - " + jsonStocks.supplier);
                    sType.add("purchase");
                    sQty.add(String.valueOf(jsonStocks.itemqty[ii]) + " " + ksFnc.GetUnitMeasure(c, jsonStocks.itemid[ii]));
                    sPrice.add(ksFnc.MakeIDR(jsonStocks.itemprice[ii]));
                    sOrderID.add("");
                }
            }
        }

        String[] msName = new String[sName.size()];
        String[] msType = new String[sType.size()];
        String[] msQty = new String[sQty.size()];
        String[] msPrice = new String[sPrice.size()];
        String[] msOrderID = new String[sOrderID.size()];
        msName = sName.toArray(msName);
        msType = sType.toArray(msType);
        msQty = sQty.toArray(msQty);
        msPrice = sPrice.toArray(msPrice);
        msOrderID = sOrderID.toArray(msOrderID);

        Parcelable state = lv.onSaveInstanceState();
        AdapterTracking adapterTracking = new AdapterTracking(c, msType, msName, msQty, msPrice);
        lv.setAdapter(adapterTracking);
        final String[] finalMsOrderID = msOrderID;
        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(c, InventoryTrackingActivity.class);
                intent.putExtra("com.kason.pos:sIDItem", finalMsOrderID[position]);
                a.startActivity(intent);
            }
        });
        lv.onRestoreInstanceState(state);
    }

    public void PrintThermal(final Context c, String sTransaction) {
        try {
            Gson gson = new Gson();
            JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "details.ks"), JsonDataArray.class)
                    ;                    final JsonDetails jsonDetails = gson.fromJson(jsonDataArray.data[0], JsonDetails.class);
            final JsonSetting jsonSetting = gson.fromJson(ReadFile(c,"setup.ks"), JsonSetting.class);
            final JsonTransaction jsonTransaction = gson.fromJson(sTransaction, JsonTransaction.class);

            Bitmap bmp = null;
            Bitmap newbmp = null;

            if (!jsonDetails.shoplogo.isEmpty()) {
                byte[] decodedString = Base64.decode(jsonDetails.shoplogo, Base64.DEFAULT);
                bmp = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                newbmp = bmp.createScaledBitmap(bmp, 400, 140, false);
            }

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
            final Bitmap finalNewbmp = newbmp;
            mPrinter.connectPrinter(new KSPrint.PrinterConnectListener() {
                @Override public void onConnected() {
                    int iStatePrint = 0;
                    int iGrandTotal = 0;
                    int iService = 0;
                    int iTax = 0;
                    int iTaxOnline = 0;
                    int iTotalQty = 0;

                    mPrinter.printImage(finalNewbmp);
                    mPrinter.setAlign(KSPrint.ALIGN_CENTER);
                    mPrinter.setBold(true);
                    mPrinter.printText(jsonDetails.shopname);
                    mPrinter.printText(jsonDetails.shopaddress + ", " + jsonDetails.shopcity + ", " + jsonDetails.shopprovince + ", " + jsonDetails.shopstate + ", " + jsonDetails.shopzipcode);
                    mPrinter.printText(jsonDetails.shopphone);
                    mPrinter.printLine();
                    mPrinter.printText(mPrinter.printLeftRight(jsonTransaction.date, jsonTransaction.time));
                    mPrinter.printText(mPrinter.printLeftRight("Recipt Number", jsonTransaction.orderrn));
                    mPrinter.printText(mPrinter.printLeftRight("ID Orderr", jsonTransaction.orderid));
                    mPrinter.printText(mPrinter.printLeftRight("Cashier", jsonTransaction.cashier));
                    mPrinter.printLine();

                    if (!jsonTransaction.custid.isEmpty()) {
                        mPrinter.printText("Customer : " + jsonTransaction.custid);
                        iStatePrint = 1;
                    }
                    if (!jsonTransaction.service.isEmpty()) {
                        if (jsonSetting.setService.equals("yes")) {
                            mPrinter.printText("Service : " + jsonTransaction.service);
                            iStatePrint = 1;
                        }
                    }
                    if (jsonSetting.setQueue.equals("yes")) {
                        mPrinter.printText("Queue no : " + jsonTransaction.queue);
                        iStatePrint = 1;
                    }
                    if (iStatePrint == 1) {
                        mPrinter.printLine();
                    }
                    for (int i = 0; i < jsonTransaction.itemname.length; i++) {
                        mPrinter.setAlign(KSPrint.ALIGN_LEFT);
                        mPrinter.printText(jsonTransaction.itemname[i]);
                        mPrinter.printText(mPrinter.printLeftRight(MakeIDR(jsonTransaction.itemprice[i]) + " x " + jsonTransaction.itemqty[i] + jsonTransaction.unitmeasure[i], MakeIDR(jsonTransaction.itemprice[i] * jsonTransaction.itemqty[i])));
                        if (!jsonTransaction.itemnote[i].isEmpty()) {
                            mPrinter.printText(jsonTransaction.itemnote[i]);
                        }
                        iGrandTotal += jsonTransaction.itemprice[i] * jsonTransaction.itemqty[i];
                        int iDiscount = 0;
                        if (jsonTransaction.itemdisc[i] < 100) {
                            if (!jsonTransaction.itemdisc[i].equals(0)) {
                                double d = (double) (jsonTransaction.itemprice[i] * jsonTransaction.itemqty[i]) * (Double.valueOf(jsonTransaction.itemdisc[i]) / 100.00);
                                iDiscount = (int) d;
                                mPrinter.printText(mPrinter.printLeftRight("Discount (" + jsonTransaction.itemdisc[i] + "%)", "-" + MakeIDR(iDiscount)));
                                iGrandTotal -= iDiscount;
                            }
                        } else {
                            iDiscount = jsonTransaction.itemdisc[i];
                            mPrinter.printText(mPrinter.printLeftRight("Discount ", "-" + MakeIDR(jsonTransaction.itemdisc[i])));
                            iGrandTotal -= iDiscount;
                        }
                        iTotalQty += jsonTransaction.itemqty[i];
                    }
                    mPrinter.printLine();
                    int iState = 0;
                    mPrinter.printText(mPrinter.printLeftRight("Total Qty", iTotalQty + " pcs"));
                    mPrinter.printText(mPrinter.printLeftRight("Total", MakeIDR(iGrandTotal)));
                    if (jsonTransaction.storeservice != 0) {
                        double d = (double) iGrandTotal * ((double) jsonTransaction.storeservice / 100.00);
                        iService = (int) d;
                        mPrinter.printText(mPrinter.printLeftRight("Service (" + jsonTransaction.storeservice + "%)", MakeIDR(iService)));
                        iState = 1;
                    }
                    if (jsonTransaction.storetax != 0) {
                        double d = (double) (iGrandTotal + iService) * ((double) jsonTransaction.storetax / 100.00);
                        iTax = (int) d;
                        mPrinter.printText(mPrinter.printLeftRight("Tax (" + jsonTransaction.storetax + "%)", MakeIDR(iTax)));
                        iState = 1;
                    }
                    if (jsonTransaction.paymenttype.equals("GoFood")) {
                        double d = (double) (iGrandTotal + iService + iTax) * (Double.parseDouble(jsonTransaction.paymentamount) / 100.00);
                        iTaxOnline = (int) d;
                        mPrinter.printText(mPrinter.printLeftRight("Go-Food Tax (" + jsonTransaction.paymentamount + "%)", MakeIDR(iTaxOnline)));
                        iState = 1;
                    }
                    if (jsonTransaction.paymenttype.equals("GrabFood")) {
                        double d = (double) (iGrandTotal + iService + iTax) * (Double.parseDouble(jsonTransaction.paymentamount) / 100.00);
                        iTaxOnline = (int) d;
                        mPrinter.printText(mPrinter.printLeftRight("Grab Food Tax (" + jsonTransaction.paymentamount + "%)", MakeIDR(iTaxOnline)));
                        iState = 1;
                    }
                    if (iState == 1) {
                        mPrinter.printText(mPrinter.printLeftRight("Grand Total", MakeIDR(iGrandTotal + iService + iTax + iTaxOnline)));
                        mPrinter.printLine();
                    }

                    if (jsonTransaction.paymenttype.equals("Cash")) {
                        mPrinter.printText(mPrinter.printLeftRight("Cash", MakeIDR(ConvertToInt(jsonTransaction.paymentamount))));
                        int iPaymentAmount = ConvertToInt(jsonTransaction.paymentamount);
                        if (iPaymentAmount > iGrandTotal) {
                            int iChange = iPaymentAmount - (iGrandTotal + iService + iTax + iTaxOnline);
                            mPrinter.printText(mPrinter.printLeftRight("Change", MakeIDR(iChange)));
                        }
                    }

                    if (jsonTransaction.paymenttype.equals("Card")) {
                        mPrinter.printText(mPrinter.printLeftRight("Card", jsonTransaction.paymentamount));
                    }

                    if (jsonTransaction.paymenttype.equals("GoFood")) {
                        mPrinter.printText(mPrinter.printLeftRight("Online Delivery", "Go-Food"));
                    }

                    if (jsonTransaction.paymenttype.equals("GrabFood")) {
                        mPrinter.printText(mPrinter.printLeftRight("Online Delivery", "Grab Food"));
                    }

                    if (jsonTransaction.paymenttype.equals("Online Payment")) {
                        mPrinter.printText(mPrinter.printLeftRight("Online Payment", jsonTransaction.paymentamount));
                    }
                    mPrinter.addNewLine();
                    mPrinter.setAlign(KSPrint.ALIGN_CENTER);
                    mPrinter.printText(jsonDetails.shopnote);
                    mPrinter.addNewLines(2);
                    mPrinter.finish();
                }

                @Override
                public void onFailed() {
                    Toast.makeText(c, "Bluetooth Connection Failed", Toast.LENGTH_LONG).show();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String GetUnitMeasure(Context c, String sItemID) {
        String[] sReadList = ReadFile(c, "items.ks").split("\n");
        Gson gson = new Gson();
        String sUnitMeasure = "";
        int i = 0;
        JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "items.ks"), JsonDataArray.class);
        for (String s : jsonDataArray.data) {
            JsonItems jsonItems = gson.fromJson(s, JsonItems.class);
            if (jsonItems.id.equals(sItemID)) {
                sUnitMeasure = jsonItems.unitmeasure;
            }
            i += 1;
        }
        return sUnitMeasure;
    }

    public boolean isJSONValid(String test) {
        try {
            new JSONObject(test);
        } catch (JSONException ex) {
            // edited, to include @Arthur's comment
            // e.g. in case JSONArray is valid as well...
            try {
                new JSONArray(test);
            } catch (JSONException ex1) {
                return false;
            }
        }
        return true;
    }

    public void SetAdapterItemList(final Context c, ListView lv, int iCount, String sCategory, String sFind) {
        try {
            Gson gson = new Gson();
            KSFnc ksFnc = new KSFnc();

            JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(c, "items.ks"), JsonDataArray.class);
            ArrayList<String> sID = new ArrayList<String>();
            ArrayList<String> sName = new ArrayList<String>();
            ArrayList<String> sPrice = new ArrayList<String>();
            ArrayList<String> sImage = new ArrayList<String>();
            ArrayList<String> sStock = new ArrayList<String>();
            ArrayList<String> sQty = new ArrayList<String>();
            ArrayList<String> sVariant = new ArrayList<>();
            ArrayList<String> sSKU = new ArrayList<>();

            int iMax = 0;
            for (int i = jsonDataArray.data.length - 1; i >= 0; i--) {
                JsonItems jsonItems = gson.fromJson(jsonDataArray.data[i], JsonItems.class);
                if (iMax < iCount) {
                    int iState = 0;
                    if (!sFind.isEmpty()) {

                        if (jsonItems.name.toLowerCase().contains(sFind.toLowerCase())) {
                            sID.add(jsonItems.id);
                            sName.add(jsonItems.name);
                            sPrice.add(ksFnc.MakeIDR(jsonItems.price));
                            sImage.add(jsonItems.image);
                            sStock.add(jsonItems.stocks + " " + jsonItems.unitmeasure);
                            sSKU.add(jsonItems.sku);
                            iMax += 1;
                        }
                        if (jsonItems.barcode.equals(sFind)) {
                            sID.add(jsonItems.id);
                            sName.add(jsonItems.name);
                            sPrice.add(ksFnc.MakeIDR(jsonItems.price));
                            sImage.add(jsonItems.image);
                            sStock.add(jsonItems.stocks + " " + jsonItems.unitmeasure);
                            sSKU.add(jsonItems.sku);
                            iMax += 1;
                        }
                        iState = 1;
                    } else {
                        if (!sCategory.isEmpty()) {
                            if (!sCategory.equals("All category")) {
                                if (jsonItems.category.equals(sCategory)) {
                                    sID.add(jsonItems.id);
                                    sName.add(jsonItems.name);
                                    sPrice.add(ksFnc.MakeIDR(jsonItems.price));
                                    sImage.add(jsonItems.image);
                                    sStock.add(jsonItems.stocks + " " + jsonItems.unitmeasure);
                                    sSKU.add(jsonItems.sku);
                                    iMax += 1;
                                }
                                iState = 1;
                            }
                        }
                    }

                    if (iState == 0) {
                        sID.add(jsonItems.id);
                        sName.add(jsonItems.name);
                        sPrice.add(ksFnc.MakeIDR(jsonItems.price));
                        sImage.add(jsonItems.image);
                        sStock.add(jsonItems.stocks + " " + jsonItems.unitmeasure);
                        sSKU.add(jsonItems.sku);
                        iMax += 1;
                    }
                }
            }

            String[] msID = new String[sID.size()];
            String[] msName = new String[sName.size()];
            String[] msPrice = new String[sPrice.size()];
            String[] msImage = new String[sImage.size()];
            String[] msStock = new String[sStock.size()];
            String[] msSKU = new String[sSKU.size()];
            msID = sID.toArray(msID);
            msName = sName.toArray(msName);
            msPrice = sPrice.toArray(msPrice);
            msImage = sImage.toArray(msImage);
            msStock = sStock.toArray(msStock);
            msSKU = sSKU.toArray(msSKU);

            Parcelable state = lv.onSaveInstanceState();
            AdapterItemMenu adapterItemMenu = new AdapterItemMenu(c, msImage, msName, msPrice, msStock, msSKU);
            lv.setAdapter(adapterItemMenu);

            final String[] finalMsID = msID;
            lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                    Intent intent = new Intent(c, ItemEditActivity.class);
                    intent.putExtra("com.kason.pos:sData", finalMsID[position]);
                    intent.putExtra("com.kason.pos:sOrigin", "cashier");
                    c.startActivity(intent);
                }
            });
            lv.onRestoreInstanceState(state);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean isInteger(String s) {
        try {
            Integer.parseInt(s);
        } catch(NumberFormatException e) {
            return false;
        } catch(NullPointerException e) {
            return false;
        }
        return true;
    }
    ProgressDialog progressDialog;
    public void showPDialog(Context c, String sMessage) {
        progressDialog = new ProgressDialog(c);
        progressDialog.setCancelable(false);
        progressDialog.setMessage(sMessage);
        progressDialog.show();
    }
    public void setProgressDialogMessage(Context c, String sMessage) {
        progressDialog.setMessage(sMessage);
    }

    public void hideProgressDialog(Context c) {
        progressDialog.dismiss();
    }

    public String MakeIDR(int sData) {
        DecimalFormat decim = new DecimalFormat("#,###");
        return  "Rp " + decim.format(sData);
    }

    public String GetNameID(Context c, String sID) {
        Gson gson = new Gson();
        String sName = "";
        JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "items.ks"), JsonDataArray.class);
        for (int i = 0; i < jsonDataArray.data.length; i++) {
            JsonItems jsonItems = gson.fromJson(jsonDataArray.data[i], JsonItems.class);
            if (jsonItems.id.equals(sID)) {
                sName = jsonItems.name;
            }
        }
        return sName;
    }

    public boolean GetIDSKU(Context c, String sID) {
        Gson gson = new Gson();
        boolean sSKU = false;
        JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "items.ks"), JsonDataArray.class);
        for (int i = 0; i < jsonDataArray.data.length; i++) {
            JsonItems jsonItems = gson.fromJson(jsonDataArray.data[i], JsonItems.class);
            if (jsonItems.id.equals(sID)) {
                if (!jsonItems.sku.isEmpty()) {
                    sSKU = true;
                } else {
                    sSKU = false;
                }

            }
        }
        return sSKU;
    }

    public Integer GetTimesTransaction(Context c, String sID) {
        Gson gson = new Gson();
        Integer sTimes = 0;
        JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "transactions.ks"), JsonDataArray.class);
        for (int i = 0; i < jsonDataArray.data.length; i++) {
            JsonTransaction jsonTransaction = gson.fromJson(jsonDataArray.data[i], JsonTransaction.class);
            if (jsonTransaction.status.equals("paid")) {
                for (int ii = 0; ii < jsonTransaction.itemid.length; ii++) {
                    if (sID.equals(jsonTransaction.itemid[ii])) {
                        sTimes += jsonTransaction.itemqty[ii];
                    }
                }
            }
        }
        return sTimes;
    }

    public Integer GetBasePrice(Context c, String sID, Integer sTimes) {
        Gson gson = new Gson();
        Integer sBasePrice = 0;
        Integer sTimess = 0;
        JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "stocks.ks"), JsonDataArray.class);
        for (int i = 0; i < jsonDataArray.data.length; i++) {
            JsonStocks jsonStocks = gson.fromJson(jsonDataArray.data[i], JsonStocks.class);
            for (int ii = 0; ii < jsonStocks.itemid.length; ii++) {
                if (sID.equals(jsonStocks.itemid[ii])) {
                    sTimess += jsonStocks.itemqty[ii];
                    if (sTimess >= sTimes) {
                        sBasePrice = jsonStocks.itemprice[ii];
                    }
                }
            }
        }
        return sBasePrice;
    }

    public boolean CheckInteger(String sData) {
        try {
            int num = Integer.parseInt(sData);
            return  true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public String GenerateSKU(String sData) {
        try {
            String line = sData;
            String sSKU = line.substring(0,1);
            for (int i = 1; i < line.length(); i ++) {
                String sNow = line.substring(i, i+1);
                if (CheckInteger(sNow)) {
                    sSKU += sNow;
                } else {
                    if (sNow.equals(" ")) {
                        sSKU += line.substring(i+1,i+2);
                    }
                }

            }
            return sSKU;
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }




    public static Bitmap createQR(String sBarcode, String sName, String sPrice) {
        MultiFormatWriter multiFormatWriter = new MultiFormatWriter();
        try {
            BitMatrix bitMatrix = multiFormatWriter.encode(sBarcode, BarcodeFormat.QR_CODE, 200, 200);
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            Bitmap bitmap = barcodeEncoder.createBitmap(bitMatrix);

            Bitmap btqr = Bitmap.createBitmap(400, 215, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(btqr);
            canvas.drawColor(Color.WHITE);
            canvas.drawBitmap(bitmap, -30, -30,null);
            canvas.drawBitmap(textAsBitmap(sBarcode, 20, Color.BLACK), 0, 135, null);

            int iRow = 0;

            if (sName.length() <= 18) {
                iRow = 1;
            } else {
                if (sName.length() <= 36) {
                    iRow = 2;
                } else {
                    if (sName.length() <= 54) {
                        iRow = 3;
                    } else {
                        iRow = 4;
                    }
                }
            }

            if (iRow == 1) {
                canvas.drawBitmap(textAsBitmap(sName, 20, Color.BLACK), 150, 0, null);
            }

            if (iRow == 2) {
                canvas.drawBitmap(textAsBitmap(sName.substring(0,18), 20, Color.BLACK), 150, 0, null);
                canvas.drawBitmap(textAsBitmap(sName.substring(18), 20, Color.BLACK), 150, 25, null);
            }

            if (iRow == 3) {
                canvas.drawBitmap(textAsBitmap(sName.substring(0,18), 20, Color.BLACK), 150, 0, null);
                canvas.drawBitmap(textAsBitmap(sName.substring(18, 36), 20, Color.BLACK), 150, 25, null);
                canvas.drawBitmap(textAsBitmap(sName.substring(36), 20, Color.BLACK), 150, 50, null);
            }

            if (iRow >= 4) {
                canvas.drawBitmap(textAsBitmap(sName.substring(0,18), 20, Color.BLACK), 150, 0, null);
                canvas.drawBitmap(textAsBitmap(sName.substring(18, 36), 20, Color.BLACK), 150, 25, null);
                canvas.drawBitmap(textAsBitmap(sName.substring(36, 54), 20, Color.BLACK), 150, 50, null);
                canvas.drawBitmap(textAsBitmap(sName.substring(54), 20, Color.BLACK), 150, 75, null);
            }
            canvas.drawBitmap(textAsBitmapBold(sPrice, 20, Color.BLACK), 150, 100, null);
            return btqr;
        } catch (WriterException e) {
            Bitmap bitmap = null;
            return bitmap;
        }
    }



    public void saveLanguage(Context c, String sLang) {
        Locale locale = new Locale(sLang);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.locale = locale;
        c.getResources().updateConfiguration(config, c.getResources().getDisplayMetrics());

        SharedPreferences.Editor editor = c.getSharedPreferences("Setting", c.MODE_PRIVATE).edit();
        editor.putString("Lang", sLang);
        editor.apply();
    }

    public void loadLang(Context c) {
        SharedPreferences pref = c.getSharedPreferences("Setting", c.MODE_PRIVATE);
        String slanguage = pref.getString("Lang", "");
        saveLanguage(c, slanguage);
    }

    public String getRnd(Context c) {
        Gson gson = new Gson();
        JsonDataArray jsonDataArray = gson.fromJson(ReadFile(c, "items.ks"), JsonDataArray.class);
        String sRandomString = getRandomString(12);
        for (int i = 0; i < jsonDataArray.data.length; i++) {
            try {
                JsonItems jsonItems = gson.fromJson(jsonDataArray.data[i], JsonItems.class);
                if (jsonItems.barcode.equals(sRandomString)) {
                    sRandomString = getRandomString(12);
                }
            } catch (Exception e){
                e.printStackTrace();
            }
        }
        return  sRandomString;
    }


    public String getRandomString(final int sizeOfRandomString)
    {
        String ALLOWED_CHARACTERS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        final Random random=new Random();
        final StringBuilder sb=new StringBuilder(sizeOfRandomString);
        for(int i=0;i<sizeOfRandomString;++i)
            sb.append(ALLOWED_CHARACTERS.charAt(random.nextInt(ALLOWED_CHARACTERS.length())));
        return sb.toString();
    }

    public static Bitmap textAsBitmapBold(String text, float textSize, int textColor) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(textSize);
        paint.setColor(textColor);
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        float baseline = -paint.ascent(); // ascent() is negative
        int width = (int) (paint.measureText(text) + 0.5f); // round
        int height = (int) (baseline + paint.descent() + 0.5f);
        Bitmap image = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(image);
        canvas.drawText(text, 0, baseline, paint);
        return image;
    }
    public static Bitmap textAsBitmap(String text, float textSize, int textColor) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setTextSize(textSize);
        paint.setColor(textColor);
        paint.setTextAlign(Paint.Align.LEFT);
        paint.setTypeface(Typeface.MONOSPACE);
        float baseline = -paint.ascent(); // ascent() is negative
        int width = (int) (paint.measureText(text) + 0.5f); // round
        int height = (int) (baseline + paint.descent() + 0.5f);
        Bitmap image = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(image);
        canvas.drawText(text, 0, baseline, paint);
        return image;
    }

    public void SendToServerWriteToFile(final Context c, final String sData, final String sFileName) {
        StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/api/index.php",
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        WriteFile(c, sFileName,response);
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                SendToServerWriteToFile(c, sData, sFileName);
            }
        }) {
            @Override
            protected Map<String, String> getParams()  {
                Map<String,String> params = new HashMap<>();
                params.put("dat", sData);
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
        Volley.newRequestQueue(c).add(request);
    }

    public boolean isMyServiceRunning(Context c, Class<?> serviceClass) {
        ActivityManager manager = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (serviceClass.getName().equals(service.service.getClassName())) {
                return true;
            }
        }
        return false;
    }

    public String printSpacer(){
        return "                                ";
    }
    public String printDivider() {
        return "--------------------------------";
    }

    public String printLeftRight(String sLeft, String sRight){
        String sOutput = "";
        int iCount = sLeft.length() + sRight.length();
        int iCountSpacer = 32 - iCount;
        if (iCountSpacer == 1) {
            sOutput = sLeft + " " + sRight;
        }
        if (iCountSpacer == 2) {
            sOutput = sLeft + "  " + sRight;
        }
        if (iCountSpacer == 3) {
            sOutput = sLeft + "   " + sRight;
        }
        if (iCountSpacer == 4) {
            sOutput = sLeft + "    " + sRight;
        }
        if (iCountSpacer == 5) {
            sOutput = sLeft + "     " + sRight;
        }
        if (iCountSpacer == 6) {
            sOutput = sLeft + "      " + sRight;
        }
        if (iCountSpacer == 7) {
            sOutput = sLeft + "       " + sRight;
        }
        if (iCountSpacer == 8) {
            sOutput = sLeft + "        " + sRight;
        }
        if (iCountSpacer == 9) {
            sOutput = sLeft + "         " + sRight;
        }
        if (iCountSpacer == 10) {
            sOutput = sLeft + "          " + sRight;
        }
        if (iCountSpacer == 11) {
            sOutput = sLeft + "           " + sRight;
        }
        if (iCountSpacer == 12) {
            sOutput = sLeft + "            " + sRight;
        }
        if (iCountSpacer == 13) {
            sOutput = sLeft + "             " + sRight;
        }
        if (iCountSpacer == 14) {
            sOutput = sLeft + "              " + sRight;
        }
        if (iCountSpacer == 15) {
            sOutput = sLeft + "               " + sRight;
        }
        if (iCountSpacer == 16) {
            sOutput = sLeft + "                " + sRight;
        }
        if (iCountSpacer == 17) {
            sOutput = sLeft + "                 " + sRight;
        }
        if (iCountSpacer == 18) {
            sOutput = sLeft + "                  " + sRight;
        }
        if (iCountSpacer == 19) {
            sOutput = sLeft + "                   " + sRight;
        }
        if (iCountSpacer == 20) {
            sOutput = sLeft + "                    " + sRight;
        }
        if (iCountSpacer == 21) {
            sOutput = sLeft + "                     " + sRight;
        }
        if (iCountSpacer == 22) {
            sOutput = sLeft + "                      " + sRight;
        }
        if (iCountSpacer == 23) {
            sOutput = sLeft + "                       " + sRight;
        }
        if (iCountSpacer == 24) {
            sOutput = sLeft + "                        " + sRight;
        }
        if (iCountSpacer == 25) {
            sOutput = sLeft + "                         " + sRight;
        }
        if (iCountSpacer == 26) {
            sOutput = sLeft + "                          " + sRight;
        }
        if (iCountSpacer == 27) {
            sOutput = sLeft + "                           " + sRight;
        }
        if (iCountSpacer == 28) {
            sOutput = sLeft + "                            " + sRight;
        }
        if (iCountSpacer == 29) {
            sOutput = sLeft + "                             " + sRight;
        }
        if (iCountSpacer == 30) {
            sOutput = sLeft + "                              " + sRight;
        }
        if (iCountSpacer == 31) {
            sOutput = sLeft + "                               " + sRight;
        }
        if (iCountSpacer == 32) {
            sOutput = sLeft + "                                " + sRight;
        }
        return  sOutput;
    }

    public String printCenter(String sData) {
        int iCount = sData.length();
        int iCountSpacer = (32 - iCount) / 2;
        String sOutput = "";
        if (iCountSpacer == 0) {
            sOutput = " " + sData + "";
        }
        if (iCountSpacer == 1) {
            sOutput = " " + sData + " ";
        }
        if (iCountSpacer == 2) {
            sOutput = ".  " + sData + "  ";
        }
        if (iCountSpacer == 3) {
            sOutput = ".   " + sData + "   ";
        }
        if (iCountSpacer == 4) {
            sOutput = ".    " + sData + "    ";
        }
        if (iCountSpacer == 5) {
            sOutput = ".     " + sData + "     ";
        }
        if (iCountSpacer == 6) {
            sOutput = ".     " + sData + "      ";
        }
        if (iCountSpacer == 7) {
            sOutput = ".      " + sData + "       ";
        }
        if (iCountSpacer == 8) {
            sOutput = ".       " + sData + "        ";
        }
        if (iCountSpacer == 9) {
            sOutput = ".        " + sData + "        ";
        }
        if (iCountSpacer == 10) {
            sOutput = "          " + sData + "          ";
        }
        if (iCountSpacer == 11) {
            sOutput = "           " + sData + "           ";
        }
        if (iCountSpacer == 12) {
            sOutput = "            " + sData + "            ";
        }
        if (iCountSpacer == 13) {
            sOutput = "             " + sData + "             ";
        }
        if (iCountSpacer == 14) {
            sOutput = "              " + sData + "              ";
        }
        if (iCountSpacer == 15) {
            sOutput = "               " + sData + "               ";
        }
        if (iCountSpacer == 16) {
            sOutput = "                " + sData + "                ";
        }
        if (iCount > 32) {
            int iGetInt = (iCount / 32) * 32;
            String sFirst = sData.substring(0, iGetInt);
            int iGetInt2 = (32 - (iCount - iGetInt)) / 2;
            if (iGetInt2 == 0) {
                sOutput = sFirst + " " + sData.substring(iGetInt) + "";
            }
            if (iGetInt2 == 1) {
                sOutput = sFirst + " " + sData.substring(iGetInt) + " ";
            }
            if (iGetInt2 == 2) {
                sOutput = sFirst + "  " + sData.substring(iGetInt) + "  ";
            }
            if (iGetInt2 == 3) {
                sOutput = sFirst + "   " + sData.substring(iGetInt) + "   ";
            }
            if (iGetInt2 == 4) {
                sOutput = sFirst + "    " + sData.substring(iGetInt) + "    ";
            }
            if (iGetInt2 == 5) {
                sOutput = sFirst + "     " + sData.substring(iGetInt) + "     ";
            }
            if (iGetInt2 == 6) {
                sOutput = sFirst + "      " + sData.substring(iGetInt) + "      ";
            }
            if (iGetInt2 == 7) {
                sOutput = sFirst + "       " + sData.substring(iGetInt) + "       ";
            }
            if (iGetInt2 == 8) {
                sOutput = sFirst + "        " + sData.substring(iGetInt) + "        ";
            }
            if (iGetInt2 == 9) {
                sOutput = sFirst + "         " + sData.substring(iGetInt) + "         ";
            }
            if (iGetInt2 == 10) {
                sOutput = sFirst + "          " + sData.substring(iGetInt) + "          ";
            }
            if (iGetInt2 == 11) {
                sOutput = sFirst + "           " + sData.substring(iGetInt) + "           ";
            }
            if (iGetInt2 == 12) {
                sOutput = sFirst + "            " + sData.substring(iGetInt) + "            ";
            }
            if (iGetInt2 == 13) {
                sOutput = sFirst + "             " + sData.substring(iGetInt) + "             ";
            }
            if (iGetInt2 == 14) {
                sOutput = sFirst + "              " + sData.substring(iGetInt) + "              ";
            }
            if (iGetInt2 == 15) {
                sOutput = sFirst + "               " + sData.substring(iGetInt) + "               ";
            }
            if (iGetInt2 == 16) {
                sOutput = sFirst + "                " + sData.substring(iGetInt) + "                ";
            }
        }
        return sOutput;
    }
}
