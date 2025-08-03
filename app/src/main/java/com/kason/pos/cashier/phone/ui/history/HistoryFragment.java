package com.kason.pos.cashier.phone.ui.history;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonDetails;
import com.kason.pos.R;
import com.kason.pos.json.JsonReadData;
import com.kason.pos.utility.KSFnc;
import com.kason.pos.utility.MyListView;

import java.util.HashMap;
import java.util.Map;

public class HistoryFragment extends Fragment {

    SwipeRefreshLayout srlListHistory;
    ListView lvHistory;
    View root;
    KSFnc ksFnc;
    Gson gson;
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        root = inflater.inflate(R.layout.fragment_history, container, false);
        ksFnc = new KSFnc();
        gson = new Gson();

        ksFnc.SetAdapterHistory(getContext(), lvHistory, srlListHistory, "", "");

        srlListHistory = root.findViewById(R.id.srlListHistory);
        lvHistory = root.findViewById(R.id.lvListHistory);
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
                                ksFnc.SetAdapterHistory(getContext(), lvHistory, srlListHistory, "", "");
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

    @Override
    public void onResume() {
        super.onResume();
        ksFnc.SetAdapterHistory(getContext(), lvHistory, srlListHistory, "", "");
    }
}