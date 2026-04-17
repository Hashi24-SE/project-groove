package com.hapi.project_groove;

import android.content.ContentResolver;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.hapi.project_groove.util.StatusBarUtil;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;


import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;




public class AddVinylRecordsActivity extends AppCompatActivity {

    FirebaseFirestore firestore = FirebaseFirestore.getInstance();
    HashMap<String, String> genreMap = new HashMap<>();
    HashMap<String, String> sizeMap = new HashMap<>();


    private Uri firstImageUri;
    ActivityResultLauncher<PickVisualMediaRequest> firstImagePicker =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    firstImageUri = uri;
                    Log.d("logTP", "Selected first Image URI: " + uri.toString());
                } else {
                    Log.d("logTP", "No media selected");
                    firstImageUri = null;
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_vinyl_records);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.addProduct), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        StatusBarUtil.setStatusBarColor(this, getResources().getColor(R.color.color1));



        loadGenreFromFirebase();
        loadSizeFromFirebase();

        Button addRecord = findViewById(R.id.buttonAddRecord);
        addRecord.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                addProductToFirebase();
            }
        });


        findViewById(R.id.addProductImageButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.d("logTP", "Button Clicked");
                firstImagePicker.launch(new PickVisualMediaRequest.Builder().setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE).build());
            }
        });

    }

    private void loadGenreFromFirebase() {
        firestore.collection("genre").get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            List<DocumentSnapshot> documentSnapshotList = task.getResult().getDocuments();
                            List<String> brandNames = new ArrayList<>(); // More descriptive name
                            for (DocumentSnapshot documentSnapshot : documentSnapshotList) {
                                String genreName = documentSnapshot.getString("name");
                                String genreId = documentSnapshot.getId();
                                genreMap.put(genreName, genreId);
                                brandNames.add(genreName);
                            }
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                    AddVinylRecordsActivity.this,
                                    R.layout.genre, // Assuming you have this layout
                                    brandNames
                            );

                            Spinner spinner = findViewById(R.id.genreSpinner);
                            spinner.setAdapter(adapter);
                            spinner.invalidate();
                        } else {
                            Toast.makeText(AddVinylRecordsActivity.this, "Error loading genre. Please try again!", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void loadSizeFromFirebase() {
        firestore.collection("size").get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            List<DocumentSnapshot> documentSnapshotList = task.getResult().getDocuments();
                            List<String> sizes = new ArrayList<>(); // More descriptive name
                            for (DocumentSnapshot documentSnapshot : documentSnapshotList) {
                                String size = documentSnapshot.getString("name");
                                String sizeId = documentSnapshot.getId();
                                sizeMap.put(size, sizeId);
                                sizes.add(size);
                            }
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                    AddVinylRecordsActivity.this,
                                    R.layout.size, // Assuming you have this layout
                                    sizes
                            );

                            Spinner spinner = findViewById(R.id.addProductSpinnerSize);
                            spinner.setAdapter(adapter);
                            spinner.invalidate();
                        } else {
                            Toast.makeText(AddVinylRecordsActivity.this, "Error loading sizes. Please try again!", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void addProductToFirebase() {
        EditText artistACT = findViewById(R.id.artistACT);
        Spinner genreSpinner = findViewById(R.id.genreSpinner);
        EditText addProductTitle = findViewById(R.id.addProductTitle);
        Spinner sizeSpinner = findViewById(R.id.addProductSpinnerSize);
        EditText addProductDescription = findViewById(R.id.addProductDescription);
        EditText addProductPrice = findViewById(R.id.addProductPrice);
        EditText addProductQty = findViewById(R.id.addProductQty);

        String artistName = artistACT.getText().toString().trim();
        String genreSprin = genreSpinner.getSelectedItem().toString();
        String genreId = genreMap.get(genreSprin);
        String addTitle = addProductTitle.getText().toString().trim();
        String sizeSprin = sizeSpinner.getSelectedItem().toString();
        String sizeId = sizeMap.get(sizeSprin);
        String addDescription = addProductDescription.getText().toString().trim();
        String addPrice = addProductPrice.getText().toString().trim();
        String addQty = addProductQty.getText().toString().trim();

        // Input Validations
        if (artistName.isEmpty()) {
            artistACT.setError("Name is required");
            return;
        }

        if (addTitle.isEmpty()) {
            addProductTitle.setError("Name is required");
            return;
        }

        if (addPrice.isEmpty()) {
            addProductPrice.setError("Price is required");
            return;
        }

        if (addQty.isEmpty()) {
            addProductQty.setError("Quantity is required");
            return;
        }

        if (addDescription.isEmpty()) {
            addProductDescription.setError("Description is required");
            return;
        }

        if (firstImageUri == null) {
            addProductDescription.setError("Please Select First Image");
            return;
        }

        HashMap<String, Object> productMap = new HashMap<>();
        productMap.put("artistName", artistName);
        productMap.put("genreId", genreId);
        productMap.put("productTitle", addTitle);
        productMap.put("productPrice", addPrice);
        productMap.put("addQty", addQty);
        productMap.put("size", sizeId);
        productMap.put("addDescription", addDescription);
        productMap.put("status", true);

        // Add Date and Time
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        String dateTime = sdf.format(new Date());
        productMap.put("createdAt", dateTime);

        // Image URL Removed as per request

        firestore.collection("records")
                .add(productMap)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference documentReference) {
                        Toast.makeText(AddVinylRecordsActivity.this, "Product added successfully", Toast.LENGTH_SHORT).show();
                        // Clear the input fields here
                        artistACT.setText("");
                        addProductTitle.setText("");
                        addProductPrice.setText("");
                        addProductQty.setText("");
                        addProductDescription.setText("");
                        // Image related lines removed
                        uploadImages(documentReference.getId());
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(AddVinylRecordsActivity.this, "Failed to add record: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });


    }


    private File getFileFromContentUri(Uri contentUri) {
        File file = null;
        try {
            ContentResolver contentResolver = this.getContentResolver();
            String fileName = getFileName(contentUri);
            if (fileName != null) {
                file = new File(this.getCacheDir(), fileName);
                InputStream inputStream = contentResolver.openInputStream(contentUri);
                OutputStream outputStream = new FileOutputStream(file);
                byte[] buffer = new byte[4 * 1024]; // 4KB buffer
                int read;
                while ((read = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, read);
                }
                outputStream.flush();
                outputStream.close();
                inputStream.close();
            }
        } catch (Exception e) {
            Log.e("logTP", "Error getting file from content URI: " + e.getMessage());
        }
        return file;
    }

    private String getFileName(Uri uri) {
        String result = null;
        if (uri.getScheme().equals("content")) {
            try (Cursor cursor = this.getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (index != -1) {
                        result = cursor.getString(index);
                    }
                }
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) {
                result = result.substring(cut + 1);
            }
        }
        return result;
    }

    private void uploadImages(String productId) {

        new Thread(new Runnable() {
            @Override
            public void run() {
                Log.d("logTP", "Image Thread");
                OkHttpClient client = new OkHttpClient();
                MediaType MEDIA_TYPE_PNG = MediaType.parse("image/png");

                MultipartBody.Builder builder = new MultipartBody.Builder().setType(MultipartBody.FORM);

                File firstImageFile = getFileFromContentUri(firstImageUri);
                builder.addFormDataPart("image0", firstImageFile.getName(), RequestBody.create(firstImageFile, MEDIA_TYPE_PNG));

                builder.addFormDataPart("product_id", productId);

                RequestBody requestBody = builder.build();

                Request request = new Request.Builder()
                        .url(getString(R.string.url)+"/Image")
                        .post(requestBody)
                        .build();


                try (Response response = client.newCall(request).execute()) {
                    if (response.isSuccessful()) {
                        Log.d("logTP", "Images uploaded successfully");
                    } else {
                        Log.e("logTP", "Failed to upload images: " + response.body().string());
                    }
                } catch (IOException e) {
                    Log.e("logTP", "Error uploading images: " + e.getMessage());
                }
            }
        }
        ).start();
    }

}