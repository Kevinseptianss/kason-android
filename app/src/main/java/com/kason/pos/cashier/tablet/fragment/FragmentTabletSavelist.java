package com.kason.pos.cashier.tablet.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.utility.KSFnc;

public class FragmentTabletSavelist extends Fragment {
    View root;
    KSFnc ksFnc;
    Gson gson;
    ImageView ivBackSavelist, ivAddItems, ivDeleteSavelist;
    ImageButton btnPrintSavelist;
    TextView tvSavelistName, tvSelectTransaction;
    Button btnPayBasket;
    ListView lvSavelist;
    ListView lvSavelistDetails;
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        root = inflater.inflate(R.layout.fragment_tablet_savelist, container, false);
        ksFnc = new KSFnc();
        gson = new Gson();
        ivBackSavelist = root.findViewById(R.id.ivBackSavelist);
        ivAddItems = root.findViewById(R.id.ivAddItems);
        tvSavelistName = root.findViewById(R.id.tvSaveListName);
        tvSelectTransaction = root.findViewById(R.id.tvSelectTransaction);
        ivDeleteSavelist = root.findViewById(R.id.ivDeleteSavelist);
        btnPrintSavelist = root.findViewById(R.id.btnPrintSavelist);
        btnPayBasket = root.findViewById(R.id.btnPaySavelist);
        lvSavelist = root.findViewById(R.id.lvListHistory);
        lvSavelistDetails = root.findViewById(R.id.lvBasketItem);

        ImageView ivBackSavelist = root.findViewById(R.id.ivBackSavelist);

        ivBackSavelist.setVisibility(View.GONE);

        ksFnc.SetAdapterSavelist(getContext(),getActivity(),lvSavelist,lvSavelistDetails,tvSavelistName,tvSelectTransaction,ivAddItems,ivDeleteSavelist,btnPrintSavelist,btnPayBasket,true);
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
    }
}
