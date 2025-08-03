package com.kason.pos.admin.fragment;

import android.animation.ValueAnimator;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.admin.details.ExpensesActivity;
import com.kason.pos.admin.details.NetProfitActivity;
import com.kason.pos.admin.details.SalesListActivity;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonExpenses;
import com.kason.pos.json.JsonReadData;
import com.kason.pos.json.JsonTransaction;
import com.kason.pos.json.JsonDetails;
import com.kason.pos.utility.KSFnc;
import com.kason.pos.utility.MyListView;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

//import pl.pawelkleczkowski.customgauge.CustomGauge;

public class TransactionDashFragment extends Fragment {

    TextView tvDate;
    ImageView ivDatePlus;
    ImageView ivDateMin;
    SwipeRefreshLayout srlTransaction;
    MyListView lvListTransaction;
    ProgressDialog progressDialog;

    View root;

    String[] saList;
    private static String sPeriodNow;

    KSFnc ksFileRW;
    KSFnc ksFnc;
    Gson gson;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        root = inflater.inflate(R.layout.fragment_dash_transaction, container, false);

        ksFileRW = new KSFnc();
        ksFnc = new KSFnc();
        gson = new Gson();

        sPeriodNow = "Daily";
        tvDate = root.findViewById(R.id.tvDate);
        ivDateMin = root.findViewById(R.id.ivDateMin);
        ivDatePlus = root.findViewById(R.id.ivDatePlus);

        tvDate.setText(getCurrentDate());

        lvListTransaction = root.findViewById(R.id.lvListTransaction);


        ivDatePlus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    tvDate.setText(ksFnc.CalculateDate(sPeriodNow, tvDate.getText().toString(), 1));
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                showPDialog();
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        RefreshList();
                    }
                },100);
            }
        });

        ivDateMin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    tvDate.setText(ksFnc.CalculateDate(sPeriodNow, tvDate.getText().toString(), -1));
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                showPDialog();
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        RefreshList();
                    }
                },100);
            }
        });

        tvDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saList = new String[] {"Daily", "Monthly", "Yearly"};
                int iLoc = 0;
                if (sPeriodNow.equals("Daily")) {
                    iLoc = 0;
                }
                if (sPeriodNow.equals("Monthly")) {
                    iLoc = 1;
                }
                if (sPeriodNow.equals("Yearly")) {
                    iLoc = 2;
                }
                AlertDialog.Builder mBuilder = new AlertDialog.Builder(getContext());
                mBuilder.setTitle("Select period");
                mBuilder.setSingleChoiceItems(saList, iLoc, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        sPeriodNow = saList[which];
                        tvDate.setText(getCurrentDate());
                        dialog.dismiss();
                        showPDialog();
                        new Handler().postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                RefreshList();
                            }
                        },100);
                    }
                });
                mBuilder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {

                    }
                });
                AlertDialog mDialog = mBuilder.create();
                mDialog.show();
            }
        });

        srlTransaction = (SwipeRefreshLayout) root.findViewById(R.id.srlTransaction);
        srlTransaction.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            JsonDataArray jsonDataArrayy = gson.fromJson(ksFnc.ReadFile(getContext(), "details.ks"), JsonDataArray.class);
            JsonDetails jsonDetails = gson.fromJson(jsonDataArrayy.data[0], JsonDetails.class);
            @Override
            public void onRefresh() {
                StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                        new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                try {
                                    JsonReadData jsonReadData = gson.fromJson(response, JsonReadData.class);
                                    JsonDataArray jsonDataArray = new JsonDataArray(jsonReadData.transactions);
                                    ksFnc.WriteFile(getContext(),"transactions.ks", gson.toJson(jsonDataArray));
                                    jsonDataArray = new JsonDataArray(jsonReadData.items);
                                    ksFnc.WriteFile(getContext(),"items.ks", gson.toJson(jsonDataArray));
                                    jsonDataArray = new JsonDataArray(jsonReadData.details);
                                    ksFnc.WriteFile(getContext(),"details.ks", gson.toJson(jsonDataArray));
                                    jsonDataArray = new JsonDataArray(jsonReadData.stocks);
                                    ksFnc.WriteFile(getContext(),"stocks.ks", gson.toJson(jsonDataArray));
                                    jsonDataArray = new JsonDataArray(jsonReadData.staffs);
                                    ksFnc.WriteFile(getContext(),"staffs.ks", gson.toJson(jsonDataArray));
                                    jsonDataArray = new JsonDataArray(jsonReadData.expenses);
                                    ksFnc.WriteFile(getContext(),"expenses.ks", gson.toJson(jsonDataArray));
                                    RefreshList();
                                } catch (Exception e) {
                                    Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_LONG).show();
                                }

                            }
                        }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                        srlTransaction.setRefreshing(false);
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
                Volley.newRequestQueue(getContext()).add(request);
            }
        });
        showPDialog();
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                RefreshList();
            }
        },100);
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        RefreshList();
    }

    public void showPDialog() {
        this.progressDialog = new ProgressDialog(getContext());
        progressDialog.setCancelable(false);
        progressDialog.setMessage("Please wait!");
        progressDialog.show();
    }

    public static String getCurrentDate() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMMM yyyy");
        if (sPeriodNow.equals("Daily")) {
            dateFormat = new SimpleDateFormat("dd MMMM yyyy");
        }
        if (sPeriodNow.equals("Monthly")) {
            dateFormat = new SimpleDateFormat("MMMM yyyy");
        }
        if (sPeriodNow.equals("Yearly")) {
            dateFormat = new SimpleDateFormat("yyyy");
        }
        dateFormat.setTimeZone(TimeZone.getTimeZone("Asia/Jakarta"));
        Date today = Calendar.getInstance().getTime();
        return dateFormat.format(today);
    }

    public static String getCurrentTime() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm");
        dateFormat.setTimeZone(TimeZone.getDefault());
        Date today = Calendar.getInstance().getTime();
        return dateFormat.format(today);
    }

    public void RefreshList() {
        try {

            Gson gson = new Gson();
            KSFnc ksFnc = new KSFnc();

            int iSalesAll = 0;
            int iExpensesAll = 0;
            int iBasePrice = 0;

            JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getContext(), "transactions.ks"), JsonDataArray.class);
            for (int i = 0; i < jsonDataArray.data.length; i++) {
                try {
                    JsonTransaction jsonTransaction = gson.fromJson(jsonDataArray.data[i], JsonTransaction.class);

                    int iGrandTotal = 0;
                    int iService = 0;
                    int iTax = 0;
                    SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
                    SimpleDateFormat fmtEqualDaily = new SimpleDateFormat("dd MMMM yyyy");
                    SimpleDateFormat fmtEqualMonthly = new SimpleDateFormat("MMMM yyyy");
                    SimpleDateFormat fmtEqualYearly = new SimpleDateFormat("yyyy");
                    Date datee = fmt.parse(jsonTransaction.date);

                    String sDateFilterHistory = "";
                    if (sPeriodNow.equals("Daily")) {
                        sDateFilterHistory = fmtEqualDaily.format(datee);
                    }
                    if (sPeriodNow.equals("Monthly")) {
                        sDateFilterHistory = fmtEqualMonthly.format(datee);
                    }
                    if (sPeriodNow.equals("Yearly")) {
                        sDateFilterHistory = fmtEqualYearly.format(datee);
                    }

                    if (sDateFilterHistory.contains(tvDate.getText().toString())) {
                        if (jsonTransaction.status.equals("paid")) {
                            for (int ii = 0; ii < jsonTransaction.itemid.length; ii++) {
                                if (ksFnc.GetIDSKU(getContext(), jsonTransaction.itemid[ii])) {
                                    Integer sTimes = ksFnc.GetTimesTransaction(getContext(), jsonTransaction.itemid[ii]);
                                    iBasePrice += ksFnc.GetBasePrice(getContext(), jsonTransaction.itemid[ii], sTimes) * jsonTransaction.itemqty[ii];
                                }

                                int iTotal = 0;
                                iTotal = jsonTransaction.itemprice[ii] * jsonTransaction.itemqty[ii];
                                if (jsonTransaction.itemdisc[ii] <= 100) {
                                    iGrandTotal += iTotal - ksFnc.CalculateDisc(jsonTransaction.itemdisc[ii], iTotal);
                                } else {
                                    iGrandTotal += iTotal -  jsonTransaction.itemdisc[ii];
                                }
                            }

                            if (jsonTransaction.storeservice != 0) {
                                double d = Double.valueOf(iGrandTotal) * (Double.valueOf(jsonTransaction.storeservice) / 100.00);
                                int iServiceDouble = (int) d;
                                iService = iServiceDouble;
                            }

                            if (jsonTransaction.storetax != 0) {
                                double d = Double.valueOf(iGrandTotal + iService) * (Double.valueOf(jsonTransaction.storetax)  / 100.00);
                                int iTaxDouble = (int) d;
                                iTax = iTaxDouble;
                            }

                            if (jsonTransaction.status.toLowerCase().equals("paid")) {
                                int iGrandTotalAll = iGrandTotal + iService + iTax;
                                iSalesAll += iGrandTotalAll;
                            }
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();

                }
            }

            JsonDataArray jsonDataArray1 = gson.fromJson(ksFnc.ReadFile(getContext(), "expenses.ks"), JsonDataArray.class);
            for (int ii = 0; ii < jsonDataArray1.data.length; ii++) {
                JsonExpenses jsonExpenses = gson.fromJson(jsonDataArray1.data[ii], JsonExpenses.class);

                SimpleDateFormat fmt2 = new SimpleDateFormat("yyyy-MM-dd");
                SimpleDateFormat fmtEqualDaily2 = new SimpleDateFormat("dd MMMM yyyy");
                SimpleDateFormat fmtEqualMonthly2 = new SimpleDateFormat("MMMM yyyy");
                SimpleDateFormat fmtEqualYearly2 = new SimpleDateFormat("yyyy");
                Date datee2 = fmt2.parse(jsonExpenses.date);

                String sDateFilterHistory2 = "";
                if (sPeriodNow.equals("Daily")) {
                    sDateFilterHistory2 = fmtEqualDaily2.format(datee2);
                }
                if (sPeriodNow.equals("Monthly")) {
                    sDateFilterHistory2 = fmtEqualMonthly2.format(datee2);
                }
                if (sPeriodNow.equals("Yearly")) {
                    sDateFilterHistory2 = fmtEqualYearly2.format(datee2);
                }

                if (sDateFilterHistory2.equals(tvDate.getText().toString())) {
                    iExpensesAll += jsonExpenses.price;
                }
            }

            for (int ii = 0; ii < jsonDataArray1.data.length; ii++) {
                JsonExpenses jsonExpenses = gson.fromJson(jsonDataArray1.data[ii], JsonExpenses.class);

                SimpleDateFormat fmt2 = new SimpleDateFormat("yyyy-MM-dd");
                SimpleDateFormat fmtEqualDaily2 = new SimpleDateFormat("dd MMMM yyyy");
                SimpleDateFormat fmtEqualMonthly2 = new SimpleDateFormat("MMMM yyyy");
                SimpleDateFormat fmtEqualYearly2 = new SimpleDateFormat("yyyy");
                Date datee2 = fmt2.parse(jsonExpenses.date);

                String sDateFilterHistory2 = "";
                if (sPeriodNow.equals("Daily")) {
                    sDateFilterHistory2 = fmtEqualDaily2.format(datee2);
                }
                if (sPeriodNow.equals("Monthly")) {
                    sDateFilterHistory2 = fmtEqualMonthly2.format(datee2);
                }
                if (sPeriodNow.equals("Yearly")) {
                    sDateFilterHistory2 = fmtEqualYearly2.format(datee2);
                }

            }

            String sSalesAll = ksFnc.MakeIDR(iSalesAll);
            String sPurchase = ksFnc.MakeIDR(iBasePrice);
            String sGross = ksFnc.MakeIDR(iSalesAll - iBasePrice);
            String sExpenses = ksFnc.MakeIDR(iExpensesAll);
            String sNetProfit = ksFnc.MakeIDR(iSalesAll - iBasePrice - iExpensesAll);

            TextView tvExpenses = (TextView) root.findViewById(R.id.tvExpenseText);
            TextView tvSales = (TextView) root.findViewById(R.id.tvSalesText);
            TextView tvPurchase = (TextView) root.findViewById(R.id.tvPurchaseText);
            TextView tvGross = (TextView) root.findViewById(R.id.tvGrossText);
            TextView tvNetSales = (TextView) root.findViewById(R.id.tvNetProfitText);

            tvExpenses.setText(sExpenses);
            tvSales.setText(sSalesAll);
            tvNetSales.setText(sNetProfit);
            tvPurchase.setText(sPurchase);
            tvGross.setText(sGross);

            tvNetSales.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(getActivity(), NetProfitActivity.class);
                    intent.putExtra("com.kason.pos:sDate", tvDate.getText().toString());
                    intent.putExtra("com.kason.pos:sDateType", sPeriodNow);
                    startActivity(intent);
                }
            });


            tvSales.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(getActivity(), SalesListActivity.class);
                    intent.putExtra("com.kason.pos:sDate", tvDate.getText().toString());
                    intent.putExtra("com.kason.pos:sDateType", sPeriodNow);
                    startActivity(intent);

                }
            });

            tvExpenses.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(getActivity(), ExpensesActivity.class);
                    intent.putExtra("com.kason.pos:sDate", tvDate.getText().toString());
                    intent.putExtra("com.kason.pos:sDateType", sPeriodNow);
                    startActivity(intent);
                }
            });



            ksFnc.SetAdapterHistory(getContext(), lvListTransaction, srlTransaction, tvDate.getText().toString(), sPeriodNow);
            progressDialog.dismiss();
        } catch (Exception e) {
            progressDialog.dismiss();
            e.printStackTrace();
        }
    }
}
