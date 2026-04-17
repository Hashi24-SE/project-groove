package com.hapi.project_groove.adapter;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import com.bumptech.glide.Glide;
import com.hapi.project_groove.R;
//import com.hapi.project_groove.SingleProductFragment;
import com.hapi.project_groove.SingleProductViewFragment;
import com.hapi.project_groove.model.Product;
public class HomeItemAdapter extends RecyclerView.Adapter<HomeItemAdapter.ProductViewHolder> {

    private List<Product> productList;
    private FragmentActivity activity;

    public HomeItemAdapter(List<Product> productList, FragmentActivity activity) {
        this.productList = productList;
        this.activity = activity;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.homeitemlayout, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        holder.titleTextView.setText(productList.get(position).getTitle());
        holder.priceTextView.setText(productList.get(position).getPrice()+ " Quantity");
        holder.productItemQuantity.setText("Rs: " +  productList.get(position).getQuantity());
        holder.artistName.setText(productList.get(position).getArtistName());

        Glide.with(activity).load(activity.getString(R.string.url) + "images/" + productList.get(position).getItemId() + "/image0.png").into(holder.imageView);

        holder.constraintLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //single Product
                FragmentManager fragmentManager = activity.getSupportFragmentManager();
                SingleProductViewFragment.id = productList.get(position).getItemId();
                fragmentManager.beginTransaction().
                        replace(R.id.container1, new SingleProductViewFragment())
                        .commit();

            }
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    static class ProductViewHolder extends RecyclerView.ViewHolder {

        TextView titleTextView;
        TextView artistName;
        TextView priceTextView;
        TextView productItemQuantity;
        ImageView imageView;
        ConstraintLayout constraintLayout;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.productItemTitle);
            priceTextView = itemView.findViewById(R.id.productItemPrice);
            productItemQuantity = itemView.findViewById(R.id.productItemQuantity);
            imageView = itemView.findViewById(R.id.productItemImage);
            constraintLayout = itemView.findViewById(R.id.productItemConstraintLayout);
            artistName = itemView.findViewById(R.id.productItemArtistName);

        }
    }
}
