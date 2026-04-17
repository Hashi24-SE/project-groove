package com.hapi.project_groove.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hapi.project_groove.R;
import com.hapi.project_groove.model.Order;

import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private List<Order> orderList;
    private OnOrderConfirmedListener listener;

    public interface OnOrderConfirmedListener {
        void onOrderConfirmed(Order order);
    }

    public OrderAdapter(List<Order> orderList, OnOrderConfirmedListener listener) {
        this.orderList = orderList;
        this.listener = listener;
    }

@NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.order_item, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        holder.recordName.setText(order.getRecordName());
        holder.quantity.setText("Quantity: " + order.getQty());

        holder.confirmButton.setOnClickListener(v -> {
            listener.onOrderConfirmed(order);
        });
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    public static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView recordName, quantity;
        Button confirmButton;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            recordName = itemView.findViewById(R.id.recordName);
            quantity = itemView.findViewById(R.id.quantity);
            confirmButton = itemView.findViewById(R.id.confirmButton);
        }
    }
}
