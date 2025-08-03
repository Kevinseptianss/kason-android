package com.kason.pos.admin.fragment;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.admin.activiy.StaffsListActivity;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonDetails;
import com.kason.pos.login.LoginActivity;
import com.kason.pos.utility.KSFnc;

public class SettingDashFragment extends Fragment {

    KSFnc ksFnc;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_dash_setting, container, false);

        ksFnc = new KSFnc();
        Button btnSignout = (Button) root.findViewById(R.id.btnSignOut);
        View btnStaffAccount = (View) root.findViewById(R.id.view7);

        btnStaffAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), StaffsListActivity.class);
                startActivity(intent);
            }
        });

        try {

            Gson gson = new Gson();

            TextView tvShopName = root.findViewById(R.id.tvShopName);
            TextView tvShopAddress = root.findViewById(R.id.tvShopAddress);
            TextView tvShopNumbers = root.findViewById(R.id.tvShopNumbers);
            TextView tvShopEmail = root.findViewById(R.id.tvShopEmail);
            TextView tvShopExpired = root.findViewById(R.id.tvShopExpired);

            JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getContext(), "details.ks"), JsonDataArray.class);
            JsonDetails jsonDetails = gson.fromJson(jsonDataArray.data[0], JsonDetails.class);
            tvShopName.setText(jsonDetails.shopname);
            tvShopAddress.setText(jsonDetails.shopaddress + ", " + jsonDetails.shopcity + ", " + jsonDetails.shopprovince + ", " + jsonDetails.shopstate);
            tvShopNumbers.setText(jsonDetails.shopphone);
            tvShopEmail.setText(jsonDetails.email);
            tvShopExpired.setText(jsonDetails.exp);

        } catch (Exception e) {
            e.printStackTrace();
        }

        btnSignout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DialogInterface.OnClickListener dialogClickListener = new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        switch (which){
                            case DialogInterface.BUTTON_POSITIVE:
                                ksFnc.DeleteFile(getContext(), "details.ks");
                                ksFnc.DeleteFile(getContext(), "items.ks");
                                ksFnc.DeleteFile(getContext(), "key.ks");
                                ksFnc.DeleteFile(getContext(), "setup.ks");
                                ksFnc.DeleteFile(getContext(), "transacions.ks");
                                ksFnc.DeleteFile(getContext(), "grandtotal.ks");

                                Intent intent = new Intent(getContext(), LoginActivity.class);
                                startActivity(intent);
                                getActivity().finish();
                                break;

                            case DialogInterface.BUTTON_NEGATIVE:
                                //No button clicked
                                break;
                        }
                    }
                };

                AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                builder.setMessage("Are you sure?").setPositiveButton("Yes", dialogClickListener).setNegativeButton("No", dialogClickListener).show();
            }
        });

        return root;
    }
}
