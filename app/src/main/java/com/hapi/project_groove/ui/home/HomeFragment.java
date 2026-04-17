package com.hapi.project_groove.ui.home;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.hapi.project_groove.R;
import com.hapi.project_groove.SignInActivity;
import com.hapi.project_groove.SignUpActivity;
import com.hapi.project_groove.adapter.HomeItemAdapter;
import com.hapi.project_groove.databinding.FragmentHomeBinding;
import com.hapi.project_groove.model.Product;
import com.hapi.project_groove.util.IntentUtil;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_home, container, false);

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        ImageButton imageButton = view.findViewById(R.id.imageButton);

        imageButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                IntentUtil.startActivity(getActivity(), SignUpActivity.class);
            }
        });

        ArrayList<Product> productList = new ArrayList();
        HomeItemAdapter HomeItemAdapter = new HomeItemAdapter(productList, getActivity());

        RecyclerView recyclerView = view.findViewById(R.id.recordsOfTheWeekRecyclerView);

        firestore.collection("records")
                .get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        List<DocumentSnapshot> documents = task.getResult().getDocuments();

                        for (DocumentSnapshot document : documents) {
                            String artistName = String.valueOf(document.get("artistName"));
                            String title = document.getString("productTitle");
                            String price = String.valueOf(document.get("productPrice"));
                            String qty = String.valueOf(document.get("addQty"));

                            productList.add(new Product(document.getId(), artistName,title, price, qty));

                        }
                       HomeItemAdapter.notifyDataSetChanged();
                        Log.i("tag1", String.valueOf(productList.size()));
                    }
                });

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(HomeItemAdapter);

//        view.findViewById(R.id.homeSearchButton).setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                EditText searchText = view.findViewById(R.id.homeSearchText);
//                productList.clear();
//                firestore.collection("product")
//                        .where(Filter.greaterThanOrEqualTo("gameName", String.valueOf(searchText.getText())))
//                        .get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
//                            @Override
//                            public void onComplete(@NonNull Task<QuerySnapshot> task) {
//                                List<DocumentSnapshot> documents = task.getResult().getDocuments();
//
//                                for (DocumentSnapshot document : documents) {
//                                    String title = document.getString("gameName");
//                                    String price = String.valueOf(document.get("gamePrice"));
//                                    String soldCount = String.valueOf(document.get("gameQuantity"));
//
//                                    productList.add(new Product(document.getId(), title, price, soldCount));
//
//                                }
//                                productAdapter.notifyDataSetChanged();
//                            }
//                        });
//
//                recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
//                recyclerView.setAdapter(productAdapter);
//            }
//        });
    }

}