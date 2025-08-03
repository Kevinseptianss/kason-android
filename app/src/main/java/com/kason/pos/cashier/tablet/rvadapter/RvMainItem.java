package com.kason.pos.cashier.tablet.rvadapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.kason.pos.R;

import java.util.List;

public class RvMainItem  extends RecyclerView.Adapter<RvMainItem.MyViewHolder> {
    private Context mContext;
    private List<RvItem> mData;
    private OnClickItemListener mOnClickItemListener;

    public RvMainItem (Context mContext, List<RvItem> mData, OnClickItemListener onClickItemListener) {
        this.mData = mData;
        this.mContext = mContext;
        this.mOnClickItemListener = onClickItemListener;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        LayoutInflater mInflater = LayoutInflater.from(mContext);
        view = mInflater.inflate(R.layout.cardview_item, parent, false);
        return new MyViewHolder(view, mOnClickItemListener);
    }

    @SuppressLint({"DefaultLocale", "SetTextI18n"})
    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        if (!mData.get(position).getItemImage().isEmpty()) {
            byte[] decodedString = Base64.decode(mData.get(position).getItemImage(), Base64.DEFAULT);
            Bitmap imgProduct = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
            Drawable imgProduct2 = new BitmapDrawable(holder.itemView.getResources(), imgProduct);
            holder.ivItemImage.setImageDrawable(imgProduct2);
            holder.tvIcon.setVisibility(View.GONE);
        } else {
            holder.tvIcon.setVisibility(View.VISIBLE);
            holder.ivItemImage.setVisibility(View.GONE);
        }
        holder.tvItemName.setText(mData.get(position).getItemName());
        holder.tvIcon.setText(mData.get(position).getItemName().substring(0, 1).toUpperCase() + mData.get(position).getItemName().substring(1, 2).toLowerCase());
    }

    @Override
    public int getItemCount() {
        return mData.size();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        ImageView ivItemImage;
        TextView tvItemName;
        TextView tvIcon;
        CardView cvItem;
        OnClickItemListener onClickItemListener;

        public MyViewHolder (View itemView, OnClickItemListener onClickItemListener) {
            super(itemView);

            ivItemImage = (ImageView) itemView.findViewById(R.id.ivItemImage);
            tvItemName = (TextView) itemView.findViewById(R.id.tvItemName);
            tvIcon = (TextView) itemView.findViewById(R.id.tvIcon);
            cvItem = (CardView) itemView.findViewById(R.id.cvItem);
            this.onClickItemListener = onClickItemListener;
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View v) {
            onClickItemListener.OnItemClick(getAdapterPosition());
        }
    }

    public interface OnClickItemListener {
        void OnItemClick(int position);
    }
}
