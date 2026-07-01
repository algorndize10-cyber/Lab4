package com.example.lab4;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText etName, etPrice;
    Button btnAdd;
    ListView listView;

    DatabaseReference databaseReference;
    ArrayList<Product> productList;
    ArrayAdapter<String> adapter;
    ArrayList<String> displayList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etName = findViewById(R.id.etName);
        etPrice = findViewById(R.id.etPrice);
        btnAdd = findViewById(R.id.btnAdd);
        listView = findViewById(R.id.listView);

        productList = new ArrayList<>();
        displayList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        listView.setAdapter(adapter);

        databaseReference = FirebaseDatabase.getInstance("https://lab4-seg2105-3c647-default-rtdb.firebaseio.com").getReference("products");

        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                productList.clear();
                displayList.clear();
                for (DataSnapshot data : snapshot.getChildren()) {
                    Product product = data.getValue(Product.class);
                    if (product != null) {
                        productList.add(product);
                        displayList.add(product.name + " - $" + product.price);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Erreur: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        btnAdd.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String price = etPrice.getText().toString().trim();

            if (name.isEmpty() || price.isEmpty()) {
                Toast.makeText(this, "Remplis les deux champs", Toast.LENGTH_SHORT).show();
                return;
            }

            String id = databaseReference.push().getKey();
            Product product = new Product(id, name, price);
            databaseReference.child(id).setValue(product);

            etName.setText("");
            etPrice.setText("");
            Toast.makeText(this, "Produit ajouté !", Toast.LENGTH_SHORT).show();
        });

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Product selected = productList.get(position);
            showUpdateDeleteDialog(selected);
        });
    }

    private void showUpdateDeleteDialog(Product product) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Modifier ou Supprimer");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_update, null);
        builder.setView(dialogView);

        EditText etNewName = dialogView.findViewById(R.id.etNewName);
        EditText etNewPrice = dialogView.findViewById(R.id.etNewPrice);
        Button btnUpdate = dialogView.findViewById(R.id.btnUpdate);
        Button btnDelete = dialogView.findViewById(R.id.btnDelete);

        etNewName.setText(product.name);
        etNewPrice.setText(product.price);

        AlertDialog dialog = builder.create();

        btnUpdate.setOnClickListener(v -> {
            String newName = etNewName.getText().toString().trim();
            String newPrice = etNewPrice.getText().toString().trim();
            databaseReference.child(product.id).setValue(new Product(product.id, newName, newPrice));
            Toast.makeText(this, "Produit mis à jour !", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        btnDelete.setOnClickListener(v -> {
            databaseReference.child(product.id).removeValue();
            Toast.makeText(this, "Produit supprimé !", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
    }
}