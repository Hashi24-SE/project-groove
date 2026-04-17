package com.hapi.project_groove;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.hapi.project_groove.ui.home.HomeFragment;
import com.hapi.project_groove.util.IntentUtil;

public class SingleProductViewFragment extends Fragment {

    public static String id;

    String price;

//    @Override
//    public void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//
//    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_single_product_view, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageButton imageButton = view.findViewById(R.id.homeButton);
        imageButton.setOnClickListener(view1 -> {
            IntentUtil.startActivity(getActivity(), HomeActivity.class);
        });

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        TextView singleProductName = view.findViewById(R.id.productName);
        TextView artistName = view.findViewById(R.id.artistName);
        TextView singleProductPrice = view.findViewById(R.id.productPrice);
        TextView singleProductQuantity = view.findViewById(R.id.productStock);
        TextView singleProductGenre = view.findViewById(R.id.productGenre);
        TextView singleProductSize = view.findViewById(R.id.productSize);
        TextView singleProductDescription = view.findViewById(R.id.productDescription);
        Button bbn = view.findViewById(R.id.btnBuyNow);


        firestore.collection("records").document(id).get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                        DocumentSnapshot documentSnapshot = task.getResult();
                        if (documentSnapshot.exists()) {
                            String productTitle = String.valueOf(documentSnapshot.get("productTitle"));
                            String productArtist = String.valueOf(documentSnapshot.get("artistName"));
                            String productPrice = String.valueOf(documentSnapshot.get("productPrice"));
                            String productQty = String.valueOf(documentSnapshot.get("addQty"));
                            String genreId = String.valueOf(documentSnapshot.get("genreId"));
                            String sizeId = String.valueOf(documentSnapshot.get("size"));

                            final String[] productGenre = {""};
                            final String[] productSize = {""};

                            firestore.collection("genre")
                                    .document(genreId)
                                    .get()
                                    .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                                        @Override
                                        public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                                            DocumentSnapshot documentSnapshot1 = task.getResult();
                                            if (documentSnapshot1.exists()){
                                                singleProductGenre.setText("Genre: " + documentSnapshot1.get("name"));
                                            }
                                        }
                                    });

                            firestore.collection("size")
                                    .document(sizeId)
                                    .get()
                                    .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                                        @Override
                                        public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                                            DocumentSnapshot documentSnapshot2 = task.getResult();
                                            if (documentSnapshot2.exists()){
                                                singleProductSize.setText("Size: " + documentSnapshot2.get("name"));
                                            } else
                                                Log.i("tag1", "Error");
                                        }
                                    });

                            String productDescription = String.valueOf(documentSnapshot.get("addDescription"));

                            ImageView singleProductImage = view.findViewById(R.id.productImage);

                            Glide.with(SingleProductViewFragment.this).load( getString(R.string.url) + "images/" + id + "/image0.png").into(singleProductImage);

                            singleProductName.setText(productTitle);
                            artistName.setText("by"+" "+ productArtist);
                            singleProductPrice.setText("Price" +" \nRs." + productPrice);
                            singleProductQuantity.setText("Stock" + "\n" +productQty);
                            singleProductDescription.setText("Description" + "\n" + productDescription);
                        }
                    }
                });


    }
}