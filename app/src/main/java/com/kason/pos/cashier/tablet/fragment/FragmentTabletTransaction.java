package com.kason.pos.cashier.tablet.fragment;

import android.app.ProgressDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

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
import com.kason.pos.json.JsonDetails;
import com.kason.pos.json.JsonPostState;
import com.kason.pos.json.JsonReadData;
import com.kason.pos.json.JsonUserInfo;
import com.kason.pos.utility.KSFnc;
import com.kason.pos.utility.MyListView;
import com.kason.pos.utility.Utils;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static android.widget.Toast.LENGTH_SHORT;

public class FragmentTabletTransaction extends Fragment {
    SwipeRefreshLayout srlListHistory;
    View root;

    String sIDOrder;
    String srpGrandTotal;
    String sTransaction;
    String sOrigin;

    ListView lvListHistory;

    ProgressDialog progressDialog;

    LinearLayout llHistoryButton;
    TextView tvPayment;
    TextView tvRN;
    TextView tvID;
    TextView tvDate;
    TextView tvTime;
    TextView tvCust;
    TextView tvSelectTransaction;
    Button btnPrint;
    Button btnRefund;
    MyListView lvHistoryDetails;

    KSFnc ksFnc;
    Gson gson;
    int iLvItemMenu;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        root = inflater.inflate(R.layout.fragment_tablet_transaction, container, false);
        ksFnc = new KSFnc();
        gson = new Gson();

        llHistoryButton = (LinearLayout) root.findViewById(R.id.llHistoryButton);
        tvPayment = (TextView) root.findViewById(R.id.tvDetailsPayment);
        tvRN = (TextView) root.findViewById(R.id.tvDetailsRN);
        tvID = (TextView) root.findViewById(R.id.tvDetailsID);
        tvDate = (TextView) root.findViewById(R.id.tvDetailsDate);
        tvTime = (TextView) root.findViewById(R.id.tvDetailsTime);
        tvCust = (TextView) root.findViewById(R.id.tvDetailsCust);
        tvSelectTransaction = (TextView) root.findViewById(R.id.tvSelectTransaction);
        btnPrint = (Button) root.findViewById(R.id.btnDetailsReprint);
        btnRefund = (Button) root.findViewById(R.id.btnDetailsRefund);
        lvHistoryDetails = (MyListView) root.findViewById(R.id.lvHistoryDetails);

        srlListHistory = root.findViewById(R.id.srlListHistory);
        lvListHistory = root.findViewById(R.id.lvListHistory);

        iLvItemMenu = 10;

        lvListHistory.setOnScrollListener(new AbsListView.OnScrollListener() {
            private int currentVisibleItemCount;
            private int currentScrollState;
            private int currentFirstVisibleItem;
            private int totalItem;
            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {
                this.currentScrollState = scrollState;
                this.isScrollCompleted();
            }

            @Override
            public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                this.currentFirstVisibleItem = firstVisibleItem;
                this.currentVisibleItemCount = visibleItemCount;
                this.totalItem = totalItemCount;
            }

            private void isScrollCompleted() {
                if (totalItem - currentFirstVisibleItem == currentVisibleItemCount
                        && this.currentScrollState == SCROLL_STATE_IDLE) {
                    iLvItemMenu += 5;
                    ksFnc.SetAdapterHistoryTablet(
                            getContext(),
                            getActivity(),
                            lvListHistory,
                            srlListHistory,
                            "",
                            "",
                            llHistoryButton,
                            tvPayment,
                            tvRN,
                            tvID,
                            tvDate,
                            tvTime,
                            tvCust,
                            btnPrint,
                            btnRefund,
                            lvHistoryDetails,
                            tvSelectTransaction,
                            iLvItemMenu
                    );
                }
            }
        });

        ksFnc.SetAdapterHistoryTablet(
                getContext(),
                getActivity(),
                lvListHistory,
                srlListHistory,
                "",
                "",
                llHistoryButton,
                tvPayment,
                tvRN,
                tvID,
                tvDate,
                tvTime,
                tvCust,
                btnPrint,
                btnRefund,
                lvHistoryDetails,
                tvSelectTransaction,
                iLvItemMenu
        );

        srlListHistory.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                JsonDataArray jsonDataArrayy = gson.fromJson(ksFnc.ReadFile(getContext(), "details.ks"), JsonDataArray.class);
                final JsonDetails jsonDetails = gson.fromJson(jsonDataArrayy.data[0], JsonDetails.class);
                StringRequest request = new StringRequest(Request.Method.POST, "https://kason.id/pos/android/req.php",
                        new Response.Listener<String>() {
                            @Override
                            public void onResponse(String response) {
                                JsonReadData jsonReadData = gson.fromJson(response, JsonReadData.class);
                                JsonDataArray jsonDataArray = new JsonDataArray(jsonReadData.transactions);
                                ksFnc.WriteFile(getContext(),"transactions.ks", gson.toJson(jsonDataArray));
                                ksFnc.SetAdapterHistoryTablet(
                                        getContext(),
                                        getActivity(),
                                        lvListHistory,
                                        srlListHistory,
                                        "",
                                        "",
                                        llHistoryButton,
                                        tvPayment,
                                        tvRN,
                                        tvID,
                                        tvDate,
                                        tvTime,
                                        tvCust,
                                        btnPrint,
                                        btnRefund,
                                        lvHistoryDetails,
                                        tvSelectTransaction,
                                        iLvItemMenu
                                );
                            }
                        }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(getContext(), error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                }) {
                    @Override
                    protected Map<String, String> getParams()  {
                        Map<String,String> params = new HashMap<>();
                        params.put("state", "getdatatransactions");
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

        return root;
    }




    public void showPDialog() {
        this.progressDialog = new ProgressDialog(getContext());
        progressDialog.setCancelable(false);
        progressDialog.setTitle("Please Wait");
        progressDialog.setMessage("Printing receipt!");
        progressDialog.show();
    }

    @Override
    public void onResume() {
        super.onResume();
        ksFnc.SetAdapterHistoryTablet(
                getContext(),
                getActivity(),
                lvListHistory,
                srlListHistory,
                "",
                "",
                llHistoryButton,
                tvPayment,
                tvRN,
                tvID,
                tvDate,
                tvTime,
                tvCust,
                btnPrint,
                btnRefund,
                lvHistoryDetails,
                tvSelectTransaction,
                iLvItemMenu
        );
    }
}
