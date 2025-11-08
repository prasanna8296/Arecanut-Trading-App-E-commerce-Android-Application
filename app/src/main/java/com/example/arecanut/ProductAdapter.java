package com.example.arecanut;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.squareup.picasso.Picasso;

public class ProductAdapter extends FirebaseRecyclerAdapter<MainModel, ProductAdapter.ViewHolder> {

    public interface OnProductClickListener {
        void onProductClick(String productId);
    }

    private final Context context;
    private final OnProductClickListener onProductClickListener;

    public ProductAdapter(Context context, FirebaseRecyclerOptions<MainModel> options, OnProductClickListener onProductClickListener) {
        super(options);
        this.context = context;
        this.onProductClickListener = onProductClickListener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView img;
        TextView category, quantity, quality, price, description, location, sp2;

        public ViewHolder(View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.img1);
            category = itemView.findViewById(R.id.categorytext);
            quantity = itemView.findViewById(R.id.quantitytext);
            quality = itemView.findViewById(R.id.qualitytext);
            price = itemView.findViewById(R.id.pricetext);
            sp2 = itemView.findViewById(R.id.spinner2txt);
        }
    }

    @Override
    protected void onBindViewHolder(@NonNull ViewHolder holder, int position, @NonNull MainModel model) {
        holder.category.setText(model.getCategory());
        holder.quality.setText(model.getSp1());
        holder.sp2.setText(model.getSp2());
        holder.quantity.setText(model.getQuantity());
        holder.price.setText(model.getPrice());
        holder.img.setScaleType(ImageView.ScaleType.FIT_XY);
        Picasso.get().load(model.getImageUrl()).into(holder.img);

        holder.itemView.setOnClickListener(v -> {
            if (onProductClickListener != null) {
                onProductClickListener.onProductClick(getRef(position).getKey());
            }
        });
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.view_product, parent, false);
        return new ViewHolder(view);
    }
}
